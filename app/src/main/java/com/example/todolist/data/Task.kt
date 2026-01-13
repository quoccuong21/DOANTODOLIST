package com.example.todolist.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val username: String, // Associate task with a user
    val title: String,
    val description: String,
    val priority: Priority,
    val category: Category,
    val createdDate: Long = System.currentTimeMillis(),
    val dueDate: Long? = null,
    val isCompleted: Boolean = false,
    val completedDate: Long? = null,
    val notificationTime: Long? = null
)
