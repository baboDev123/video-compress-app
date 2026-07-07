package com.videoeditorpro.data.di

import android.app.Application
import com.arthenica.ffmpegkit.FFmpegKitConfig
import com.arthenica.ffmpegkit.Level
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FFmpegInitializer @Inject constructor(
    application: Application,
) {
    init {
        FFmpegKitConfig.setLogLevel(Level.AV_LOG_WARNING)
    }
}
