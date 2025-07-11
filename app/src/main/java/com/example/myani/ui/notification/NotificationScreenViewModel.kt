package com.example.myani.ui.notification

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.api.toJson
import com.example.NotificationsQuery
import com.example.ViewerNotificationQuery
import com.example.myani.data.response.Notification
import com.example.myani.data.response.NotificationConverter
import com.example.myani.helper.copyToClipboard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NotificationUIState(
    val notification: Notification? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)


class NotificationScreenViewModel(private val apolloClient: ApolloClient, private val context: Context): ViewModel() {
    private val _uiState = MutableStateFlow(NotificationUIState())
    val uiState: StateFlow<NotificationUIState> = _uiState.asStateFlow()

    fun fetchNotifications() {
        if (_uiState.value.notification == null) {
            _uiState.update { it.copy(isLoading = true) }
            try {
                viewModelScope.launch {
                    apolloClient.query(NotificationsQuery(page = Optional.presentIfNotNull(1), perPage = Optional.presentIfNotNull(25))).execute().let { response ->
                        _uiState.update { it->
                            it.copy(
                                notification = null,
                                isLoading = false
                            )
                        }

                        copyToClipboard(context, response.data.toString())
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }
}

class NotificationScreenViewModelFactory(private val apolloClient: ApolloClient, private val context: Context): ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NotificationScreenViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NotificationScreenViewModel(apolloClient, context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}