package com.example.myani.data.notification

import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.apollographql.apollo.ApolloClient
import com.example.NotificationsQuery
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import androidx.core.content.edit
import com.apollographql.apollo.api.Optional
import com.example.myani.R

const val KEY_LAST_NOTIFICATION_COUNT = "last_notification_count"

@HiltWorker
class AnilistNotificationWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val apolloClient: ApolloClient,
    private val sharedPreferences: SharedPreferences
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        try {
            // 1. Build the GraphQL query
            val query = NotificationsQuery(
                page = Optional.presentIfNotNull(1),
                perPage = Optional.presentIfNotNull(50),
                resetCount = Optional.presentIfNotNull(false)
            )
            val response = apolloClient.query(query).execute()

            println("did a work")

            // 2. Check for successful response and data
            val viewer = response.data?.Viewer
            val notifications = response.data?.Page?.notifications
            if (response.hasErrors() || viewer == null || notifications == null) {
                // API error or no data, retry later
                return Result.retry()
            }

            // 3. Compare notification counts
            val remoteCount = viewer.unreadNotificationCount ?: 0
            val storedCount = sharedPreferences.getInt(KEY_LAST_NOTIFICATION_COUNT, 0)

            if (remoteCount > storedCount) {
                // We have new notifications!
                val latestNotification = notifications.firstOrNull()
                latestNotification?.let {
                    // 4. Create and show a notification for the newest item
                    createNotificationFromApi(it)
                }
            }

            // 5. Update the stored count
            sharedPreferences.edit { putInt(KEY_LAST_NOTIFICATION_COUNT, remoteCount) }

            return Result.success()

        } catch (e: Exception) {
            // Network error or other exception, retry later
            return Result.retry()
        }
    }

    private fun createNotificationFromApi(notification: NotificationsQuery.Notification) {
        val title: String
        val content: String

        // Create user-friendly text based on notification type
        when  {
            notification.onAiringNotification != null -> {
                title = "New Episode Alert"
                content = "${notification.onAiringNotification.media?.title?.userPreferred} episode ${notification.onAiringNotification.episode} just aired!"
            }
            notification.onFollowingNotification != null -> {
                title = "New Follower"
                content = "${notification.onFollowingNotification.user?.name} started following you."
            }
            notification.onActivityReplyNotification != null -> {
                title = "New Reply"
                content = "${notification.onActivityReplyNotification.user?.name} replied to your activity."
            }
            // Add more cases here for other notification types you want to handle
            else -> {
                title = "New Notification"
                content = "You have new activity on Anilist."
            }
        }

        // Build and display the notification
        val builder = NotificationCompat.Builder(context, "default_channel")
            .setSmallIcon(R.drawable.ic_notification) // Your icon
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(context)) {
            if (ActivityCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
            // Use a consistent ID or a dynamic one
            notify(5, builder.build())
        }
    }
}