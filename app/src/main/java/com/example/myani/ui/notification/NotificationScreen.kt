package com.example.myani.ui.notification

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.NotificationsQuery
import com.example.adapter.NotificationsQuery_ResponseAdapter
import java.text.SimpleDateFormat
import java.util.*



@Composable
fun NotificationScreenFetch(viewModel: NotificationScreenViewModel) {

    val context: Context = LocalContext.current
    val fetchNotifications = remember {
        { viewModel.fetchNotifications() }
    }

    LaunchedEffect(fetchNotifications) {
        fetchNotifications()
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NotificationScreen(
        notifications = uiState
    )

}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    notifications: NotificationUIState,
    onNotificationClick: (NotificationsQuery_ResponseAdapter.Notification) -> Unit = {},
    onMarkAsRead: (Int) -> Unit = {}
) {
    var selectedFilter by remember { mutableStateOf(NotificationFilter.ALL) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top App Bar
        TopAppBar(
            title = {
                Text(
                    text = "Notifications",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )

        // Filter Chips
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(NotificationFilter.values()) { filter ->
                FilterChip(
                    onClick = { selectedFilter = filter },
                    label = { Text(filter.displayName) },
                    selected = selectedFilter == filter,
                    leadingIcon = if (selectedFilter == filter) {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    } else null
                )
            }
        }

        // Notifications List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val filteredNotifications = notifications.notification?.Page?.notifications?.filter { notification ->
                when (selectedFilter) {
                    NotificationFilter.ALL -> true
                    NotificationFilter.AIRING -> notification?.onAiringNotification != null
                    NotificationFilter.SOCIAL -> notification?.onFollowingNotification != null ||
                            notification?.onActivityMessageNotification != null ||
                            notification?.onActivityLikeNotification != null
                    NotificationFilter.FORUM -> notification?.onThreadCommentReplyNotification != null ||
                            notification?.onThreadCommentMentionNotification != null ||
                            notification?.onThreadCommentLikeNotification != null
                    NotificationFilter.MEDIA -> notification?.onMediaDataChangeNotification != null ||
                            notification?.onMediaMergeNotification != null ||
                            notification?.onMediaDeletionNotification != null
                }
            }

            items(filteredNotifications?.size ?: 0) { notification ->
                NotificationItem(
                    notification = notifications.notification?.Page?.notifications?.get(notification) ?: null,
                    onClick = {  },
                    onMarkAsRead = {  }
                )
            }
        }
    }
}

@Composable
fun NotificationItem(
    notification: NotificationsQuery.Notification?,
    onClick: () -> Unit,
    onMarkAsRead: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Notification Icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = getNotificationColor(notification).copy(alpha = 0.1f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getNotificationIcon(notification),
                    contentDescription = null,
                    tint = getNotificationColor(notification),
                    modifier = Modifier.size(24.dp)
                )
            }

            // Notification Content
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Title
                Text(
                    text = getNotificationTitle(notification),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Content based on notification type
                when {
                    notification?.onAiringNotification != null -> {
                        AiringNotificationContent(notification.onAiringNotification)
                    }
                    notification?.onFollowingNotification != null -> {
                        UserNotificationContent(notification.onFollowingNotification)
                    }
                    notification?.onActivityMessageNotification != null -> {
                        ActivityMessageContent(notification.onActivityMessageNotification)
                    }
                    notification?.onActivityLikeNotification != null -> {
                        ActivityLikeContent(notification.onActivityLikeNotification)
                    }
                    notification?.onThreadCommentReplyNotification != null -> {
                        ThreadCommentContent(notification.onThreadCommentReplyNotification)
                    }
                    notification?.onMediaDataChangeNotification != null -> {
                        MediaChangeContent(notification.onMediaDataChangeNotification)
                    }
                    notification?.onMediaDeletionNotification != null -> {
                        MediaDeletionContent(notification.onMediaDeletionNotification)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Timestamp
                Text(
                    text = formatTimestamp(getNotificationTimestamp(notification)),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun AiringNotificationContent(notification: NotificationsQuery.OnAiringNotification?) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Media thumbnail placeholder
        Box(
            modifier = Modifier
                .size(40.dp, 54.dp)
                .background(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(4.dp)
                )
        ) {
            AsyncImage(
                model = notification?.media?.coverImage?.medium,
                contentDescription = null,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column {
            Text(
                text = notification?.media?.title?.userPreferred.toString(),
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
            Text(
                text = "Episode ${notification?.episode}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun UserNotificationContent(notification:  NotificationsQuery.OnFollowingNotification?) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // User avatar
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }

        Column {
            Text(
                text = notification?.user?.name ?: "Unknown User",
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
            Text(
                text = notification?.context ?: "",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ActivityMessageContent(notification: NotificationsQuery.OnActivityMessageNotification?) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(
                    color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.1f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(18.dp)
            )
        }

        Column {
            Text(
                text = notification?.user?.name ?: "Unknown User",
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
            Text(
                text = notification?.context ?: "sent you a message",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ActivityLikeContent(notification: NotificationsQuery.OnActivityLikeNotification?) {
    Text(
        text = notification?.context ?: "liked your activity",
        fontSize = 14.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
fun ThreadCommentContent(notification: NotificationsQuery.OnThreadCommentReplyNotification?) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(
                text = notification?.user?.name ?: "Unknown User",
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
        }

        Text(
            text = notification?.context ?: "replied to your comment",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = "in ${notification?.thread?.title}",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun MediaChangeContent(notification: NotificationsQuery.OnMediaDataChangeNotification) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = notification.media?.title.toString(),
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp
        )
        Text(
            text = notification.context ?: "Information updated",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        notification.reason?.let { reason ->
            Text(
                text = reason,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun MediaDeletionContent(notification: NotificationsQuery.OnMediaDeletionNotification?) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = notification?.deletedMediaTitle ?: "Unknown Media",
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp
        )
        Text(
            text = notification?.context ?: "Media was deleted",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.error
        )
        notification?.reason?.let { reason ->
            Text(
                text = reason,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
        }
    }
}

// Helper functions
fun getNotificationIcon(notification: NotificationsQuery.Notification?): ImageVector {
    return when {
        notification?.onAiringNotification != null -> Icons.Default.PlayArrow
        notification?.onFollowingNotification != null -> Icons.Default.Person
        notification?.onActivityMessageNotification != null -> Icons.Default.Email
        notification?.onActivityLikeNotification != null -> Icons.Default.Favorite
        notification?.onActivityReplyNotification != null -> Icons.Default.Edit
        notification?.onThreadCommentReplyNotification != null -> Icons.Default.Edit
        notification?.onThreadCommentMentionNotification != null -> Icons.Default.Email
        notification?.onThreadCommentLikeNotification != null -> Icons.Default.ThumbUp
        notification?.onMediaDataChangeNotification != null -> Icons.Default.Edit
        notification?.onMediaMergeNotification != null -> Icons.Default.Build
        notification?.onMediaDeletionNotification != null -> Icons.Default.Delete
        else -> Icons.Default.Notifications
    }
}

fun getNotificationColor(notification: NotificationsQuery.Notification?): Color {
    return when {
        notification?.onAiringNotification != null -> Color(0xFF2196F3)
        notification?.onFollowingNotification != null -> Color(0xFF4CAF50)
        notification?.onActivityMessageNotification != null -> Color(0xFF9C27B0)
        notification?.onActivityLikeNotification != null -> Color(0xFFE91E63)
        notification?.onActivityReplyNotification != null -> Color(0xFF3F51B5)
        notification?.onThreadCommentReplyNotification != null -> Color(0xFF607D8B)
        notification?.onThreadCommentMentionNotification != null -> Color(0xFF795548)
        notification?.onThreadCommentLikeNotification != null -> Color(0xFFFF9800)
        notification?.onMediaDataChangeNotification != null -> Color(0xFFFFEB3B)
        notification?.onMediaMergeNotification != null -> Color(0xFFFF5722)
        notification?.onMediaDeletionNotification != null -> Color(0xFFF44336)
        else -> Color(0xFF757575)
    }
}

fun getNotificationTitle(notification: NotificationsQuery.Notification?): String {
    return when {
        notification?.onAiringNotification != null -> "New Episode Available"
        notification?.onFollowingNotification != null -> "New Follower"
        notification?.onActivityMessageNotification != null -> "Activity Message"
        notification?.onActivityLikeNotification != null -> "Activity Liked"
        notification?.onActivityReplyNotification != null -> "Activity Reply"
        notification?.onThreadCommentReplyNotification != null -> "Thread Reply"
        notification?.onThreadCommentMentionNotification != null -> "Thread Mention"
        notification?.onThreadCommentLikeNotification != null -> "Comment Liked"
        notification?.onMediaDataChangeNotification != null -> "Media Updated"
        notification?.onMediaMergeNotification != null -> "Media Merged"
        notification?.onMediaDeletionNotification != null -> "Media Deleted"
        else -> "Notification"
    }
}

fun getNotificationId(notification: NotificationsQuery.Notification?): Int {
    return when {
        notification?.onAiringNotification != null -> notification.onAiringNotification.id ?: 0
        notification?.onFollowingNotification != null -> notification.onFollowingNotification.id
        notification?.onActivityMessageNotification != null -> notification.onActivityMessageNotification.id
        notification?.onActivityLikeNotification != null -> notification.onActivityLikeNotification.id
        notification?.onActivityReplyNotification != null -> notification.onActivityReplyNotification.id
        notification?.onThreadCommentReplyNotification != null -> notification.onThreadCommentReplyNotification.id
        notification?.onThreadCommentMentionNotification != null -> notification.onThreadCommentMentionNotification.id
        notification?.onThreadCommentLikeNotification != null -> notification.onThreadCommentLikeNotification.id
        notification?.onMediaDataChangeNotification != null -> notification.onMediaDataChangeNotification.id
        notification?.onMediaMergeNotification != null -> notification.onMediaMergeNotification.id
        notification?.onMediaDeletionNotification != null -> notification.onMediaDeletionNotification.id
        else -> 0
    }
}

fun getNotificationTimestamp(notification: NotificationsQuery.Notification?): Int? {
    return when {
        notification?.onAiringNotification != null -> notification.onAiringNotification.createdAt
        notification?.onFollowingNotification != null -> notification.onFollowingNotification.createdAt
        notification?.onActivityMessageNotification != null -> notification.onActivityMessageNotification.createdAt
        notification?.onActivityReplyNotification != null -> notification.onActivityReplyNotification.createdAt
        notification?.onThreadCommentReplyNotification != null -> notification.onThreadCommentReplyNotification.createdAt
        notification?.onThreadCommentMentionNotification != null -> notification.onThreadCommentMentionNotification.createdAt
        notification?.onThreadCommentLikeNotification != null -> notification.onThreadCommentLikeNotification.createdAt
        notification?.onMediaDataChangeNotification != null -> notification.onMediaDataChangeNotification.createdAt
        notification?.onMediaMergeNotification != null -> notification.onMediaMergeNotification.createdAt
        notification?.onMediaDeletionNotification != null -> notification.onMediaDeletionNotification.createdAt
        else -> null
    }
}

fun formatTimestamp(timestamp: Int?): String {
    if (timestamp == null) return "Unknown"

    val date = Date(timestamp.toLong() * 1000)
    val now = Date()
    val diff = now.time - date.time

    return when {
        diff < 60000 -> "Just now"
        diff < 3600000 -> "${diff / 60000}m ago"
        diff < 86400000 -> "${diff / 3600000}h ago"
        diff < 604800000 -> "${diff / 86400000}d ago"
        else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(date)
    }
}

enum class NotificationFilter(val displayName: String) {
    ALL("All"),
    AIRING("Airing"),
    SOCIAL("Social"),
    FORUM("Forum"),
    MEDIA("Media")
}

// You'll need to add these missing data classes to make it work with your existing code
data class NotificationMedia(
    val title: String?,
    val coverImage: String? = null
)

data class User2(
    val name: String?,
    val avatar: String? = null
)

data class Thread(
    val title: String,
    val id: Int
)

data class PageInfo(
    val total: Int? = null,
    val currentPage: Int? = null,
    val lastPage: Int? = null,
    val hasNextPage: Boolean? = null,
    val perPage: Int? = null
)

enum class NotificationType {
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
    THREAD_COMMENT_SUBSCRIBED,
    THREAD_COMMENT_LIKE,
    THREAD_LIKE,
    RELATED_MEDIA_ADDITION,
    MEDIA_DATA_CHANGE,
    MEDIA_MERGE,
    MEDIA_DELETION
}