package com.videoeditorpro.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.videoeditorpro.core.common.util.FormatUtils
import com.videoeditorpro.domain.model.AudioExportFormat
import com.videoeditorpro.domain.model.AudioExtractConfig
import com.videoeditorpro.domain.model.CompressionConfig
import com.videoeditorpro.domain.model.CompressionQuality
import com.videoeditorpro.domain.model.CropAspectRatio
import com.videoeditorpro.domain.model.CropConfig
import com.videoeditorpro.domain.model.ExportConfig
import com.videoeditorpro.domain.model.ExportFormat
import com.videoeditorpro.domain.model.SizeEstimation
import com.videoeditorpro.domain.model.SpeedConfig
import com.videoeditorpro.domain.model.TrimConfig
import com.videoeditorpro.domain.model.VideoCodec
import com.videoeditorpro.domain.model.WatermarkConfig
import com.videoeditorpro.domain.model.WatermarkType
import com.videoeditorpro.domain.repository.PreferencesRepository
import com.videoeditorpro.domain.usecase.audio.ExtractAudioUseCase
import com.videoeditorpro.domain.usecase.compress.CompressVideoUseCase
import com.videoeditorpro.domain.usecase.crop.CropVideoUseCase
import com.videoeditorpro.domain.usecase.speed.ChangeSpeedUseCase
import com.videoeditorpro.domain.usecase.trim.TrimVideoUseCase
import com.videoeditorpro.domain.usecase.watermark.ApplyWatermarkUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CompressViewModel @Inject constructor(
    private val compressVideo: CompressVideoUseCase,
    preferencesRepository: PreferencesRepository,
) : ViewModel() {

    val preferences = preferencesRepository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.videoeditorpro.domain.model.AppPreferences())

    private val _config = MutableStateFlow(CompressionConfig())
    val config: StateFlow<CompressionConfig> = _config.asStateFlow()

    private val _estimation = MutableStateFlow<SizeEstimation?>(null)
    val estimation: StateFlow<SizeEstimation?> = _estimation.asStateFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    private val _batchUris = MutableStateFlow<List<Pair<String, String>>>(emptyList())
    val batchUris: StateFlow<List<Pair<String, String>>> = _batchUris.asStateFlow()

    fun updateConfig(transform: (CompressionConfig) -> CompressionConfig) {
        _config.value = transform(_config.value)
    }

    fun setQuality(quality: CompressionQuality) {
        _config.value = _config.value.copy(quality = quality)
    }

    fun addToBatch(uri: String, name: String) {
        _batchUris.value = _batchUris.value + (uri to name)
    }

    fun removeFromBatch(uri: String) {
        _batchUris.value = _batchUris.value.filter { it.first != uri }
    }

    fun estimateSize(uri: String) {
        viewModelScope.launch {
            runCatching { compressVideo.estimateSize(uri, _config.value) }
                .onSuccess { _estimation.value = it }
        }
    }

    fun compress(uri: String, name: String, onStarted: () -> Unit) {
        viewModelScope.launch {
            _isProcessing.value = true
            val prefs = preferences.first()
            val fileName = "${FormatUtils.sanitizeFileName(name)}_compressed"
            runCatching {
                if (_batchUris.value.isNotEmpty()) {
                    compressVideo.executeBatch(_batchUris.value, _config.value, prefs.defaultOutputFolderUri)
                } else {
                    compressVideo.execute(uri, name, _config.value, fileName, prefs.defaultOutputFolderUri)
                }
            }.onSuccess { onStarted() }
            _isProcessing.value = false
        }
    }
}

@HiltViewModel
class TrimViewModel @Inject constructor(
    private val trimVideo: TrimVideoUseCase,
    preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val prefs = preferencesRepository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.videoeditorpro.domain.model.AppPreferences())

    private val _startMs = MutableStateFlow(0L)
    val startMs: StateFlow<Long> = _startMs.asStateFlow()

    private val _endMs = MutableStateFlow(0L)
    val endMs: StateFlow<Long> = _endMs.asStateFlow()

    fun initDuration(durationMs: Long) {
        if (_endMs.value == 0L) _endMs.value = durationMs
    }

    fun setRange(start: Long, end: Long) {
        _startMs.value = start.coerceAtLeast(0)
        _endMs.value = end.coerceAtLeast(_startMs.value + 100)
    }

    fun trim(uri: String, name: String, onStarted: () -> Unit) {
        viewModelScope.launch {
            val folder = prefs.value.defaultOutputFolderUri
            val fileName = "${FormatUtils.sanitizeFileName(name)}_trimmed"
            trimVideo.execute(uri, name, TrimConfig(_startMs.value, _endMs.value), fileName, folder)
            onStarted()
        }
    }
}

@HiltViewModel
class CropViewModel @Inject constructor(
    private val cropVideo: CropVideoUseCase,
    preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val prefs = preferencesRepository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.videoeditorpro.domain.model.AppPreferences())

    private val _config = MutableStateFlow(CropConfig())
    val config: StateFlow<CropConfig> = _config.asStateFlow()

    fun updateConfig(transform: (CropConfig) -> CropConfig) {
        _config.value = transform(_config.value)
    }

    fun setAspectRatio(ratio: CropAspectRatio) {
        _config.value = _config.value.copy(aspectRatio = ratio)
    }

    fun crop(uri: String, name: String, onStarted: () -> Unit) {
        viewModelScope.launch {
            cropVideo.execute(uri, name, _config.value, "${FormatUtils.sanitizeFileName(name)}_cropped", prefs.value.defaultOutputFolderUri)
            onStarted()
        }
    }
}

@HiltViewModel
class WatermarkViewModel @Inject constructor(
    private val applyWatermark: ApplyWatermarkUseCase,
    preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val prefs = preferencesRepository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.videoeditorpro.domain.model.AppPreferences())

    private val _config = MutableStateFlow(WatermarkConfig())
    val config: StateFlow<WatermarkConfig> = _config.asStateFlow()

    fun updateConfig(transform: (WatermarkConfig) -> WatermarkConfig) {
        _config.value = transform(_config.value)
    }

    fun apply(uri: String, name: String, onStarted: () -> Unit) {
        viewModelScope.launch {
            applyWatermark.execute(uri, name, _config.value, "${FormatUtils.sanitizeFileName(name)}_watermarked", prefs.value.defaultOutputFolderUri)
            onStarted()
        }
    }
}

@HiltViewModel
class SpeedViewModel @Inject constructor(
    private val changeSpeed: ChangeSpeedUseCase,
    preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val prefs = preferencesRepository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.videoeditorpro.domain.model.AppPreferences())

    private val _config = MutableStateFlow(SpeedConfig())
    val config: StateFlow<SpeedConfig> = _config.asStateFlow()

    fun setSpeed(speed: Float) {
        _config.value = _config.value.copy(speed = speed)
    }

    fun setMaintainPitch(maintain: Boolean) {
        _config.value = _config.value.copy(maintainPitch = maintain)
    }

    fun apply(uri: String, name: String, onStarted: () -> Unit) {
        viewModelScope.launch {
            changeSpeed.execute(uri, name, _config.value, "${FormatUtils.sanitizeFileName(name)}_${_config.value.speed}x", prefs.value.defaultOutputFolderUri)
            onStarted()
        }
    }
}

@HiltViewModel
class AudioExtractViewModel @Inject constructor(
    private val extractAudio: ExtractAudioUseCase,
    preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val prefs = preferencesRepository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.videoeditorpro.domain.model.AppPreferences())

    private val _config = MutableStateFlow(AudioExtractConfig())
    val config: StateFlow<AudioExtractConfig> = _config.asStateFlow()

    fun setFormat(format: AudioExportFormat) {
        _config.value = _config.value.copy(format = format)
    }

    fun setBitrate(kbps: Int) {
        _config.value = _config.value.copy(bitrateKbps = kbps)
    }

    fun setHighQuality(enabled: Boolean) {
        _config.value = _config.value.copy(highQuality = enabled)
    }

    fun extract(uri: String, name: String, onStarted: () -> Unit) {
        viewModelScope.launch {
            extractAudio.execute(uri, name, _config.value, FormatUtils.sanitizeFileName(name), prefs.value.defaultOutputFolderUri)
            onStarted()
        }
    }
}

@HiltViewModel
class ExportViewModel @Inject constructor(
    private val processingRepository: com.videoeditorpro.domain.repository.ProcessingRepository,
    preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val prefs = preferencesRepository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.videoeditorpro.domain.model.AppPreferences())

    private val _config = MutableStateFlow(ExportConfig(fileName = "export"))
    val config: StateFlow<ExportConfig> = _config.asStateFlow()

    fun updateConfig(transform: (ExportConfig) -> ExportConfig) {
        _config.value = transform(_config.value)
    }

    fun export(uri: String, name: String, onStarted: () -> Unit) {
        viewModelScope.launch {
            val config = _config.value.copy(fileName = _config.value.fileName.ifBlank { FormatUtils.sanitizeFileName(name) })
            val job = com.videoeditorpro.domain.model.ProcessingJob(
                id = java.util.UUID.randomUUID().toString(),
                type = com.videoeditorpro.domain.model.ProcessingType.EXPORT,
                inputUri = uri,
                inputName = name,
                exportConfig = config.copy(outputFolderUri = prefs.value.defaultOutputFolderUri),
            )
            processingRepository.enqueueJob(job)
            onStarted()
        }
    }
}
