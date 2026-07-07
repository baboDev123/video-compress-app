package com.videoeditorpro.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.videoeditorpro.data.local.dao.ProcessingHistoryDao
import com.videoeditorpro.data.local.dao.ProcessingJobDao
import com.videoeditorpro.data.local.entity.ProcessingHistoryEntity
import com.videoeditorpro.data.local.entity.ProcessingJobEntity

@Database(
    entities = [ProcessingJobEntity::class, ProcessingHistoryEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class VideoEditorDatabase : RoomDatabase() {
    abstract fun processingJobDao(): ProcessingJobDao
    abstract fun processingHistoryDao(): ProcessingHistoryDao
}
