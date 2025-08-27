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
import dagger.hilt.android.HiltAndroidApp
import jakarta.inject.Inject
import java.util.concurrent.TimeUnit

@HiltAndroidApp
class MyApplication : Application(), Configuration.Provider {

    @Inject // Hilt will provide this factory
    lateinit var workerFactory: HiltWorkerFactory

    // This is the correct way to delay initialization
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        scheduleApiWorker()
    }

    private fun scheduleApiWorker() {
        // Define constraints, e.g., only run when network is available
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        // Use PeriodicWorkRequest to run the task periodically.
        // The minimum interval is 15 minutes.
        val workRequest =
            PeriodicWorkRequestBuilder<AnilistNotificationWorker>(15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()

        val genreWorker = PeriodicWorkRequestBuilder<UpdateGenre>(1, TimeUnit.DAYS)
            .setConstraints(constraints)
            .build()

        // Enqueue the work as unique to prevent duplicates
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "anilist_notification_worker",
            ExistingPeriodicWorkPolicy.KEEP, // Keep the existing worker if one is already scheduled
            workRequest
        )

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "genre_worker",
            ExistingPeriodicWorkPolicy.KEEP, // Keep the existing worker if one is already scheduled
            genreWorker
        )
    }


}



