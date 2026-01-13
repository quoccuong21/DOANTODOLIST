package com.example.todolist

import android.app.Application
import com.example.todolist.data.AuthManager

class ToDoListApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AuthManager.init(this)
    }
}