package com.taskreminder.repository

import com.taskreminder.data.dao.TaskDao
import com.taskreminder.data.model.Recurrence
import com.taskreminder.data.model.Task
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import java.util.Date

class TaskRepository(private val taskDao: TaskDao) {

    val allTasks: Flow<List<Task>> = taskDao.getAllTasks()

    suspend fun insertTask(task: Task): Long = taskDao.insertTask(task)

    suspend fun updateTask(task: Task) = taskDao.updateTask(task)

    suspend fun deleteTask(task: Task) = taskDao.deleteTask(task)

    suspend fun getTaskById(taskId: Long): Task? = taskDao.getTaskById(taskId)

    suspend fun completeTask(task: Task) {
        val updatedTask = task.copy(isCompleted = true)
        taskDao.updateTask(updatedTask)

        if (task.recurrence != null) {
            createRecurringTask(task)
        }
    }

    private suspend fun createRecurringTask(completedTask: Task) {
        val newDueDate = calculateNextDueDate(completedTask.dueDate, completedTask.recurrence!!)
        
        val newTask = completedTask.copy(
            id = 0,
            isCompleted = false,
            dueDate = newDueDate,
            parentTaskId = completedTask.id
        )
        
        taskDao.insertTask(newTask)
    }

    private fun calculateNextDueDate(currentDueDate: Date, recurrence: Recurrence): Date {
        val calendar = Calendar.getInstance().apply {
            time = currentDueDate
        }

        when (recurrence) {
            Recurrence.DAILY -> calendar.add(Calendar.DAY_OF_YEAR, 1)
            Recurrence.WEEKLY -> calendar.add(Calendar.WEEK_OF_YEAR, 1)
        }

        return calendar.time
    }
}
