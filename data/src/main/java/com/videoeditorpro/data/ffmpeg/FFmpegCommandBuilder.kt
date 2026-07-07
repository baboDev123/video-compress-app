package com.videoeditorpro.data.ffmpeg

import com.videoeditorpro.domain.model.AudioCodec
import com.videoeditorpro.domain.model.AudioExportFormat
import com.videoeditorpro.domain.model.AudioExtractConfig
import com.videoeditorpro.domain.model.CompressionConfig
import com.videoeditorpro.domain.model.CompressionQuality
import com.videoeditorpro.domain.model.CropConfig
import com.videoeditorpro.domain.model.CropAspectRatio
import com.videoeditorpro.domain.model.ExportConfig
import com.videoeditorpro.domain.model.ExportFormat
import com.videoeditorpro.domain.model.SpeedConfig
import com.videoeditorpro.domain.model.TrimConfig
import com.videoeditorpro.domain.model.VideoCodec
import com.videoeditorpro.domain.model.VideoMetadata
import com.videoeditorpro.domain.model.WatermarkConfig
import com.videoeditorpro.domain.model.WatermarkType
import kotlin.math.roundToInt

/**
 * Builds optimized FFmpeg command strings for all video processing operations.
 */
object FFmpegCommandBuilder {

    fun buildCompressCommand(
        inputPath: String,
        outputPath: String,
        metadata: VideoMetadata,
        config: CompressionConfig,
    ): String {
        val args = mutableListOf<String>()
        if (config.useHardwareAcceleration) {
            args += "-hwaccel auto"
        }
        args += "-i \"$inputPath\""

        val videoCodec = resolveVideoCodec(config.videoCodec)
        val bitrate = resolveBitrate(metadata, config)
        val scale = resolveScale(metadata, config)

        if (videoCodec == "copy") {
            args += "-c:v copy"
        } else {
            args += "-c:v $videoCodec"
            args += "-b:v ${bitrate}k"
            config.frameRate?.let { args += "-r $it" }
            if (scale != null) args += "-vf \"$scale\""
            args += videoCodecPreset(videoCodec)
        }

        if (config.preserveAudio) {
            args += "-c:a aac -b:a ${resolveAudioBitrate(metadata)}k"
        } else {
            args += "-an"
        }

        args += "-movflags +faststart"
        args += "-y \"$outputPath\""
        return args.joinToString(" ")
    }

    fun buildTrimCommand(
        inputPath: String,
        outputPath: String,
        trimConfig: TrimConfig,
        exportConfig: ExportConfig?,
    ): String {
        val startSec = trimConfig.startMs / 1000.0
        val durationSec = (trimConfig.endMs - trimConfig.startMs) / 1000.0
        return buildString {
            append("-ss $startSec ")
            append("-i \"$inputPath\" ")
            append("-t $durationSec ")
            append("-c copy ")
            append("-avoid_negative_ts make_zero ")
            append("-y \"$outputPath\"")
        }
    }

    fun buildCropCommand(
        inputPath: String,
        outputPath: String,
        metadata: VideoMetadata,
        cropConfig: CropConfig,
        exportConfig: ExportConfig?,
    ): String {
        val cropFilter = buildCropFilter(metadata, cropConfig)
        val videoCodec = exportConfig?.videoCodec?.ffmpegName ?: VideoCodec.H264.ffmpegName
        val bitrate = exportConfig?.bitrateKbps ?: (metadata.videoBitrate / 1000).coerceAtLeast(2000)

        return buildString {
            append("-i \"$inputPath\" ")
            append("-vf \"$cropFilter\" ")
            append("-c:v $videoCodec ")
            append("-b:v ${bitrate}k ")
            append(videoCodecPreset(videoCodec))
            append("-c:a aac -b:a 192k ")
            append("-movflags +faststart ")
            append("-y \"$outputPath\"")
        }
    }

    fun buildWatermarkCommand(
        inputPath: String,
        outputPath: String,
        watermarkConfig: WatermarkConfig,
        imagePath: String?,
        metadata: VideoMetadata,
    ): String {
        val filter = when (watermarkConfig.type) {
            WatermarkType.TEXT -> buildTextWatermarkFilter(watermarkConfig, metadata)
            WatermarkType.IMAGE, WatermarkType.LOGO -> {
                requireNotNull(imagePath) { "Image path required for image watermark" }
                buildImageWatermarkFilter(watermarkConfig, imagePath, metadata)
            }
        }

        return buildString {
            if (watermarkConfig.type != WatermarkType.TEXT && imagePath != null) {
                append("-i \"$inputPath\" -i \"$imagePath\" ")
            } else {
                append("-i \"$inputPath\" ")
            }
            append("-filter_complex \"$filter\" ")
            append("-c:v libx264 -preset fast -crf 23 ")
            append("-c:a aac -b:a 192k ")
            append("-movflags +faststart ")
            append("-y \"$outputPath\"")
        }
    }

    fun buildSpeedCommand(
        inputPath: String,
        outputPath: String,
        speedConfig: SpeedConfig,
    ): String {
        val speed = speedConfig.speed.coerceIn(0.25f, 4f)
        val videoFilter = "setpts=${1.0 / speed}*PTS"
        val audioFilter = if (speedConfig.maintainPitch) {
            "atempo=${buildAtempoChain(speed.toDouble())}"
        } else {
            "atempo=$speed"
        }

        return buildString {
            append("-i \"$inputPath\" ")
            append("-filter_complex \"[0:v]$videoFilter[v];[0:a]$audioFilter[a]\" ")
            append("-map \"[v]\" -map \"[a]\" ")
            append("-c:v libx264 -preset fast -crf 23 ")
            append("-c:a aac -b:a 192k ")
            append("-movflags +faststart ")
            append("-y \"$outputPath\"")
        }
    }

    fun buildAudioExtractCommand(
        inputPath: String,
        outputPath: String,
        config: AudioExtractConfig,
    ): String {
        val codec = config.format.ffmpegCodec
        val bitrate = if (config.format == AudioExportFormat.WAV || config.format == AudioExportFormat.FLAC) {
            ""
        } else {
            "-b:a ${config.bitrateKbps}k"
        }
        val quality = if (config.highQuality && config.format == AudioExportFormat.MP3) "-q:a 0" else ""

        return buildString {
            append("-i \"$inputPath\" ")
            append("-vn ")
            append("-c:a $codec ")
            if (bitrate.isNotEmpty()) append("$bitrate ")
            if (quality.isNotEmpty()) append("$quality ")
            append("-y \"$outputPath\"")
        }
    }

    fun buildExportCommand(
        inputPath: String,
        outputPath: String,
        metadata: VideoMetadata,
        exportConfig: ExportConfig,
    ): String {
        val format = exportConfig.format.ffmpegFormat
        val videoCodec = when (exportConfig.format) {
            ExportFormat.WEBM -> "libvpx-vp9"
            else -> exportConfig.videoCodec.ffmpegName
        }
        val scale = if (exportConfig.resolutionWidth != null && exportConfig.resolutionHeight != null) {
            "scale=${exportConfig.resolutionWidth}:${exportConfig.resolutionHeight}"
        } else null
        val bitrate = exportConfig.bitrateKbps ?: (metadata.videoBitrate / 1000).coerceAtLeast(2000)

        return buildString {
            append("-i \"$inputPath\" ")
            if (scale != null) append("-vf \"$scale\" ")
            append("-c:v $videoCodec ")
            append("-b:v ${bitrate}k ")
            exportConfig.frameRate?.let { append("-r $it ") }
            append(videoCodecPreset(videoCodec))
            append("-c:a aac -b:a 192k ")
            append("-f $format ")
            append("-movflags +faststart ")
            append("-y \"$outputPath\"")
        }
    }

    private fun resolveVideoCodec(codec: VideoCodec): String {
        return when (codec) {
            VideoCodec.COPY -> "copy"
            else -> codec.ffmpegName
        }
    }

    private fun resolveBitrate(metadata: VideoMetadata, config: CompressionConfig): Int {
        config.bitrateKbps?.let { return it }
        return when (config.quality) {
            CompressionQuality.HIGH -> (metadata.videoBitrate / 1000 * 0.85).roundToInt().coerceAtLeast(4000)
            CompressionQuality.MEDIUM -> 2500
            CompressionQuality.LOW -> 1000
            CompressionQuality.CUSTOM -> config.bitrateKbps ?: 2000
        }
    }

    private fun resolveAudioBitrate(metadata: VideoMetadata): Int {
        return (metadata.audioBitrate / 1000).coerceIn(128, 320).takeIf { it > 0 } ?: 192
    }

    private fun resolveScale(metadata: VideoMetadata, config: CompressionConfig): String? {
        val width = config.resolutionWidth
        val height = config.resolutionHeight
        if (width == null && height == null) {
            return when (config.quality) {
                CompressionQuality.LOW -> "scale='min(854,iw)':-2"
                CompressionQuality.MEDIUM -> "scale='min(1280,iw)':-2"
                else -> null
            }
        }
        if (width != null && height != null) {
            return "scale=$width:$height"
        }
        if (width != null) return "scale=$width:-2"
        if (height != null) return "scale=-2:$height"
        return null
    }

    private fun buildCropFilter(metadata: VideoMetadata, cropConfig: CropConfig): String {
        val srcW = metadata.width
        val srcH = metadata.height

        val (cropW, cropH) = when (cropConfig.aspectRatio) {
            CropAspectRatio.FREE -> {
                val w = (srcW * cropConfig.cropWidth).roundToInt().coerceAtLeast(2)
                val h = (srcH * cropConfig.cropHeight).roundToInt().coerceAtLeast(2)
                w to h
            }
            CropAspectRatio.CUSTOM -> {
                val ratio = cropConfig.customRatioWidth / cropConfig.customRatioHeight
                calculateAspectCrop(srcW, srcH, ratio)
            }
            else -> {
                val ratio = cropConfig.aspectRatio.ratio ?: 1f
                calculateAspectCrop(srcW, srcH, ratio)
            }
        }

        val x = (srcW * cropConfig.cropX).roundToInt().coerceIn(0, srcW - cropW)
        val y = (srcH * cropConfig.cropY).roundToInt().coerceIn(0, srcH - cropH)

        val filters = mutableListOf<String>()
        filters += "crop=$cropW:$cropH:$x:$y"

        if (cropConfig.rotationDegrees != 0) {
            val radians = "PI*${cropConfig.rotationDegrees}/180"
            filters += "rotate=$radians:ow=rotw($radians):oh=roth($radians):c=black"
        }
        if (cropConfig.flipHorizontal) filters += "hflip"
        if (cropConfig.flipVertical) filters += "vflip"

        return filters.joinToString(",")
    }

    private fun calculateAspectCrop(srcW: Int, srcH: Int, ratio: Float): Pair<Int, Int> {
        val srcRatio = srcW.toFloat() / srcH
        return if (srcRatio > ratio) {
            val h = srcH
            val w = (h * ratio).roundToInt().coerceAtLeast(2)
            w to h
        } else {
            val w = srcW
            val h = (w / ratio).roundToInt().coerceAtLeast(2)
            w to h
        }
    }

    private fun buildTextWatermarkFilter(config: WatermarkConfig, metadata: VideoMetadata): String {
        val escapedText = config.text.replace("'", "\\'").replace(":", "\\:")
        val fontSize = (metadata.height * config.size).roundToInt().coerceAtLeast(12)
        val color = String.format("0x%06X", config.textColor and 0xFFFFFF)
        val x = "(w*${config.positionX})-(text_w/2)"
        val y = "(h*${config.positionY})-(text_h/2)"
        val alpha = config.opacity.coerceIn(0f, 1f)

        return "drawtext=text='$escapedText':fontsize=$fontSize:fontcolor=$color@${alpha}:" +
            "x=$x:y=$y:fontfile=/system/fonts/Roboto-Regular.ttf"
    }

    private fun buildImageWatermarkFilter(
        config: WatermarkConfig,
        imagePath: String,
        metadata: VideoMetadata,
    ): String {
        val targetW = (metadata.width * config.size).roundToInt().coerceAtLeast(16)
        val x = "(main_w*${config.positionX})-(overlay_w/2)"
        val y = "(main_h*${config.positionY})-(overlay_h/2)"
        val opacity = config.opacity.coerceIn(0f, 1f)

        return "[1:v]scale=$targetW:-1,format=rgba,colorchannelmixer=aa=$opacity[wm];" +
            "[0:v][wm]overlay=$x:$y"
    }

    private fun buildAtempoChain(speed: Double): String {
        val tempos = mutableListOf<Double>()
        var remaining = speed
        while (remaining > 2.0) {
            tempos += 2.0
            remaining /= 2.0
        }
        while (remaining < 0.5) {
            tempos += 0.5
            remaining /= 0.5
        }
        tempos += remaining
        return tempos.joinToString(",") { "atempo=$it" }
    }

    private fun videoCodecPreset(codec: String): String {
        return when (codec) {
            "libx264" -> "-preset fast -crf 23"
            "libx265" -> "-preset medium -crf 28"
            "libvpx-vp9" -> "-crf 30 -b:v 0"
            else -> ""
        }
    }
}
