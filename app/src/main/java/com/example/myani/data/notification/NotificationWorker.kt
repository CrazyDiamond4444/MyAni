package com.example.myani.data.notification

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.apollographql.apollo.ApolloClient
import com.example.myani.R

/*
class NotificationWorker(
    private val context: Context,
    workerParams: WorkerParameters,
    private val apolloClient: ApolloClient

) : CoroutineWorker(context, workerParams) {
    override suspend fun doWork(): Result {

        sendNotification(context)

        return Result.success()
    }

    private fun sendNotification(context: Context) {
        val builder = NotificationCompat.Builder(context, "default_channel")
            .setSmallIcon(R.drawable.ic_notification) // Ensure this drawable exists
            .setContentTitle("Scheduled Notification")
            .setContentText("This notification was sent by WorkManager!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(context)) {
            // Permission check is crucial here since the worker runs in the background
            if (ActivityCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                // If permission is not granted, you can't send a notification.
                // The work can be considered 'failed' or you can just return.
                return
            }
            notify(4, builder.build()) // Use a unique ID for this notification
        }
    }
}
*/
