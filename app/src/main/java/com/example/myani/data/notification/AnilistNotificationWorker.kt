package com.example.myani.data.notification

import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.util.Log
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
import jakarta.inject.Named

const val KEY_LAST_NOTIFICATION_COUNT = "last_notification_count"
private const val TAG = "AnilistNotificationWorker"

@HiltWorker
class AnilistNotificationWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val apolloClient: ApolloClient,
    @Named("notification_prefs") private val sharedPreferences: SharedPreferences
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        Log.d(TAG, "Starting notification worker...")

        return try {
            // Check if user is authenticated first
            val hasAuthToken = checkAuthToken()
            if (!hasAuthToken) {
                Log.w(TAG, "No auth token found, skipping notification check")
                return Result.success() // Don't retry if not authenticated
            }

            // 1. Build the GraphQL query
            val query = NotificationsQuery(
                page = Optional.presentIfNotNull(1),
                perPage = Optional.presentIfNotNull(50),
                resetCount = Optional.presentIfNotNull(false)
            )

            Log.d(TAG, "Executing GraphQL query...")
            val response = apolloClient.query(query).execute()

            Log.d(TAG, "Query executed, checking response...")

            // 2. Check for successful response and data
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

            // 3. Compare notification counts
            val remoteCount = viewer.unreadNotificationCount ?: 0
            val storedCount = sharedPreferences.getInt(KEY_LAST_NOTIFICATION_COUNT, 0)

            Log.d(TAG, "Remote count: $remoteCount, Stored count: $storedCount")

            if (remoteCount > storedCount) {
                Log.d(TAG, "New notifications found!")
                // We have new notifications!
                val latestNotification = notifications.firstOrNull()
                latestNotification?.let {
                    // 4. Create and show a notification for the newest item
                    createNotificationFromApi(it)
                }
            } else {
                Log.d(TAG, "No new notifications")
            }

            // 5. Update the stored count
            sharedPreferences.edit { putInt(KEY_LAST_NOTIFICATION_COUNT, remoteCount) }

            Log.d(TAG, "Notification worker completed successfully")
            Result.success()

        } catch (e: Exception) {
            Log.e(TAG, "Error in notification worker", e)
            // Network error or other exception, retry later
            Result.retry()
        }
    }

    private fun checkAuthToken(): Boolean {
        // Check if there's an auth token available
        // You might need to adjust this based on how you store your auth token
        val userPrefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        val token = userPrefs.getString("auth_token", null)
        return !token.isNullOrBlank()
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