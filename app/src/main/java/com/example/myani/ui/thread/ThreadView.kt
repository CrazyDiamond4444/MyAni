package com.example.myani.ui.thread

import androidx.compose.material3.MaterialTheme
import com.example.myani.ui.theme.appColors
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.ToggleLikeMutation
import com.example.myani.data.response.Comment
import com.example.myani.data.response.ThreadDetail
import com.example.myani.helper.FullscreenImageViewer
import com.example.myani.helper.LinkDirectDialog
import com.example.myani.helper.provideMarkDownTextStyle
import com.example.myani.ui.ErrorScreen
import com.example.myani.ui.character.SpoilerDialog
import com.example.myani.ui.media.HeaderInfo
import com.example.myani.ui.media.review.formatCount
import com.example.myani.ui.media.review.formatCreatedAt
import com.example.myani.utils.ANILIST_THREAD_URL
import com.example.myani.utils.ContextUtils.openActionView
import com.example.myani.utils.MarkDownUtils.formatCompatibleMarkdown
import com.example.myani.utils.MarkDownUtils.onMarkdownLinkClicked
import com.example.type.LikeableType
import dev.jeziellago.compose.markdowntext.MarkdownText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThreadView(
    threadId: Int,
    viewModel: ThreadViewModel,
    navController: NavController,
    apolloClient: ApolloClient
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(threadId) { viewModel.fetchThread(threadId) }

    var spoilerText by remember { mutableStateOf<String?>(null) }
    var imageUrl by remember { mutableStateOf<String?>(null) }
    var externalLink by remember { mutableStateOf<String?>(null) }

    spoilerText?.let { SpoilerDialog(it) { spoilerText = null } }
    imageUrl?.let { FullscreenImageViewer(it) { imageUrl = null } }
    externalLink?.let { LinkDirectDialog(it) { externalLink = null } }

    var commentText by rememberSaveable(threadId) { mutableStateOf("") }
    var replyingTo by remember(threadId) { mutableStateOf<Comment?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    when (uiState.isLoading) {
                        true -> Text("Loading")
                        false -> Text("${uiState.thread?.user?.name}'s Thread")
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = MaterialTheme.colorScheme.onBackground)
                    }
                },
                actions = {
                    IconButton(onClick = { context.openActionView("$ANILIST_THREAD_URL$threadId") }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, "Open on AniList")
                    }
                }
            )
        },
        bottomBar = {
            if (uiState.thread != null && uiState.thread?.isLocked != true) {
                CommentComposer(
                    text = commentText,
                    onTextChange = {
                        commentText = it
                        if (uiState.postCommentError != null) viewModel.clearPostCommentError()
                    },
                    replyingTo = replyingTo,
                    onCancelReply = { replyingTo = null },
                    isPosting = uiState.isPostingComment,
                    error = uiState.postCommentError,
                    onSend = {
                        viewModel.postComment(threadId, commentText, replyingTo?.id) {
                            commentText = ""
                            replyingTo = null
                        }
                    }
                )
            }
        }
    ) { padding ->
        when {
            threadId > 0 && uiState.thread == null && uiState.error == null -> Loading(Modifier.padding(padding))
            uiState.thread == null -> Box(Modifier
                .fillMaxSize()
                .padding(padding)) { ErrorScreen(uiState.error) { viewModel.fetchThread(threadId) } }
            else -> ThreadContent(
                thread = uiState.thread!!,
                comments = uiState.comments?.comments.orEmpty(),
                totalComments = uiState.comments?.pageInfo?.total,
                error = uiState.error,
                hasMoreComments = uiState.hasMoreComments,
                isLoadingMoreComments = uiState.isLoadingMoreComments,
                loadMoreError = uiState.loadMoreCommentsError,
                onLoadMore = { viewModel.loadMoreComments(threadId) },
                navController = navController,
                modifier = Modifier.padding(padding),
                onSpoiler = { spoilerText = it },
                onImage = { imageUrl = it },
                onLink = { externalLink = it },
                onReply = if (uiState.thread?.isLocked == true) null else { comment -> replyingTo = comment },
                apolloClient = apolloClient
            )
        }
    }
}

@Composable
private fun Loading(modifier: Modifier = Modifier) = Box(
    modifier.fillMaxSize(), contentAlignment = Alignment.Center
) { CircularProgressIndicator() }

@Composable
private fun ThreadContent(
    apolloClient: ApolloClient,
    thread: ThreadDetail,
    comments: List<Comment>,
    totalComments: Int?,
    error: String?,
    hasMoreComments: Boolean,
    isLoadingMoreComments: Boolean,
    loadMoreError: String?,
    onLoadMore: () -> Unit,
    navController: NavController,
    modifier: Modifier,
    onSpoiler: (String) -> Unit,
    onImage: (String) -> Unit,
    onLink: (String) -> Unit,
    onReply: ((Comment) -> Unit)?
) {
    val listState = rememberLazyListState()

    // Request the next page once the user scrolls within a few items of the end.
    // A failed load isn't retried automatically; the footer offers a retry instead.
    val nearEnd by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: return@derivedStateOf false
            lastVisible >= info.totalItemsCount - 3
        }
    }
    LaunchedEffect(nearEnd, hasMoreComments, comments.size) {
        if (nearEnd && hasMoreComments && loadMoreError == null) onLoadMore()
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ThreadCard(apolloClient, thread, navController, onSpoiler, onImage, onLink)
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.ChatBubbleOutline, null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Comments (${totalComments?.takeIf { it > 0 } ?: comments.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        error?.let {
            item { Text(it, color = MaterialTheme.colorScheme.error) }
        }
        if (comments.isEmpty() && error == null) {
            item {
                Text(
                    "No comments yet.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            }
        } else {
            items(comments, key = Comment::id) { comment ->
                CommentTree(
                    apolloClient, comment, navController,
                    onSpoiler = onSpoiler, onImage = onImage, onLink = onLink, onReply = onReply
                )
            }
        }
        if (isLoadingMoreComments) {
            item(key = "loading_more") {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 2.5.dp) }
            }
        } else if (loadMoreError != null && hasMoreComments) {
            item(key = "load_more_error") {
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(loadMoreError, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = onLoadMore) { Text("Retry") }
                }
            }
        }
    }
}

@Composable
private fun ThreadCard(
    apolloClient: ApolloClient,
    thread: ThreadDetail,
    navController: NavController,
    onSpoiler: (String) -> Unit,
    onImage: (String) -> Unit,
    onLink: (String) -> Unit
) {
    ContentCard {
        UserHeader(
            thread.user?.name,
            thread.user?.avatar?.large ?: thread.user?.avatar?.medium,
            thread.createdAt,
            thread.user?.id,
            navController
        )
        HorizontalDivider(
            Modifier.padding(vertical = 14.dp),
            color = MaterialTheme.colorScheme.outlineVariant
        )
        ThreadMarkdown(thread.body.orEmpty(), onSpoiler, onImage, onLink)
        Spacer(Modifier.height(14.dp))
        LikeInfoThread(apolloClient, thread.id!!, thread.likesCount ?: 0, thread.isLiked == true)
    }
}

@Composable
private fun ContentCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceContainer),
        elevation = CardDefaults.cardElevation(0.dp)
    ) { Column(Modifier.padding(16.dp), content = content) }
}

@Composable
private fun CommentTree(
    apolloClient: ApolloClient,
    comment: Comment,
    navController: NavController,
    depth: Int = 0,
    onSpoiler: (String) -> Unit,
    onImage: (String) -> Unit,
    onLink: (String) -> Unit,
    onReply: ((Comment) -> Unit)?
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(start = (depth.coerceAtMost(3) * 14).dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (depth > 0) Modifier.border(
                        1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)
                    ) else Modifier
                ),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                if (depth == 0) MaterialTheme.colorScheme.surfaceContainer
                else MaterialTheme.colorScheme.surfaceContainerLow
            ),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(Modifier.padding(14.dp)) {
                UserHeader(
                    comment.user.name,
                    comment.user.avatar?.large ?: comment.user.avatar?.medium,
                    comment.createdAt,
                    comment.user.id,
                    navController,
                    compact = true
                )
                Spacer(Modifier.height(12.dp))
                ThreadMarkdown(comment.comment.orEmpty(), onSpoiler, onImage, onLink)
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LikeInfoComment(apolloClient, comment.id, comment.likeCount ?: 0, comment.isLiked == true)
                    if (onReply != null && comment.isLocked != true) {
                        Spacer(Modifier.width(16.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onReply(comment) }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Reply, null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "Reply",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (comment.isLocked == true) {
                        Spacer(Modifier.width(12.dp))
                        Icon(
                            Icons.Default.Lock, "Locked",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "Locked",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        comment.childComments.forEach { child ->
            Spacer(Modifier.height(8.dp))
            CommentTree(apolloClient, child, navController, depth + 1, onSpoiler, onImage, onLink, onReply)
        }
    }
}

@Composable
private fun CommentComposer(
    text: String,
    onTextChange: (String) -> Unit,
    replyingTo: Comment?,
    onCancelReply: () -> Unit,
    isPosting: Boolean,
    error: String?,
    onSend: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 2.dp
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            replyingTo?.let {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.AutoMirrored.Filled.Reply, null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Replying to ${it.user.name}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onCancelReply, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, "Cancel reply", modifier = Modifier.size(16.dp))
                    }
                }
            }
            error?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = text,
                    onValueChange = onTextChange,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(if (replyingTo != null) "Write a reply..." else "Write a comment...") },
                    enabled = !isPosting,
                    maxLines = 5,
                    shape = RoundedCornerShape(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                if (isPosting) {
                    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                    }
                } else {
                    IconButton(onClick = onSend, enabled = text.isNotBlank()) {
                        Icon(
                            Icons.AutoMirrored.Filled.Send, "Send",
                            tint = if (text.isNotBlank()) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UserHeader(
    name: String?,
    avatar: String?,
    createdAt: Int?,
    userId: Int?,
    navController: NavController,
    compact: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (userId != null) Modifier.clickable { navController.navigate("profile2/$userId") }
            else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = avatar,
            contentDescription = "User avatar",
            modifier = Modifier
                .size(if (compact) 40.dp else 52.dp)
                .clip(CircleShape)
                .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape),
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                name ?: "Unknown user",
                style = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            createdAt?.let {
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.DateRange, null,
                        modifier = Modifier.size(13.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        formatCreatedAt(it),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ThreadMarkdown(
    text: String,
    onSpoiler: (String) -> Unit,
    onImage: (String) -> Unit,
    onLink: (String) -> Unit
) {
    MarkdownText(
        markdown = text.formatCompatibleMarkdown(),
        linkColor = MaterialTheme.colorScheme.primary,
        linkifyMask = 0,
        onLinkClicked = { link ->
            link.onMarkdownLinkClicked(
                onImageClicked = onImage,
                onSpoilerClicked = onSpoiler,
                onLinkClicked = onLink
            )
        },
        style = provideMarkDownTextStyle(MaterialTheme.colorScheme.onSurface)
    )
}

@Composable
private fun LikeInfoThread(apolloClient: ApolloClient, id: Int, count: Int, isLiked: Boolean) {

    var isFavorite by remember { mutableStateOf(isLiked) }

    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = {
                CoroutineScope(Dispatchers.IO).launch {
                    if (togglethreadCommentLike(apolloClient, id)) isFavorite = !isFavorite!!
                }
            },
            modifier = Modifier.size(18.dp)
        ) {
            Icon(
                Icons.Default.Favorite, null,
                tint = if (isFavorite == true) MaterialTheme.appColors.favorite else MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(17.dp)
            )
        }
        Spacer(Modifier.width(5.dp))
        Text(
            formatCount(count),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun LikeInfoComment(apolloClient: ApolloClient, id: Int, count: Int, isLiked: Boolean) {
    var isFavorite by remember { mutableStateOf(isLiked) }

    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = {
                CoroutineScope(Dispatchers.IO).launch {
                    if (togglethreadCommentLike(
                            apolloClient,
                            id,
                            type = LikeableType.THREAD_COMMENT
                        )
                    ) isFavorite = !isFavorite!!
                }
            },
            modifier = Modifier.size(18.dp)
        ) {
            Icon(
                Icons.Default.Favorite, null,
                tint = if (isFavorite == true) MaterialTheme.appColors.favorite else MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(17.dp)
            )
        }
        Spacer(Modifier.width(5.dp))
        Text(
            formatCount(count),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

suspend fun togglethreadCommentLike(apolloClient: ApolloClient, threadId: Int, type: LikeableType = LikeableType.THREAD): Boolean {
    val response = apolloClient.mutation(
        ToggleLikeMutation(
            Optional.present(type),
            Optional.presentIfNotNull(threadId)
        )
    ).execute()
    return !response.hasErrors() && response.data != null
}