package com.videoeditorpro.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.videoeditorpro.domain.model.ProcessingHistory
import com.videoeditorpro.domain.model.ProcessingJob
import com.videoeditorpro.domain.model.ProcessingStatus
import com.videoeditorpro.domain.model.ProcessingType

@Entity(tableName = "processing_jobs")
data class ProcessingJobEntity(
    @PrimaryKey val id: String,
    val type: String,
    val inputUri: String,
    val inputName: String,
    val outputUri: String?,
    val outputName: String?,
    val status: String,
    val progress: Int,
    val estimatedRemainingSeconds: Long,
    val errorMessage: String?,
    val createdAt: Long,
    val jobJson: String,
)

@Entity(tableName = "processing_history")
data class ProcessingHistoryEntity(
    @PrimaryKey val id: String,
    val inputName: String,
    val outputName: String,
    val inputUri: String,
    val outputUri: String,
    val type: String,
    val inputSizeBytes: Long,
    val outputSizeBytes: Long,
    val durationMs: Long,
    val completedAt: Long,
)

fun ProcessingJobEntity.toDomain(job: ProcessingJob): ProcessingJob = job.copy(
    status = ProcessingStatus.valueOf(status),
    progress = progress,
    estimatedRemainingSeconds = estimatedRemainingSeconds,
    errorMessage = errorMessage,
    outputUri = outputUri,
    outputName = outputName,
)

fun ProcessingHistoryEntity.toDomain(): ProcessingHistory = ProcessingHistory(
    id = id,
    inputName = inputName,
    outputName = outputName,
    inputUri = inputUri,
    outputUri = outputUri,
    type = ProcessingType.valueOf(type),
    inputSizeBytes = inputSizeBytes,
    outputSizeBytes = outputSizeBytes,
    durationMs = durationMs,
    completedAt = completedAt,
)

fun ProcessingHistory.toEntity(): ProcessingHistoryEntity = ProcessingHistoryEntity(
    id = id,
    inputName = inputName,
    outputName = outputName,
    inputUri = inputUri,
    outputUri = outputUri,
    type = type.name,
    inputSizeBytes = inputSizeBytes,
    outputSizeBytes = outputSizeBytes,
    durationMs = durationMs,
    completedAt = completedAt,
)
