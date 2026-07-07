package com.videoeditorpro.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.videoeditorpro.domain.model.AppPreferences
import com.videoeditorpro.domain.model.ProcessingJob
import com.videoeditorpro.domain.model.VideoFile
import com.videoeditorpro.domain.model.VideoMetadata
import com.videoeditorpro.domain.repository.PreferencesRepository
import com.videoeditorpro.domain.usecase.file.GetRecentVideosUseCase
import com.videoeditorpro.domain.usecase.processing.CancelProcessingJobUseCase
import com.videoeditorpro.domain.usecase.processing.ObserveProcessingJobsUseCase
import com.videoeditorpro.domain.usecase.processing.PauseProcessingJobUseCase
import com.videoeditorpro.domain.usecase.processing.ResumeProcessingJobUseCase
import com.videoeditorpro.domain.usecase.processing.RetryProcessingJobUseCase
import com.videoeditorpro.domain.usecase.compress.GetVideoMetadataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getRecentVideos: GetRecentVideosUseCase,
    observeJobs: ObserveProcessingJobsUseCase,
) : ViewModel() {

    private val _videos = MutableStateFlow<List<VideoFile>>(emptyList())
    val videos: StateFlow<List<VideoFile>> = _videos.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val activeJobs: StateFlow<List<ProcessingJob>> = observeJobs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init { loadVideos() }

    fun loadVideos() {
        viewModelScope.launch {
            _isLoading.value = true
            runCatching { getRecentVideos(30) }
                .onSuccess { _videos.value = it }
                .onFailure { _videos.value = emptyList() }
            _isLoading.value = false
        }
    }
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {
    val preferences = preferencesRepository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppPreferences())

    fun setDarkMode(enabled: Boolean?) {
        viewModelScope.launch {
            preferencesRepository.updatePreferences { it.copy(darkMode = enabled) }
        }
    }

    fun updatePreferences(transform: (AppPreferences) -> AppPreferences) {
        viewModelScope.launch {
            preferencesRepository.updatePreferences(transform)
        }
    }
}

@HiltViewModel
class ProcessingViewModel @Inject constructor(
    observeJobs: ObserveProcessingJobsUseCase,
    private val cancelJob: CancelProcessingJobUseCase,
    private val pauseJob: PauseProcessingJobUseCase,
    private val resumeJob: ResumeProcessingJobUseCase,
    private val retryJob: RetryProcessingJobUseCase,
) : ViewModel() {

    val jobs = observeJobs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun cancel(jobId: String) = viewModelScope.launch { cancelJob(jobId) }
    fun pause(jobId: String) = viewModelScope.launch { pauseJob(jobId) }
    fun resume(jobId: String) = viewModelScope.launch { resumeJob(jobId) }
    fun retry(jobId: String) = viewModelScope.launch { retryJob(jobId) }
}

@HiltViewModel
class VideoMetadataViewModel @Inject constructor(
    private val getMetadata: GetVideoMetadataUseCase,
) : ViewModel() {

    private val _metadata = MutableStateFlow<VideoMetadata?>(null)
    val metadata: StateFlow<VideoMetadata?> = _metadata.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun load(uri: String) {
        viewModelScope.launch {
            runCatching { getMetadata(uri) }
                .onSuccess { _metadata.value = it; _error.value = null }
                .onFailure { _error.value = it.message }
        }
    }
}
