package com.example.todolist

import android.app.Application
import com.example.todolist.ui.NotificationScheduler

class ToDoListApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationScheduler.createNotificationChannel(this)
    }
}