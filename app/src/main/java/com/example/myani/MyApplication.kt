package com.example.myani

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.myani.data.genrebanners.UpdateGenre
import com.example.myani.data.notification.AnilistNotificationWorker
import dagger.hilt.android.HiltAndroidApp
import jakarta.inject.Inject
import java.util.concurrent.TimeUnit

@HiltAndroidApp
class MyApplication : Application(), Configuration.Provider {

//    @EntryPoint
//    @InstallIn(SingletonComponent::class)
//    interface HiltWorkerFactoryEntryPoint {
//        fun hiltWorkerFactory(): HiltWorkerFactory
//    }
//
//    override val workManagerConfiguration: Configuration
//        get() = Configuration.Builder()
//            .setWorkerFactory(
//                EntryPointAccessors.fromApplication(this, HiltWorkerFactoryEntryPoint::class.java).hiltWorkerFactory()
//            )
//            .build()

    @Inject lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(
                workerFactory
            )
            .build()

    override fun onCreate() {
        super.onCreate()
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



        // Enqueue both as unique periodic work
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "anilist_notification_worker",
            ExistingPeriodicWorkPolicy.KEEP,
            notificationWorkRequest
        )



        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "genre_worker",
            ExistingPeriodicWorkPolicy.KEEP,
            genreWorker
        )

    }


}



