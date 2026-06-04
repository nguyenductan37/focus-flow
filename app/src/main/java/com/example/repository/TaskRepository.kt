package com.example.repository

import com.example.data.Task
import com.example.data.TaskDao
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {

    /**
     * Retrieves live stream of tasks matching optional filters.
     */
    fun getFilteredTasks(eisenhowerQ: Int?, energyLevel: String?): Flow<List<Task>> {
        return taskDao.getFilteredTasks(eisenhowerQ, energyLevel)
    }

    /**
     * Inserts or updates a task.
     */
    suspend fun insertTask(task: Task) {
        taskDao.insertTask(task)
    }

    /**
     * Performs a soft delete by marking the deletedAt timestamp.
     */
    suspend fun softDeleteTask(taskId: Int) {
        taskDao.softDeleteTask(taskId, System.currentTimeMillis())
    }

    /**
     * Updates the completion status of a task.
     */
    suspend fun updateTaskStatus(taskId: Int, status: String, isCompleted: Boolean) {
        val completedTime = if (isCompleted) System.currentTimeMillis() else null
        taskDao.updateTaskStatus(taskId, status, completedTime, System.currentTimeMillis())
    }

    /**
     * Chunk 1 - AC4-3 & AC4-4 implementation:
     * - Filters for estimated_min <= minutes and status of todo/in_progress.
     * - Returns a maximum of 2 tasks.
     * - Sorts by: eisenhower_q ascending (1 -> 4), then energy_level descending (high -> medium -> low).
     */
    suspend fun getQuickSuggest(minutes: Int): List<Task> {
        val eligibleTasks = taskDao.getEligibleQuickTasks(minutes)
        return eligibleTasks.sortedWith(
            compareBy<Task> { it.eisenhowerQ }
                .thenByDescending {
                    when (it.energyLevel.lowercase()) {
                        "high" -> 3
                        "medium" -> 2
                        "low" -> 1
                        else -> 0
                    }
                }
        ).take(2)
    }
}
