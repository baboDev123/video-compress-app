package com.videoeditorpro.domain.usecase.compress

import com.videoeditorpro.domain.model.CompressionConfig
import com.videoeditorpro.domain.model.CompressionQuality
import com.videoeditorpro.domain.model.ProcessingJob
import com.videoeditorpro.domain.model.ProcessingType
import com.videoeditorpro.domain.model.SizeEstimation
import com.videoeditorpro.domain.model.VideoMetadata
import com.videoeditorpro.domain.repository.EstimationRepository
import com.videoeditorpro.domain.repository.ProcessingRepository
import com.videoeditorpro.domain.repository.VideoRepository
import java.util.UUID
import javax.inject.Inject

class CompressVideoUseCase @Inject constructor(
    private val processingRepository: ProcessingRepository,
    private val videoRepository: VideoRepository,
    private val estimationRepository: EstimationRepository,
) {
    suspend fun execute(
        inputUri: String,
        inputName: String,
        config: CompressionConfig,
        outputFileName: String,
        outputFolderUri: String?,
    ): String {
        val job = ProcessingJob(
            id = UUID.randomUUID().toString(),
            type = if (config.quality == CompressionQuality.CUSTOM) ProcessingType.COMPRESS else ProcessingType.COMPRESS,
            inputUri = inputUri,
            inputName = inputName,
            compressionConfig = config,
            exportConfig = com.videoeditorpro.domain.model.ExportConfig(
                fileName = outputFileName,
                outputFolderUri = outputFolderUri,
            ),
        )
        return processingRepository.enqueueJob(job)
    }

    suspend fun executeBatch(
        videos: List<Pair<String, String>>,
        config: CompressionConfig,
        outputFolderUri: String?,
    ): String {
        val job = ProcessingJob(
            id = UUID.randomUUID().toString(),
            type = ProcessingType.BATCH_COMPRESS,
            inputUri = videos.first().first,
            inputName = "Batch (${videos.size} videos)",
            batchInputUris = videos.map { it.first },
            compressionConfig = config,
            exportConfig = com.videoeditorpro.domain.model.ExportConfig(
                fileName = "batch",
                outputFolderUri = outputFolderUri,
            ),
        )
        return processingRepository.enqueueJob(job)
    }

    suspend fun estimateSize(
        uri: String,
        config: CompressionConfig,
    ): SizeEstimation {
        val metadata = videoRepository.getVideoMetadata(uri)
        val (width, height, bitrate) = resolveCompressionTargets(metadata, config)
        return estimationRepository.estimateCompressionSize(
            metadata = metadata,
            targetBitrateKbps = bitrate,
            targetWidth = width,
            targetHeight = height,
            durationMs = metadata.durationMs,
        )
    }

    private fun resolveCompressionTargets(
        metadata: VideoMetadata,
        config: CompressionConfig,
    ): Triple<Int?, Int?, Int?> {
        val bitrate = config.bitrateKbps ?: when (config.quality) {
            CompressionQuality.HIGH -> (metadata.videoBitrate / 1000).coerceAtLeast(4000)
            CompressionQuality.MEDIUM -> 2500
            CompressionQuality.LOW -> 1000
            CompressionQuality.CUSTOM -> config.bitrateKbps
        }
        val width = config.resolutionWidth
        val height = config.resolutionHeight
        return Triple(width, height, bitrate)
    }
}

class GetVideoMetadataUseCase @Inject constructor(
    private val videoRepository: VideoRepository,
) {
    suspend operator fun invoke(uri: String): VideoMetadata =
        videoRepository.getVideoMetadata(uri)
}
