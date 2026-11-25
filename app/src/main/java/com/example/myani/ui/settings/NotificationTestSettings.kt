package com.example.myani.ui.settings

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import androidx.compose.foundation.layout.FlowRow
import androidx.core.app.NotificationManagerCompat
import androidx.compose.material3.AssistChip
import com.example.myani.data.notification.AnilistNotificationWorker
import com.example.myani.data.notification.AppNotificationKind
import com.example.myani.data.notification.NotificationPoster
import com.example.myani.data.notification.sampleNotifications
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Optional battery-optimization exemption. Not asked for automatically any more: background checks
 * work without it on most phones, but OEM battery savers (Xiaomi, Samsung, …) can delay or skip
 * them while the app is closed, and this is the standard way to opt out of that.
 */
@Composable
fun BatteryOptimizationSetting() {
    val context = LocalContext.current
    var exempt by remember { mutableStateOf(isIgnoringBatteryOptimizations(context)) }
    // Re-check when coming back from the system dialog / settings screen.
    LifecycleResumeEffect(Unit) {
        exempt = isIgnoringBatteryOptimizations(context)
        onPauseOrDispose { }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Unrestricted battery use",
                style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = if (exempt) "On. Notification checks can run while the app is closed."
                else "Optional. Turn on if notifications arrive late or only when the app is open.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (!exempt) {
            Spacer(modifier = Modifier.width(8.dp))
            TextButton(onClick = { requestBatteryOptimizationExemption(context) }) { Text("Allow") }
        }
    }
}

private fun isIgnoringBatteryOptimizations(context: Context): Boolean =
    (context.getSystemService(Context.POWER_SERVICE) as PowerManager)
        .isIgnoringBatteryOptimizations(context.packageName)

@SuppressLint("BatteryLife")
private fun requestBatteryOptimizationExemption(context: Context) {
    val request = Intent(
        Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
        "package:${context.packageName}".toUri()
    )
    try {
        context.startActivity(request)
    } catch (_: Exception) {
        try {
            context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        } catch (_: Exception) {
            Toast.makeText(context, "This phone has no battery optimization settings", Toast.LENGTH_SHORT).show()
        }
    }
}

/**
 * Debug-build-only tools for checking every notification type and where tapping it goes.
 * - Samples: one fake notification per type, pointing at real AniList pages. Works offline.
 * - Recent: runs the real background worker, which re-posts your newest real notification of each
 *   type (without marking anything as seen), so the real API data and code path are exercised.
 */
@Composable
fun NotificationTestTools(viewerId: Int?, viewerName: String?) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var replaying by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = "Notification testing (debug build)",
            style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Tap a posted notification to check where it opens. Media → anime/manga page, " +
                "thread → thread, follower → profile, activity → notifications list.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))

        // One button per type: tap one, then tap the notification it posts. Some phones cap how many
        // notifications one app keeps in the shade (Xiaomi HyperOS keeps about 8 and dismisses the
        // rest), so clear between rounds when testing many types.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Post a sample:",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            TextButton(onClick = { NotificationManagerCompat.from(context).cancelAll() }) {
                Text("Clear MyAni notifications")
            }
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            sampleNotifications(viewerId, viewerName).forEach { sample ->
                AssistChip(
                    onClick = {
                        if (!NotificationPoster.canPost(context)) {
                            Toast.makeText(context, "Notifications are off for this app", Toast.LENGTH_SHORT).show()
                            return@AssistChip
                        }
                        scope.launch { NotificationPoster.postAll(context, listOf(sample)) }
                    },
                    label = { Text(sample.kind.label()) }
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            enabled = !replaying,
            onClick = {
                replaying = true
                val request = OneTimeWorkRequestBuilder<AnilistNotificationWorker>()
                    .setInputData(workDataOf(AnilistNotificationWorker.KEY_REPLAY_RECENT to true))
                    .build()
                val workManager = WorkManager.getInstance(context)
                workManager.enqueue(request)
                scope.launch {
                    val info = workManager.getWorkInfoByIdFlow(request.id).first { it?.state?.isFinished == true }
                    val posted = info?.outputData?.getInt(AnilistNotificationWorker.KEY_POSTED_COUNT, 0) ?: 0
                    val message = if (info?.state == WorkInfo.State.SUCCEEDED)
                        "Re-posted $posted of your recent notification type(s)"
                    else "Couldn't fetch notifications"
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    replaying = false
                }
            }
        ) { Text(if (replaying) "Fetching…" else "Re-post my latest real notifications") }
    }
}

/** "THREAD_COMMENT_REPLY" -> "Thread comment reply" */
private fun AppNotificationKind.label(): String =
    name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() }
