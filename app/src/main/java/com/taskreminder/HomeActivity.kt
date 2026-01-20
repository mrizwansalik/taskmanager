package com.taskreminder

import android.app.WallpaperManager
import android.content.Context
import android.content.Intent
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.taskreminder.data.database.TaskDatabase
import com.taskreminder.data.model.Priority
import com.taskreminder.data.model.Task
import com.taskreminder.repository.TaskRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class HomeActivity : ComponentActivity() {
    private lateinit var repository: TaskRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val database = TaskDatabase.getDatabase(applicationContext)
        repository = TaskRepository(database.taskDao())
        
        startService(Intent(this, TaskReminderService::class.java))

        setContent {
            TaskDashboard(repository)
        }
    }
}

@Composable
fun TaskDashboard(repository: TaskRepository) {
    val tasks by repository.allTasks.collectAsStateWithLifecycle(initialValue = emptyList())
    val context = LocalContext.current
    val wallpaperBitmap = remember { 
        WallpaperManager.getInstance(context).drawable?.toBitmap()?.asImageBitmap() 
    }
    val taskIds by remember { derivedStateOf { tasks.map { it.id } } }

    Box(modifier = Modifier.fillMaxSize()) {
        wallpaperBitmap?.let {
            Image(
                bitmap = it,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            renderEffect = RenderEffect.createBlurEffect(25f, 25f, Shader.TileMode.CLAMP)
                        }
                    },
                contentScale = ContentScale.Crop
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Tasks",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }

            itemsIndexed(tasks, key = { _, task -> task.id }) { index, task ->
                AnimatedTaskCard(task, repository, index)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimatedTaskCard(task: Task, repository: TaskRepository, index: Int) {
    val context = LocalContext.current
    var visible by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        visible = true
    }
    
    val offsetY by animateFloatAsState(
        targetValue = if (visible) 0f else 30f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "offsetY"
    )
    
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 300, delayMillis = index * 50),
        label = "alpha"
    )
    
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { dismissValue ->
            if (dismissValue == SwipeToDismissBoxValue.EndToStart) {
                triggerHaptic(context)
                kotlinx.coroutines.MainScope().launch {
                    repository.completeTask(task)
                }
                true
            } else false
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            val color by animateFloatAsState(
                if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) 0.8f else 0f,
                label = "color"
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Green.copy(alpha = color))
                    .padding(16.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text("Complete", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        enableDismissFromStartToEnd = false,
        modifier = Modifier.graphicsLayer {
            translationY = offsetY
            this.alpha = alpha
        }
    ) {
        GlassmorphicTaskCard(task)
    }
}

private fun triggerHaptic(context: Context) {
    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator?.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
    } else {
        @Suppress("DEPRECATION")
        vibrator?.vibrate(50)
    }
}

@Composable
fun GlassmorphicTaskCard(task: Task) {
    val priorityColor = remember(task.priority) {
        when (task.priority) {
            Priority.HIGH -> Color.Red
            Priority.MEDIUM -> Color.Yellow
            Priority.LOW -> Color.Green
        }
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .graphicsLayer {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    renderEffect = RenderEffect.createBlurEffect(10f, 10f, Shader.TileMode.CLAMP)
                }
                alpha = 0.95f
            },
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.2f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = task.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                PriorityBadge(task.priority, priorityColor)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = task.description,
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.9f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = task.category,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Text(
                    text = SimpleDateFormat("MMM dd", Locale.getDefault()).format(task.dueDate),
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }

            task.recurrence?.let {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "↻ ${it.name}",
                    fontSize = 12.sp,
                    color = Color.Cyan.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
fun PriorityBadge(priority: Priority, color: Color) {

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.3f),
        modifier = Modifier.padding(4.dp)
    ) {
        Text(
            text = priority.name,
            fontSize = 10.sp,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            fontWeight = FontWeight.Bold
        )
    }
}
