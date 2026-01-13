package com.example.todolist.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getIntExtra("task_id", 0)
        val taskTitle = intent.getStringExtra("task_title") ?: "Task Reminder"

        // Start the sound service
        val soundIntent = Intent(context, NotificationSoundService::class.java)
        context.startService(soundIntent)

        // Show the notification
        NotificationUtils.showNotification(context, taskId, taskTitle)
    }
}
