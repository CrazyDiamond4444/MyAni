package com.example.myani

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.example.myani.data.notification.NotificationChannels
import com.example.myani.data.notification.NotificationScheduler
import dagger.hilt.android.HiltAndroidApp
import jakarta.inject.Inject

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
        NotificationScheduler.schedule(this)
    }
}
