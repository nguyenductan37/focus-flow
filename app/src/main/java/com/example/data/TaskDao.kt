package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Query("""
        SELECT * FROM tasks 
        WHERE deletedAt IS NULL 
        AND (:eisenhowerQ IS NULL OR eisenhowerQ = :eisenhowerQ)
        AND (:energyLevel IS NULL OR energyLevel = :energyLevel)
        ORDER BY createdAt DESC
    """)
    fun getFilteredTasks(eisenhowerQ: Int?, energyLevel: String?): Flow<List<Task>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task)

    @Query("""
        SELECT * FROM tasks 
        WHERE deletedAt IS NULL 
        AND (status = 'todo' OR status = 'in_progress')
        AND (estimatedMin IS NOT NULL AND estimatedMin <= :minutes)
    """)
    suspend fun getEligibleQuickTasks(minutes: Int): List<Task>

    @Query("UPDATE tasks SET deletedAt = :deletedTime, updatedAt = :deletedTime WHERE id = :taskId")
    suspend fun softDeleteTask(taskId: Int, deletedTime: Long)

    @Query("UPDATE tasks SET status = :status, completedAt = :completedTime, updatedAt = :updatedTime WHERE id = :taskId")
    suspend fun updateTaskStatus(taskId: Int, status: String, completedTime: Long?, updatedTime: Long)
}
