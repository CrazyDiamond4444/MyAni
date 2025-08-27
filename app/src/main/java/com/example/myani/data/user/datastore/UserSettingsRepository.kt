package com.example.myani.data.user.datastore

import androidx.appcompat.app.AppCompatDelegate
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Singleton

// 1. Updated UserSettingsRepository interface (add this method if it doesn't exist)
interface UserSettingsRepository {
    suspend fun changeTheme(isDark: Boolean)
    suspend fun getTheme(): Boolean? // Returns null if no preference is saved
    fun getThemeFlow(): Flow<Boolean> // For observing theme changes
}

// Example implementation using DataStore (recommended)
class UserSettingsRepositoryImpl(private val dataStore: DataStore<Preferences>) : UserSettingsRepository {

    companion object {
        private val THEME_KEY = booleanPreferencesKey("dark_theme")
    }

    override suspend fun changeTheme(isDark: Boolean) {
        dataStore.edit { preferences ->
            preferences[THEME_KEY] = isDark
        }
    }

    override suspend fun getTheme(): Boolean? {
        return dataStore.data.first()[THEME_KEY]
    }

    override fun getThemeFlow(): Flow<Boolean> {
        return dataStore.data.map { preferences ->
            preferences[THEME_KEY] ?: isSystemInDarkTheme()
        }
    }

    private fun isSystemInDarkTheme(): Boolean {
        return AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES
    }
}