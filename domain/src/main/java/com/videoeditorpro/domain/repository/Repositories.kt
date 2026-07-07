package com.videoeditorpro.domain.repository

import com.videoeditorpro.domain.model.AppPreferences
import com.videoeditorpro.domain.model.ProcessingHistory
import com.videoeditorpro.domain.model.ProcessingJob
import com.videoeditorpro.domain.model.SizeEstimation
import com.videoeditorpro.domain.model.ThumbnailFrame
import com.videoeditorpro.domain.model.VideoFile
import com.videoeditorpro.domain.model.VideoMetadata
import kotlinx.coroutines.flow.Flow

interface VideoRepository {
    suspend fun getVideoFiles(): List<VideoFile>
    suspend fun getVideoMetadata(uri: String): VideoMetadata
    suspend fun getRecentVideos(limit: Int = 20): List<VideoFile>
    suspend fun deleteVideo(uri: String): Boolean
    suspend fun renameVideo(uri: String, newName: String): Boolean
    suspend fun copyToOutput(uri: String, fileName: String, folderUri: String?): String?
}

interface ProcessingRepository {
    fun observeJobs(): Flow<List<ProcessingJob>>
    fun observeJob(jobId: String): Flow<ProcessingJob?>
    suspend fun enqueueJob(job: ProcessingJob): String
    suspend fun cancelJob(jobId: String)
    suspend fun pauseJob(jobId: String)
    suspend fun resumeJob(jobId: String)
    suspend fun retryJob(jobId: String)
    suspend fun clearCompletedJobs()
}

interface HistoryRepository {
    fun observeHistory(): Flow<List<ProcessingHistory>>
    suspend fun saveHistory(history: ProcessingHistory)
    suspend fun deleteHistory(id: String)
    suspend fun clearHistory()
}

interface PreferencesRepository {
    val preferences: Flow<AppPreferences>
    suspend fun updatePreferences(transform: (AppPreferences) -> AppPreferences)
}

interface ThumbnailRepository {
    suspend fun generateThumbnails(uri: String, count: Int, durationMs: Long): List<ThumbnailFrame>
    suspend fun getFrameAtPosition(uri: String, positionMs: Long): String?
    fun clearCache()
}

interface EstimationRepository {
    suspend fun estimateCompressionSize(
        metadata: VideoMetadata,
        targetBitrateKbps: Int?,
        targetWidth: Int?,
        targetHeight: Int?,
        durationMs: Long,
    ): SizeEstimation
}

interface FileOperationsRepository {
    suspend fun createOutputPath(fileName: String, extension: String, folderUri: String?): String
    suspend fun getFileSize(uri: String): Long
    suspend fun uriToPath(uri: String): String?
    suspend fun shareFile(uri: String)
    suspend fun openWithExternalApp(uri: String)
}
