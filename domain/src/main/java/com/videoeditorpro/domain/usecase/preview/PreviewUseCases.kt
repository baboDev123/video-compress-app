package com.videoeditorpro.domain.usecase.preview

import com.videoeditorpro.domain.model.ThumbnailFrame
import com.videoeditorpro.domain.repository.ThumbnailRepository
import javax.inject.Inject

class GenerateThumbnailsUseCase @Inject constructor(
    private val thumbnailRepository: ThumbnailRepository,
) {
    suspend operator fun invoke(uri: String, count: Int, durationMs: Long): List<ThumbnailFrame> =
        thumbnailRepository.generateThumbnails(uri, count, durationMs)
}

class GetFrameAtPositionUseCase @Inject constructor(
    private val thumbnailRepository: ThumbnailRepository,
) {
    suspend operator fun invoke(uri: String, positionMs: Long): String? =
        thumbnailRepository.getFrameAtPosition(uri, positionMs)
}
