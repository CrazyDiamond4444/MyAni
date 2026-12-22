package com.example.myani.ui.thread

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.ThreadCommentsQuery
import com.example.ThreadLeaveCommentMutation
import com.example.ThreadQuery
import com.example.myani.data.converter.converter
import com.example.myani.data.network.failureMessage
import com.example.myani.data.response.ThreadComments
import com.example.myani.data.response.ThreadDetail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val COMMENTS_PER_PAGE = 50

data class ThreadUIState(
    val thread: ThreadDetail? = null,
    val comments: ThreadComments? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isLoadingMoreComments: Boolean = false,
    val loadMoreCommentsError: String? = null,
    val isPostingComment: Boolean = false,
    val postCommentError: String? = null
) {
    val hasMoreComments: Boolean
        get() = comments?.pageInfo?.hasNextPage == true
}

class ThreadViewModel(private val apolloClient: ApolloClient) : ViewModel() {
    private val _uiState = MutableStateFlow(ThreadUIState())
    val uiState = _uiState.asStateFlow()

    fun fetchThread(threadId: Int) {
        // Called from a LaunchedEffect, which runs again when coming back to this screen.
        if (threadId <= 0 || _uiState.value.thread != null || _uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, loadMoreCommentsError = null) }
            try {
                val threadResponse = apolloClient
                    .query(ThreadQuery(Optional.presentIfNotNull(threadId)))
                    .execute()
                // Checked first so a failed thread doesn't cost a second request.
                val thread = threadResponse.data?.converter() ?: error(threadResponse.failureMessage())
                val comments = fetchComments(threadId, page = 1) ?: error("Comments could not be loaded")

                _uiState.update { it.copy(thread = thread, comments = comments) }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(error = exception.localizedMessage ?: "Something went wrong")
                }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    /** Appends the next page of comments, if there is one. */
    fun loadMoreComments(threadId: Int) {
        val state = _uiState.value
        val current = state.comments ?: return
        if (threadId <= 0 || state.isLoading || state.isLoadingMoreComments || !state.hasMoreComments) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMoreComments = true, loadMoreCommentsError = null) }
            try {
                val nextPage = (current.pageInfo.currentPage ?: 1) + 1
                val next = fetchComments(threadId, nextPage)
                    ?: error("More comments could not be loaded")

                _uiState.update {
                    val loaded = it.comments ?: current
                    it.copy(comments = next.copy(comments = (loaded.comments + next.comments).distinctBy { c -> c.id }))
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(loadMoreCommentsError = exception.localizedMessage ?: "More comments could not be loaded")
                }
            } finally {
                _uiState.update { it.copy(isLoadingMoreComments = false) }
            }
        }
    }

    /**
     * Posts a new comment to the thread, or a reply when [parentCommentId] is set.
     * Every page loaded so far is reloaded on success so the new comment shows up
     * in the tree wherever it landed.
     */
    fun postComment(
        threadId: Int,
        comment: String,
        parentCommentId: Int? = null,
        onSuccess: () -> Unit = {}
    ) {
        val text = comment.trim()
        val state = _uiState.value
        if (threadId <= 0 || text.isEmpty() || state.isPostingComment || state.thread?.isLocked == true) return

        viewModelScope.launch {
            _uiState.update { it.copy(isPostingComment = true, postCommentError = null) }
            try {
                val response = apolloClient
                    .mutation(
                        ThreadLeaveCommentMutation(
                            threadId = Optional.present(threadId),
                            comment = Optional.present(text),
                            parentCommentId = Optional.presentIfNotNull(parentCommentId)
                        )
                    )
                    .execute()

                if (response.hasErrors() || response.data?.SaveThreadComment == null) {
                    error(
                        response.errors?.firstOrNull()?.message
                            ?: response.exception?.localizedMessage
                            ?: "Comment could not be posted"
                    )
                }

                onSuccess()
                reloadLoadedComments(threadId)
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(postCommentError = exception.localizedMessage ?: "Comment could not be posted")
                }
            } finally {
                _uiState.update { it.copy(isPostingComment = false) }
            }
        }
    }

    fun clearPostCommentError() {
        _uiState.update { it.copy(postCommentError = null) }
    }

    private suspend fun reloadLoadedComments(threadId: Int) {
        val loadedPages = (_uiState.value.comments?.pageInfo?.currentPage ?: 1).coerceAtLeast(1)
        var latest: ThreadComments? = null
        val comments = buildList {
            for (page in 1..loadedPages) {
                val result = fetchComments(threadId, page) ?: return
                addAll(result.comments)
                latest = result
                if (result.pageInfo.hasNextPage != true) break
            }
        }
        latest?.let { result ->
            _uiState.update { it.copy(comments = result.copy(comments = comments.distinctBy { c -> c.id })) }
        }
    }

    private suspend fun fetchComments(threadId: Int, page: Int): ThreadComments? = apolloClient
        .query(
            ThreadCommentsQuery(
                threadId = Optional.presentIfNotNull(threadId),
                page = Optional.presentIfNotNull(page),
                perPage = Optional.presentIfNotNull(COMMENTS_PER_PAGE)
            )
        )
        .execute()
        .data
        ?.converter()
}

class ThreadViewModelFactory(
    private val apolloClient: ApolloClient
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ThreadViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ThreadViewModel(apolloClient) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
