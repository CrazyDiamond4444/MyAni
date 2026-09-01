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

interface UserSettingsRepository {
    suspend fun changeTheme(isDark: Boolean)
    suspend fun getTheme(): Boolean?
    fun getThemeFlow(): Flow<Boolean>

    /** Home "Airing Soon" section: only show entries that are on the user's list. */
    fun getAiringOnlyMyListFlow(): Flow<Boolean>
    suspend fun setAiringOnlyMyList(enabled: Boolean)

    /** Home "Airing Soon" section: include 18+ titles (only honoured when the account allows adult content). */
    fun getAiringShowAdultFlow(): Flow<Boolean>
    suspend fun setAiringShowAdult(enabled: Boolean)
}

class UserSettingsRepositoryImpl(private val dataStore: DataStore<Preferences>) : UserSettingsRepository {

    companion object {
        private val THEME_KEY = booleanPreferencesKey("dark_theme")
        private val AIRING_ONLY_MY_LIST_KEY = booleanPreferencesKey("airing_only_my_list")
        private val AIRING_SHOW_ADULT_KEY = booleanPreferencesKey("airing_show_adult")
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

    override fun getAiringOnlyMyListFlow(): Flow<Boolean> =
        dataStore.data.map { it[AIRING_ONLY_MY_LIST_KEY] ?: false }

    override suspend fun setAiringOnlyMyList(enabled: Boolean) {
        dataStore.edit { it[AIRING_ONLY_MY_LIST_KEY] = enabled }
    }

    override fun getAiringShowAdultFlow(): Flow<Boolean> =
        dataStore.data.map { it[AIRING_SHOW_ADULT_KEY] ?: false }

    override suspend fun setAiringShowAdult(enabled: Boolean) {
        dataStore.edit { it[AIRING_SHOW_ADULT_KEY] = enabled }
    }

    private fun isSystemInDarkTheme(): Boolean {
        return AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
    }
}