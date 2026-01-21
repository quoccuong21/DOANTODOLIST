package com.example.todolist.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.todolist.data.Task

class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        Log.e("NOTI_DEBUG", "🔥 NotificationReceiver triggered")

        val task = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(NotificationScheduler.EXTRA_TASK, Task::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(NotificationScheduler.EXTRA_TASK)
        }

        if (task == null) {
            Log.e("NOTI_DEBUG", "❌ task is null → abort")
            return
        }

        // Hiển thị notification (KHÔNG dùng Service)
        NotificationScheduler.showInstantNotification(
            context = context,
            task = task
        )
    }
}
