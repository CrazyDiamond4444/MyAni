package com.example.myani.data.notification

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings.Global.getString
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.myani.R

@Composable
fun NotificationPermissionScreen() {
    val context = LocalContext.current
    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true // Pre Android 13 doesn't need runtime permission
            }
        )
    }

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasNotificationPermission = isGranted
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Notification Permission Demo",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Permission status
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (hasNotificationPermission) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.errorContainer
                }
            )
        ) {
            Text(
                text = if (hasNotificationPermission) {
                    "✓ Notification permission granted"
                } else {
                    "⚠ Notification permission required"
                },
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Request permission button
        if (!hasNotificationPermission) {
            Button(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Request Notification Permission")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Send notification button
        Button(
            onClick = {
                sendNotification(context)
            },
            enabled = hasNotificationPermission,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Send Test Notification")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Send notification with action
        Button(
            onClick = {
                sendNotificationWithAction(context)
            },
            enabled = hasNotificationPermission,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Send Notification with Action")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Send big text notification
        Button(
            onClick = {
                sendBigTextNotification(context)
            },
            enabled = hasNotificationPermission,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Send Big Text Notification")
        }
    }
}

// Import your R file at the top of MainActivity.kt
// import com.your.package.name.R
fun sendNotification(context: Context) {
    try {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            println("Notifications are disabled by user")
            return
        }

        val builder = NotificationCompat.Builder(context, "default_channel")
            // Use your new drawable resource here
            .setSmallIcon(R.drawable.ic_notifications_2)
            .setContentTitle("Test Notification")
            .setContentText("This is a test notification from Jetpack Compose!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(context)) {
            // Permission check is good for safety, but the button is already disabled
            // if permission is not granted.
            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                // This check is mainly for Android 13 and higher
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    println("POST_NOTIFICATIONS permission not granted")
                    return
                }
            }
            notify(1, builder.build())
            println("Notification sent with ID: 1")
        }
    } catch (e: Exception) {
        println("Error sending notification: ${e.message}")
        e.printStackTrace()
    }
}

// Function to send notification with action
fun sendNotificationWithAction(context: Context) {
    try {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            println("Notifications are disabled by user")
            return
        }

        val builder = NotificationCompat.Builder(context, "default_channel")
            .setSmallIcon(android.R.drawable.ic_dialog_email)
            .setContentTitle("Message Received")
            .setContentText("You have a new message!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            // Add action (Note: In real app, you'd create PendingIntents)
            .addAction(
                android.R.drawable.ic_menu_send,
                "Reply",
                null // PendingIntent would go here
            )
            .addAction(
                android.R.drawable.ic_menu_view,
                "View",
                null // PendingIntent would go here
            )

        with(NotificationManagerCompat.from(context)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ActivityCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    println("POST_NOTIFICATIONS permission not granted")
                    return
                }
            }
            notify(2, builder.build())
            println("Action notification sent with ID: 2")
        }
    } catch (e: Exception) {
        println("Error sending action notification: ${e.message}")
        e.printStackTrace()
    }
}

// Function to send big text notification
fun sendBigTextNotification(context: Context) {
    try {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            println("Notifications are disabled by user")
            return
        }

        val bigText = """
            This is a big text notification that can contain much more content than a regular notification.
            
            It can span multiple lines and provide detailed information to the user. This is useful for 
            showing email content, message previews, or any other lengthy text that needs to be displayed 
            in the notification.
            
            The user can expand and collapse this content as needed.
        """.trimIndent()

        val builder = NotificationCompat.Builder(context, "default_channel")
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Big Text Notification")
            .setContentText("Tap to see full content...")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(bigText)
                    .setBigContentTitle("Detailed Information")
                    .setSummaryText("Expandable notification")
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(context)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ActivityCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    println("POST_NOTIFICATIONS permission not granted")
                    return
                }
            }
            notify(3, builder.build())
            println("Big text notification sent with ID: 3")
        }
    } catch (e: Exception) {
        println("Error sending big text notification: ${e.message}")
        e.printStackTrace()
    }
}