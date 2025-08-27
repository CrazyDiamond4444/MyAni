package com.example.myani.data.notification

import androidx.lifecycle.ViewModel
import com.apollographql.apollo.ApolloClient
import com.example.NotificationsQuery
import kotlinx.coroutines.flow.MutableStateFlow

data class NotificationsUIState(
    val notifications: List<NotificationsQuery.Notification> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class NotificationsViewModel(
    private val apolloClient: ApolloClient
): ViewModel()  {

    val _notifications = MutableStateFlow(NotificationsUIState())

    private fun getNotificationData() {

    }
}