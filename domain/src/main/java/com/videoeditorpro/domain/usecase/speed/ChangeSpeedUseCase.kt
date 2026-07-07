package com.videoeditorpro.domain.usecase.speed

import com.videoeditorpro.domain.model.ExportConfig
import com.videoeditorpro.domain.model.ProcessingJob
import com.videoeditorpro.domain.model.ProcessingType
import com.videoeditorpro.domain.model.SpeedConfig
import com.videoeditorpro.domain.repository.ProcessingRepository
import java.util.UUID
import javax.inject.Inject

class ChangeSpeedUseCase @Inject constructor(
    private val processingRepository: ProcessingRepository,
) {
    suspend fun execute(
        inputUri: String,
        inputName: String,
        speedConfig: SpeedConfig,
        outputFileName: String,
        outputFolderUri: String?,
    ): String {
        val job = ProcessingJob(
            id = UUID.randomUUID().toString(),
            type = ProcessingType.SPEED,
            inputUri = inputUri,
            inputName = inputName,
            speedConfig = speedConfig,
            exportConfig = ExportConfig(
                fileName = outputFileName,
                outputFolderUri = outputFolderUri,
            ),
        )
        return processingRepository.enqueueJob(job)
    }
}
