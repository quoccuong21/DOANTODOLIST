package com.example.todolist.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class UserPreferences(context: Context) {

    private val dataStore = context.dataStore

    companion object {
        val THEME_MODE_KEY = intPreferencesKey("theme_mode")
        val NOTIFICATIONS_ENABLED_KEY = booleanPreferencesKey("notifications_enabled")
        val PROFILE_PICTURE_KEY = intPreferencesKey("profile_picture")
    }

    val themeMode: Flow<Int> = dataStore.data.map {
        it[THEME_MODE_KEY] ?: 0
    }

    val notificationsEnabled: Flow<Boolean> = dataStore.data.map {
        it[NOTIFICATIONS_ENABLED_KEY] ?: true
    }

    val profilePicture: Flow<Int> = dataStore.data.map {
        it[PROFILE_PICTURE_KEY] ?: 0
    }

    suspend fun updateThemeMode(theme: Int) {
        dataStore.edit {
            it[THEME_MODE_KEY] = theme
        }
    }

    suspend fun updateNotifications(enabled: Boolean) {
        dataStore.edit {
            it[NOTIFICATIONS_ENABLED_KEY] = enabled
        }
    }

    suspend fun updateProfilePicture(pictureId: Int) {
        dataStore.edit {
            it[PROFILE_PICTURE_KEY] = pictureId
        }
    }
}