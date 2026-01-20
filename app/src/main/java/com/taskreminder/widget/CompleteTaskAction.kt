package com.taskreminder.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import com.taskreminder.data.database.TaskDatabase
import com.taskreminder.repository.TaskRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CompleteTaskAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val taskId = parameters[TASK_ID_KEY] ?: return
        
        withContext(Dispatchers.IO) {
            val repository = TaskRepository(TaskDatabase.getDatabase(context).taskDao())
            val task = repository.getTaskById(taskId) ?: return@withContext
            repository.completeTask(task)
        }

        TaskWidget().update(context, glanceId)
    }

    companion object {
        val TASK_ID_KEY = ActionParameters.Key<Long>("task_id")
    }
}
