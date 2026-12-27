package com.example.myani.ui.profile

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.cache.normalized.FetchPolicy
import com.apollographql.apollo.cache.normalized.fetchPolicy
import com.example.FollowerQuery
import com.example.FollowingQuery
import com.example.UserFavoritesPageQuery
import com.example.UserProfileQuery
import com.example.ViewerProfileQuery
import com.example.myani.data.network.failureMessage
import com.example.myani.data.response.CharacterImage
import com.example.myani.data.response.User
import com.example.myani.helper.toggleFollow
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.myani.data.user.datastore.User as Account

enum class PeopleKind(val label: String) { FOLLOWERS("Followers"), FOLLOWING("Following") }

data class PeopleList(
    /** Null until the first page has loaded. */
    val people: List<User>? = null,
    val page: Int = 0,
    val hasMore: Boolean = true,
    val isLoading: Boolean = false,
    val failed: Boolean = false
)

data class ProfileState(
    val profile: ProfileDetails? = null,
    /** Your own profile, which can't be followed. */
    val isOwn: Boolean = false,
    val canFollow: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val loadingFavorites: Set<FavoriteCategory> = emptySet(),
    val failedFavorites: Set<FavoriteCategory> = emptySet(),
    val isTogglingFollow: Boolean = false,
    val people: Map<PeopleKind, PeopleList> = emptyMap()
)

/** Someone's profile, or your own when the route has no `userId`. */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val apolloClient: ApolloClient,
    private val accountFlow: Flow<Account>,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val userId: Int? = savedStateHandle["userId"]

    private val _state = MutableStateFlow(ProfileState(isOwn = userId == null))
    val state = _state.asStateFlow()

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages: Flow<String> = _messages.receiveAsFlow()

    private var request: Job? = null

    init {
        load()
    }

    fun load() = load(FetchPolicy.CacheFirst)

    fun refresh() {
        _state.update { it.copy(isRefreshing = true) }
        load(FetchPolicy.NetworkOnly)
    }

    private fun load(policy: FetchPolicy) {
        request?.cancel()
        _state.update { it.copy(error = null) }
        request = viewModelScope.launch {
            try {
                val account = accountFlow.first()
                val loggedIn = account.isLoggedIn == true
                val profile = fetch(policy)
                val isOwn = userId == null || loggedIn && account.id == userId.toString()
                _state.update {
                    it.copy(
                        profile = profile, isOwn = isOwn, canFollow = loggedIn && !isOwn,
                        isRefreshing = false, failedFavorites = emptySet(), people = emptyMap()
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val message = e.message ?: "Couldn’t load this profile."
                // What was loaded before stays, so a failed refresh is only a message.
                if (_state.value.profile != null) _messages.send(message)
                _state.update { it.copy(isRefreshing = false, error = message.takeIf { _ -> it.profile == null }) }
            }
        }
    }

    private suspend fun fetch(policy: FetchPolicy): ProfileDetails {
        val fields = if (userId == null) {
            val response = apolloClient.query(ViewerProfileQuery()).fetchPolicy(policy).execute()
            response.data?.Viewer?.profileFields ?: error(response.failureMessage())
        } else {
            val response = apolloClient.query(UserProfileQuery(userId)).fetchPolicy(policy).execute()
            response.data?.User?.profileFields ?: error(response.failureMessage())
        }
        return fields.toProfile()
    }

    /** Adds the next page of one category. After a failure only the retry button asks again. */
    fun loadMoreFavorites(category: FavoriteCategory) {
        val profile = _state.value.profile ?: return
        val current = profile.favorites[category] ?: return
        if (!current.hasMore || category in _state.value.loadingFavorites) return
        _state.update {
            it.copy(loadingFavorites = it.loadingFavorites + category, failedFavorites = it.failedFavorites - category)
        }
        viewModelScope.launch {
            try {
                val page = current.page + 1
                val response = apolloClient.query(
                    UserFavoritesPageQuery(
                        userId = profile.id,
                        page = page,
                        includeAnime = category == FavoriteCategory.ANIME,
                        includeManga = category == FavoriteCategory.MANGA,
                        includeCharacters = category == FavoriteCategory.CHARACTERS,
                        includeStaff = category == FavoriteCategory.STAFF,
                        includeStudios = category == FavoriteCategory.STUDIOS
                    )
                ).execute()
                val next = response.data?.User?.favourites?.toList(category) ?: error(response.failureMessage())
                _state.update { state ->
                    val shown = state.profile ?: return@update state
                    // A refresh in the meantime started over at the first page.
                    if (shown.favorites[category]?.page != current.page) return@update state
                    val list = FavoriteList(
                        items = (current.items + next.items).distinctBy { it.id },
                        hasMore = next.hasMore && next.items.isNotEmpty(),
                        page = page
                    )
                    state.copy(profile = shown.copy(favorites = shown.favorites + (category to list)))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _state.update { it.copy(failedFavorites = it.failedFavorites + category) }
            } finally {
                _state.update { it.copy(loadingFavorites = it.loadingFavorites - category) }
            }
        }
    }

    fun toggleFollow() {
        val profile = _state.value.profile ?: return
        if (_state.value.isTogglingFollow || !_state.value.canFollow) return
        _state.update { it.copy(isTogglingFollow = true) }
        viewModelScope.launch {
            try {
                if (!toggleFollow(apolloClient, profile.id)) error("Not saved")
                _state.update { it.copy(profile = it.profile?.copy(isFollowing = !profile.isFollowing)) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _messages.send("Couldn’t save this. Check your sign-in.")
            } finally {
                _state.update { it.copy(isTogglingFollow = false) }
            }
        }
    }

    /** Opening the notifications marks them as read on AniList. */
    fun notificationsOpened() =
        _state.update { it.copy(profile = it.profile?.copy(unreadNotifications = 0)) }

    fun loadPeople(kind: PeopleKind) {
        val id = _state.value.profile?.id ?: return
        val current = _state.value.people[kind] ?: PeopleList()
        if (current.isLoading || !current.hasMore) return
        changePeople(kind) { it.copy(isLoading = true, failed = false) }
        viewModelScope.launch {
            try {
                val page = current.page + 1
                val (people, hasMore) = fetchPeople(kind, id, page)
                changePeople(kind) {
                    PeopleList((current.people.orEmpty() + people).distinctBy { user -> user.id }, page, hasMore)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                changePeople(kind) { it.copy(isLoading = false, failed = true) }
            }
        }
    }

    private suspend fun fetchPeople(kind: PeopleKind, id: Int, page: Int): Pair<List<User>, Boolean> {
        val number = Optional.present(page)
        val size = Optional.present(50)
        return when (kind) {
            PeopleKind.FOLLOWERS -> {
                val response = apolloClient.query(FollowerQuery(number, size, id)).execute()
                val result = response.data?.Page ?: error(response.failureMessage())
                result.followers.orEmpty().filterNotNull().map { user(it.id, it.name, it.avatar?.large, it.avatar?.medium) } to
                    (result.pageInfo?.hasNextPage == true)
            }
            PeopleKind.FOLLOWING -> {
                val response = apolloClient.query(FollowingQuery(number, size, id)).execute()
                val result = response.data?.Page ?: error(response.failureMessage())
                result.following.orEmpty().filterNotNull().map { user(it.id, it.name, it.avatar?.large, it.avatar?.medium) } to
                    (result.pageInfo?.hasNextPage == true)
            }
        }
    }

    private fun user(id: Int, name: String, large: String?, medium: String?) =
        User(id, name, CharacterImage(large = large.orEmpty(), medium = medium.orEmpty()))

    private fun changePeople(kind: PeopleKind, change: (PeopleList) -> PeopleList) =
        _state.update { it.copy(people = it.people + (kind to change(it.people[kind] ?: PeopleList()))) }
}
