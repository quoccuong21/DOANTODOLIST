package com.example.todolist.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.todolist.data.AppDatabase
import com.example.todolist.data.TaskRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val repository = TaskRepository(AppDatabase.getDatabase(context).taskDao())
            val pendingResult = goAsync()

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val tasks = repository.getAllTasksBoot()
                    tasks.forEach { task ->
                        task.notificationTime?.let { notificationTime ->
                            val localDateTime = Instant.ofEpochMilli(notificationTime)
                                .atZone(ZoneId.systemDefault())
                                .toLocalDateTime()
                            NotificationScheduler.scheduleTaskNotification(context, task, localDateTime)
                        }
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
