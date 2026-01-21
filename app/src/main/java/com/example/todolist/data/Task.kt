package com.example.todolist.data

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey
    @DocumentId
    var id: String = "",

    var userId: String = "",
    var username: String = "",
    var title: String = "",
    var description: String = "",
    var priority: Priority = Priority.MEDIUM,
    var category: Category = Category.WORK,
    var createdDate: Long = System.currentTimeMillis(),
    var dueDate: Long? = null,

    // 🔥 CỰC KỲ QUAN TRỌNG
    var completed: Boolean = false,

    var completedDate: Long? = null,
    var notificationTime: Long? = null
) : Parcelable

