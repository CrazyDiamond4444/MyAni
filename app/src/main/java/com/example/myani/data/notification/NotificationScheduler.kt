package com.example.myani.data.notification

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/**
 * Single source of truth for scheduling the background workers.
 *
 * WorkManager persists periodic work across process death and device reboots, but only while the
 * app has not been *force-stopped* (swiping the app off recents counts as a force-stop on many
 * OEM builds). Calling [schedule] from every entry point — [com.example.myani.MyApplication],
 * [BootReceiver] and the first Activity launch — re-arms the work as soon as the user interacts
 * with the app again, which is the best we can do without a push server.
 */
object NotificationScheduler {

    const val NOTIFICATION_WORK_NAME = "anilist_notification_worker"
    /** Removed daily genre-banner job; still cancelled so installs that scheduled it drop it. */
    private const val LEGACY_GENRE_WORK_NAME = "genre_worker"

    /** WorkManager's hard floor for periodic work is 15 minutes. */
    private const val NOTIFICATION_INTERVAL_MINUTES = 15L

    /**
     * Normal starts keep the existing work: replacing it while WorkManager is starting the app to
     * run it would cancel that run. [replace] is for app updates, the only time the spec changes.
     */
    fun schedule(context: Context, replace: Boolean = false) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val notificationWork = PeriodicWorkRequestBuilder<AnilistNotificationWorker>(
            NOTIFICATION_INTERVAL_MINUTES, TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .build()

        val workManager = WorkManager.getInstance(context)

        workManager.enqueueUniquePeriodicWork(
            NOTIFICATION_WORK_NAME,
            if (replace) ExistingPeriodicWorkPolicy.UPDATE else ExistingPeriodicWorkPolicy.KEEP,
            notificationWork
        )

        workManager.cancelUniqueWork(LEGACY_GENRE_WORK_NAME)
    }
}
