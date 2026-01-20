package com.taskreminder

import android.app.Activity
import android.os.Bundle
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import com.taskreminder.data.database.TaskDatabase
import com.taskreminder.data.model.Priority
import com.taskreminder.data.model.Recurrence
import com.taskreminder.data.model.Task
import com.taskreminder.repository.TaskRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Date

class MainActivity : Activity() {
    private lateinit var repository: TaskRepository
    private lateinit var textView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        textView = TextView(this).apply {
            textSize = 16f
            setPadding(32, 32, 32, 32)
        }
        setContentView(textView)

        val database = TaskDatabase.getDatabase(applicationContext)
        repository = TaskRepository(database.taskDao())

        lifecycleScope.launch {
            insertSampleTasks()
            observeTasks()
        }
    }

    private suspend fun insertSampleTasks() {
        val task1 = Task(
            title = "Daily Standup",
            description = "Team sync meeting",
            priority = Priority.HIGH,
            dueDate = Date(),
            category = "Work",
            recurrence = Recurrence.DAILY
        )
        
        val task2 = Task(
            title = "Weekly Report",
            description = "Submit weekly progress",
            priority = Priority.MEDIUM,
            dueDate = Date(),
            category = "Work",
            recurrence = Recurrence.WEEKLY
        )

        repository.insertTask(task1)
        repository.insertTask(task2)
    }

    private suspend fun observeTasks() {
        repository.allTasks.collectLatest { tasks ->
            val output = buildString {
                appendLine("Task Management System Running\n")
                appendLine("Total Tasks: ${tasks.size}\n")
                tasks.forEach { task ->
                    appendLine("• ${task.title}")
                    appendLine("  Priority: ${task.priority}")
                    appendLine("  Completed: ${task.isCompleted}")
                    appendLine("  Recurrence: ${task.recurrence ?: "None"}")
                    appendLine()
                }
            }
            runOnUiThread { textView.text = output }
        }
    }
}
