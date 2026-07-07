package com.videoeditorpro.data.repository

import com.videoeditorpro.data.local.dao.ProcessingHistoryDao
import com.videoeditorpro.data.local.dao.ProcessingJobDao
import com.videoeditorpro.data.local.entity.ProcessingJobEntity
import com.videoeditorpro.data.local.entity.toDomain
import com.videoeditorpro.data.local.entity.toEntity
import com.videoeditorpro.data.service.ProcessingQueueManager
import com.videoeditorpro.domain.model.ProcessingHistory
import com.videoeditorpro.domain.model.ProcessingJob
import com.videoeditorpro.domain.model.ProcessingStatus
import com.videoeditorpro.domain.repository.HistoryRepository
import com.videoeditorpro.domain.repository.ProcessingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProcessingRepositoryImpl @Inject constructor(
    private val jobDao: ProcessingJobDao,
    private val queueManager: ProcessingQueueManager,
    private val json: Json,
) : ProcessingRepository {

    override fun observeJobs(): Flow<List<ProcessingJob>> =
        jobDao.observeAll().map { entities ->
            entities.mapNotNull { entity ->
                runCatching {
                    val job = json.decodeFromString<ProcessingJob>(entity.jobJson)
                    entity.toDomain(job)
                }.getOrNull()
            }
        }

    override fun observeJob(jobId: String): Flow<ProcessingJob?> =
        jobDao.observeById(jobId).map { entity ->
            entity?.let {
                runCatching {
                    val job = json.decodeFromString<ProcessingJob>(it.jobJson)
                    it.toDomain(job)
                }.getOrNull()
            }
        }

    override suspend fun enqueueJob(job: ProcessingJob): String {
        val entity = ProcessingJobEntity(
            id = job.id,
            type = job.type.name,
            inputUri = job.inputUri,
            inputName = job.inputName,
            outputUri = job.outputUri,
            outputName = job.outputName,
            status = ProcessingStatus.QUEUED.name,
            progress = 0,
            estimatedRemainingSeconds = 0,
            errorMessage = null,
            createdAt = job.createdAt,
            jobJson = json.encodeToString(job),
        )
        jobDao.insert(entity)
        queueManager.enqueue(job)
        return job.id
    }

    override suspend fun cancelJob(jobId: String) {
        queueManager.cancel(jobId)
        updateStatus(jobId, ProcessingStatus.CANCELLED, 0, 0, "Cancelled by user")
    }

    override suspend fun pauseJob(jobId: String) {
        queueManager.pause(jobId)
        updateStatus(jobId, ProcessingStatus.PAUSED, getProgress(jobId), 0, null)
    }

    override suspend fun resumeJob(jobId: String) {
        queueManager.resume(jobId)
        updateStatus(jobId, ProcessingStatus.RUNNING, getProgress(jobId), 0, null)
    }

    override suspend fun retryJob(jobId: String) {
        val entity = jobDao.getById(jobId) ?: return
        val job = json.decodeFromString<ProcessingJob>(entity.jobJson)
        val resetJob = job.copy(status = ProcessingStatus.QUEUED, progress = 0, errorMessage = null)
        jobDao.insert(
            entity.copy(
                status = ProcessingStatus.QUEUED.name,
                progress = 0,
                errorMessage = null,
                jobJson = json.encodeToString(resetJob),
            ),
        )
        queueManager.enqueue(resetJob)
    }

    override suspend fun clearCompletedJobs() {
        jobDao.clearFinished()
    }

    private suspend fun updateStatus(
        jobId: String,
        status: ProcessingStatus,
        progress: Int,
        remaining: Long,
        error: String?,
    ) {
        val entity = jobDao.getById(jobId) ?: return
        jobDao.updateProgress(jobId, status.name, progress, remaining, error, entity.outputUri, entity.outputName)
    }

    private suspend fun getProgress(jobId: String): Int =
        jobDao.getById(jobId)?.progress ?: 0
}

@Singleton
class HistoryRepositoryImpl @Inject constructor(
    private val historyDao: ProcessingHistoryDao,
) : HistoryRepository {

    override fun observeHistory(): Flow<List<ProcessingHistory>> =
        historyDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun saveHistory(history: ProcessingHistory) {
        historyDao.insert(history.toEntity())
    }

    override suspend fun deleteHistory(id: String) {
        historyDao.delete(id)
    }

    override suspend fun clearHistory() {
        historyDao.clearAll()
    }
}
