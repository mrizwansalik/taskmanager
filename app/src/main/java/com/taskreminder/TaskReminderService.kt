package com.taskreminder

import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.taskreminder.data.database.TaskDatabase
import com.taskreminder.repository.TaskRepository
import kotlinx.coroutines.launch

class TaskReminderService : LifecycleService() {
    private lateinit var repository: TaskRepository

    override fun onCreate() {
        super.onCreate()
        val database = TaskDatabase.getDatabase(applicationContext)
        repository = TaskRepository(database.taskDao())
        
        lifecycleScope.launch {
            repository.allTasks.collect { tasks ->
                // Monitor tasks for notifications/reminders
            }
        }
    }
}
