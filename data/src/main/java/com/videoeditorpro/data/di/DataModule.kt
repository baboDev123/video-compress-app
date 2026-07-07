package com.videoeditorpro.data.di

import android.content.Context
import androidx.room.Room
import com.videoeditorpro.data.local.dao.ProcessingHistoryDao
import com.videoeditorpro.data.local.dao.ProcessingJobDao
import com.videoeditorpro.data.local.database.VideoEditorDatabase
import com.videoeditorpro.data.local.datastore.PreferencesRepositoryImpl
import com.videoeditorpro.data.repository.EstimationRepositoryImpl
import com.videoeditorpro.data.repository.FileOperationsRepositoryImpl
import com.videoeditorpro.data.repository.HistoryRepositoryImpl
import com.videoeditorpro.data.repository.ProcessingRepositoryImpl
import com.videoeditorpro.data.repository.ThumbnailRepositoryImpl
import com.videoeditorpro.data.repository.VideoRepositoryImpl
import com.videoeditorpro.domain.repository.EstimationRepository
import com.videoeditorpro.domain.repository.FileOperationsRepository
import com.videoeditorpro.domain.repository.HistoryRepository
import com.videoeditorpro.domain.repository.PreferencesRepository
import com.videoeditorpro.domain.repository.ProcessingRepository
import com.videoeditorpro.domain.repository.ThumbnailRepository
import com.videoeditorpro.domain.repository.VideoRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindVideoRepository(impl: VideoRepositoryImpl): VideoRepository
    @Binds @Singleton abstract fun bindProcessingRepository(impl: ProcessingRepositoryImpl): ProcessingRepository
    @Binds @Singleton abstract fun bindHistoryRepository(impl: HistoryRepositoryImpl): HistoryRepository
    @Binds @Singleton abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository
    @Binds @Singleton abstract fun bindThumbnailRepository(impl: ThumbnailRepositoryImpl): ThumbnailRepository
    @Binds @Singleton abstract fun bindEstimationRepository(impl: EstimationRepositoryImpl): EstimationRepository
    @Binds @Singleton abstract fun bindFileOperationsRepository(impl: FileOperationsRepositoryImpl): FileOperationsRepository
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): VideoEditorDatabase =
        Room.databaseBuilder(context, VideoEditorDatabase::class.java, "video_editor.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideJobDao(db: VideoEditorDatabase): ProcessingJobDao = db.processingJobDao()
    @Provides fun provideHistoryDao(db: VideoEditorDatabase): ProcessingHistoryDao = db.processingHistoryDao()

    @Provides @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
}
