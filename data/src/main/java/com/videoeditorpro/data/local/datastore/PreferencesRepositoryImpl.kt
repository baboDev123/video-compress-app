package com.videoeditorpro.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.videoeditorpro.domain.model.AppPreferences
import com.videoeditorpro.domain.model.CompressionQuality
import com.videoeditorpro.domain.model.ExportFormat
import com.videoeditorpro.domain.repository.PreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "video_editor_prefs")

@Singleton
class PreferencesRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : PreferencesRepository {

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val EXPORT_FORMAT = stringPreferencesKey("export_format")
        val COMPRESSION_QUALITY = stringPreferencesKey("compression_quality")
        val OUTPUT_FOLDER = stringPreferencesKey("output_folder")
        val HW_ACCEL = booleanPreferencesKey("hw_accel")
        val KEEP_ORIGINAL = booleanPreferencesKey("keep_original")
        val SHOW_SIZE_EST = booleanPreferencesKey("show_size_est")
    }

    override val preferences: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        AppPreferences(
            darkMode = prefs[Keys.DARK_MODE],
            defaultExportFormat = prefs[Keys.EXPORT_FORMAT]?.let {
                runCatching { ExportFormat.valueOf(it) }.getOrDefault(ExportFormat.MP4)
            } ?: ExportFormat.MP4,
            defaultCompressionQuality = prefs[Keys.COMPRESSION_QUALITY]?.let {
                runCatching { CompressionQuality.valueOf(it) }.getOrDefault(CompressionQuality.MEDIUM)
            } ?: CompressionQuality.MEDIUM,
            defaultOutputFolderUri = prefs[Keys.OUTPUT_FOLDER],
            useHardwareAcceleration = prefs[Keys.HW_ACCEL] ?: true,
            keepOriginalAfterProcessing = prefs[Keys.KEEP_ORIGINAL] ?: false,
            showSizeEstimation = prefs[Keys.SHOW_SIZE_EST] ?: true,
        )
    }

    override suspend fun updatePreferences(transform: (AppPreferences) -> AppPreferences) {
        context.dataStore.edit { prefs ->
            val current = AppPreferences(
                darkMode = prefs[Keys.DARK_MODE],
                defaultExportFormat = prefs[Keys.EXPORT_FORMAT]?.let {
                    runCatching { ExportFormat.valueOf(it) }.getOrDefault(ExportFormat.MP4)
                } ?: ExportFormat.MP4,
                defaultCompressionQuality = prefs[Keys.COMPRESSION_QUALITY]?.let {
                    runCatching { CompressionQuality.valueOf(it) }.getOrDefault(CompressionQuality.MEDIUM)
                } ?: CompressionQuality.MEDIUM,
                defaultOutputFolderUri = prefs[Keys.OUTPUT_FOLDER],
                useHardwareAcceleration = prefs[Keys.HW_ACCEL] ?: true,
                keepOriginalAfterProcessing = prefs[Keys.KEEP_ORIGINAL] ?: false,
                showSizeEstimation = prefs[Keys.SHOW_SIZE_EST] ?: true,
            )
            val updated = transform(current)
            updated.darkMode?.let { prefs[Keys.DARK_MODE] = it }
            prefs[Keys.EXPORT_FORMAT] = updated.defaultExportFormat.name
            prefs[Keys.COMPRESSION_QUALITY] = updated.defaultCompressionQuality.name
            updated.defaultOutputFolderUri?.let { prefs[Keys.OUTPUT_FOLDER] = it }
            prefs[Keys.HW_ACCEL] = updated.useHardwareAcceleration
            prefs[Keys.KEEP_ORIGINAL] = updated.keepOriginalAfterProcessing
            prefs[Keys.SHOW_SIZE_EST] = updated.showSizeEstimation
        }
    }
}
