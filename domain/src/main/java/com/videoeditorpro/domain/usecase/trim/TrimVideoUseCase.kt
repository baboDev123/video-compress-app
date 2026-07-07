package com.videoeditorpro.domain.usecase.trim

import com.videoeditorpro.domain.model.ExportConfig
import com.videoeditorpro.domain.model.ProcessingJob
import com.videoeditorpro.domain.model.ProcessingType
import com.videoeditorpro.domain.model.TrimConfig
import com.videoeditorpro.domain.repository.ProcessingRepository
import java.util.UUID
import javax.inject.Inject

class TrimVideoUseCase @Inject constructor(
    private val processingRepository: ProcessingRepository,
) {
    suspend fun execute(
        inputUri: String,
        inputName: String,
        trimConfig: TrimConfig,
        outputFileName: String,
        outputFolderUri: String?,
    ): String {
        val job = ProcessingJob(
            id = UUID.randomUUID().toString(),
            type = ProcessingType.TRIM,
            inputUri = inputUri,
            inputName = inputName,
            trimConfig = trimConfig,
            exportConfig = ExportConfig(
                fileName = outputFileName,
                outputFolderUri = outputFolderUri,
            ),
        )
        return processingRepository.enqueueJob(job)
    }
}
