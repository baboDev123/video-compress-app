package com.videoeditorpro.domain.usecase.watermark

import com.videoeditorpro.domain.model.ExportConfig
import com.videoeditorpro.domain.model.ProcessingJob
import com.videoeditorpro.domain.model.ProcessingType
import com.videoeditorpro.domain.model.WatermarkConfig
import com.videoeditorpro.domain.repository.ProcessingRepository
import java.util.UUID
import javax.inject.Inject

class ApplyWatermarkUseCase @Inject constructor(
    private val processingRepository: ProcessingRepository,
) {
    suspend fun execute(
        inputUri: String,
        inputName: String,
        watermarkConfig: WatermarkConfig,
        outputFileName: String,
        outputFolderUri: String?,
    ): String {
        val job = ProcessingJob(
            id = UUID.randomUUID().toString(),
            type = ProcessingType.WATERMARK,
            inputUri = inputUri,
            inputName = inputName,
            watermarkConfig = watermarkConfig,
            exportConfig = ExportConfig(
                fileName = outputFileName,
                outputFolderUri = outputFolderUri,
            ),
        )
        return processingRepository.enqueueJob(job)
    }
}
