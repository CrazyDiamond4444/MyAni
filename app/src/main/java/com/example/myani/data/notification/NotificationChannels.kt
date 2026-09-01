package com.example.myani.data.notification

import android.content.Context
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationManagerCompat

/**
 * Single source of truth for the app's notification channels.
 *
 * The channel has to exist *before* [NotificationManagerCompat.notify] is called, otherwise
 * Android (API 26+) silently drops the notification. Because [AnilistNotificationWorker] runs
 * in a background process that may be cold-started by WorkManager without any Activity ever
 * being created, the channel must be (re)created outside of the UI as well. Creating a channel
 * is idempotent, so it is safe to call this from every entry point.
 */
object NotificationChannels {

    const val DEFAULT_CHANNEL_ID = "default_channel"

    fun ensureDefaultChannel(context: Context) {
        val channel = NotificationChannelCompat.Builder(
            DEFAULT_CHANNEL_ID,
            NotificationManagerCompat.IMPORTANCE_DEFAULT
        )
            .setName("Default Channel")
            .setDescription("Channel for app notifications")
            .build()

        NotificationManagerCompat.from(context).createNotificationChannel(channel)
    }
}
