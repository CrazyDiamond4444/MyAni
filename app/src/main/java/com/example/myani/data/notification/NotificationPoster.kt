package com.example.myani.data.notification

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.os.SystemClock
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.example.myani.MainActivity
import com.example.myani.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

/** Posts [AppNotification]s as system notifications. Used by the worker and the debug test tool. */
object NotificationPoster {
    private const val TAG = "NotificationPoster"

    /** Intent extra carrying the navigation route to open when a notification is tapped. */
    const val EXTRA_ROUTE = "com.example.myani.NOTIFICATION_ROUTE"

    private const val IMAGE_TIMEOUT_MS = 5_000L
    private const val MAX_ORIGINAL_TIME_AGE_MS = 7L * 24 * 60 * 60 * 1000

    /**
     * Android drops an app's notifications beyond roughly 5 per second without telling it.
     * A check that finds several new notifications at once would lose some, so posts are spaced out.
     */
    private const val MIN_POST_INTERVAL_MS = 250L
    private val postLock = Mutex()
    private var lastPostAt = 0L

    /**
     * All AniList notifications share one group with a summary. Without it, some launchers
     * (e.g. Xiaomi HyperOS) dismiss part of a burst of loose notifications from the same app.
     */
    private const val GROUP_KEY = "com.example.myani.ANILIST_NOTIFICATIONS"
    private const val SUMMARY_ID = 1

    /**
     * Posts [notifications] in the given order (post oldest first so the newest ends up on top),
     * then updates the group summary. Returns how many were posted; 0 when notifications are off.
     */
    suspend fun postAll(context: Context, notifications: List<AppNotification>): Int = postLock.withLock {
        if (notifications.isEmpty() || !canPost(context)) return@withLock 0
        NotificationChannels.ensureDefaultChannel(context)

        var posted = 0
        notifications.forEach { if (notifyThrottled(context, it.id, build(context, it))) posted++ }

        val inGroup = activeGroupCount(context)
        if (inGroup >= 2) notifyThrottled(context, SUMMARY_ID, buildSummary(context, inGroup))
        posted
    }

    private suspend fun build(context: Context, notification: AppNotification): android.app.Notification {
        val content = notification.toContent()
        val builder = NotificationCompat.Builder(context, NotificationChannels.DEFAULT_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(content.title)
            .setContentText(content.text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content.text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setGroup(GROUP_KEY)
            .setContentIntent(tapIntent(context, notification.id, content.route))

        // Show when it happened on AniList. Android rejects notifications stamped more than ~2 weeks
        // in the past ("Ignored enqueue for old notification"), which hits unread backlog on the first
        // check, so older ones keep the default post time instead.
        val createdAtMs = notification.createdAt?.times(1000)
        if (createdAtMs != null && System.currentTimeMillis() - createdAtMs < MAX_ORIGINAL_TIME_AGE_MS) {
            builder.setWhen(createdAtMs).setShowWhen(true)
        }

        content.imageUrl?.takeIf { it.isNotBlank() }?.let { url ->
            loadBitmap(context, url)?.let(builder::setLargeIcon)
        }
        return builder.build()
    }

    private fun buildSummary(context: Context, count: Int): android.app.Notification =
        NotificationCompat.Builder(context, NotificationChannels.DEFAULT_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("AniList")
            .setContentText("$count notifications")
            .setStyle(NotificationCompat.InboxStyle().setSummaryText("$count notifications"))
            .setGroup(GROUP_KEY)
            .setGroupSummary(true)
            // The children already made a sound; don't alert again for the summary.
            .setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_CHILDREN)
            .setAutoCancel(true)
            .setContentIntent(tapIntent(context, SUMMARY_ID, NotificationRoutes.NOTIFICATIONS))
            .build()

    private fun activeGroupCount(context: Context): Int =
        context.getSystemService(NotificationManager::class.java).activeNotifications
            .count { it.notification.group == GROUP_KEY && it.id != SUMMARY_ID }

    private suspend fun notifyThrottled(context: Context, id: Int, notification: android.app.Notification): Boolean {
        val wait = MIN_POST_INTERVAL_MS - (SystemClock.elapsedRealtime() - lastPostAt)
        if (wait > 0) delay(wait)
        return try {
            // The AniList notification ID keeps each one distinct and stops repeats stacking up.
            NotificationManagerCompat.from(context).notify(id, notification)
            true
        } catch (e: SecurityException) {
            Log.e(TAG, "Notification permission revoked while posting", e)
            false
        } finally {
            lastPostAt = SystemClock.elapsedRealtime()
        }
    }

    fun canPost(context: Context): Boolean {
        // POST_NOTIFICATIONS is a runtime permission only from Android 13; before that it's implied.
        val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (!granted) Log.w(TAG, "Notification permission not granted")
        return granted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    private fun tapIntent(context: Context, requestCode: Int, route: String): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
            .putExtra(EXTRA_ROUTE, route)
            // Reuse the running activity (it's singleTop) instead of stacking a new one.
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        // Extras don't make PendingIntents distinct, so the request code must differ per notification.
        return PendingIntent.getActivity(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /** Blocking Glide load on an IO thread (Glide's `into()` would require the main thread). */
    private suspend fun loadBitmap(context: Context, url: String): Bitmap? =
        withContext(Dispatchers.IO) {
            try {
                Glide.with(context.applicationContext)
                    .asBitmap()
                    .load(url)
                    .centerCrop()
                    .submit(256, 256)
                    .get(IMAGE_TIMEOUT_MS, TimeUnit.MILLISECONDS)
            } catch (e: Exception) {
                Log.w(TAG, "Couldn't load notification image $url", e)
                null
            }
        }
}
