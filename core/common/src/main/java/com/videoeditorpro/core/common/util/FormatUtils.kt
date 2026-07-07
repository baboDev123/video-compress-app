package com.videoeditorpro.core.common.util

import java.util.Locale
import java.util.concurrent.TimeUnit

object FormatUtils {

    fun formatDuration(millis: Long): String {
        val totalSeconds = millis / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        val ms = millis % 1000
        return if (hours > 0) {
            String.format(Locale.US, "%02d:%02d:%02d.%03d", hours, minutes, seconds, ms)
        } else {
            String.format(Locale.US, "%02d:%02d.%03d", minutes, seconds, ms)
        }
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt()
        return String.format(
            Locale.US,
            "%.1f %s",
            bytes / Math.pow(1024.0, digitGroups.toDouble()),
            units[digitGroups.coerceAtMost(units.lastIndex)],
        )
    }

    fun formatBitrate(bitsPerSecond: Int): String {
        return when {
            bitsPerSecond >= 1_000_000 -> String.format(Locale.US, "%.1f Mbps", bitsPerSecond / 1_000_000.0)
            bitsPerSecond >= 1_000 -> String.format(Locale.US, "%.0f Kbps", bitsPerSecond / 1_000.0)
            else -> "$bitsPerSecond bps"
        }
    }

    fun formatRemainingTime(seconds: Long): String {
        if (seconds <= 0) return "Calculating..."
        val hours = TimeUnit.SECONDS.toHours(seconds)
        val minutes = TimeUnit.SECONDS.toMinutes(seconds) % 60
        val secs = seconds % 60
        return when {
            hours > 0 -> String.format(Locale.US, "%dh %dm %ds", hours, minutes, secs)
            minutes > 0 -> String.format(Locale.US, "%dm %ds", minutes, secs)
            else -> String.format(Locale.US, "%ds", secs)
        }
    }

    fun sanitizeFileName(name: String): String {
        return name.replace(Regex("[\\\\/:*?\"<>|]"), "_").trim().ifBlank { "video_export" }
    }
}
