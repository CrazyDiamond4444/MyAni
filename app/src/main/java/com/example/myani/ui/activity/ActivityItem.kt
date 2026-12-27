package com.example.myani.ui.activity

import com.apollographql.apollo.ApolloClient
import com.example.ActivityDetailQuery
import com.example.ActivityFeedQuery
import com.example.fragment.ActivityReplyFields
import com.example.fragment.ActivityUser
import com.example.fragment.ListActivityFields
import com.example.fragment.TextActivityFields
import com.example.myani.data.response.CharacterImage
import com.example.myani.data.response.Title
import com.example.myani.data.response.User
import com.example.myani.ui.items.displayTitle
import com.example.myani.ui.items.postedOn
import com.example.myani.ui.items.usable
import com.example.myani.ui.thread.togglethreadCommentLike
import com.example.type.LikeableType
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

/** One AniList activity: a list update ([media] is set), a status or a message ([text] is set). */
data class ActivityItem(
    val id: Int,
    val user: User?,
    /** Seconds since the epoch. */
    val createdAt: Int,
    val liked: Boolean,
    val likes: Int,
    val replies: Int,
    val locked: Boolean,
    val text: String? = null,
    /** What happened to [media], such as "Watched episode 5 of". */
    val action: String? = null,
    val media: ActivityMedia? = null,
    /** Who a message was sent to. */
    val recipient: User? = null,
    val isPrivate: Boolean = false
)

data class ActivityMedia(val id: Int, val title: String, val cover: String?, val adult: Boolean)

data class ActivityReply(
    val id: Int,
    val user: User?,
    val text: String,
    val createdAt: Int,
    val liked: Boolean,
    val likes: Int
)

/** AniList sends "watched episode" with "1 - 3", or "completed" on its own. */
internal fun listAction(status: String?, progress: String?): String {
    val done = status.usable()?.replaceFirstChar { it.uppercase() } ?: "Updated"
    return progress.usable()?.let { "$done $it of" } ?: done
}

internal fun activityTime(createdAt: Int, now: Long = System.currentTimeMillis() / 1000): String {
    val minutes = (now - createdAt) / 60
    return when {
        minutes < 1 -> "Just now"
        minutes < 60 -> "$minutes min ago"
        minutes < 24 * 60 -> "${minutes / 60} h ago"
        minutes < 7 * 24 * 60 -> "${minutes / (24 * 60)} d ago"
        else -> postedOn(createdAt)
    }
}

private fun ActivityUser.toUser() = User(id, name, CharacterImage(large = avatar?.large, medium = avatar?.medium))

private fun ListActivityFields.toItem() = ActivityItem(
    id = id, user = user?.activityUser?.toUser(), createdAt = createdAt,
    liked = isLiked == true, likes = likeCount, replies = replyCount, locked = isLocked == true,
    action = listAction(status, progress),
    media = media?.let {
        ActivityMedia(
            id = it.id,
            title = it.title?.run { Title(romaji, english, native, userPreferred) }.displayTitle(),
            cover = it.coverImage?.run { large.usable() ?: medium },
            adult = it.isAdult == true
        )
    }
)

internal fun TextActivityFields.toItem() = ActivityItem(
    id = id, user = user?.activityUser?.toUser(), createdAt = createdAt,
    liked = isLiked == true, likes = likeCount, replies = replyCount, locked = isLocked == true,
    text = text.orEmpty()
)

internal fun ActivityFeedQuery.Activity.toItem(): ActivityItem? =
    listActivityFields?.toItem() ?: textActivityFields?.toItem()

internal fun ActivityDetailQuery.Activity.toItem(): ActivityItem? =
    onListActivity?.listActivityFields?.toItem()
        ?: onTextActivity?.textActivityFields?.toItem()
        ?: onMessageActivity?.run {
            ActivityItem(
                id = id, user = messenger?.activityUser?.toUser(), createdAt = createdAt,
                liked = isLiked == true, likes = likeCount, replies = replyCount, locked = isLocked == true,
                text = message.orEmpty(), recipient = recipient?.activityUser?.toUser(), isPrivate = isPrivate == true
            )
        }

internal fun ActivityDetailQuery.Activity.replies(): List<ActivityReply> = (
    onListActivity?.replies?.map { it?.activityReplyFields }
        ?: onTextActivity?.replies?.map { it?.activityReplyFields }
        ?: onMessageActivity?.replies?.map { it?.activityReplyFields }
).orEmpty().mapNotNull { it?.toReply() }

internal fun ActivityReplyFields.toReply() = ActivityReply(
    id = id, user = user?.activityUser?.toUser(), text = text.orEmpty(), createdAt = createdAt,
    liked = isLiked == true, likes = likeCount
)

/**
 * Posts, deletions, likes and replies made on any activity screen. A feed stays in memory behind an activity's own page,
 * so this is how each of them learns what was done on the other, without asking AniList again.
 */
internal object ActivityUpdates {
    class Update(val id: Int, val change: (ActivityItem) -> ActivityItem)

    private val _updates = MutableSharedFlow<Update>(extraBufferCapacity = 64)
    val updates: SharedFlow<Update> = _updates.asSharedFlow()

    fun publish(id: Int, change: (ActivityItem) -> ActivityItem) {
        _updates.tryEmit(Update(id, change))
    }

    private val _posts = MutableSharedFlow<ActivityItem>(extraBufferCapacity = 16)

    /** Your own new status posts. */
    val posts: SharedFlow<ActivityItem> = _posts.asSharedFlow()

    fun posted(activity: ActivityItem) {
        _posts.tryEmit(activity)
    }

    private val _deletions = MutableSharedFlow<Int>(extraBufferCapacity = 16)

    /** Ids of activities you deleted. */
    val deletions: SharedFlow<Int> = _deletions.asSharedFlow()

    fun deleted(id: Int) {
        _deletions.tryEmit(id)
    }

    private val saving = mutableSetOf<Int>()

    /** Shows the like at once and takes it back when AniList doesn't accept it. False if it failed. */
    suspend fun toggleLike(client: ApolloClient, id: Int): Boolean {
        if (!saving.add(id)) return true
        publish(id, ::flipLike)
        // Finishes even when the screen is closed meanwhile, so the feed behind it stays right.
        return withContext(NonCancellable) {
            val saved = try {
                togglethreadCommentLike(client, id, LikeableType.ACTIVITY)
            } catch (_: Exception) {
                false
            }
            saving -= id
            if (!saved) publish(id, ::flipLike)
            saved
        }
    }

    private fun flipLike(item: ActivityItem) =
        item.copy(liked = !item.liked, likes = (item.likes + if (item.liked) -1 else 1).coerceAtLeast(0))
}
