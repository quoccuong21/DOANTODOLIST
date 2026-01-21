package com.example.todolist.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationManagerCompat
import com.example.todolist.data.AppDatabase
import com.example.todolist.data.Task
import com.example.todolist.data.TaskRepository
import com.example.todolist.ui.NotificationScheduler.EXTRA_TASK
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.ZoneId

class NotificationActionReceiver : BroadcastReceiver() {
    companion object {
        const val ACTION_MARK_DONE = "com.example.todolist.ACTION_MARK_DONE"
        const val ACTION_SNOOZE = "com.example.todolist.ACTION_SNOOZE"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val task = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(EXTRA_TASK, Task::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(EXTRA_TASK)
        }

        if (task == null) {
            Log.e("NotificationAction", "Task không hợp lệ")
            return
        }

        val repository = TaskRepository(AppDatabase.getDatabase(context).taskDao())
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (intent.action) {
                    ACTION_MARK_DONE -> {
                        Log.d("NotificationAction", "Đánh dấu hoàn thành task ${task.id}")
                        val updatedTask = task.copy(completed = true, completedDate = System.currentTimeMillis())
                        repository.update(updatedTask, context)
                        NotificationManagerCompat.from(context).cancel(task.id.hashCode())
                    }

                    ACTION_SNOOZE -> {
                        Log.d("NotificationAction", "Hoãn task ${task.id}")
                        val snoozeTime = LocalDateTime.now().plusMinutes(10)
                        val updatedTask = task.copy(notificationTime = snoozeTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())
                        repository.update(updatedTask, context)
                        NotificationManagerCompat.from(context).cancel(task.id.hashCode())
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
