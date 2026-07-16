package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChildProgressDao {
    @Query("SELECT * FROM child_progress WHERE id = 1 LIMIT 1")
    fun getProgressFlow(): Flow<ChildProgress?>

    @Query("SELECT * FROM child_progress WHERE id = 1 LIMIT 1")
    suspend fun getProgress(): ChildProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProgress(progress: ChildProgress)
}

@Dao
interface LevelActivityDao {
    @Query("SELECT * FROM level_activity ORDER BY timestamp DESC")
    fun getAllActivitiesFlow(): Flow<List<LevelActivity>>

    @Query("SELECT * FROM level_activity ORDER BY timestamp DESC")
    suspend fun getAllActivities(): List<LevelActivity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: LevelActivity)

    @Query("DELETE FROM level_activity")
    suspend fun clearActivities()
}
