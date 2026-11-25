package com.example.myani.data.notification

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.example.NotificationsQuery
import com.example.myani.R
import com.example.myani.data.user.datastore.UserPreferencesRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

private const val TAG = "AnilistNotificationWorker"

@HiltWorker
class AnilistNotificationWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val apolloClient: ApolloClient,
    private val sharedPreferences: UserPreferencesRepository
) : CoroutineWorker(appContext = context, params = workerParams) {

    override suspend fun doWork(): Result {
        return try {
            // Periodic work retries with backoff until the next period. Cap it so a persistent
            // failure (e.g. API outage) doesn't keep waking the device every few minutes.
            val giveUp = runAttemptCount >= MAX_RETRY_ATTEMPTS

            // The process may have been cold-started by WorkManager with no Activity ever
            // created, so make sure the channel exists before we try to post anything.
            NotificationChannels.ensureDefaultChannel(context)

            // 1. Build the GraphQL query
            val query = NotificationsQuery(
                page = Optional.presentIfNotNull(1),
                perPage = Optional.presentIfNotNull(50),
                resetCount = Optional.presentIfNotNull(false)
            )

            val response = apolloClient.query(query).execute()

//            println(response.data)


            if (response.hasErrors()) {
                println("GraphQL errors: ${response.errors}")
                return if (giveUp) Result.success() else Result.retry()
            }

            val viewer = response.data?.Viewer
            val notifications = response.data?.Page?.notifications

            if (viewer == null) {
                println("No viewer data - user might not be authenticated")
                return Result.success()
            }

            if (notifications == null) {
                println("No notifications data")
                return Result.success()
            }

//            println("Notifications: $notifications")

            // AniList's notification `createdAt` is a Unix timestamp in SECONDS,
            // so the stored watermark must also be in seconds to compare correctly.
            val storedSeconds = sharedPreferences.getLatestNotificationCheckTime()?.toLongOrNull()

            val unreadNotificationCount = viewer.unreadNotificationCount ?: 0

            val currentTimeSeconds = System.currentTimeMillis() / 1000

            if (unreadNotificationCount != 0) {
                if (storedSeconds == null) {
                    // First time: show the most recent unread notifications only.
                    // `notifications` is newest-first, so take just the unread ones off the top.
                    notifications
                        .take(unreadNotificationCount)
                        .forEach { it ->
                            it?.onAiringNotification?.let { airing -> onAiringNotification(airing) }
                        }
                } else {
                    // Subsequent runs: only show notifications newer than the watermark.
                    notifications.forEach { notification ->
                        val createdAt = notification?.onAiringNotification?.createdAt?.toLong() ?: return@forEach

                        // Skip if already seen
                        if (createdAt <= storedSeconds) return@forEach

                        notification.onAiringNotification.let { onAiringNotification(it) }
                    }
                }
            }

            sharedPreferences.updateNotificationCheckTime(currentTimeSeconds)

            Result.success()

        } catch (e: Exception) {
            Log.e(TAG, "Error in notification worker", e)
            if (runAttemptCount >= MAX_RETRY_ATTEMPTS) Result.success() else Result.retry()
        }
    }

    private companion object {
        const val MAX_RETRY_ATTEMPTS = 3
    }


    private suspend fun onAiringNotification(notification: NotificationsQuery.OnAiringNotification?) {

        //println("notification: ${notification.onAiringNotification}")
        val title: String = "New Episode Alert"
        val animeName = notification?.media?.title?.userPreferred ?: "Unknown Anime"
        val episode = notification?.episode
        val content = "$animeName episode $episode just aired!"
        val imageUrl = notification?.media?.coverImage?.medium ?: ""


        if (ActivityCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.w(TAG, "Notification permission not granted")
            return
        }


        // Build and display the notification
        val builder = NotificationCompat.Builder(context, NotificationChannels.DEFAULT_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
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


//        showNotificationWithImage(context, title, content, imageUrl)
    }

    /**
     * Shows a notification with an image.
     *
     * This function constructs and displays a notification. If an `imageUrl` is provided and valid,
     * it attempts to load the image and display it as a large icon and in a BigPictureStyle.
     * If image loading fails or no `imageUrl` is provided, a default small icon is used.
     */
    private suspend fun showNotificationWithImage(context: Context, title: String, content: String, imageUrl: String) {
        val builder = NotificationCompat.Builder(context, "default_channel")
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        if (imageUrl.isNotEmpty()) {
            try {
                val bitmap = loadImageAsBitmap(imageUrl)
                if (bitmap != null) {
                    builder.setLargeIcon(bitmap)
                    builder.setStyle(
                        NotificationCompat.BigPictureStyle()
                            .bigPicture(bitmap)
                            .bigLargeIcon(null as Bitmap?)
                    )
                } else {
                    builder.setSmallIcon(R.drawable.ic_notification)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load image: $imageUrl", e)
                builder.setSmallIcon(R.drawable.ic_notification)
            }
        } else {
            builder.setSmallIcon(R.drawable.ic_notification)
        }

    }
    private suspend fun loadImageAsBitmap(imageUrl: String): Bitmap? {
        return suspendCancellableCoroutine { continuation ->
            try {
                Glide.with(context)
                    .asBitmap()
                    .load(imageUrl)
                    .override(256, 256)
                    .centerCrop()
                    .into(object : CustomTarget<Bitmap>() {
                        override fun onLoadCleared(placeholder: Drawable?) {
                            if (continuation.isActive) {
                                continuation.resume(null)
                            }
                        }

                        override fun onLoadFailed(errorDrawable: Drawable?) {
                            if (continuation.isActive) {
                                continuation.resume(null)
                            }
                        }

                        override fun onResourceReady(
                            resource: Bitmap,
                            transition: com.bumptech.glide.request.transition.Transition<in Bitmap>?
                        ) {
                            continuation.resume(resource)
                        }
                    })
            } catch (e: Exception) {
                Log.e(TAG, "Error loading image with Glide", e)
                if (continuation.isActive) {
                    continuation.resume(null)
                }
            }

            continuation.invokeOnCancellation {
                Glide.with(context).clear(object : CustomTarget<Bitmap>() {
                    override fun onResourceReady(
                        resource: Bitmap,
                        transition: com.bumptech.glide.request.transition.Transition<in Bitmap>?
                    ) {}

                    override fun onLoadCleared(placeholder: Drawable?) {}
                })
            }
        }
    }
}