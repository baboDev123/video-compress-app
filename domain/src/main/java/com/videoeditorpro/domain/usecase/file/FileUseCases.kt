package com.videoeditorpro.domain.usecase.file

import com.videoeditorpro.domain.model.ProcessingHistory
import com.videoeditorpro.domain.model.VideoFile
import com.videoeditorpro.domain.repository.HistoryRepository
import com.videoeditorpro.domain.repository.VideoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetRecentVideosUseCase @Inject constructor(
    private val videoRepository: VideoRepository,
) {
    suspend operator fun invoke(limit: Int = 20): List<VideoFile> =
        videoRepository.getRecentVideos(limit)
}

class DeleteVideoUseCase @Inject constructor(
    private val videoRepository: VideoRepository,
) {
    suspend operator fun invoke(uri: String): Boolean = videoRepository.deleteVideo(uri)
}

class RenameVideoUseCase @Inject constructor(
    private val videoRepository: VideoRepository,
) {
    suspend operator fun invoke(uri: String, newName: String): Boolean =
        videoRepository.renameVideo(uri, newName)
}

class ObserveHistoryUseCase @Inject constructor(
    private val historyRepository: HistoryRepository,
) {
    operator fun invoke(): Flow<List<ProcessingHistory>> = historyRepository.observeHistory()
}

class DeleteHistoryUseCase @Inject constructor(
    private val historyRepository: HistoryRepository,
) {
    suspend operator fun invoke(id: String) = historyRepository.deleteHistory(id)
}

class ClearHistoryUseCase @Inject constructor(
    private val historyRepository: HistoryRepository,
) {
    suspend operator fun invoke() = historyRepository.clearHistory()
}
