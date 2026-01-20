package com.taskreminder.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String,
    val priority: Priority,
    val isCompleted: Boolean = false,
    val dueDate: Date,
    val category: String,
    val recurrence: Recurrence? = null,
    val parentTaskId: Long? = null
)

enum class Priority {
    LOW, MEDIUM, HIGH
}

enum class Recurrence {
    DAILY, WEEKLY
}
