package com.taskreminder.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.taskreminder.HomeActivity
import com.taskreminder.data.database.TaskDatabase
import com.taskreminder.data.model.Priority
import com.taskreminder.data.model.Task
import com.taskreminder.repository.TaskRepository
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.*

class TaskWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = TaskRepository(TaskDatabase.getDatabase(context).taskDao())
        val tasks = repository.allTasks.first()
        val todayTasks = tasks.filter { !it.isCompleted && isToday(it.dueDate) }

        provideContent {
            TaskWidgetContent(todayTasks)
        }
    }

    private fun isToday(date: Date): Boolean {
        val today = Calendar.getInstance()
        val taskDate = Calendar.getInstance().apply { time = date }
        return today.get(Calendar.YEAR) == taskDate.get(Calendar.YEAR) &&
               today.get(Calendar.DAY_OF_YEAR) == taskDate.get(Calendar.DAY_OF_YEAR)
    }
}

@Composable
fun TaskWidgetContent(tasks: List<Task>) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(android.graphics.Color.parseColor("#1A1A1A")))
            .padding(16.dp)
            .clickable(actionStartActivity<HomeActivity>())
    ) {
        Text(
            text = "Today's Focus",
            style = TextStyle(
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = ColorProvider(android.graphics.Color.WHITE)
            )
        )

        Spacer(modifier = GlanceModifier.height(8.dp))

        Text(
            text = "${tasks.size} tasks",
            style = TextStyle(
                fontSize = 16.sp,
                color = ColorProvider(android.graphics.Color.parseColor("#AAAAAA"))
            )
        )

        Spacer(modifier = GlanceModifier.height(16.dp))

        tasks.take(5).forEach { task ->
            TaskWidgetItem(task)
            Spacer(modifier = GlanceModifier.height(12.dp))
        }
    }
}

@Composable
fun TaskWidgetItem(task: Task) {
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(ColorProvider(android.graphics.Color.parseColor("#2A2A2A")))
            .padding(12.dp)
            .cornerRadius(12.dp)
            .clickable(
                actionRunCallback<CompleteTaskAction>(
                    actionParametersOf(CompleteTaskAction.TASK_ID_KEY to task.id)
                )
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = GlanceModifier.defaultWeight()
        ) {
            Text(
                text = task.title,
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorProvider(android.graphics.Color.WHITE)
                )
            )

            Spacer(modifier = GlanceModifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = getPriorityEmoji(task.priority),
                    style = TextStyle(fontSize = 14.sp)
                )

                Spacer(modifier = GlanceModifier.width(8.dp))

                Text(
                    text = task.category,
                    style = TextStyle(
                        fontSize = 12.sp,
                        color = ColorProvider(android.graphics.Color.parseColor("#AAAAAA"))
                    )
                )

                task.recurrence?.let {
                    Spacer(modifier = GlanceModifier.width(8.dp))
                    Text(
                        text = "↻",
                        style = TextStyle(
                            fontSize = 12.sp,
                            color = ColorProvider(android.graphics.Color.parseColor("#00FFFF"))
                        )
                    )
                }
            }
        }

        Text(
            text = "✓",
            style = TextStyle(
                fontSize = 24.sp,
                color = ColorProvider(android.graphics.Color.parseColor("#4CAF50"))
            )
        )
    }
}

private fun getPriorityEmoji(priority: Priority): String = when (priority) {
    Priority.HIGH -> "🔴"
    Priority.MEDIUM -> "🟡"
    Priority.LOW -> "🟢"
}
