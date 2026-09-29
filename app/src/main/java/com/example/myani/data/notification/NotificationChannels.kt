package com.example.myani.data.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

object NotificationChannels {
    const val DEFAULT_CHANNEL_ID = "default_channel"

    /**
     * Creates the default channel if needed. Safe to call repeatedly and from any process
     * entry point (Application, Activity, Worker); without the channel, notifications are
     * silently dropped on API 26+.
     */
    fun ensureDefaultChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(DEFAULT_CHANNEL_ID) != null) return
        manager.createNotificationChannel(
            NotificationChannel(
                DEFAULT_CHANNEL_ID,
                "Anime notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "New episode and AniList activity alerts"
            }
        )
    }
}
