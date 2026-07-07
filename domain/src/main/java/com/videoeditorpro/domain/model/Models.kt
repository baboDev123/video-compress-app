package com.videoeditorpro.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class VideoFile(
    val id: String,
    val uri: String,
    val displayName: String,
    val path: String?,
    val sizeBytes: Long,
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val mimeType: String,
    val dateAdded: Long,
)

@Serializable
data class VideoMetadata(
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val frameRate: Float,
    val videoBitrate: Int,
    val audioBitrate: Int,
    val videoCodec: String,
    val audioCodec: String,
    val sizeBytes: Long,
)

@Serializable
enum class CompressionQuality {
    HIGH,
    MEDIUM,
    LOW,
    CUSTOM,
}

@Serializable
enum class VideoCodec(val ffmpegName: String, val displayName: String) {
    H264("libx264", "H.264"),
    H265("libx265", "H.265/HEVC"),
    VP9("libvpx-vp9", "VP9"),
    MPEG4("mpeg4", "MPEG-4"),
    COPY("copy", "Copy (No Re-encode)"),
}

@Serializable
enum class AudioCodec(val ffmpegName: String, val displayName: String) {
    AAC("aac", "AAC"),
    MP3("libmp3lame", "MP3"),
    OPUS("libopus", "Opus"),
    COPY("copy", "Copy"),
}

@Serializable
enum class ExportFormat(val extension: String, val mimeType: String, val ffmpegFormat: String) {
    MP4("mp4", "video/mp4", "mp4"),
    MOV("mov", "video/quicktime", "mov"),
    MKV("mkv", "video/x-matroska", "matroska"),
    WEBM("webm", "video/webm", "webm"),
}

@Serializable
enum class AudioExportFormat(val extension: String, val mimeType: String, val ffmpegCodec: String) {
    MP3("mp3", "audio/mpeg", "libmp3lame"),
    AAC("aac", "audio/aac", "aac"),
    WAV("wav", "audio/wav", "pcm_s16le"),
    FLAC("flac", "audio/flac", "flac"),
}

@Serializable
enum class CropAspectRatio(val label: String, val ratio: Float?) {
    FREE("Free", null),
    SQUARE("1:1", 1f),
    PORTRAIT_4_5("4:5", 4f / 5f),
    STORY("9:16", 9f / 16f),
    LANDSCAPE("16:9", 16f / 9f),
    PORTRAIT_3_4("3:4", 3f / 4f),
    CUSTOM("Custom", null),
}

@Serializable
enum class WatermarkType {
    TEXT,
    IMAGE,
    LOGO,
}

@Serializable
enum class ProcessingStatus {
    QUEUED,
    RUNNING,
    PAUSED,
    COMPLETED,
    FAILED,
    CANCELLED,
}

@Serializable
enum class ProcessingType {
    COMPRESS,
    TRIM,
    CROP,
    WATERMARK,
    SPEED,
    AUDIO_EXTRACT,
    EXPORT,
    BATCH_COMPRESS,
}

@Serializable
data class CompressionConfig(
    val quality: CompressionQuality = CompressionQuality.MEDIUM,
    val resolutionWidth: Int? = null,
    val resolutionHeight: Int? = null,
    val bitrateKbps: Int? = null,
    val frameRate: Int? = null,
    val videoCodec: VideoCodec = VideoCodec.H264,
    val preserveAudio: Boolean = true,
    val useHardwareAcceleration: Boolean = true,
)

@Serializable
data class TrimConfig(
    val startMs: Long,
    val endMs: Long,
)

@Serializable
data class CropConfig(
    val aspectRatio: CropAspectRatio = CropAspectRatio.FREE,
    val customRatioWidth: Float = 1f,
    val customRatioHeight: Float = 1f,
    val cropX: Float = 0f,
    val cropY: Float = 0f,
    val cropWidth: Float = 1f,
    val cropHeight: Float = 1f,
    val rotationDegrees: Int = 0,
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false,
)

@Serializable
data class WatermarkConfig(
    val type: WatermarkType = WatermarkType.TEXT,
    val text: String = "",
    val imageUri: String? = null,
    val opacity: Float = 0.8f,
    val size: Float = 0.15f,
    val rotation: Float = 0f,
    val positionX: Float = 0.5f,
    val positionY: Float = 0.85f,
    val fontFamily: String = "sans-serif",
    val textColor: Long = 0xFFFFFFFF,
    val backgroundColor: Long? = null,
)

@Serializable
data class SpeedConfig(
    val speed: Float = 1f,
    val maintainPitch: Boolean = true,
)

@Serializable
data class AudioExtractConfig(
    val format: AudioExportFormat = AudioExportFormat.MP3,
    val bitrateKbps: Int = 320,
    val highQuality: Boolean = true,
)

@Serializable
data class ExportConfig(
    val format: ExportFormat = ExportFormat.MP4,
    val fileName: String,
    val outputFolderUri: String? = null,
    val resolutionWidth: Int? = null,
    val resolutionHeight: Int? = null,
    val videoCodec: VideoCodec = VideoCodec.H264,
    val bitrateKbps: Int? = null,
    val frameRate: Int? = null,
)

@Serializable
data class ProcessingJob(
    val id: String,
    val type: ProcessingType,
    val inputUri: String,
    val inputName: String,
    val outputUri: String? = null,
    val outputName: String? = null,
    val status: ProcessingStatus = ProcessingStatus.QUEUED,
    val progress: Int = 0,
    val estimatedRemainingSeconds: Long = 0,
    val errorMessage: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val compressionConfig: CompressionConfig? = null,
    val trimConfig: TrimConfig? = null,
    val cropConfig: CropConfig? = null,
    val watermarkConfig: WatermarkConfig? = null,
    val speedConfig: SpeedConfig? = null,
    val audioExtractConfig: AudioExtractConfig? = null,
    val exportConfig: ExportConfig? = null,
    val batchInputUris: List<String> = emptyList(),
)

@Serializable
data class ProcessingHistory(
    val id: String,
    val inputName: String,
    val outputName: String,
    val inputUri: String,
    val outputUri: String,
    val type: ProcessingType,
    val inputSizeBytes: Long,
    val outputSizeBytes: Long,
    val durationMs: Long,
    val completedAt: Long,
)

@Serializable
data class AppPreferences(
    val darkMode: Boolean? = null,
    val defaultExportFormat: ExportFormat = ExportFormat.MP4,
    val defaultCompressionQuality: CompressionQuality = CompressionQuality.MEDIUM,
    val defaultOutputFolderUri: String? = null,
    val useHardwareAcceleration: Boolean = true,
    val keepOriginalAfterProcessing: Boolean = false,
    val showSizeEstimation: Boolean = true,
)

@Serializable
data class SizeEstimation(
    val estimatedBytes: Long,
    val compressionRatio: Float,
    val originalBytes: Long,
)

@Serializable
data class ThumbnailFrame(
    val positionMs: Long,
    val bitmapPath: String,
)
