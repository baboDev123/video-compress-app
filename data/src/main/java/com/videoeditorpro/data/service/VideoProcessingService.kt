package com.videoeditorpro.data.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.videoeditorpro.domain.model.ProcessingStatus
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class VideoProcessingService : Service() {

    @Inject lateinit var queueManager: ProcessingQueueManager

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var activeJobName: String = "Video processing"

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification("Preparing...", 0))

        serviceScope.launch {
            queueManager.activeJobProgress.collectLatest { progress ->
                if (progress != null) {
                    activeJobName = progress.jobName
                    val notification = buildNotification(
                        message = "${progress.jobName} - ${progress.percentage}%",
                        progress = progress.percentage,
                        canCancel = true,
                        jobId = progress.jobId,
                    )
                    val nm = getSystemService(NotificationManager::class.java)
                    nm.notify(NOTIFICATION_ID, notification)
                }
            }
        }

        serviceScope.launch {
            queueManager.isProcessing.collectLatest { processing ->
                if (!processing) {
                    stopForeground(STOP_FOREGROUND_DETACH)
                    stopSelf()
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CANCEL -> {
                val jobId = intent.getStringExtra(EXTRA_JOB_ID)
                if (jobId != null) queueManager.cancel(jobId)
            }
            ACTION_PAUSE -> {
                val jobId = intent.getStringExtra(EXTRA_JOB_ID)
                if (jobId != null) queueManager.pause(jobId)
            }
            ACTION_RESUME -> {
                val jobId = intent.getStringExtra(EXTRA_JOB_ID)
                if (jobId != null) queueManager.resume(jobId)
            }
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun buildNotification(
        message: String,
        progress: Int,
        canCancel: Boolean = false,
        jobId: String? = null,
    ): Notification {
        val cancelIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, VideoProcessingService::class.java).apply {
                action = ACTION_CANCEL
                putExtra(EXTRA_JOB_ID, jobId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("VideoEditor Pro")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_menu_upload)
            .setOngoing(true)
            .setProgress(100, progress, progress == 0)
            .apply {
                if (canCancel && jobId != null) {
                    addAction(android.R.drawable.ic_menu_close_clear_cancel, "Cancel", cancelIntent)
                }
            }
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Video Processing",
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = "Shows progress for video processing tasks"
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "video_processing_channel"
        const val NOTIFICATION_ID = 1001
        const val EXTRA_JOB_ID = "extra_job_id"
        const val ACTION_CANCEL = "com.videoeditorpro.action.CANCEL"
        const val ACTION_PAUSE = "com.videoeditorpro.action.PAUSE"
        const val ACTION_RESUME = "com.videoeditorpro.action.RESUME"

        fun start(context: Context) {
            val intent = Intent(context, VideoProcessingService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
}

data class ActiveJobProgress(
    val jobId: String,
    val jobName: String,
    val percentage: Int,
    val remainingSeconds: Long,
    val status: ProcessingStatus,
)
