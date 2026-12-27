package com.example.myani.ui.activity

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.ActivityFeedQuery
import com.example.SaveTextActivityMutation
import com.example.myani.data.network.failureMessage
import com.example.myani.data.user.datastore.User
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

/** [USER] is one person's activity, shown on their profile. */
enum class FeedTab { FOLLOWING, GLOBAL, USER }

data class Feed(
    /** Null until the first page has loaded. */
    val items: List<ActivityItem>? = null,
    val page: Int = 0,
    val hasMore: Boolean = true,
    /** Off when a page added nothing to show, so hidden titles can't make the app load page after page. */
    val autoLoad: Boolean = true,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    /** Goes up when newer activities were put on top, which the list then scrolls to. */
    val newOnTop: Int = 0
)

data class FeedState(
    /** What can be switched between. Empty when there is nothing to choose. */
    val tabs: List<FeedTab> = emptyList(),
    /** Off until it is known who is logged in, which decides what [tab] is. */
    val ready: Boolean = false,
    val tab: FeedTab = FeedTab.GLOBAL,
    val feeds: Map<FeedTab, Feed> = emptyMap(),
    /** Logged in, and not looking at someone else's activity. */
    val canPost: Boolean = false,
    val isPosting: Boolean = false,
    val postError: String? = null
) {
    val feed: Feed get() = feeds[tab] ?: Feed()
}

@HiltViewModel
class ActivityFeedViewModel @Inject constructor(
    private val apolloClient: ApolloClient,
    private val userFlow: Flow<User>,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    /** Whose activity to show. Null for the feeds that aren't about one person. */
    private var userId: Int? = savedStateHandle["userId"]

    /** The section on Home, which leaves out your own activity. */
    private val onHome: Boolean = savedStateHandle[HOME_ACTIVITY] ?: false
    private var viewerId: Int? = null

    private val _state = MutableStateFlow(FeedState())
    val state = _state.asStateFlow()

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages: Flow<String> = _messages.receiveAsFlow()

    private val requests = mutableMapOf<FeedTab, Job>()

    init {
        viewModelScope.launch {
            // Logged out, AniList ignores isFollowing and sends the global feed, so don't offer it.
            val viewer = userFlow.first()
            val loggedIn = viewer.isLoggedIn == true
            if (loggedIn) viewerId = viewer.id?.toIntOrNull()
            if (savedStateHandle[OWN_ACTIVITY] ?: false) userId = viewer.id?.toIntOrNull() ?: return@launch
            _state.value = when {
                userId != null -> FeedState(
                    ready = true, tab = FeedTab.USER, canPost = loggedIn && viewer.id == userId.toString()
                )
                loggedIn -> FeedState(listOf(FeedTab.FOLLOWING, FeedTab.GLOBAL), true, FeedTab.FOLLOWING, canPost = true)
                else -> FeedState(ready = true, tab = FeedTab.GLOBAL)
            }
            // On Home and on a profile the activity is at the bottom, and loads when it comes into view.
            if (userId == null && !onHome) loadMore()
        }
        viewModelScope.launch {
            ActivityUpdates.updates.collect { update ->
                _state.update { state ->
                    state.copy(feeds = state.feeds.mapValues { (_, feed) ->
                        feed.copy(items = feed.items?.map { if (it.id == update.id) update.change(it) else it })
                    })
                }
            }
        }
    }

    init {
        viewModelScope.launch {
            ActivityUpdates.posts.collect { post ->
                if (onHome || userId != null && userId != post.user?.id) return@collect
                _state.update { state ->
                    // A tab that hasn't loaded yet will get the post from AniList.
                    state.copy(feeds = state.feeds.mapValues { (_, feed) ->
                        feed.copy(
                            items = feed.items?.let { items -> listOf(post) + items.filter { it.id != post.id } },
                            newOnTop = feed.newOnTop + 1
                        )
                    })
                }
            }
        }
    }

    init {
        viewModelScope.launch {
            ActivityUpdates.deletions.collect { id ->
                _state.update { state ->
                    state.copy(feeds = state.feeds.mapValues { (_, feed) ->
                        feed.copy(items = feed.items?.filter { it.id != id })
                    })
                }
            }
        }
    }

    /** Each tab loads the first time it is opened. */
    fun select(tab: FeedTab) {
        _state.update { it.copy(tab = tab) }
        if (_state.value.feed.items == null) loadMore()
    }

    fun loadMore() {
        val feed = _state.value.feed
        if (feed.isLoading || !feed.hasMore) return
        load(_state.value.tab, feed.page + 1)
    }

    fun refresh() = load(_state.value.tab, 1)

    fun toggleLike(id: Int) {
        viewModelScope.launch {
            if (!ActivityUpdates.toggleLike(apolloClient, id)) _messages.send(LIKE_FAILED)
        }
    }

    fun post(text: String, onPosted: () -> Unit) {
        val status = text.trim()
        if (status.isEmpty() || _state.value.isPosting || !_state.value.canPost) return
        _state.update { it.copy(isPosting = true, postError = null) }
        viewModelScope.launch {
            try {
                val response = apolloClient.mutation(SaveTextActivityMutation(Optional.present(status))).execute()
                val saved = response.data?.SaveTextActivity?.textActivityFields?.toItem()
                    ?: error(response.failureMessage())
                ActivityUpdates.posted(saved)
                onPosted()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(postError = e.message ?: "Your status could not be posted.") }
            } finally {
                _state.update { it.copy(isPosting = false) }
            }
        }
    }

    fun clearPostError() = _state.update { it.copy(postError = null) }

    private fun load(tab: FeedTab, page: Int) {
        requests[tab]?.cancel()
        val refreshing = page == 1 && _state.value.feeds[tab]?.items != null
        change(tab) { it.copy(isLoading = true, isRefreshing = refreshing, error = null) }
        requests[tab] = viewModelScope.launch {
            try {
                val result = fetch(tab, page)
                val fetched = result.activities.orEmpty().filterNotNull()
                val showAdult = userFlow.first().displayAdultContent.toBoolean()
                val shown = fetched.mapNotNull { it.toItem() }.filter {
                    (showAdult || it.media?.adult != true) && !(onHome && it.user?.id != null && it.user.id == viewerId)
                }
                change(tab) { feed ->
                    val before = if (page == 1) emptyList() else feed.items.orEmpty()
                    // New activities push older ones onto the next page, so some arrive twice.
                    val items = (before + shown).distinctBy { it.id }
                    Feed(
                        items = items,
                        page = page,
                        hasMore = result.pageInfo?.hasNextPage == true && fetched.isNotEmpty(),
                        autoLoad = items.size > before.size,
                        newOnTop = feed.newOnTop + if (page == 1) 1 else 0
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val message = e.message ?: "Couldn’t load this from AniList."
                // What was loaded before stays, so a failed refresh is only a message.
                change(tab) {
                    it.copy(isLoading = false, isRefreshing = false, error = message.takeUnless { refreshing })
                }
                if (refreshing) _messages.send(message)
            }
        }
    }

    private suspend fun fetch(tab: FeedTab, page: Int): ActivityFeedQuery.Page {
        val response = apolloClient.query(
            ActivityFeedQuery(
                page = Optional.present(page),
                userId = Optional.presentIfNotNull(userId),
                isFollowing = Optional.presentIfNotNull(true.takeIf { tab == FeedTab.FOLLOWING }),
                // Like AniList's own global feed: list updates only show up there once someone replies.
                hasRepliesOrTypeText = Optional.presentIfNotNull(true.takeIf { tab == FeedTab.GLOBAL })
            )
        ).execute()
        return response.data?.Page ?: error(response.failureMessage())
    }

    private fun change(tab: FeedTab, change: (Feed) -> Feed) =
        _state.update { it.copy(feeds = it.feeds + (tab to change(it.feeds[tab] ?: Feed()))) }
}

/** Route argument for the profile of whoever is logged in, whose route has no `userId`. */
internal const val OWN_ACTIVITY = "ownActivity"

/** Route argument for the activity section on Home. */
internal const val HOME_ACTIVITY = "homeActivity"

internal const val LIKE_FAILED = "Couldn’t save your like. Check your sign-in."
