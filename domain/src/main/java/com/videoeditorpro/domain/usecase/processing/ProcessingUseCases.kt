package com.videoeditorpro.domain.usecase.processing

import com.videoeditorpro.domain.model.ProcessingJob
import com.videoeditorpro.domain.repository.ProcessingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveProcessingJobsUseCase @Inject constructor(
    private val processingRepository: ProcessingRepository,
) {
    operator fun invoke(): Flow<List<ProcessingJob>> = processingRepository.observeJobs()
}

class ObserveProcessingJobUseCase @Inject constructor(
    private val processingRepository: ProcessingRepository,
) {
    operator fun invoke(jobId: String): Flow<ProcessingJob?> = processingRepository.observeJob(jobId)
}

class CancelProcessingJobUseCase @Inject constructor(
    private val processingRepository: ProcessingRepository,
) {
    suspend operator fun invoke(jobId: String) = processingRepository.cancelJob(jobId)
}

class PauseProcessingJobUseCase @Inject constructor(
    private val processingRepository: ProcessingRepository,
) {
    suspend operator fun invoke(jobId: String) = processingRepository.pauseJob(jobId)
}

class ResumeProcessingJobUseCase @Inject constructor(
    private val processingRepository: ProcessingRepository,
) {
    suspend operator fun invoke(jobId: String) = processingRepository.resumeJob(jobId)
}

class RetryProcessingJobUseCase @Inject constructor(
    private val processingRepository: ProcessingRepository,
) {
    suspend operator fun invoke(jobId: String) = processingRepository.retryJob(jobId)
}
