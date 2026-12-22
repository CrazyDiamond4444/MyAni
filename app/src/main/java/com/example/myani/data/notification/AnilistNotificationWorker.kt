package com.example.myani.data.notification

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.NotificationsQuery
import com.example.myani.data.user.datastore.UserPreferencesRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

private const val TAG = "AnilistNotificationWorker"

@HiltWorker
class AnilistNotificationWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val apolloClient: ApolloClient,
    private val sharedPreferences: UserPreferencesRepository
) : CoroutineWorker(appContext = context, params = workerParams) {

    override suspend fun doWork(): Result {
        return try {
            // Periodic work retries with backoff until the next period. Cap it so a persistent
            // failure (e.g. API outage) doesn't keep waking the device every few minutes.
            val giveUp = runAttemptCount >= MAX_RETRY_ATTEMPTS

            // The process may have been cold-started by WorkManager with no Activity ever
            // created, so make sure the channel exists before we try to post anything.
            NotificationChannels.ensureDefaultChannel(context)

            val response = apolloClient.query(
                NotificationsQuery(
                    page = Optional.present(1),
                    perPage = Optional.present(50),
                    resetCount = Optional.present(false)
                )
            ).execute()

            if (response.hasErrors() || response.exception != null) {
                Log.w(TAG, "Request failed: ${response.errors ?: response.exception}")
                return if (giveUp) Result.success() else Result.retry()
            }

            val viewer = response.data?.Viewer
            if (viewer == null) {
                Log.i(TAG, "No viewer data - user might not be authenticated")
                return Result.success()
            }

            // Newest first, as AniList returns them.
            val notifications = response.data?.Page?.notifications
                .orEmpty()
                .mapNotNull { it?.toAppNotification() }

            if (inputData.getBoolean(KEY_REPLAY_RECENT, false)) {
                return replayRecent(notifications)
            }

            // AniList's notification `createdAt` is a Unix timestamp in SECONDS,
            // so the stored watermark must also be in seconds to compare correctly.
            val storedSeconds = sharedPreferences.getLatestNotificationCheckTime()?.toLongOrNull()
            val unreadCount = viewer.unreadNotificationCount ?: 0
            val currentTimeSeconds = System.currentTimeMillis() / 1000

            if (unreadCount != 0) {
                val toShow = if (storedSeconds == null) {
                    // First run: only the unread ones, which are at the top of the list.
                    notifications.take(unreadCount)
                } else {
                    // Later runs: only what arrived since the last check.
                    notifications.filter { (it.createdAt ?: 0) > storedSeconds }
                }
                // Post oldest first so the newest ends up on top of the shade.
                NotificationPoster.postAll(context, toShow.asReversed())
            }

            sharedPreferences.updateNotificationCheckTime(currentTimeSeconds)
            Result.success()

        } catch (e: Exception) {
            Log.e(TAG, "Error in notification worker", e)
            if (runAttemptCount >= MAX_RETRY_ATTEMPTS) Result.success() else Result.retry()
        }
    }

    /**
     * Test mode: re-posts the newest real notification of each type, ignoring what was already
     * shown and leaving the "last checked" watermark alone so normal polling isn't affected.
     */
    private suspend fun replayRecent(notifications: List<AppNotification>): Result {
        val newestPerKind = notifications.distinctBy { it.kind }
        val posted = NotificationPoster.postAll(context, newestPerKind.asReversed())
        Log.i(TAG, "Replayed $posted notification(s): ${newestPerKind.map { it.kind }}")
        return Result.success(workDataOf(KEY_POSTED_COUNT to posted))
    }

    companion object {
        private const val MAX_RETRY_ATTEMPTS = 3

        /** Input flag for the debug "re-post my recent notifications" test. */
        const val KEY_REPLAY_RECENT = "replay_recent"
        const val KEY_POSTED_COUNT = "posted_count"
    }
}
