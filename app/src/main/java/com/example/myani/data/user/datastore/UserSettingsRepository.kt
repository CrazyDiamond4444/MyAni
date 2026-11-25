package com.example.myani.data.user.datastore

import androidx.appcompat.app.AppCompatDelegate
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Singleton

/** Text color for the user name and stats drawn on top of the Home banner. */
enum class BannerTextColor { AUTO, WHITE, BLACK }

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

    /** Home banner: text color for the user name and stats (AUTO follows the theme). */
    fun getBannerTextColorFlow(): Flow<BannerTextColor>
    suspend fun setBannerTextColor(color: BannerTextColor)
}

class UserSettingsRepositoryImpl(private val dataStore: DataStore<Preferences>) : UserSettingsRepository {

    companion object {
        private val THEME_KEY = booleanPreferencesKey("dark_theme")
        private val AIRING_ONLY_MY_LIST_KEY = booleanPreferencesKey("airing_only_my_list")
        private val AIRING_SHOW_ADULT_KEY = booleanPreferencesKey("airing_show_adult")
        private val BANNER_TEXT_COLOR_KEY = stringPreferencesKey("home_banner_text_color")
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

    override fun getBannerTextColorFlow(): Flow<BannerTextColor> =
        dataStore.data.map { prefs ->
            BannerTextColor.entries.firstOrNull { it.name == prefs[BANNER_TEXT_COLOR_KEY] } ?: BannerTextColor.AUTO
        }

    override suspend fun setBannerTextColor(color: BannerTextColor) {
        dataStore.edit { it[BANNER_TEXT_COLOR_KEY] = color.name }
    }

    private fun isSystemInDarkTheme(): Boolean {
        return AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
    }
}