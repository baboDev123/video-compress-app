package com.videoeditorpro.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.videoeditorpro.domain.model.ProcessingHistory
import com.videoeditorpro.domain.model.VideoFile
import com.videoeditorpro.domain.repository.FileOperationsRepository
import com.videoeditorpro.domain.usecase.file.ClearHistoryUseCase
import com.videoeditorpro.domain.usecase.file.DeleteHistoryUseCase
import com.videoeditorpro.domain.usecase.file.DeleteVideoUseCase
import com.videoeditorpro.domain.usecase.file.GetRecentVideosUseCase
import com.videoeditorpro.domain.usecase.file.ObserveHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FilesViewModel @Inject constructor(
    private val getRecentVideos: GetRecentVideosUseCase,
    private val deleteVideo: DeleteVideoUseCase,
    private val fileOperations: FileOperationsRepository,
) : ViewModel() {

    private val _videos = MutableStateFlow<List<VideoFile>>(emptyList())
    val videos: StateFlow<List<VideoFile>> = _videos.asStateFlow()

    fun loadVideos() {
        viewModelScope.launch {
            _videos.value = getRecentVideos(100)
        }
    }

    fun delete(uri: String) {
        viewModelScope.launch {
            deleteVideo(uri)
            loadVideos()
        }
    }

    fun share(uri: String) {
        viewModelScope.launch { fileOperations.shareFile(uri) }
    }
}

@HiltViewModel
class HistoryViewModel @Inject constructor(
    observeHistory: ObserveHistoryUseCase,
    private val deleteHistory: DeleteHistoryUseCase,
    private val clearHistory: ClearHistoryUseCase,
    private val fileOperations: FileOperationsRepository,
) : ViewModel() {

    val history: StateFlow<List<ProcessingHistory>> = observeHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun delete(id: String) = viewModelScope.launch { deleteHistory(id) }
    fun clear() = viewModelScope.launch { clearHistory() }
    fun share(uri: String) = viewModelScope.launch { fileOperations.shareFile(uri) }
}
