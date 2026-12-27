package com.example.myani.data.user.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.ViewerInformationQuery
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton


fun <T> DataStore<Preferences>.getValue(key: Preferences.Key<T>) = data.map { it[key] }

@Singleton
class UserPreferencesRepository @Inject constructor(private val dataStore: DataStore<Preferences>) {

    private val last_time_notification_check = stringPreferencesKey("last_time_notification_check")

    private val USER_ID = stringPreferencesKey("user_id")
    private val USER_NAME = stringPreferencesKey("user_name")
    private val USER_AVATAR = stringPreferencesKey("user_avatar")
    private val USER_BANNER_IMAGE = stringPreferencesKey("user_banner_image")
    private val USER_SCORE_FORMAT = stringPreferencesKey("user_score_format")
    private val USER_DISPLAY_ADULT_CONTENT = stringPreferencesKey("user_display_adult_content")
    private val AGE_CHECKED = booleanPreferencesKey("age_checked")
    private val USER_TITLE_LANGUAGE = stringPreferencesKey("user_title_language")
    private val USER_PROFILE_COLOR = stringPreferencesKey("user_profile_color")
    private val USER_UPDATED_AT = stringPreferencesKey("user_updated_at")
    private val ANIME_EPISODES_WATCHED = stringPreferencesKey("anime_episodes_watched")
    private val MANGA_CHAPTERS_READ = stringPreferencesKey("manga_episodes_read")
    private val ANIME_CUSTOM_LISTS = stringPreferencesKey("anime_custom_lists")
    private val MANGA_CUSTOM_LISTS = stringPreferencesKey("manga_custom_lists")


    //These variables are to use in media detail genre backgrounds. Thought it would be more aesthetic.


    private val lastExecutionKey = stringPreferencesKey("last_execution")

    private val LAST_SAVED_DATE_KEY = longPreferencesKey("last_saved_date")

    private val isLoggedIn = booleanPreferencesKey("is_logged_in")

    private val token = stringPreferencesKey("token")

    val tokenFlow: Flow<String?> = dataStore.data.map { preferences ->
        preferences[token]
    }

    suspend fun updateNotificationCheckTime(time: Long) {
        dataStore.edit { preferences ->
            preferences[last_time_notification_check] = time.toString()
        }
    }

    suspend fun getLatestNotificationCheckTime(): String? {
        return dataStore.data.first()[last_time_notification_check]
    }

    suspend fun saveToken(tokenValue: String) {
        dataStore.edit { preferences ->
            preferences[token] = tokenValue
        }
    }

    suspend fun clearToken() {
        dataStore.edit { preferences ->
            preferences.remove(token)
        }
    }

    suspend fun getToken(): String? {
        return dataStore.data.first()[token]
    }


    suspend fun setLoggedIn() {
        dataStore.edit { preferences ->
            preferences[isLoggedIn] = true
        }
    }

    suspend fun setLoggedOut() {
        dataStore.edit { preferences ->
            preferences[isLoggedIn] = false
        }
    }

    suspend fun isLoggedIn() : Boolean {
        return dataStore.data.map { preferences ->
            preferences[isLoggedIn] ?: false
        }.first()
    }

    suspend fun saveLastExecution(date: String) {
        dataStore.edit { preferences ->
            preferences[lastExecutionKey] = date
        }
    }

    fun getLastExecution(): Flow<String?> {
        return dataStore.data.map { preferences ->
            preferences[lastExecutionKey]
        }
    }

    suspend fun setLoginDate() {
        dataStore.edit { preferences ->
            preferences[LAST_SAVED_DATE_KEY] = LocalDate.now().toEpochDay()
        }
    }

    //Token's expiration date is 365 days. Just for safety it returns as expired in 364 days
    fun hasOneYearPassed(context: Context): Boolean {
        val savedDateEpochDay = runBlocking {
            val preferences = context.dataStore.data.first()
            preferences[LAST_SAVED_DATE_KEY] ?: return@runBlocking 0L
        }

        if (savedDateEpochDay == 0L) {
            return false
        }

        val savedDate = LocalDate.ofEpochDay(savedDateEpochDay)
        val currentDate = LocalDate.now()

        val daysBetween = TimeUnit.DAYS.convert(
            java.time.Duration.between(savedDate.atStartOfDay(), currentDate.atStartOfDay()).toMillis(),
            TimeUnit.MILLISECONDS
        )

        return daysBetween >= 364
    }

    val userName: Flow<String?> = dataStore.data
        .map { preferences -> preferences[USER_NAME] }
    val userAvatar: Flow<String?> = dataStore.data
        .map { preferences -> preferences[USER_AVATAR] }
    val userBannerImage: Flow<String?> = dataStore.data
        .map { preferences -> preferences[USER_BANNER_IMAGE] }
    val userScoreFormat: Flow<String?> = dataStore.data
        .map { preferences -> preferences[USER_SCORE_FORMAT] }
    val userDisplayAdultContent: Flow<String?> = dataStore.data
        .map { preferences -> preferences[USER_DISPLAY_ADULT_CONTENT] }
    val userTitleLanguage: Flow<String?> = dataStore.data
        .map { preferences -> preferences[USER_TITLE_LANGUAGE] }
    val userProfileColor: Flow<String?> = dataStore.data
        .map { preferences -> preferences[USER_PROFILE_COLOR] }
    val userUpdatedAt: Flow<String?> = dataStore.data
        .map { preferences -> preferences[USER_UPDATED_AT] }
    val animeEpisodesWatched: Flow<String?> = dataStore.data
        .map { preferences -> preferences[ANIME_EPISODES_WATCHED] }
    val mangaChaptersRead: Flow<String?> = dataStore.data
        .map { preferences -> preferences[MANGA_CHAPTERS_READ] }

    suspend fun saveViewer(viewer: ViewerInformationQuery.Data?) {
        dataStore.edit { preferences ->
            if (viewer != null) {
                preferences[USER_UPDATED_AT] = viewer.Viewer?.updatedAt.toString()
                preferences[USER_PROFILE_COLOR] = viewer.Viewer?.options?.profileColor.toString()
                preferences[USER_TITLE_LANGUAGE] = viewer.Viewer?.options?.titleLanguage.toString()
                preferences[USER_DISPLAY_ADULT_CONTENT] = viewer.Viewer?.options?.displayAdultContent.toString()
                preferences[USER_SCORE_FORMAT] = viewer.Viewer?.mediaListOptions?.scoreFormat.toString()
                preferences[USER_BANNER_IMAGE] = viewer.Viewer?.bannerImage.toString()
                preferences[USER_AVATAR] = viewer.Viewer?.avatar?.large.toString()
                preferences[USER_NAME] = viewer.Viewer?.name.toString()
                preferences[USER_ID] = viewer.Viewer?.id.toString()
                preferences[ANIME_EPISODES_WATCHED] = viewer.Viewer?.statistics?.anime?.episodesWatched.toString()
                preferences[MANGA_CHAPTERS_READ] = viewer.Viewer?.statistics?.manga?.chaptersRead.toString()
                preferences[ANIME_CUSTOM_LISTS] = viewer.Viewer?.mediaListOptions?.animeList?.customLists.toString()
                preferences[MANGA_CUSTOM_LISTS] = viewer.Viewer?.mediaListOptions?.mangaList?.customLists.toString()
            }
        }
    }

    private fun Preferences.adultAccess() = adultAccess(
        loggedIn = this[isLoggedIn] == true,
        onAniList = this[USER_DISPLAY_ADULT_CONTENT].toBoolean(),
        ageChecked = this[AGE_CHECKED]
    )

    suspend fun setAgeChecked(isAdult: Boolean) {
        dataStore.edit { it[AGE_CHECKED] = isAdult }
    }

    fun getUser(): Flow<User?> = dataStore.data.map { preferences ->
        User(
            id = preferences[USER_ID],
            name = preferences[USER_NAME],
            avatar = preferences[USER_AVATAR],
            bannerImage = preferences[USER_BANNER_IMAGE],
            scoreFormat = preferences[USER_SCORE_FORMAT],
            displayAdultContent = (preferences.adultAccess() == AdultAccess.ALLOWED).toString(),
            adultAccess = preferences.adultAccess(),
            titleLanguage = preferences[USER_TITLE_LANGUAGE],
            profileColor = preferences[USER_PROFILE_COLOR],
            updatedAt = preferences[USER_UPDATED_AT]?.toLong(),
            animeEpisodesWatched = preferences[ANIME_EPISODES_WATCHED],
            mangaChaptersRead = preferences[MANGA_CHAPTERS_READ],
            isLoggedIn = isLoggedIn(),
            token = getToken(),
            lastSaved = preferences[LAST_SAVED_DATE_KEY],
            animeCustomLists = preferences[ANIME_CUSTOM_LISTS],
            mangaCustomLists = preferences[MANGA_CUSTOM_LISTS]
        )
    }

    fun getUser2(): Flow<User?> = dataStore.data.map { preferences ->
        User(
            id = preferences[USER_ID],
            name = preferences[USER_NAME],
            avatar = preferences[USER_AVATAR],
            bannerImage = preferences[USER_BANNER_IMAGE],
            scoreFormat = preferences[USER_SCORE_FORMAT],
            displayAdultContent = (preferences.adultAccess() == AdultAccess.ALLOWED).toString(),
            adultAccess = preferences.adultAccess(),
            titleLanguage = preferences[USER_TITLE_LANGUAGE],
            profileColor = preferences[USER_PROFILE_COLOR],
            updatedAt = preferences[USER_UPDATED_AT]?.toLongOrNull(),
            animeEpisodesWatched = preferences[ANIME_EPISODES_WATCHED],
            mangaChaptersRead = preferences[MANGA_CHAPTERS_READ],
            isLoggedIn = preferences[isLoggedIn] ?: false, // Provide default
            token = preferences[token],
            lastSaved = preferences[LAST_SAVED_DATE_KEY],
            animeCustomLists = preferences[ANIME_CUSTOM_LISTS],
            mangaCustomLists = preferences[MANGA_CUSTOM_LISTS]
        )
    }

    /** Signs out. App settings live in the same store and are kept. */
    suspend fun clearViewer() {
        dataStore.edit { preferences ->
            listOf(
                last_time_notification_check, USER_ID, USER_NAME, USER_AVATAR, USER_BANNER_IMAGE,
                USER_SCORE_FORMAT, USER_DISPLAY_ADULT_CONTENT, AGE_CHECKED, USER_TITLE_LANGUAGE, USER_PROFILE_COLOR,
                USER_UPDATED_AT, ANIME_EPISODES_WATCHED, MANGA_CHAPTERS_READ, ANIME_CUSTOM_LISTS,
                MANGA_CUSTOM_LISTS, lastExecutionKey, LAST_SAVED_DATE_KEY, isLoggedIn, token
            ).forEach { preferences.remove(it) }
        }
    }
}

data class User(
    val id: String?,
    val name: String?,
    val avatar: String?,
    val bannerImage: String?,
    val scoreFormat: String?,
    /** "true" only when [adultAccess] is allowed, not just when AniList's setting is on. */
    val displayAdultContent: String?,
    val titleLanguage: String?,
    val profileColor: String?,
    val updatedAt: Long?,
    val animeEpisodesWatched: String?,
    val mangaChaptersRead: String?,
    val isLoggedIn: Boolean? = false,
    val token: String?,
    val lastSaved: Long?,
    val animeCustomLists: String?,
    val mangaCustomLists: String?,
    val adultAccess: AdultAccess = AdultAccess.LOGGED_OUT
)