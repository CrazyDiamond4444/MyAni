@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.notifications

import android.content.Context
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myani.ui.notification.NotificationScreenViewModel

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

}
/*
@Composable
fun NotificationScreen(
    notifications: List<Notification> = getSampleNotifications(),
    onNotificationClick: (Notification) -> Unit = {},
    onUserClick: (String) -> Unit = {},
    onMediaClick: (String) -> Unit = {}
) {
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
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            },
            actions = {
                IconButton(onClick = { /* Mark all as read */ }) {
                    Icon(
                        imageVector = Icons.Default.Done,
                        contentDescription = "Mark all as read"
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )

        // Notifications List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(notifications) { notification ->
                NotificationItem(
                    notification = notification,
                    onClick = { onNotificationClick(notification) },
                    onUserClick = onUserClick,
                    onMediaClick = onMediaClick
                )
            }
        }
    }
}

@Composable
fun NotificationItem(
    notification: Notification,
    onClick: () -> Unit,
    onUserClick: (String) -> Unit,
    onMediaClick: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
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
            NotificationIcon(
                type = notification.ty,
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = getNotificationColor(notification.type).copy(alpha = 0.1f),
                        shape = CircleShape
                    )
                    .padding(8.dp)
            )

            // Content
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Notification text
                Text(
                    text = getNotificationText(notification),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Time ago
                Text(
                    text = getTimeAgo(notification.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Context or additional info
                notification.context?.let { context ->
                    Text(
                        text = context,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Media thumbnail or user avatar
            when (notification.type) {
                NotificationType.AIRING -> {
                    notification.media?.coverImage?.medium?.let { imageUrl ->
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = "Anime cover",
                            modifier = Modifier
                                .size(60.dp, 80.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                NotificationType.FOLLOWING,
                NotificationType.ACTIVITY_MESSAGE,
                NotificationType.ACTIVITY_REPLY -> {
                    notification.user?.avatar?.medium?.let { avatarUrl ->
                        AsyncImage(
                            model = avatarUrl,
                            contentDescription = "User avatar",
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                else -> {
                    // Default placeholder
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                CircleShape
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun NotificationIcon(
    type: NotificationType,
    modifier: Modifier = Modifier
) {
    val (icon, color) = when (type) {
        NotificationType.AIRING -> Icons.Default.PlayArrow to Color(0xFF02A9FF)
        NotificationType.FOLLOWING -> Icons.Default.Person to Color(0xFF4CAF50)
        NotificationType.ACTIVITY_MESSAGE -> Icons.Default.Email to Color(0xFFFF9800)
        NotificationType.ACTIVITY_REPLY -> Icons.Default.Edit to Color(0xFF9C27B0)
        NotificationType.ACTIVITY_LIKE -> Icons.Default.Favorite to Color(0xFFF44336)
        NotificationType.ACTIVITY_REPLY_LIKE -> Icons.Default.ThumbUp to Color(0xFF673AB7)
    }

    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = color,
        modifier = modifier
    )
}

fun getNotificationColor(type: NotificationType): Color {
    return when (type) {
        NotificationType.AIRING -> Color(0xFF02A9FF)
        NotificationType.FOLLOWING -> Color(0xFF4CAF50)
        NotificationType.ACTIVITY_MESSAGE -> Color(0xFFFF9800)
        NotificationType.ACTIVITY_REPLY -> Color(0xFF9C27B0)
        NotificationType.ACTIVITY_LIKE -> Color(0xFFF44336)
        NotificationType.ACTIVITY_REPLY_LIKE -> Color(0xFF673AB7)
    }
}

fun getNotificationText(notification: NotificationData): String {
    return when (notification.type) {
        NotificationType.AIRING -> {
            val title = notification.media?.title?.userPreferred
                ?: notification.media?.title?.english
                ?: notification.media?.title?.romaji
                ?: "Unknown"
            "Episode ${notification.episode} of $title aired"
        }
        NotificationType.FOLLOWING -> {
            "${notification.user?.name} started following you"
        }
        NotificationType.ACTIVITY_MESSAGE -> {
            "${notification.user?.name} sent you a message"
        }
        NotificationType.ACTIVITY_REPLY -> {
            "${notification.user?.name} replied to your activity"
        }
        NotificationType.ACTIVITY_LIKE -> {
            "${notification.user?.name} liked your activity"
        }
        NotificationType.ACTIVITY_REPLY_LIKE -> {
            "${notification.user?.name} liked your reply"
        }
    }
}

fun getTimeAgo(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp

    return when {
        diff < 60_000 -> "Just now"
        diff < 3600_000 -> "${diff / 60_000}m ago"
        diff < 86400_000 -> "${diff / 3600_000}h ago"
        diff < 2592000_000 -> "${diff / 86400_000}d ago"
        else -> SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date(timestamp))
    }
}

// Sample data for preview
fun getSampleNotifications(): List<NotificationData> {
    return listOf(
        NotificationData(
            id = "1",
            type = NotificationType.AIRING,
            createdAt = System.currentTimeMillis() - 3600000, // 1 hour ago
            episode = 12,
            media = MediaData(
                id = "1",
                title = MediaTitle(
                    romaji = "Attack on Titan",
                    english = "Attack on Titan",
                    native = "進撃の巨人",
                    userPreferred = "Attack on Titan"
                ),
                coverImage = CoverImage(
                    medium = "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx16498-73IhOXpJZiMF.jpg",
                    large = null,
                    extraLarge = null,
                    color = "#e4a15d"
                ),
                bannerImage = null,
                episodes = 75,
                averageScore = 90,
                genres = listOf("Action", "Drama"),
                nextAiringEpisode = null,
                status = "FINISHED"
            )
        ),
        NotificationData(
            id = "2",
            type = NotificationType.FOLLOWING,
            createdAt = System.currentTimeMillis() - 7200000, // 2 hours ago
            user = UserData(
                id = "user1",
                name = "AnimeFan123",
                avatar = Avatar(
                    medium = "https://s4.anilist.co/file/anilistcdn/user/avatar/medium/default.png",
                    large = null
                )
            )
        ),
        NotificationData(
            id = "3",
            type = NotificationType.ACTIVITY_MESSAGE,
            createdAt = System.currentTimeMillis() - 10800000, // 3 hours ago
            context = "Hey! Did you watch the latest episode?",
            user = UserData(
                id = "user2",
                name = "OtakuMaster",
                avatar = Avatar(
                    medium = "https://s4.anilist.co/file/anilistcdn/user/avatar/medium/default.png",
                    large = null
                )
            ),
            message = MessageData(
                id = "msg1",
                message = "Hey! Did you watch the latest episode?",
                likeCount = 3,
                isLiked = false
            )
        ),
        NotificationData(
            id = "4",
            type = NotificationType.ACTIVITY_REPLY,
            createdAt = System.currentTimeMillis() - 14400000, // 4 hours ago
            context = "I totally agree with your review!",
            user = UserData(
                id = "user3",
                name = "ReviewerPro",
                avatar = Avatar(
                    medium = "https://s4.anilist.co/file/anilistcdn/user/avatar/medium/default.png",
                    large = null
                )
            ),
            activity = ActivityData(
                id = "act1",
                text = "I totally agree with your review!",
                likeCount = 5,
                replyCount = 2,
                isLiked = true
            )
        )
    )
}
 */