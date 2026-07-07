package com.videoeditorpro.domain.usecase.audio

import com.videoeditorpro.domain.model.AudioExtractConfig
import com.videoeditorpro.domain.model.ExportConfig
import com.videoeditorpro.domain.model.ProcessingJob
import com.videoeditorpro.domain.model.ProcessingType
import com.videoeditorpro.domain.repository.ProcessingRepository
import java.util.UUID
import javax.inject.Inject

class ExtractAudioUseCase @Inject constructor(
    private val processingRepository: ProcessingRepository,
) {
    suspend fun execute(
        inputUri: String,
        inputName: String,
        audioConfig: AudioExtractConfig,
        outputFileName: String,
        outputFolderUri: String?,
    ): String {
        val job = ProcessingJob(
            id = UUID.randomUUID().toString(),
            type = ProcessingType.AUDIO_EXTRACT,
            inputUri = inputUri,
            inputName = inputName,
            audioExtractConfig = audioConfig,
            exportConfig = ExportConfig(
                fileName = outputFileName,
                outputFolderUri = outputFolderUri,
            ),
        )
        return processingRepository.enqueueJob(job)
    }
}
