package com.example.myani.data.user.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

data class BlockedUser(val id: Int, val name: String)

/**
 * The people whose content the app hides. Kept on this device, and through a log out, because
 * AniList's API can say who you blocked on the site but can't block anyone.
 */
class BlockedUsersRepository(private val dataStore: DataStore<Preferences>) {
    val blocked: Flow<List<BlockedUser>> = dataStore.data
        .map { preferences -> preferences[KEY].orEmpty().toBlockedUsers() }
        .distinctUntilChanged()

    suspend fun block(user: BlockedUser) = change { it.filter { other -> other.id != user.id } + user }

    suspend fun unblock(id: Int) = change { it.filter { user -> user.id != id } }

    private suspend fun change(change: (List<BlockedUser>) -> List<BlockedUser>) {
        dataStore.edit { preferences ->
            preferences[KEY] = change(preferences[KEY].orEmpty().toBlockedUsers())
                .mapTo(mutableSetOf()) { "${it.id}:${it.name}" }
        }
    }

    private companion object {
        val KEY = stringSetPreferencesKey("blocked_users")
    }
}

internal fun Set<String>.toBlockedUsers(): List<BlockedUser> = mapNotNull { entry ->
    entry.substringBefore(':').toIntOrNull()?.let { BlockedUser(it, entry.substringAfter(':')) }
}.sortedBy { it.name.lowercase() }
