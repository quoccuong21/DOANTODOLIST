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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TaskRepository
    val allTasks: LiveData<List<Task>>
    private val context = application.applicationContext
    private val userIdFlow = MutableStateFlow(AuthManager.currentUser?.uid)

    init {
        val taskDao = AppDatabase.getDatabase(application).taskDao()
        repository = TaskRepository(taskDao)
        allTasks = userIdFlow.flatMapLatest { userId ->
            if (userId != null) {
                repository.getAllTasksForUser(userId)
            } else {
                MutableStateFlow(emptyList())
            }
        }.asLiveData()

        AuthManager.currentUser?.uid?.let { 
            userIdFlow.value = it 
        }
    }

    fun insert(task: Task) = viewModelScope.launch(Dispatchers.IO) {
        AuthManager.currentUser?.let { user ->
            val newTask = task.copy(
                userId = user.uid,
                username = user.username ?: user.email ?: ""
            )
            repository.insert(newTask, context)
        }
    }

    fun update(task: Task) = viewModelScope.launch(Dispatchers.IO) {
        repository.update(task, context)
    }

    fun delete(task: Task) = viewModelScope.launch(Dispatchers.IO) {
        repository.delete(task, context)
    }

    suspend fun getTaskById(taskId: String): Task? {
        return repository.getTaskById(taskId)
    }
}