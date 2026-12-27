package com.example.myani.ui.activity

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.exception.ApolloHttpException
import com.example.ActivityDetailQuery
import com.example.DeleteActivityMutation
import com.example.DeleteActivityReplyMutation
import com.example.SaveActivityReplyMutation
import com.example.myani.data.network.failureMessage
import com.example.myani.data.user.datastore.User
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ActivityState(
    val activity: ActivityItem? = null,
    val replies: List<ActivityReply> = emptyList(),
    val loggedIn: Boolean = false,
    /** Null when logged out. */
    val viewerId: Int? = null,
    val error: String? = null,
    val isPosting: Boolean = false,
    val postError: String? = null,
    val isDeleting: Boolean = false,
    val deleteError: String? = null
) {
    val isOwn: Boolean get() = viewerId != null && activity?.user?.id == viewerId

    val canReply: Boolean get() = loggedIn && activity?.locked == false
}

/** One activity with its replies, which AniList sends together. */
@HiltViewModel
class ActivityViewModel @Inject constructor(
    private val apolloClient: ApolloClient,
    private val userFlow: Flow<User>,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    val activityId: Int = savedStateHandle["activityId"] ?: 0

    private val _state = MutableStateFlow(ActivityState())
    val state = _state.asStateFlow()

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages: Flow<String> = _messages.receiveAsFlow()

    init {
        load()
        viewModelScope.launch {
            ActivityUpdates.updates.collect { update ->
                if (update.id == activityId) _state.update { it.copy(activity = it.activity?.let(update.change)) }
            }
        }
    }

    fun load() {
        _state.update { it.copy(error = null) }
        viewModelScope.launch {
            try {
                val viewer = userFlow.first()
                val loggedIn = viewer.isLoggedIn == true
                val response = apolloClient.query(ActivityDetailQuery(Optional.present(activityId))).execute()
                val found = response.data?.Activity
                val activity = found?.toItem() ?: error(
                    if ((response.exception as? ApolloHttpException)?.statusCode == 404)
                        "This activity was deleted, or you can’t see it."
                    else response.failureMessage()
                )
                _state.update { 
                    it.copy(
                        activity = activity, replies = found.replies(), loggedIn = loggedIn,
                        viewerId = viewer.id?.toIntOrNull().takeIf { loggedIn }
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Couldn’t load this from AniList.") }
            }
        }
    }

    fun toggleLike() {
        viewModelScope.launch {
            if (!ActivityUpdates.toggleLike(apolloClient, activityId)) _messages.send(LIKE_FAILED)
        }
    }

    fun reply(text: String, onSent: () -> Unit) {
        val reply = text.trim()
        if (reply.isEmpty() || _state.value.isPosting || !_state.value.canReply) return
        _state.update { it.copy(isPosting = true, postError = null) }
        viewModelScope.launch {
            try {
                val response = apolloClient.mutation(
                    SaveActivityReplyMutation(Optional.present(activityId), Optional.present(reply))
                ).execute()
                val saved = response.data?.SaveActivityReply?.activityReplyFields?.toReply()
                    ?: error(response.failureMessage())
                _state.update { it.copy(replies = it.replies + saved) }
                ActivityUpdates.publish(activityId) { it.copy(replies = it.replies + 1) }
                onSent()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(postError = e.message ?: "Your reply could not be posted.") }
            } finally {
                _state.update { it.copy(isPosting = false) }
            }
        }
    }

    fun deleteActivity(onDeleted: () -> Unit) = delete(onDeleted) {
        val response = apolloClient.mutation(DeleteActivityMutation(Optional.present(activityId))).execute()
        if (response.data?.DeleteActivity?.deleted != true) error(response.failureMessage())
        ActivityUpdates.deleted(activityId)
    }

    fun deleteReply(id: Int, onDeleted: () -> Unit) = delete(onDeleted) {
        val response = apolloClient.mutation(DeleteActivityReplyMutation(Optional.present(id))).execute()
        if (response.data?.DeleteActivityReply?.deleted != true) error(response.failureMessage())
        _state.update { state -> state.copy(replies = state.replies.filter { it.id != id }) }
        ActivityUpdates.publish(activityId) { it.copy(replies = (it.replies - 1).coerceAtLeast(0)) }
    }

    private fun delete(onDeleted: () -> Unit, request: suspend () -> Unit) {
        if (_state.value.isDeleting) return
        _state.update { it.copy(isDeleting = true, deleteError = null) }
        viewModelScope.launch {
            try {
                request()
                onDeleted()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(deleteError = e.message ?: "It could not be deleted.") }
            } finally {
                _state.update { it.copy(isDeleting = false) }
            }
        }
    }

    fun clearDeleteError() = _state.update { it.copy(deleteError = null) }

    fun clearPostError() = _state.update { it.copy(postError = null) }
}
