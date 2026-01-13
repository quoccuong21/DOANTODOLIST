package com.example.todolist.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.todolist.data.AppDatabase
import com.example.todolist.data.TaskRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TaskNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getIntExtra(NotificationScheduler.EXTRA_TASK_ID, 0)
        Log.d("Notification Receiver", "Alarm received for task ID: $taskId")

        if (taskId != 0) {
            val repository = TaskRepository(AppDatabase.getDatabase(context).taskDao())
            val pendingResult = goAsync()

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val task = repository.getTaskById(taskId)
                    task?.let {
                        NotificationScheduler.showInstantNotification(context, it)
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}