package com.videoeditorpro.data.repository

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import androidx.documentfile.provider.DocumentFile
import com.videoeditorpro.core.common.util.AppLogger
import com.videoeditorpro.core.common.util.FormatUtils
import com.videoeditorpro.domain.repository.FileOperationsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FileOperationsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : FileOperationsRepository {

    override suspend fun createOutputPath(fileName: String, extension: String, folderUri: String?): String =
        withContext(Dispatchers.IO) {
            val safeName = FormatUtils.sanitizeFileName(fileName)
            val fullName = if (safeName.endsWith(".$extension")) safeName else "$safeName.$extension"

            if (folderUri != null) {
                val treeUri = Uri.parse(folderUri)
                val docTree = DocumentFile.fromTreeUri(context, treeUri)
                val docFile = docTree?.createFile("video/$extension", fullName)
                    ?: throw IllegalStateException("Cannot create file in selected folder")
                copyToCacheForProcessing(docFile.uri)
            } else {
                val outputDir = File(context.getExternalFilesDir(Environment.DIRECTORY_MOVIES), "exports")
                if (!outputDir.exists()) outputDir.mkdirs()
                File(outputDir, fullName).absolutePath
            }
        }

    override suspend fun getFileSize(uri: String): Long = withContext(Dispatchers.IO) {
        runCatching {
            val parsed = Uri.parse(uri)
            when (parsed.scheme) {
                "file" -> File(parsed.path!!).length()
                "content" -> {
                    context.contentResolver.openFileDescriptor(parsed, "r")?.use { it.statSize } ?: 0L
                }
                else -> 0L
            }
        }.getOrDefault(0L)
    }

    override suspend fun uriToPath(uri: String): String? = withContext(Dispatchers.IO) {
        val parsed = Uri.parse(uri)
        when (parsed.scheme) {
            "file" -> parsed.path
            "content" -> {
                val cacheFile = File(context.cacheDir, "input_${parsed.hashCode()}.tmp")
                if (!cacheFile.exists() || cacheFile.length() == 0L) {
                    context.contentResolver.openInputStream(parsed)?.use { input ->
                        FileOutputStream(cacheFile).use { output -> input.copyTo(output) }
                    }
                }
                cacheFile.absolutePath
            }
            else -> null
        }
    }

    suspend fun finalizeOutput(tempPath: String, fileName: String, extension: String, folderUri: String?): String =
        withContext(Dispatchers.IO) {
            val fullName = if (fileName.endsWith(".$extension")) fileName else "$fileName.$extension"

            if (folderUri != null) {
                val treeUri = Uri.parse(folderUri)
                val docTree = DocumentFile.fromTreeUri(context, treeUri)
                val docFile = docTree?.createFile("video/$extension", fullName)
                    ?: throw IllegalStateException("Cannot create output in folder")
                context.contentResolver.openOutputStream(docFile.uri)?.use { out ->
                    File(tempPath).inputStream().use { it.copyTo(out) }
                }
                File(tempPath).delete()
                docFile.uri.toString()
            } else {
                val outputDir = File(context.getExternalFilesDir(Environment.DIRECTORY_MOVIES), "exports")
                if (!outputDir.exists()) outputDir.mkdirs()
                val dest = File(outputDir, fullName)
                File(tempPath).copyTo(dest, overwrite = true)
                File(tempPath).delete()
                Uri.fromFile(dest).toString()
            }
        }

    suspend fun scanMediaFile(path: String) = withContext(Dispatchers.IO) {
        val file = File(path)
        if (file.exists()) {
            android.media.MediaScannerConnection.scanFile(
                context,
                arrayOf(file.absolutePath),
                arrayOf("video/*"),
                null,
            )
        }
    }

    override suspend fun shareFile(uri: String) = withContext(Dispatchers.Main) {
        val parsed = Uri.parse(uri)
        val shareUri = if (parsed.scheme == "file") {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", File(parsed.path!!))
        } else parsed

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "video/*"
            putExtra(Intent.EXTRA_STREAM, shareUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Share video").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    override suspend fun openWithExternalApp(uri: String) = withContext(Dispatchers.Main) {
        val parsed = Uri.parse(uri)
        val openUri = if (parsed.scheme == "file") {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", File(parsed.path!!))
        } else parsed

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(openUri, "video/*")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    private fun copyToCacheForProcessing(uri: Uri): String {
        val cacheFile = File(context.cacheDir, "doc_${uri.hashCode()}.tmp")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(cacheFile).use { output -> input.copyTo(output) }
        }
        return cacheFile.absolutePath
    }
}
