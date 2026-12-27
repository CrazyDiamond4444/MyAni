package com.example.myani.data.notification

/**
 * Every AniList notification type the app knows how to show as a system notification.
 * Plain Kotlin (no Android or Apollo types) so it can be unit-tested and used for test samples.
 */
enum class AppNotificationKind {
    AIRING,
    FOLLOWING,
    ACTIVITY_MESSAGE,
    ACTIVITY_MENTION,
    ACTIVITY_REPLY,
    ACTIVITY_REPLY_SUBSCRIBED,
    ACTIVITY_LIKE,
    ACTIVITY_REPLY_LIKE,
    THREAD_COMMENT_MENTION,
    THREAD_COMMENT_REPLY,
    THREAD_SUBSCRIBED,
    THREAD_COMMENT_LIKE,
    THREAD_LIKE,
    RELATED_MEDIA_ADDITION,
    MEDIA_DATA_CHANGE,
    MEDIA_MERGE,
    MEDIA_DELETION,
}

/** One AniList notification, flattened from the GraphQL union. Only the fields its kind uses are set. */
data class AppNotification(
    val id: Int,
    val kind: AppNotificationKind,
    /** Unix seconds, as AniList returns it. */
    val createdAt: Long?,
    val userId: Int? = null,
    val userName: String? = null,
    val mediaId: Int? = null,
    val mediaTitle: String? = null,
    val episode: Int? = null,
    val threadId: Int? = null,
    val threadTitle: String? = null,
    val activityId: Int? = null,
    val reason: String? = null,
    val deletedMediaTitle: String? = null,
    /** Cover (media notifications) or avatar (user notifications) for the large icon. */
    val imageUrl: String? = null,
)

/** What a system notification shows and where tapping it goes. */
data class NotificationContent(
    val title: String,
    val text: String,
    /** Navigation route opened on tap; always passes [NotificationRoutes.isAllowed]. */
    val route: String,
    val imageUrl: String?,
)

object NotificationRoutes {
    /** The in-app notifications list; used when there's no screen for the specific item. */
    const val NOTIFICATIONS = "notifications"

    fun media(id: Int) = "animeDetails/$id"   // the details screen handles anime and manga
    fun profile(userId: Int) = "profile2/$userId"
    fun thread(id: Int) = "thread/$id"
    fun activity(id: Int) = "activity/$id"

    private val allowed = listOf(
        Regex("""animeDetails/\d+"""),
        Regex("""profile2/\d+"""),
        Regex("""thread/\d+"""),
        Regex("""activity/\d+"""),
        Regex(NOTIFICATIONS),
    )

    /**
     * MainActivity is exported, so any app could send it a route extra. Only routes a
     * notification can produce are accepted.
     */
    fun isAllowed(route: String?): Boolean =
        route != null && allowed.any { it.matches(route) }
}

fun AppNotification.toContent(): NotificationContent {
    val user = userName ?: "Someone"
    val media = mediaTitle ?: "A title on your list"
    val thread = threadTitle?.let { "\"$it\"" } ?: "a thread"

    // Media notifications open the anime/manga page; thread and activity ones open the
    // thread or activity; a new follower opens their profile.
    val mediaRoute = mediaId?.let(NotificationRoutes::media) ?: NotificationRoutes.NOTIFICATIONS
    val threadRoute = threadId?.let(NotificationRoutes::thread) ?: NotificationRoutes.NOTIFICATIONS
    val activityRoute = activityId?.let(NotificationRoutes::activity) ?: NotificationRoutes.NOTIFICATIONS

    val (title, text, route) = when (kind) {
        AppNotificationKind.AIRING ->
            Triple("New episode", "Episode ${episode ?: "?"} of $media just aired.", mediaRoute)
        AppNotificationKind.FOLLOWING ->
            Triple("New follower", "$user started following you.",
                userId?.let(NotificationRoutes::profile) ?: NotificationRoutes.NOTIFICATIONS)
        AppNotificationKind.ACTIVITY_MESSAGE ->
            Triple("New message", "$user sent you a message.", activityRoute)
        AppNotificationKind.ACTIVITY_MENTION ->
            Triple("Mention", "$user mentioned you in their activity.", activityRoute)
        AppNotificationKind.ACTIVITY_REPLY ->
            Triple("New reply", "$user replied to your activity.", activityRoute)
        AppNotificationKind.ACTIVITY_REPLY_SUBSCRIBED ->
            Triple("New reply", "$user replied to an activity you're subscribed to.", activityRoute)
        AppNotificationKind.ACTIVITY_LIKE ->
            Triple("New like", "$user liked your activity.", activityRoute)
        AppNotificationKind.ACTIVITY_REPLY_LIKE ->
            Triple("New like", "$user liked your reply.", activityRoute)
        AppNotificationKind.THREAD_COMMENT_MENTION ->
            Triple("Mention", "$user mentioned you in $thread.", threadRoute)
        AppNotificationKind.THREAD_COMMENT_REPLY ->
            Triple("New reply", "$user replied to your comment in $thread.", threadRoute)
        AppNotificationKind.THREAD_SUBSCRIBED ->
            Triple("New comment", "$user commented in $thread.", threadRoute)
        AppNotificationKind.THREAD_COMMENT_LIKE ->
            Triple("New like", "$user liked your comment in $thread.", threadRoute)
        AppNotificationKind.THREAD_LIKE ->
            Triple("New like", "$user liked your thread $thread.", threadRoute)
        AppNotificationKind.RELATED_MEDIA_ADDITION ->
            Triple("New related title", "$media was added to AniList.", mediaRoute)
        AppNotificationKind.MEDIA_DATA_CHANGE ->
            Triple("Title updated", withReason("$media was updated.", reason), mediaRoute)
        AppNotificationKind.MEDIA_MERGE ->
            Triple("Titles merged", withReason("$media was merged with another entry.", reason), mediaRoute)
        AppNotificationKind.MEDIA_DELETION ->
            Triple("Title removed",
                withReason("${deletedMediaTitle ?: "A title on your list"} was removed from AniList.", reason),
                NotificationRoutes.NOTIFICATIONS)
    }
    return NotificationContent(title, text, route, imageUrl)
}

private fun withReason(text: String, reason: String?): String =
    if (reason.isNullOrBlank()) text else "$text Reason: ${reason.trim()}"

/**
 * One sample of every [AppNotificationKind], pointing at real AniList pages
 * (Cowboy Bebop = anime 1, ONE PIECE = manga 30013, thread 1, activity 6), for the debug test tool.
 */
fun sampleNotifications(viewerId: Int?, viewerName: String?): List<AppNotification> {
    val userId = viewerId ?: 1
    val userName = viewerName ?: "AniList user"
    val bebopCover = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/small/bx1-GCsPm7waJ4kS.png"
    val onePieceCover = "https://s4.anilist.co/file/anilistcdn/media/manga/cover/small/bx30013-BeslEMqiPhlk.jpg"
    val now = System.currentTimeMillis() / 1000

    return AppNotificationKind.entries.mapIndexed { index, kind ->
        val base = AppNotification(
            id = SAMPLE_ID_BASE + index,
            kind = kind,
            createdAt = now,
            userId = userId,
            userName = userName,
        )
        when (kind) {
            AppNotificationKind.AIRING ->
                base.copy(mediaId = 1, mediaTitle = "Cowboy Bebop", episode = 26, imageUrl = bebopCover)
            AppNotificationKind.RELATED_MEDIA_ADDITION ->
                base.copy(mediaId = 30013, mediaTitle = "ONE PIECE", imageUrl = onePieceCover)
            AppNotificationKind.MEDIA_DATA_CHANGE ->
                base.copy(mediaId = 1, mediaTitle = "Cowboy Bebop", reason = "Episode count corrected", imageUrl = bebopCover)
            AppNotificationKind.MEDIA_MERGE ->
                base.copy(mediaId = 30013, mediaTitle = "ONE PIECE", reason = "Duplicate entry", imageUrl = onePieceCover)
            AppNotificationKind.MEDIA_DELETION ->
                base.copy(deletedMediaTitle = "Sample Deleted Title", reason = "Not an anime")
            AppNotificationKind.THREAD_COMMENT_MENTION,
            AppNotificationKind.THREAD_COMMENT_REPLY,
            AppNotificationKind.THREAD_SUBSCRIBED,
            AppNotificationKind.THREAD_COMMENT_LIKE,
            AppNotificationKind.THREAD_LIKE ->
                base.copy(threadId = 1, threadTitle = "New User Intro Thread - Welcome!")
            AppNotificationKind.ACTIVITY_MESSAGE,
            AppNotificationKind.ACTIVITY_MENTION,
            AppNotificationKind.ACTIVITY_REPLY,
            AppNotificationKind.ACTIVITY_REPLY_SUBSCRIBED,
            AppNotificationKind.ACTIVITY_LIKE,
            AppNotificationKind.ACTIVITY_REPLY_LIKE ->
                base.copy(activityId = 6)
            AppNotificationKind.FOLLOWING -> base
        }
    }
}

/** Sample IDs live far above real AniList notification IDs' range used as Android IDs. */
private const val SAMPLE_ID_BASE = 2_000_000_000
