package com.example.myani.ui.notification

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.NotificationsQuery
import com.example.myani.data.network.failureMessage
import com.example.myani.data.response.Notification
import com.example.myani.helper.copyToClipboard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.jvm.java
import kotlin.let


data class NotificationUIState(
    val notification: NotificationsQuery.Data? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)


class NotificationScreenViewModel(private val apolloClient: ApolloClient): ViewModel() {
    private val _uiState = MutableStateFlow(NotificationUIState())
    val uiState: StateFlow<NotificationUIState> = _uiState.asStateFlow()

    fun fetchNotifications() {
        if (_uiState.value.notification == null && !_uiState.value.isLoading) {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                viewModelScope.launch {
                    apolloClient.query(
                        NotificationsQuery(
                            page = Optional.presentIfNotNull(1),
                            perPage = Optional.presentIfNotNull(25),
                            resetCount = Optional.presentIfNotNull(true)
                        )
                    ).execute().let { response ->
                        _uiState.update { it->
                            it.copy(
                                notification = response.data,
                                error = if (response.data == null) response.failureMessage() else null,
                                isLoading = false
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }
}

class NotificationScreenViewModelFactory(private val apolloClient: ApolloClient): ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NotificationScreenViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NotificationScreenViewModel(apolloClient) as T
        }
        throw kotlin.IllegalArgumentException("Unknown ViewModel class")
    }
}