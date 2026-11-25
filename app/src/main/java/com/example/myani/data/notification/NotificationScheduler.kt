package com.example.myani.data.notification

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.myani.data.genrebanners.UpdateGenre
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
    private const val GENRE_WORK_NAME = "genre_worker"

    /** WorkManager's hard floor for periodic work is 15 minutes. */
    private const val NOTIFICATION_INTERVAL_MINUTES = 15L

    fun schedule(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val notificationWork = PeriodicWorkRequestBuilder<AnilistNotificationWorker>(
            NOTIFICATION_INTERVAL_MINUTES, TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .build()

        val genreWork = PeriodicWorkRequestBuilder<UpdateGenre>(1, TimeUnit.DAYS)
            .setConstraints(constraints)
            .build()

        val workManager = WorkManager.getInstance(context)

        // UPDATE (not KEEP) so a previously enqueued request with stale constraints or a broken
        // spec is replaced on the next app start instead of sticking forever.
        workManager.enqueueUniquePeriodicWork(
            NOTIFICATION_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            notificationWork
        )

        workManager.enqueueUniquePeriodicWork(
            GENRE_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            genreWork
        )
    }
}
