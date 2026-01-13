package com.example.todolist.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.lang.reflect.Type

data class User(
    val username: String,
    val email: String, // Add this line
    val password: String, // simple demo only — do NOT use plain text in production
    val pin: String = ""  // 4-digit PIN (optional)
)

object AuthManager {
    private val users = mutableMapOf<String, User>()
    var currentUser: User? = null
        private set

    private lateinit var prefs: SharedPreferences
    private val gson = Gson()
    private const val PREFS_NAME = "user_prefs"
    private const val USERS_KEY = "users_data"

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        loadUsers()
    }

    private fun loadUsers() {
        val json = prefs.getString(USERS_KEY, null)
        if (json != null) {
            val type: Type = object : TypeToken<MutableMap<String, User>>() {}.type
            val loadedUsers: MutableMap<String, User> = gson.fromJson(json, type)
            users.clear()
            users.putAll(loadedUsers)
        }
    }

    private fun saveUsers() {
        val json = gson.toJson(users)
        prefs.edit().putString(USERS_KEY, json).apply()
    }

    fun register(username: String, email: String, password: String, pin: String = ""): Boolean {
        val key = username.trim().lowercase()
        if (key.isBlank() || password.isBlank()) return false
        if (users.containsKey(key)) return false
        users[key] = User(username = username, email = email, password = password, pin = pin)
        saveUsers() // Save after modification
        return true
    }

    fun login(username: String, password: String): Boolean {
        loadUsers() // Ensure user data is fresh before login
        val key = username.trim().lowercase()
        val user = users[key] ?: return false
        return if (user.password == password) {
            currentUser = user
            true
        } else false
    }

    fun logout() {
        currentUser = null
    }

    fun verifyPin(pin: String): Boolean {
        val user = currentUser ?: return false
        return user.pin.isNotBlank() && user.pin == pin
    }

    fun setPinForCurrentUser(pin: String) {
        val user = currentUser ?: return
        val updatedUser = user.copy(pin = pin)
        users[user.username.trim().lowercase()] = updatedUser
        currentUser = updatedUser
        saveUsers() // Save after modification
    }

    fun hasUsers(): Boolean = users.isNotEmpty()

    fun deleteUser(username: String): Boolean {
        val key = username.trim().lowercase()
        return if (users.containsKey(key)) {
            users.remove(key)
            if (currentUser?.username?.trim()?.lowercase() == key) {
                currentUser = null
            }
            saveUsers() // Save after modification
            true
        } else {
            false
        }
    }

    fun resetPassword(email: String): Boolean {
        // In a real app, this would send a reset link. For this demo, we'll just check if the user exists.
        return users.any { it.value.email.equals(email, ignoreCase = true) }
    }

    fun updateUser(originalUsername: String, newUsername: String, newEmail: String): Boolean {
        val originalKey = originalUsername.trim().lowercase()
        val newKey = newUsername.trim().lowercase()

        if (originalKey != newKey && users.containsKey(newKey)) {
            return false // New username already exists
        }

        val user = users.remove(originalKey) ?: return false

        val updatedUser = user.copy(username = newUsername, email = newEmail)
        users[newKey] = updatedUser

        if (currentUser?.username?.trim()?.lowercase() == originalKey) {
            currentUser = updatedUser
        }
        saveUsers()
        return true
    }
}