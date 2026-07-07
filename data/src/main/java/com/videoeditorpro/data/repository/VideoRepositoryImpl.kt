package com.videoeditorpro.data.repository

import android.content.ContentUris
import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.documentfile.provider.DocumentFile
import com.videoeditorpro.core.common.util.AppLogger
import com.videoeditorpro.core.common.util.FormatUtils
import com.videoeditorpro.data.ffmpeg.FFmpegProcessor
import com.videoeditorpro.domain.model.VideoFile
import com.videoeditorpro.domain.model.VideoMetadata
import com.videoeditorpro.domain.repository.VideoRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VideoRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val ffmpegProcessor: FFmpegProcessor,
    private val fileOperationsRepository: FileOperationsRepositoryImpl,
) : VideoRepository {

    override suspend fun getVideoFiles(): List<VideoFile> = withContext(Dispatchers.IO) {
        queryMediaStoreVideos(limit = 100)
    }

    override suspend fun getVideoMetadata(uri: String): VideoMetadata = withContext(Dispatchers.IO) {
        val path = fileOperationsRepository.uriToPath(uri)
        if (path != null && File(path).exists()) {
            ffmpegProcessor.getMetadata(path)
        } else {
            readMetadataFromRetriever(uri)
        }
    }

    override suspend fun getRecentVideos(limit: Int): List<VideoFile> = withContext(Dispatchers.IO) {
        queryMediaStoreVideos(limit)
    }

    override suspend fun deleteVideo(uri: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val deleted = context.contentResolver.delete(Uri.parse(uri), null, null)
            deleted > 0
        }.getOrElse {
            AppLogger.e("Failed to delete video", it)
            false
        }
    }

    override suspend fun renameVideo(uri: String, newName: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val safeName = FormatUtils.sanitizeFileName(newName)
            val contentUri = Uri.parse(uri)
            val values = android.content.ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, safeName)
            }
            context.contentResolver.update(contentUri, values, null, null) > 0
        }.getOrElse {
            AppLogger.e("Failed to rename video", it)
            false
        }
    }

    override suspend fun copyToOutput(uri: String, fileName: String, folderUri: String?): String? {
        return fileOperationsRepository.createOutputPath(fileName, "mp4", folderUri)
    }

    private fun queryMediaStoreVideos(limit: Int): List<VideoFile> {
        val videos = mutableListOf<VideoFile>()
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        }

        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DATA,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.WIDTH,
            MediaStore.Video.Media.HEIGHT,
            MediaStore.Video.Media.MIME_TYPE,
            MediaStore.Video.Media.DATE_ADDED,
        )

        val sortOrder = "${MediaStore.Video.Media.DATE_ADDED} DESC LIMIT $limit"

        context.contentResolver.query(collection, projection, null, null, sortOrder)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
            val pathCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
            val widthCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH)
            val heightCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT)
            val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE)
            val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val contentUri = ContentUris.withAppendedId(collection, id)
                videos += VideoFile(
                    id = id.toString(),
                    uri = contentUri.toString(),
                    displayName = cursor.getString(nameCol) ?: "video_$id",
                    path = cursor.getString(pathCol),
                    sizeBytes = cursor.getLong(sizeCol),
                    durationMs = cursor.getLong(durationCol),
                    width = cursor.getInt(widthCol),
                    height = cursor.getInt(heightCol),
                    mimeType = cursor.getString(mimeCol) ?: "video/mp4",
                    dateAdded = cursor.getLong(dateCol) * 1000,
                )
            }
        }
        return videos
    }

    private suspend fun readMetadataFromRetriever(uri: String): VideoMetadata {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, Uri.parse(uri))
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            val width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
            val height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
            val bitrate = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)?.toIntOrNull() ?: 0
            VideoMetadata(
                durationMs = duration,
                width = width,
                height = height,
                frameRate = 30f,
                videoBitrate = bitrate,
                audioBitrate = 128_000,
                videoCodec = "unknown",
                audioCodec = "aac",
                sizeBytes = fileOperationsRepository.getFileSize(uri),
            )
        } finally {
            retriever.release()
        }
    }
}
