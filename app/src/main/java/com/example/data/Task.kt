package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String? = null,
    val status: String = "todo", // todo, in_progress, done, stuck
    val eisenhowerQ: Int = 2,    // 1 to 4
    val energyLevel: String = "medium", // high, medium, low
    val category: String? = null,       // work, learning, personal, etc.
    val estimatedMin: Int? = null,
    val actualMin: Int? = null,
    val scheduledAt: Long? = null,
    val dueAt: Long? = null,
    val completedAt: Long? = null,
    val deletedAt: Long? = null,        // soft delete
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
