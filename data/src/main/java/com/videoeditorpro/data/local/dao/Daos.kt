package com.videoeditorpro.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.videoeditorpro.data.local.entity.ProcessingHistoryEntity
import com.videoeditorpro.data.local.entity.ProcessingJobEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProcessingJobDao {
    @Query("SELECT * FROM processing_jobs ORDER BY createdAt ASC")
    fun observeAll(): Flow<List<ProcessingJobEntity>>

    @Query("SELECT * FROM processing_jobs WHERE id = :id")
    fun observeById(id: String): Flow<ProcessingJobEntity?>

    @Query("SELECT * FROM processing_jobs WHERE id = :id")
    suspend fun getById(id: String): ProcessingJobEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(job: ProcessingJobEntity)

    @Query("UPDATE processing_jobs SET status = :status, progress = :progress, estimatedRemainingSeconds = :remaining, errorMessage = :error, outputUri = :outputUri, outputName = :outputName WHERE id = :id")
    suspend fun updateProgress(
        id: String,
        status: String,
        progress: Int,
        remaining: Long,
        error: String?,
        outputUri: String?,
        outputName: String?,
    )

    @Query("DELETE FROM processing_jobs WHERE status IN ('COMPLETED', 'FAILED', 'CANCELLED')")
    suspend fun clearFinished()

    @Query("DELETE FROM processing_jobs WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface ProcessingHistoryDao {
    @Query("SELECT * FROM processing_history ORDER BY completedAt DESC")
    fun observeAll(): Flow<List<ProcessingHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(history: ProcessingHistoryEntity)

    @Query("DELETE FROM processing_history WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM processing_history")
    suspend fun clearAll()
}
