package com.videoeditorpro.data.ffmpeg

import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.FFmpegKitConfig
import com.arthenica.ffmpegkit.FFprobeKit
import com.arthenica.ffmpegkit.ReturnCode
import com.arthenica.ffmpegkit.Statistics
import com.arthenica.ffmpegkit.StatisticsCallback
import com.videoeditorpro.core.common.util.AppLogger
import com.videoeditorpro.domain.model.ProcessingJob
import com.videoeditorpro.domain.model.ProcessingType
import com.videoeditorpro.domain.model.VideoMetadata
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class ProcessingProgress(
    val percentage: Int,
    val timeMs: Long,
    val estimatedRemainingSeconds: Long,
)

@Singleton
class FFmpegProcessor @Inject constructor(
    private val commandBuilder: FFmpegCommandBuilderProvider,
) {
    private val cancelledJobs = mutableSetOf<String>()
    private val pausedJobs = mutableSetOf<String>()
    private val activeSessionRef = AtomicReference<Long?>(null)

    suspend fun getMetadata(inputPath: String): VideoMetadata = withContext(Dispatchers.IO) {
        val session = FFprobeKit.getMediaInformation(inputPath)
        val info = session.mediaInformation
            ?: throw IllegalStateException("Unable to read media information for $inputPath")

        val videoStream = info.streams?.firstOrNull { it.type == "video" }
        val audioStream = info.streams?.firstOrNull { it.type == "audio" }

        val durationMs = ((info.duration?.toDoubleOrNull() ?: 0.0) * 1000).toLong()
        val width = parseStreamInt(videoStream?.width)
        val height = parseStreamInt(videoStream?.height)
        val frameRate = parseFrameRate(videoStream?.averageFrameRate ?: videoStream?.realFrameRate)
        val videoBitrate = parseStreamInt(videoStream?.bitrate).takeIf { it > 0 }
            ?: parseStreamInt(info.bitrate)
        val audioBitrate = parseStreamInt(audioStream?.bitrate).takeIf { it > 0 } ?: 128_000

        VideoMetadata(
            durationMs = durationMs,
            width = width,
            height = height,
            frameRate = frameRate,
            videoBitrate = videoBitrate,
            audioBitrate = audioBitrate,
            videoCodec = videoStream?.codec ?: "unknown",
            audioCodec = audioStream?.codec ?: "unknown",
            sizeBytes = java.io.File(inputPath).length(),
        )
    }

    suspend fun processJob(
        job: ProcessingJob,
        inputPath: String,
        outputPath: String,
        metadata: VideoMetadata,
        imagePath: String? = null,
        onProgress: (ProcessingProgress) -> Unit,
    ): String = withContext(Dispatchers.IO) {
        if (job.id in cancelledJobs) {
            throw ProcessingCancelledException(job.id)
        }

        val command = commandBuilder.buildCommand(job, inputPath, outputPath, metadata, imagePath)
        AppLogger.i("Executing FFmpeg: $command")

        val totalDurationMs = metadata.durationMs.coerceAtLeast(1)
        val isComplete = AtomicBoolean(false)

        suspendCancellableCoroutine { continuation ->
            val statisticsCallback = StatisticsCallback { statistics: Statistics ->
                if (job.id in cancelledJobs) {
                    FFmpegKit.cancel(activeSessionRef.get() ?: return@StatisticsCallback)
                    return@StatisticsCallback
                }
                while (job.id in pausedJobs) {
                    Thread.sleep(200)
                }

                val timeMs = statistics.time.toLong()
                val percentage = ((timeMs.toDouble() / totalDurationMs) * 100).toInt().coerceIn(0, 99)
                val elapsedSec = (timeMs / 1000.0).coerceAtLeast(1.0)
                val processedFraction = timeMs.toDouble() / totalDurationMs
                val totalEstimatedSec = (elapsedSec / processedFraction).toLong()
                val remaining = (totalEstimatedSec - elapsedSec.toLong()).coerceAtLeast(0)

                onProgress(ProcessingProgress(percentage, timeMs, remaining))
            }

            FFmpegKitConfig.enableStatisticsCallback(statisticsCallback)

            val session = FFmpegKit.executeAsync(command) { completedSession ->
                FFmpegKitConfig.enableStatisticsCallback(null)
                activeSessionRef.set(null)

                if (job.id in cancelledJobs) {
                    if (continuation.isActive) {
                        continuation.resumeWithException(ProcessingCancelledException(job.id))
                    }
                    return@executeAsync
                }

                val returnCode = completedSession.returnCode
                if (ReturnCode.isSuccess(returnCode)) {
                    isComplete.set(true)
                    onProgress(ProcessingProgress(100, totalDurationMs, 0))
                    if (continuation.isActive) continuation.resume(outputPath)
                } else {
                    val failStack = completedSession.failStackTrace ?: "Unknown FFmpeg error"
                    AppLogger.e("FFmpeg failed: $failStack")
                    if (continuation.isActive) {
                        continuation.resumeWithException(
                            IllegalStateException(completedSession.output ?: failStack),
                        )
                    }
                }
            }
            activeSessionRef.set(session.sessionId)

            continuation.invokeOnCancellation {
                cancelledJobs.add(job.id)
                FFmpegKit.cancel(session.sessionId)
            }
        }
    }

    fun cancelJob(jobId: String) {
        cancelledJobs.add(jobId)
        activeSessionRef.get()?.let { FFmpegKit.cancel(it) }
    }

    fun pauseJob(jobId: String) {
        pausedJobs.add(jobId)
    }

    fun resumeJob(jobId: String) {
        pausedJobs.remove(jobId)
    }

    fun clearJobState(jobId: String) {
        cancelledJobs.remove(jobId)
        pausedJobs.remove(jobId)
    }

    private fun parseStreamInt(value: Any?): Int = when (value) {
        is Number -> value.toInt()
        is String -> value.toIntOrNull() ?: 0
        else -> 0
    }

    private fun parseFrameRate(rate: String?): Float {
        if (rate.isNullOrBlank()) return 30f
        return if (rate.contains("/")) {
            val parts = rate.split("/")
            val num = parts.getOrNull(0)?.toFloatOrNull() ?: 30f
            val den = parts.getOrNull(1)?.toFloatOrNull() ?: 1f
            if (den == 0f) 30f else num / den
        } else {
            rate.toFloatOrNull() ?: 30f
        }
    }
}

class ProcessingCancelledException(jobId: String) : Exception("Processing cancelled for job $jobId")

@Singleton
class FFmpegCommandBuilderProvider @Inject constructor() {

    fun buildCommand(
        job: ProcessingJob,
        inputPath: String,
        outputPath: String,
        metadata: VideoMetadata,
        imagePath: String?,
    ): String {
        return when (job.type) {
            ProcessingType.COMPRESS, ProcessingType.BATCH_COMPRESS -> {
                val compressionConfig = requireNotNull(job.compressionConfig)
                FFmpegCommandBuilder.buildCompressCommand(inputPath, outputPath, metadata, compressionConfig)
            }
            ProcessingType.TRIM -> {
                val trimConfig = requireNotNull(job.trimConfig)
                FFmpegCommandBuilder.buildTrimCommand(inputPath, outputPath, trimConfig, job.exportConfig)
            }
            ProcessingType.CROP -> {
                val cropConfig = requireNotNull(job.cropConfig)
                FFmpegCommandBuilder.buildCropCommand(inputPath, outputPath, metadata, cropConfig, job.exportConfig)
            }
            ProcessingType.WATERMARK -> {
                val watermarkConfig = requireNotNull(job.watermarkConfig)
                FFmpegCommandBuilder.buildWatermarkCommand(inputPath, outputPath, watermarkConfig, imagePath, metadata)
            }
            ProcessingType.SPEED -> {
                val speedConfig = requireNotNull(job.speedConfig)
                FFmpegCommandBuilder.buildSpeedCommand(inputPath, outputPath, speedConfig)
            }
            ProcessingType.AUDIO_EXTRACT -> {
                val audioExtractConfig = requireNotNull(job.audioExtractConfig)
                FFmpegCommandBuilder.buildAudioExtractCommand(inputPath, outputPath, audioExtractConfig)
            }
            ProcessingType.EXPORT -> {
                val exportConfig = requireNotNull(job.exportConfig)
                FFmpegCommandBuilder.buildExportCommand(inputPath, outputPath, metadata, exportConfig)
            }
        }
    }
}
