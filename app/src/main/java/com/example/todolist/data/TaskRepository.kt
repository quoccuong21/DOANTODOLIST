package com.example.todolist.data

import android.content.Context
import android.util.Log
import com.example.todolist.ui.NotificationScheduler
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

class TaskRepository(private val taskDao: TaskDao) {

    private val firestore = FirebaseFirestore.getInstance()

    fun getAllTasksForUser(userId: String): Flow<List<Task>> {
        return callbackFlow {
            val listenerRegistration = firestore.collection("tasks")
                .whereEqualTo("userId", userId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e("TaskRepository", "Error listening for task changes", error)
                        return@addSnapshotListener
                    }

                    if (snapshot != null) {
                        val tasks = snapshot.toObjects(Task::class.java)
                        launch {
                            // This is still a full refresh, but it's now the ONLY refresh.
                            taskDao.deleteAllTasksForUser(userId)
                            taskDao.insertAll(tasks)
                        }
                    }
                }

            // Also, return the flow from Room, which will be the single source of truth for the UI
            launch {
                taskDao.getAllTasksForUser(userId).collect { trySend(it).isSuccess }
            }

            awaitClose { listenerRegistration.remove() }
        }
    }

    suspend fun insert(task: Task, context: Context): Task {
        val docRef = firestore.collection("tasks").document()
        val taskWithId = task.copy(id = docRef.id)
        // Only write to Firestore. The snapshot listener will update Room.
        firestore.collection("tasks").document(taskWithId.id).set(taskWithId).await()

        taskWithId.notificationTime?.let { notificationTime ->
            val localDateTime = Instant.ofEpochMilli(notificationTime)
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
            NotificationScheduler.scheduleTaskNotification(context, taskWithId, localDateTime)
        }
        return taskWithId
    }

    suspend fun update(task: Task, context: Context) {
        // Only write to Firestore. The snapshot listener will update Room.
        firestore.collection("tasks").document(task.id).set(task).await()

        // Always cancel the previous notification on any update.
        NotificationScheduler.cancelNotification(context, task.id)

        // Schedule a new one if applicable.
        if (!task.completed) {
            task.notificationTime?.let { notificationTime ->
                val localDateTime = Instant.ofEpochMilli(notificationTime)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime()
                NotificationScheduler.scheduleTaskNotification(context, task, localDateTime)
            }
        }
    }

    suspend fun delete(task: Task, context: Context) {
        // Only write to Firestore. The snapshot listener will update Room.
        firestore.collection("tasks").document(task.id).delete().await()
        NotificationScheduler.cancelNotification(context, task.id)
    }

    suspend fun getTaskById(taskId: String): Task? {
        return taskDao.getTaskById(taskId)
    }

    fun getAllTasksBoot(): List<Task> {
        return taskDao.getAllTasksBoot()
    }
}
