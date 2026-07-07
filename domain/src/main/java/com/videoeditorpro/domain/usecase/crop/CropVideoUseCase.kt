package com.videoeditorpro.domain.usecase.crop

import com.videoeditorpro.domain.model.CropConfig
import com.videoeditorpro.domain.model.ExportConfig
import com.videoeditorpro.domain.model.ProcessingJob
import com.videoeditorpro.domain.model.ProcessingType
import com.videoeditorpro.domain.repository.ProcessingRepository
import java.util.UUID
import javax.inject.Inject

class CropVideoUseCase @Inject constructor(
    private val processingRepository: ProcessingRepository,
) {
    suspend fun execute(
        inputUri: String,
        inputName: String,
        cropConfig: CropConfig,
        outputFileName: String,
        outputFolderUri: String?,
    ): String {
        val job = ProcessingJob(
            id = UUID.randomUUID().toString(),
            type = ProcessingType.CROP,
            inputUri = inputUri,
            inputName = inputName,
            cropConfig = cropConfig,
            exportConfig = ExportConfig(
                fileName = outputFileName,
                outputFolderUri = outputFolderUri,
            ),
        )
        return processingRepository.enqueueJob(job)
    }
}
