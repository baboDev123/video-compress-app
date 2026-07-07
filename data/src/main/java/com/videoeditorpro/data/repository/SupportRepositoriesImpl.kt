package com.videoeditorpro.data.repository

import android.content.Context
import com.arthenica.ffmpegkit.FFmpegKit
import com.videoeditorpro.domain.model.SizeEstimation
import com.videoeditorpro.domain.model.ThumbnailFrame
import com.videoeditorpro.domain.model.VideoMetadata
import com.videoeditorpro.domain.repository.EstimationRepository
import com.videoeditorpro.domain.repository.ThumbnailRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

@Singleton
class EstimationRepositoryImpl @Inject constructor() : EstimationRepository {

    override suspend fun estimateCompressionSize(
        metadata: VideoMetadata,
        targetBitrateKbps: Int?,
        targetWidth: Int?,
        targetHeight: Int?,
        durationMs: Long,
    ): SizeEstimation = withContext(Dispatchers.Default) {
        val videoBitrate = (targetBitrateKbps ?: 2500) * 1000
        val audioBitrate = metadata.audioBitrate.coerceAtLeast(128_000)
        val durationSec = durationMs / 1000.0
        val estimatedBytes = ((videoBitrate + audioBitrate) * durationSec / 8).roundToInt().toLong()
        val originalBytes = metadata.sizeBytes.coerceAtLeast(1)
        val ratio = estimatedBytes.toFloat() / originalBytes

        SizeEstimation(
            estimatedBytes = estimatedBytes,
            compressionRatio = ratio,
            originalBytes = originalBytes,
        )
    }
}

@Singleton
class ThumbnailRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val fileOperations: FileOperationsRepositoryImpl,
) : ThumbnailRepository {

    private val cacheDir: File
        get() = File(context.cacheDir, "thumbnails").also { if (!it.exists()) it.mkdirs() }

    override suspend fun generateThumbnails(uri: String, count: Int, durationMs: Long): List<ThumbnailFrame> =
        withContext(Dispatchers.IO) {
            val path = fileOperations.uriToPath(uri) ?: return@withContext emptyList()
            val interval = if (count <= 1) durationMs else durationMs / (count - 1)
            (0 until count).mapNotNull { index ->
                val positionMs = (index * interval).coerceAtMost(durationMs)
                getFrameAtPosition(uri, positionMs, path)?.let { framePath ->
                    ThumbnailFrame(positionMs, framePath)
                }
            }
        }

    override suspend fun getFrameAtPosition(uri: String, positionMs: Long): String? =
        withContext(Dispatchers.IO) {
            val path = fileOperations.uriToPath(uri) ?: return@withContext null
            getFrameAtPosition(uri, positionMs, path)
        }

    private fun getFrameAtPosition(uri: String, positionMs: Long, inputPath: String): String? {
        val outputFile = File(cacheDir, "frame_${uri.hashCode()}_$positionMs.jpg")
        if (outputFile.exists()) return outputFile.absolutePath

        val seconds = positionMs / 1000.0
        val command = "-ss $seconds -i \"$inputPath\" -frames:v 1 -q:v 2 -y \"${outputFile.absolutePath}\""
        val session = FFmpegKit.execute(command)
        return if (outputFile.exists() && outputFile.length() > 0) outputFile.absolutePath else null
    }

    override fun clearCache() {
        cacheDir.listFiles()?.forEach { it.delete() }
    }
}
