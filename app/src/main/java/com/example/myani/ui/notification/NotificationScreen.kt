package com.example.myani.ui.notification

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.transform.CircleCropTransformation
import com.example.NotificationsQuery
import com.example.myani.helper.navigateToAnimeDetails
import com.example.type.ActivityReplyLikeNotification
import com.example.type.ActivityReplyNotification
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@Composable
fun NotificationScreenFetch(viewModel: NotificationScreenViewModel, navController: NavController) {

    val fetchNotifications = remember {
        { viewModel.fetchNotifications() }
    }

    LaunchedEffect(fetchNotifications) {
        fetchNotifications()
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NotificationScreen(
        notifications = uiState,
        onBackPressed = { navController.popBackStack() },
        navController = navController
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    notifications: NotificationUIState,
    navController: NavController,
    onMarkAsRead: (Int) -> Unit = {},
    onBackPressed: () -> Unit = {}
) {
    var selectedFilter by rememberSaveable { mutableStateOf(NotificationFilter.ALL) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            navigationIcon = {
                IconButton(onClick = { onBackPressed() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                }
            },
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
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val allNotifications = notifications.notification?.Page?.notifications ?: emptyList()

            val filteredNotifications = allNotifications.filter { notification ->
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
                            notification?.onMediaDeletionNotification != null ||
                            notification?.onRelatedMediaAdditionNotification != null
                }
            }

            items(filteredNotifications.size) { index ->
                val notification = filteredNotifications[index]

                val originalIndex = allNotifications.indexOf(notification)

                NotificationItem(
                    notification = notification,
                    onClick = {
                        getNotificationClick(navController = navController, notification = notification)
                    },
                    onMarkAsRead = { /* Handle mark as read */ },
                    isUnread = (notifications.notification?.Viewer?.unreadNotificationCount ?: 0) > originalIndex,
                    navController = navController
                )
            }
        }
    }
}

@Composable
fun NotificationItem(
    notification: NotificationsQuery.Notification?,
    navController: NavController,
    onClick: () -> Unit,
    onMarkAsRead: () -> Unit,
    isUnread: Boolean
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (isUnread) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                    modifier = Modifier.size(32.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = getNotificationTitle(notification),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                when {
                    notification?.onAiringNotification != null -> {
                        AiringNotificationContent(notification.onAiringNotification)
                    }
                    notification?.onFollowingNotification != null -> {
                        UserNotificationContent(notification.onFollowingNotification)
                    }
                    notification?.onActivityMessageNotification != null -> {
                        ActivityMessageContent(notification.onActivityMessageNotification, navController)
                    }
                    notification?.onActivityLikeNotification != null -> {
                        ActivityLikeContent(notification.onActivityLikeNotification, navController)
                    }
                    notification?.onThreadCommentReplyNotification != null -> {
                        ThreadCommentReplyNotification(notification.onThreadCommentReplyNotification, navController)
                    }
                    notification?.onThreadCommentMentionNotification != null -> {
                        ThreadCommentMentionNotification(notification.onThreadCommentMentionNotification, navController)
                    }
                    notification?.onThreadCommentLikeNotification != null -> {
                        ThreadCommentLikeNotification(notification.onThreadCommentLikeNotification, navController)
                    }
                    notification?.onThreadLikeNotification != null -> {
                        ThreadLikeNotification(notification.onThreadLikeNotification, navController)
                    }
                    notification?.onThreadCommentSubscribedNotification != null -> {
                        ThreadCommentSubscribedNotification(notification.onThreadCommentSubscribedNotification, navController)
                    }
                    notification?.onMediaDataChangeNotification != null -> {
                        MediaChangeContent(notification.onMediaDataChangeNotification)
                    }
                    notification?.onMediaDeletionNotification != null -> {
                        MediaDeletionContent(notification.onMediaDeletionNotification)
                    }
                    notification?.onRelatedMediaAdditionNotification != null -> {
                        MediaAdditionContent(notification.onRelatedMediaAdditionNotification)
                    }
                    notification?.onActivityMentionNotification != null -> {
                        ActivityMentionNotification(notification.onActivityMentionNotification, navController)
                    }
                    notification?.onActivityReplyNotification != null -> {
                        ActivityReplyNotification(notification.onActivityReplyNotification, navController)
                    }
                    notification?.onActivityReplyLikeNotification != null -> {
                        ActivityReplyLikeNotification(notification.onActivityReplyNotification, navController)
                    }
                    notification?.onActivityReplySubscribedNotification != null -> {
                        ActivityReplySubscribedNotification(notification.onActivityReplySubscribedNotification, navController)
                    }
                    notification?.onMediaMergeNotification != null -> {
                        MediaMergeNotification(notification.onRelatedMediaAdditionNotification, navController)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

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
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(notification?.user?.avatar?.medium)
                    .transformations(listOf(CircleCropTransformation()))
                    .build(),
                contentDescription = "Follow Card",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RectangleShape),
                contentScale = ContentScale.Crop,

            )
        }

        Column {
            Text(
                text = notification?.user?.name ?: "Unknown User",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
fun MediaAdditionContent(notification: NotificationsQuery.OnRelatedMediaAdditionNotification) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp, 54.dp)
                .background(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(4.dp)
                )
        ) {
            AsyncImage(
                model = notification.media?.coverImage?.medium,
                contentDescription = null,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column {
            Text(
                text = notification.media?.title?.userPreferred.toString(),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
            Text(
                text = notification.context ?: "Was Recently Added to the Site",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ActivityMessageContent(notification: NotificationsQuery.OnActivityMessageNotification?, navController: NavController) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                    shape = CircleShape
                )
                .clickable {
                    navController.navigate("profile2/${notification?.userId}")
                },
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(notification?.user?.avatar?.medium)
                    .transformations(listOf(CircleCropTransformation()))
                    .build(),
                contentDescription = "Follow Card",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RectangleShape),
                contentScale = ContentScale.Crop,

                )
        }

        Column {
            Text(
                text = notification?.user?.name ?: "Unknown User",
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                modifier = Modifier
                    .clickable {
                        navController.navigate("profile2/${notification?.userId}")
                    }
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
fun ActivityMentionNotification(notification: NotificationsQuery.OnActivityMentionNotification?, navController: NavController) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                    shape = CircleShape
                )
                .clickable {
                    navController.navigate("profile2/${notification?.userId}")
                },
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(notification?.user?.avatar?.medium)
                    .transformations(listOf(CircleCropTransformation()))
                    .build(),
                contentDescription = "Follow Card",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RectangleShape),
                contentScale = ContentScale.Crop,

                )
        }

        Column {
            Text(
                text = notification?.user?.name ?: "Unknown User",
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                modifier = Modifier
                    .clickable {
                        navController.navigate("profile2/${notification?.userId}")
                    }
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
fun ActivityReplyNotification(notification: NotificationsQuery.OnActivityReplyNotification?, navController: NavController) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                    shape = CircleShape
                )
                .clickable {
                    navController.navigate("profile2/${notification?.userId}")
                },
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(notification?.user?.avatar?.medium)
                    .transformations(listOf(CircleCropTransformation()))
                    .build(),
                contentDescription = "Follow Card",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RectangleShape),
                contentScale = ContentScale.Crop,

                )
        }

        Column {
            Text(
                text = notification?.user?.name ?: "Unknown User",
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                modifier = Modifier
                    .clickable {
                        navController.navigate("profile2/${notification?.userId}")
                    }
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
fun ActivityReplySubscribedNotification(notification: NotificationsQuery.OnActivityReplySubscribedNotification, navController: NavController) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                    shape = CircleShape
                )
                .clickable {
                    navController.navigate("profile2/${notification?.userId}")
                },
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(notification?.user?.avatar?.medium)
                    .transformations(listOf(CircleCropTransformation()))
                    .build(),
                contentDescription = "Follow Card",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RectangleShape),
                contentScale = ContentScale.Crop,

                )
        }

        Column {
            Text(
                text = notification?.user?.name ?: "Unknown User",
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                modifier = Modifier
                    .clickable {
                        navController.navigate("profile2/${notification?.userId}")
                    }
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
fun ActivityReplyLikeNotification(notification: NotificationsQuery.OnActivityReplyNotification?, navController: NavController) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                    shape = CircleShape
                )
                .clickable {
                    navController.navigate("profile2/${notification?.userId}")
                },
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(notification?.user?.avatar?.medium)
                    .transformations(listOf(CircleCropTransformation()))
                    .build(),
                contentDescription = "Follow Card",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RectangleShape),
                contentScale = ContentScale.Crop,

                )
        }

        Column {
            Text(
                text = notification?.user?.name ?: "Unknown User",
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                modifier = Modifier
                    .clickable {
                        navController.navigate("profile2/${notification?.userId}")
                    }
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
fun ActivityLikeContent(notification: NotificationsQuery.OnActivityLikeNotification?, navController: NavController) {

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                    shape = CircleShape
                )
                .clickable {
                    navController.navigate("profile2/${notification?.userId}")
                },
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(notification?.user?.avatar?.medium)
                    .transformations(listOf(CircleCropTransformation()))
                    .build(),
                contentDescription = "Follow Card",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RectangleShape),
                contentScale = ContentScale.Crop,

                )
        }

        Column {
            Text(
                text = notification?.user?.name ?: "Unknown User",
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                modifier = Modifier
                    .clickable {
                        navController.navigate("profile2/${notification?.userId}")
                    }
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
fun ThreadCommentReplyNotification(notification: NotificationsQuery.OnThreadCommentReplyNotification?, navController: NavController) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                        shape = CircleShape
                    )
                    .clickable {
                        navController.navigate("profile2/${notification?.userId}")
                    },
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current).data(notification?.user?.avatar?.medium)
                        .transformations(listOf(CircleCropTransformation()))
                        .build(),
                    contentDescription = "Follow Card",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RectangleShape),
                    contentScale = ContentScale.Crop,

                )
            }

            Text(
                text = notification?.user?.name ?: "Unknown User",
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                modifier = Modifier
                    .clickable {
                        navController.navigate("profile2/${notification?.userId}")
                    }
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
fun ThreadCommentMentionNotification(notification: NotificationsQuery.OnThreadCommentMentionNotification?, navController: NavController) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                        shape = CircleShape
                    )
                    .clickable {
                        navController.navigate("profile2/${notification?.userId}")
                    },
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current).data(notification?.user?.avatar?.medium)
                        .transformations(listOf(CircleCropTransformation()))
                        .build(),
                    contentDescription = "Follow Card",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RectangleShape),
                    contentScale = ContentScale.Crop,

                    )
            }

            Text(
                text = notification?.user?.name ?: "Unknown User",
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                modifier = Modifier
                    .clickable {
                        navController.navigate("profile2/${notification?.userId}")
                    }
            )
        }

        Text(
            text = notification?.context ?: "mentioned you in a thread",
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
fun ThreadCommentLikeNotification(notification: NotificationsQuery.OnThreadCommentLikeNotification?, navController: NavController) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                        shape = CircleShape
                    )
                    .clickable {
                        navController.navigate("profile2/${notification?.userId}")
                    },
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current).data(notification?.user?.avatar?.medium)
                        .transformations(listOf(CircleCropTransformation()))
                        .build(),
                    contentDescription = "Follow Card",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RectangleShape),
                    contentScale = ContentScale.Crop,

                    )
            }

            Text(
                text = notification?.user?.name ?: "Unknown User",
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                modifier = Modifier
                    .clickable {
                        navController.navigate("profile2/${notification?.userId}")
                    }
            )
        }

        Text(
            text = notification?.context ?: "liked your comment",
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
fun ThreadLikeNotification(notification: NotificationsQuery.OnThreadLikeNotification?, navController: NavController) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                        shape = CircleShape
                    )
                    .clickable {
                        navController.navigate("profile2/${notification?.userId}")
                    },
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current).data(notification?.user?.avatar?.medium)
                        .transformations(listOf(CircleCropTransformation()))
                        .build(),
                    contentDescription = "Follow Card",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RectangleShape),
                    contentScale = ContentScale.Crop,

                    )
            }

            Text(
                text = notification?.user?.name ?: "Unknown User",
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                modifier = Modifier
                    .clickable {
                        navController.navigate("profile2/${notification?.userId}")
                    }
            )
        }

        Text(
            text = notification?.context ?: "liked the thread",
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
fun ThreadCommentSubscribedNotification(notification: NotificationsQuery.OnThreadCommentSubscribedNotification?, navController: NavController) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                        shape = CircleShape
                    )
                    .clickable {
                        navController.navigate("profile2/${notification?.userId}")
                    },
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current).data(notification?.user?.avatar?.medium)
                        .transformations(listOf(CircleCropTransformation()))
                        .build(),
                    contentDescription = "Follow Card",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RectangleShape),
                    contentScale = ContentScale.Crop,

                    )
            }

            Text(
                text = notification?.user?.name ?: "Unknown User",
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                modifier = Modifier
                    .clickable {
                        navController.navigate("profile2/${notification?.userId}")
                    }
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
fun MediaMergeNotification(notification: NotificationsQuery.OnMediaMergeNotification?, navController: NavController) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = notification?.media?.title?.userPreferred.toString(),
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp
        )
        Text(
            text = notification?.context ?: "Media Merged",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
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

@Composable
fun MediaChangeContent(notification: NotificationsQuery.OnMediaDataChangeNotification) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = notification.media?.title?.userPreferred.toString(),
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
        notification?.onActivityMentionNotification != null -> Icons.Default.Person
        notification?.onRelatedMediaAdditionNotification != null -> Icons.Default.Add
        notification?.onThreadLikeNotification != null -> Icons.Default.ThumbUp
        notification?.onThreadCommentSubscribedNotification != null -> Icons.Default.Notifications
        notification?.onActivityReplySubscribedNotification != null -> Icons.Default.Notifications
        notification?.onActivityReplyLikeNotification != null -> Icons.Default.ThumbUp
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
        notification?.onRelatedMediaAdditionNotification != null -> Color(0xFF6A8CE7)
        notification?.onActivityMentionNotification != null -> Color(0xFF3145B4)
        notification?.onThreadLikeNotification != null -> Color(0xFF4CAF50)
        notification?.onThreadCommentSubscribedNotification != null -> Color(0xFF4CAF50)
        notification?.onActivityReplySubscribedNotification != null -> Color(0xFF4CAF50)
        notification?.onActivityReplyLikeNotification != null -> Color(0xFFE91E63)
        else -> Color(0xFF757575)
    }
}


fun getNotificationClick(notification: NotificationsQuery.Notification?, navController: NavController) {
    when {
        notification?.onAiringNotification != null -> navigateToAnimeDetails(navController = navController, mediaId = notification.onAiringNotification.animeId)
        notification?.onFollowingNotification != null -> navController.navigate("profile2/${notification.onFollowingNotification.userId}")
        notification?.onActivityMessageNotification != null -> notification.onActivityMessageNotification.createdAt
        notification?.onActivityReplyNotification != null -> notification.onActivityReplyNotification.createdAt
        notification?.onThreadCommentReplyNotification != null -> notification.onThreadCommentReplyNotification.createdAt
        notification?.onThreadCommentMentionNotification != null -> notification.onThreadCommentMentionNotification.createdAt
        notification?.onThreadCommentLikeNotification != null -> notification.onThreadCommentLikeNotification.createdAt
        notification?.onMediaDataChangeNotification != null -> navigateToAnimeDetails(navController = navController, mediaId = notification.onMediaDataChangeNotification.mediaId)
        notification?.onMediaMergeNotification != null -> navigateToAnimeDetails(navController = navController, mediaId = notification.onMediaMergeNotification.mediaId)
        notification?.onRelatedMediaAdditionNotification != null -> navigateToAnimeDetails(navController = navController, mediaId = notification.onRelatedMediaAdditionNotification.mediaId)
        notification?.onActivityLikeNotification != null -> notification.onActivityLikeNotification.createdAt
        notification?.onActivityMentionNotification != null -> notification.onActivityMentionNotification.createdAt
        notification?.onThreadLikeNotification != null -> Icons.Default.ThumbUp
        notification?.onThreadCommentSubscribedNotification != null -> Icons.Default.Notifications
        notification?.onActivityReplySubscribedNotification != null -> Icons.Default.Notifications
        notification?.onActivityReplyLikeNotification != null -> Icons.Default.ThumbUp
        else -> null
    }
}


fun getNotificationTitle(notification: NotificationsQuery.Notification?): String {
    return when {
        notification?.onAiringNotification != null -> "New Episode Available"
        notification?.onFollowingNotification != null -> "New Follower"
        notification?.onActivityMessageNotification != null -> "Activity Message"
        notification?.onActivityLikeNotification != null -> "Liked Activity"
        notification?.onActivityReplyNotification != null -> "Activity Reply"
        notification?.onThreadCommentReplyNotification != null -> "Thread Reply"
        notification?.onThreadCommentMentionNotification != null -> "Thread Mention"
        notification?.onThreadCommentLikeNotification != null -> "Comment Liked"
        notification?.onMediaDataChangeNotification != null -> "Media Updated"
        notification?.onMediaMergeNotification != null -> "Media Merged"
        notification?.onMediaDeletionNotification != null -> "Media Deleted"
        notification?.onRelatedMediaAdditionNotification != null -> "Media Added"
        notification?.onActivityMentionNotification != null -> "Activity Mention"
        notification?.onThreadLikeNotification != null -> "Thread Liked"
        notification?.onThreadCommentSubscribedNotification != null -> "Subscribed Thread Comment"
        notification?.onActivityReplySubscribedNotification != null -> "Subscribed Activity Reply"
        notification?.onActivityReplyLikeNotification != null -> "Liked Activity Reply"
        else -> "Notification"
    }
}

fun getNotificationId(notification: NotificationsQuery.Notification?): Int {
    return when {
        notification?.onAiringNotification != null -> notification.onAiringNotification.id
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
        notification?.onRelatedMediaAdditionNotification != null -> notification.onRelatedMediaAdditionNotification.id
        notification?.onThreadLikeNotification != null -> notification.onThreadLikeNotification.id
        notification?.onThreadCommentSubscribedNotification != null -> notification.onThreadCommentSubscribedNotification.id
        notification?.onActivityReplySubscribedNotification != null -> notification.onActivityReplySubscribedNotification.id
        notification?.onActivityReplyLikeNotification != null -> notification.onActivityReplyLikeNotification.id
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
        notification?.onActivityLikeNotification != null -> notification.onActivityLikeNotification.id
        notification?.onRelatedMediaAdditionNotification != null -> notification.onRelatedMediaAdditionNotification.createdAt
        notification?.onActivityMentionNotification != null -> notification.onActivityMentionNotification.createdAt
        notification?.onThreadLikeNotification != null -> notification.onThreadLikeNotification.createdAt
        notification?.onThreadCommentSubscribedNotification != null -> notification.onThreadCommentSubscribedNotification.createdAt
        notification?.onActivityReplySubscribedNotification != null -> notification.onActivityReplySubscribedNotification.createdAt
        notification?.onActivityReplyLikeNotification != null -> notification.onActivityReplyLikeNotification.createdAt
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