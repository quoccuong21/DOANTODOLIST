package com.example.todolist.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import com.example.todolist.data.AppDatabase
import com.example.todolist.data.TaskRepository
import com.example.todolist.ui.NotificationScheduler.ACTION_MARK_DONE
import com.example.todolist.ui.NotificationScheduler.ACTION_SNOOZE
import com.example.todolist.ui.NotificationScheduler.EXTRA_TASK_ID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class NotificationActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getIntExtra(EXTRA_TASK_ID, -1)

        if (taskId == -1) {
            Log.e("NotificationAction", "Task ID không hợp lệ")
            return
        }

        val repository = TaskRepository(AppDatabase.getDatabase(context).taskDao())
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val task = repository.getTaskById(taskId)
                if (task == null) {
                    Log.e("NotificationAction", "Task not found with ID: $taskId")
                    return@launch
                }

                when (intent.action) {
                    ACTION_MARK_DONE -> {
                        Log.d("NotificationAction", "Đánh dấu hoàn thành task $taskId")
                        val updatedTask = task.copy(isCompleted = true, completedDate = System.currentTimeMillis())
                        repository.update(updatedTask)
                        NotificationManagerCompat.from(context).cancel(taskId)
                    }

                    ACTION_SNOOZE -> {
                        Log.d("NotificationAction", "Hoãn task $taskId")
                        val snoozeTime = LocalDateTime.now().plusMinutes(10)
                        NotificationScheduler.scheduleTaskNotification(context, task, snoozeTime)
                        NotificationManagerCompat.from(context).cancel(taskId)
                    }

                    else -> {
                        Log.w("NotificationAction", "Action không xác định: ${intent.action}")
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
