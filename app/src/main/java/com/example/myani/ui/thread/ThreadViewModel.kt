package com.example.myani.ui.thread

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.ThreadCommentsQuery
import com.example.ThreadQuery
import com.example.myani.data.converter.converter
import com.example.myani.data.response.ThreadComments
import com.example.myani.data.response.ThreadDetail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ThreadUIState(
    val thread: ThreadDetail? = null,
    val comments: ThreadComments? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class ThreadViewModel(private val apolloClient: ApolloClient) : ViewModel() {
    private val _uiState = MutableStateFlow(ThreadUIState())
    val uiState = _uiState.asStateFlow()

    fun fetchThread(threadId: Int) {
        if (threadId <= 0) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val threadResponse = apolloClient
                    .query(ThreadQuery(Optional.presentIfNotNull(threadId)))
                    .execute()
                val commentsResponse = apolloClient
                    .query(
                        ThreadCommentsQuery(
                            threadId = Optional.presentIfNotNull(threadId),
                            page = Optional.presentIfNotNull(1),
                            perPage = Optional.presentIfNotNull(50)
                        )
                    )
                    .execute()

                val thread = threadResponse.data?.converter()
                if (thread == null) {
                    error("Thread could not be loaded")
                }

                _uiState.update {
                    it.copy(
                        thread = thread,
                        comments = commentsResponse.data?.converter()
                    )
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(error = exception.localizedMessage ?: "Something went wrong")
                }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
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
