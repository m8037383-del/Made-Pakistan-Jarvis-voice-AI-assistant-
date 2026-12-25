package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AstraDotActivityEntity
import com.example.data.model.AstraDotEntity
import com.example.data.model.AstraLongRunEntity
import com.example.data.model.AstraProjectEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AstraDao {
    // --- Dots (Proactive Personal AI Agents) ---
    @Query("SELECT * FROM astra_dots ORDER BY isEnabled DESC, lastCheckInMillis DESC, id DESC")
    fun getAllDots(): Flow<List<AstraDotEntity>>

    @Query("SELECT * FROM astra_dots ORDER BY isEnabled DESC, id DESC")
    suspend fun getAllDotsOnce(): List<AstraDotEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDot(dot: AstraDotEntity): Long

    @Update
    suspend fun updateDot(dot: AstraDotEntity)

    @Delete
    suspend fun deleteDot(dot: AstraDotEntity)

    // --- Dot Activities / Check-ins ---
    @Query("SELECT * FROM astra_dot_activities ORDER BY timestamp DESC LIMIT 60")
    fun getAllDotActivities(): Flow<List<AstraDotActivityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDotActivity(activity: AstraDotActivityEntity): Long

    @Query("UPDATE astra_dot_activities SET status = :newStatus WHERE id = :activityId")
    suspend fun updateDotActivityStatus(activityId: Long, newStatus: String)

    @Query("DELETE FROM astra_dot_activities WHERE dotId = :dotId")
    suspend fun deleteActivitiesForDot(dotId: Long)

    // --- Projects Workspace ---
    @Query("SELECT * FROM astra_projects ORDER BY isActive DESC, isPinned DESC, updatedAt DESC")
    fun getAllProjects(): Flow<List<AstraProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: AstraProjectEntity): Long

    @Update
    suspend fun updateProject(project: AstraProjectEntity)

    @Query("UPDATE astra_projects SET isActive = 0")
    suspend fun clearActiveProjects()

    @Query("UPDATE astra_projects SET isActive = 1, updatedAt = :timestamp WHERE id = :projectId")
    suspend fun activateProjectById(projectId: Long, timestamp: Long = System.currentTimeMillis())

    @Delete
    suspend fun deleteProject(project: AstraProjectEntity)

    // --- Persistent Long-Run Tasks ---
    @Query("SELECT * FROM astra_long_runs ORDER BY updatedAt DESC LIMIT 30")
    fun getAllLongRuns(): Flow<List<AstraLongRunEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLongRun(run: AstraLongRunEntity): Long

    @Update
    suspend fun updateLongRun(run: AstraLongRunEntity)

    @Delete
    suspend fun deleteLongRun(run: AstraLongRunEntity)
}
