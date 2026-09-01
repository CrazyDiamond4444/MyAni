package com.example.myani

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.myani.data.genrebanners.UpdateGenre
import com.example.myani.data.notification.AnilistNotificationWorker
import com.example.myani.data.notification.NotificationChannels
import dagger.hilt.android.HiltAndroidApp
import jakarta.inject.Inject
import java.util.concurrent.TimeUnit

@HiltAndroidApp
class MyApplication : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(
                workerFactory
            )
            .build()

    override fun onCreate() {
        super.onCreate()
        // Ensure the notification channel exists even when the process is started in the
        // background by WorkManager (no Activity involved). Without this the worker's
        // notifications are silently dropped on API 26+.
        NotificationChannels.ensureDefaultChannel(this)
        scheduleApiWorker()
    }



    private fun scheduleApiWorker() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

//        println("Scheduling notification worker")



        // Use PeriodicWorkRequest for recurring work
        val notificationWorkRequest = PeriodicWorkRequestBuilder<AnilistNotificationWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()




        val genreWorker = PeriodicWorkRequestBuilder<UpdateGenre>(1, TimeUnit.DAYS)
            .setConstraints(constraints)
            .build()



        // Enqueue both as unique periodic work.
        // UPDATE (not KEEP) so a previously enqueued request with stale constraints or a
        // broken spec is replaced on the next app start instead of sticking forever.
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "anilist_notification_worker",
            ExistingPeriodicWorkPolicy.UPDATE,
            notificationWorkRequest
        )



        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "genre_worker",
            ExistingPeriodicWorkPolicy.KEEP,
            genreWorker
        )

    }
}



