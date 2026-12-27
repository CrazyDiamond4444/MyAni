package com.example.myani.data.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Re-arms the background workers after events that clear WorkManager's schedule.
 *
 * WorkManager already reschedules itself on [Intent.ACTION_BOOT_COMPLETED] via its own receiver,
 * but only if the app was not force-stopped before the reboot. Registering our own receiver for
 * boot and for our package being replaced (an app update) makes the re-scheduling explicit and
 * also covers the `QUICKBOOT_POWERON` broadcast some OEMs send instead of the standard one.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            "android.intent.action.QUICKBOOT_POWERON",
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                Log.d(TAG, "Re-scheduling workers after ${intent.action}")
                NotificationChannels.ensureDefaultChannel(context)
                NotificationScheduler.schedule(
                    context,
                    replace = intent.action == Intent.ACTION_MY_PACKAGE_REPLACED
                )
            }
        }
    }

    private companion object {
        const val TAG = "BootReceiver"
    }
}
