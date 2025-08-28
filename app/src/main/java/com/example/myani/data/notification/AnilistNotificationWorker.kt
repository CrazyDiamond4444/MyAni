package com.example.myani.data.notification

import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.NotificationsQuery
import com.example.myani.R
import com.example.myani.data.user.datastore.UserPreferencesRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

private const val TAG = "AnilistNotificationWorker"

@HiltWorker
class AnilistNotificationWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val sharedPreferences: UserPreferencesRepository
) : CoroutineWorker(appContext = context, params = workerParams) {

    override suspend fun doWork(): Result {
        Log.d(TAG, "Starting notification worker...")

        return try {
            val accessToken = sharedPreferences.accessToken.first()

            if (accessToken?.isEmpty() == true)
                return Result.success()

            val apolloClient: ApolloClient = ApolloClient.Builder()
                .serverUrl("https://graphql.anilist.co")
                .addHttpHeader("Authorization", "Bearer $accessToken")
                .build()


            // 1. Build the GraphQL query
            val query = NotificationsQuery(
                page = Optional.presentIfNotNull(1),
                perPage = Optional.presentIfNotNull(50),
                resetCount = Optional.presentIfNotNull(false)
            )

            val response = apolloClient.query(query).execute()


            if (response.hasErrors()) {
                Log.e(TAG, "GraphQL errors: ${response.errors}")
                return Result.retry()
            }

            val viewer = response.data?.Viewer
            val notifications = response.data?.Page?.notifications

            if (viewer == null) {
                Log.w(TAG, "No viewer data - user might not be authenticated")
                return Result.success()
            }

            if (notifications == null) {
                Log.w(TAG, "No notifications data")
                return Result.success()
            }

            val storedCount = sharedPreferences.lastTimeNotificationCheck.first()

            var unreadNotificationCount = viewer.unreadNotificationCount ?: 0

            val currentTimeMillis = System.currentTimeMillis()
            println("Current time in milliseconds: $currentTimeMillis")

            notifications.forEach { it->
                it?.onAiringNotification?.createdAt?.let { it1 ->

                    if (unreadNotificationCount != 0) {
                        if (storedCount?.toInt() == null) {
                            while (unreadNotificationCount > 0) {
                                createNotificationFromApi(it)
                                unreadNotificationCount--
                            }
                        } else if (it1 > storedCount.toInt()) {
                            createNotificationFromApi(it)
                            sharedPreferences.updateNotificationCheckTime(currentTimeMillis)
                        }
                    }
                }
            }

            Result.success()

        } catch (e: Exception) {
            Log.e(TAG, "Error in notification worker", e)
            // Network error or other exception, retry later
            Result.retry()
        }
    }


    private fun createNotificationFromApi(notification: NotificationsQuery.Notification) {
        Log.d(TAG, "Creating notification from API data")

        val title: String
        val content: String

        // Create user-friendly text based on notification type
        when {
            notification.onAiringNotification != null -> {
                title = "New Episode Alert"
                val animeName = notification.onAiringNotification.media?.title?.userPreferred ?: "Unknown Anime"
                val episode = notification.onAiringNotification.episode
                content = "$animeName episode $episode just aired!"
            }
            notification.onFollowingNotification != null -> {
                title = "New Follower"
                val userName = notification.onFollowingNotification.user?.name ?: "Someone"
                content = "$userName started following you."
            }
            notification.onActivityReplyNotification != null -> {
                title = "New Reply"
                val userName = notification.onActivityReplyNotification.user?.name ?: "Someone"
                content = "$userName replied to your activity."
            }
            notification.onActivityLikeNotification != null -> {
                title = "Activity Liked"
                val userName = notification.onActivityLikeNotification.user?.name ?: "Someone"
                content = "$userName liked your activity."
            }
            notification.onActivityReplyLikeNotification != null -> {
                title = "Reply Liked"
                val userName = notification.onActivityReplyLikeNotification.user?.name ?: "Someone"
                content = "$userName liked your reply."
            }
            else -> {
                title = "New Notification"
                content = "You have new activity on Anilist."
            }
        }

        // Check for notification permission before showing notification
        if (ActivityCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.w(TAG, "Notification permission not granted")
            return
        }

        // Build and display the notification
        val builder = NotificationCompat.Builder(context, "default_channel")
            .setSmallIcon(R.drawable.ic_notification) // Make sure this icon exists
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        try {
            with(NotificationManagerCompat.from(context)) {
                // Use a unique ID for each notification
                val notificationId = System.currentTimeMillis().toInt()
                notify(notificationId, builder.build())
                Log.d(TAG, "Notification shown successfully with ID: $notificationId")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to show notification", e)
        }
    }
}