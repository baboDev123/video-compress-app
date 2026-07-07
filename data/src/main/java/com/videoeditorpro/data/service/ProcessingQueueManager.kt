package com.videoeditorpro.data.service

import android.content.Context
import com.videoeditorpro.core.common.util.AppLogger
import com.videoeditorpro.core.common.util.FormatUtils
import com.videoeditorpro.data.ffmpeg.FFmpegProcessor
import com.videoeditorpro.data.ffmpeg.ProcessingCancelledException
import com.videoeditorpro.data.local.dao.ProcessingHistoryDao
import com.videoeditorpro.data.local.dao.ProcessingJobDao
import com.videoeditorpro.data.local.entity.ProcessingHistoryEntity
import com.videoeditorpro.data.repository.FileOperationsRepositoryImpl
import com.videoeditorpro.data.repository.VideoRepositoryImpl
import com.videoeditorpro.domain.model.AudioExportFormat
import com.videoeditorpro.domain.model.ProcessingJob
import com.videoeditorpro.domain.model.ProcessingStatus
import com.videoeditorpro.domain.model.ProcessingType
import com.videoeditorpro.domain.model.WatermarkType
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.util.concurrent.ConcurrentLinkedQueue
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProcessingQueueManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val ffmpegProcessor: FFmpegProcessor,
    private val fileOperations: FileOperationsRepositoryImpl,
    private val videoRepository: VideoRepositoryImpl,
    private val jobDao: ProcessingJobDao,
    private val historyDao: ProcessingHistoryDao,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val queue = ConcurrentLinkedQueue<ProcessingJob>()
    private val mutex = Mutex()
    private var isRunning = false

    private val _activeJobProgress = MutableStateFlow<ActiveJobProgress?>(null)
    val activeJobProgress: StateFlow<ActiveJobProgress?> = _activeJobProgress.asStateFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    fun enqueue(job: ProcessingJob) {
        queue.offer(job)
        VideoProcessingService.start(context)
        processNext()
    }

    fun cancel(jobId: String) {
        ffmpegProcessor.cancelJob(jobId)
        scope.launch {
            updateJob(jobId, ProcessingStatus.CANCELLED, 0, 0, "Cancelled")
            ffmpegProcessor.clearJobState(jobId)
        }
    }

    fun pause(jobId: String) {
        ffmpegProcessor.pauseJob(jobId)
        scope.launch { updateJob(jobId, ProcessingStatus.PAUSED, getCurrentProgress(jobId), 0, null) }
    }

    fun resume(jobId: String) {
        ffmpegProcessor.resumeJob(jobId)
        scope.launch { updateJob(jobId, ProcessingStatus.RUNNING, getCurrentProgress(jobId), 0, null) }
    }

    private fun processNext() {
        scope.launch {
            mutex.withLock {
                if (isRunning) return@launch
                val job = queue.poll() ?: run {
                    _isProcessing.value = false
                    return@launch
                }
                isRunning = true
                _isProcessing.value = true
                executeJob(job)
                isRunning = false
                processNext()
            }
        }
    }

    private suspend fun executeJob(job: ProcessingJob) {
        try {
            updateJob(job.id, ProcessingStatus.RUNNING, 0, 0, null)
            _activeJobProgress.value = ActiveJobProgress(job.id, job.inputName, 0, 0, ProcessingStatus.RUNNING)

            if (job.type == ProcessingType.BATCH_COMPRESS) {
                processBatch(job)
            } else {
                processSingle(job)
            }
        } catch (e: ProcessingCancelledException) {
            updateJob(job.id, ProcessingStatus.CANCELLED, 0, 0, "Cancelled")
        } catch (e: Exception) {
            AppLogger.e("Job ${job.id} failed", e)
            updateJob(job.id, ProcessingStatus.FAILED, 0, 0, e.message)
        } finally {
            ffmpegProcessor.clearJobState(job.id)
            _activeJobProgress.value = null
        }
    }

    private suspend fun processBatch(job: ProcessingJob) {
        val uris = job.batchInputUris.ifEmpty { listOf(job.inputUri) }
        val total = uris.size
        uris.forEachIndexed { index, uri ->
            val subJob = job.copy(
                id = "${job.id}_$index",
                inputUri = uri,
                type = ProcessingType.COMPRESS,
            )
            processSingle(subJob, batchIndex = index, batchTotal = total)
            val batchProgress = ((index + 1) * 100 / total)
            updateJob(job.id, ProcessingStatus.RUNNING, batchProgress, 0, null)
        }
        updateJob(job.id, ProcessingStatus.COMPLETED, 100, 0, null)
    }

    private suspend fun processSingle(
        job: ProcessingJob,
        batchIndex: Int = 0,
        batchTotal: Int = 1,
    ) {
        val inputPath = fileOperations.uriToPath(job.inputUri)
            ?: throw IllegalStateException("Cannot access input file")
        val metadata = videoRepository.getVideoMetadata(job.inputUri)

        val extension = when (job.type) {
            ProcessingType.AUDIO_EXTRACT -> job.audioExtractConfig?.format?.extension ?: "mp3"
            else -> job.exportConfig?.format?.extension ?: "mp4"
        }
        val fileName = job.exportConfig?.fileName ?: "export_${System.currentTimeMillis()}"
        val tempOutput = File(context.cacheDir, "output_${job.id}.$extension").absolutePath

        val imagePath = job.watermarkConfig?.let { config ->
            val imageUri = config.imageUri
            if (config.type != WatermarkType.TEXT && imageUri != null) {
                fileOperations.uriToPath(imageUri)
            } else null
        }

        val outputPath = ffmpegProcessor.processJob(
            job = job,
            inputPath = inputPath,
            outputPath = tempOutput,
            metadata = metadata,
            imagePath = imagePath,
        ) { progress ->
            val adjustedProgress = if (batchTotal > 1) {
                ((batchIndex * 100 + progress.percentage) / batchTotal)
            } else {
                progress.percentage
            }
            scope.launch {
                updateJob(job.id, ProcessingStatus.RUNNING, adjustedProgress, progress.estimatedRemainingSeconds, null)
                _activeJobProgress.value = ActiveJobProgress(
                    jobId = job.id,
                    jobName = job.inputName,
                    percentage = adjustedProgress,
                    remainingSeconds = progress.estimatedRemainingSeconds,
                    status = ProcessingStatus.RUNNING,
                )
            }
        }

        val finalUri = fileOperations.finalizeOutput(
            tempPath = outputPath,
            fileName = fileName,
            extension = extension,
            folderUri = job.exportConfig?.outputFolderUri,
        )

        val outputSize = fileOperations.getFileSize(finalUri)
        val inputSize = fileOperations.getFileSize(job.inputUri)

        val outputDisplayName = android.net.Uri.parse(finalUri).lastPathSegment ?: fileName
        updateJob(job.id, ProcessingStatus.COMPLETED, 100, 0, null, finalUri, outputDisplayName)

        historyDao.insert(
            ProcessingHistoryEntity(
                id = job.id,
                inputName = job.inputName,
                outputName = FormatUtils.sanitizeFileName(fileName),
                inputUri = job.inputUri,
                outputUri = finalUri,
                type = job.type.name,
                inputSizeBytes = inputSize,
                outputSizeBytes = outputSize,
                durationMs = metadata.durationMs,
                completedAt = System.currentTimeMillis(),
            ),
        )
    }

    private suspend fun updateJob(
        jobId: String,
        status: ProcessingStatus,
        progress: Int,
        remaining: Long,
        error: String?,
        outputUri: String? = null,
        outputName: String? = null,
    ) {
        val entity = jobDao.getById(jobId) ?: return
        jobDao.updateProgress(jobId, status.name, progress, remaining, error, outputUri ?: entity.outputUri, outputName ?: entity.outputName)
    }

    private suspend fun getCurrentProgress(jobId: String): Int =
        jobDao.getById(jobId)?.progress ?: 0
}
