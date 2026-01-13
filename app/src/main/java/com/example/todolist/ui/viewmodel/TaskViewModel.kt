package com.example.todolist.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.AppDatabase
import com.example.todolist.data.AuthManager
import com.example.todolist.data.Task
import com.example.todolist.data.TaskRepository
import com.example.todolist.ui.NotificationScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TaskRepository
    val allTasks: LiveData<List<Task>>
    private val context = application.applicationContext

    init {
        val taskDao = AppDatabase.getDatabase(application).taskDao()
        repository = TaskRepository(taskDao)
        allTasks = repository.getAllTasksForUser(AuthManager.currentUser!!.username).asLiveData()
    }

    fun insert(task: Task) = viewModelScope.launch(Dispatchers.IO) {
        val newTask = task.copy(username = AuthManager.currentUser!!.username)
        val newId = repository.insert(newTask)
        newTask.notificationTime?.let { time ->
            val taskWithId = newTask.copy(id = newId.toInt())
            val notificationTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(time), ZoneId.systemDefault())
            NotificationScheduler.scheduleTaskNotification(context, taskWithId, notificationTime)
        }
    }

    fun update(task: Task) = viewModelScope.launch(Dispatchers.IO) {
        repository.update(task)

        NotificationScheduler.cancelNotification(context, task.id)

        task.notificationTime?.let { time ->
            val notificationTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(time), ZoneId.systemDefault())
            NotificationScheduler.scheduleTaskNotification(context, task, notificationTime)
        }
    }

    fun delete(task: Task) = viewModelScope.launch(Dispatchers.IO) {
        repository.delete(task)
        NotificationScheduler.cancelNotification(context, task.id)
    }

    suspend fun getTaskById(taskId: Int): Task? {
        return repository.getTaskById(taskId)
    }
}