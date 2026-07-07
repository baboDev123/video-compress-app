package com.videoeditorpro.navigation

object Routes {
    const val HOME = "home"
    const val EDITOR = "editor/{videoUri}/{videoName}"
    const val COMPRESS = "compress/{videoUri}/{videoName}"
    const val TRIM = "trim/{videoUri}/{videoName}"
    const val CROP = "crop/{videoUri}/{videoName}"
    const val WATERMARK = "watermark/{videoUri}/{videoName}"
    const val SPEED = "speed/{videoUri}/{videoName}"
    const val AUDIO = "audio/{videoUri}/{videoName}"
    const val EXPORT = "export/{videoUri}/{videoName}"
    const val PREVIEW = "preview/{videoUri}"
    const val FILES = "files"
    const val HISTORY = "history"
    const val PROCESSING = "processing"
    const val SETTINGS = "settings"

    fun editor(videoUri: String, videoName: String) =
        "editor/${encode(videoUri)}/${encode(videoName)}"
    fun compress(videoUri: String, videoName: String) =
        "compress/${encode(videoUri)}/${encode(videoName)}"
    fun trim(videoUri: String, videoName: String) =
        "trim/${encode(videoUri)}/${encode(videoName)}"
    fun crop(videoUri: String, videoName: String) =
        "crop/${encode(videoUri)}/${encode(videoName)}"
    fun watermark(videoUri: String, videoName: String) =
        "watermark/${encode(videoUri)}/${encode(videoName)}"
    fun speed(videoUri: String, videoName: String) =
        "speed/${encode(videoUri)}/${encode(videoName)}"
    fun audio(videoUri: String, videoName: String) =
        "audio/${encode(videoUri)}/${encode(videoName)}"
    fun export(videoUri: String, videoName: String) =
        "export/${encode(videoUri)}/${encode(videoName)}"
    fun preview(videoUri: String) = "preview/${encode(videoUri)}"

    private fun encode(value: String): String = java.net.URLEncoder.encode(value, "UTF-8")
    fun decode(value: String): String = java.net.URLDecoder.decode(value, "UTF-8")
}

enum class EditorFeature {
    COMPRESS, TRIM, CROP, WATERMARK, SPEED, AUDIO, EXPORT,
}
