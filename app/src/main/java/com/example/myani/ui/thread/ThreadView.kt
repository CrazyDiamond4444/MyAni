package com.example.myani.ui.thread

import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.ToggleLikeMutation
import com.example.myani.data.response.Comment
import com.example.myani.data.response.ThreadDetail
import com.example.myani.ui.ErrorScreen
import com.example.myani.ui.items.*
import com.example.myani.ui.moderation.BlockedNotice
import com.example.myani.ui.moderation.LocalModeration
import com.example.myani.ui.moderation.Reportable
import com.example.myani.ui.moderation.without
import com.example.myani.utils.ANILIST_THREAD_URL
import com.example.myani.utils.ContextUtils.openActionView
import com.example.type.LikeableType

@Composable
fun ThreadView(
    threadId: Int,
    viewModel: ThreadViewModel,
    navController: NavController,
    apolloClient: ApolloClient
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val thread = uiState.thread

    LaunchedEffect(threadId) { viewModel.fetchThread(threadId) }

    ResizeForKeyboard()

    var commentText by rememberSaveable(threadId) { mutableStateOf("") }
    var replyingTo by remember(threadId) { mutableStateOf<Comment?>(null) }

    PageFrame(
        label = "Thread",
        onBack = { navController.popBackStack() },
        actions = {
            IconButton(onClick = { context.openActionView("$ANILIST_THREAD_URL$threadId") }) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, "Open on AniList",
                    tint = MaterialTheme.colorScheme.onBackground)
            }
        }
    ) {
        when {
            thread != null -> {
                ThreadContent(
                    apolloClient = apolloClient,
                    thread = thread,
                    comments = uiState.comments?.comments.orEmpty(),
                    totalComments = uiState.comments?.pageInfo?.total,
                    error = uiState.error,
                    hasMoreComments = uiState.hasMoreComments,
                    isLoadingMoreComments = uiState.isLoadingMoreComments,
                    loadMoreError = uiState.loadMoreCommentsError,
                    onLoadMore = { viewModel.loadMoreComments(threadId) },
                    onProfile = { navController.navigate("profile2/$it") },
                    onReply = if (thread.isLocked == true) null else { comment -> replyingTo = comment },
                    modifier = Modifier.weight(1f)
                )
                if (thread.isLocked != true) CommentComposer(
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
            uiState.error != null || threadId <= 0 ->
                ErrorScreen(uiState.error) { viewModel.fetchThread(threadId) }
            else -> PageAction(loading = true, failed = false, onLoad = {}, modifier = Modifier.fillMaxSize())
        }
    }
}

/** For pages that make room for the keyboard themselves; by default the window would slide up as well. */
@Composable
internal fun ResizeForKeyboard() {
    val window = LocalActivity.current?.window
    DisposableEffect(window) {
        val before = window?.attributes?.softInputMode
        window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        onDispose { before?.let { window.setSoftInputMode(it) } }
    }
}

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
    onProfile: (Int) -> Unit,
    onReply: ((Comment) -> Unit)?,
    modifier: Modifier
) {
    val listState = rememberLazyListState()
    val moderation = LocalModeration.current
    val shown = remember(comments, moderation) { comments.without(moderation::hides) }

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
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = CatalogGutter, end = CatalogGutter, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            if (moderation.hides(thread.user?.id)) BlockedNotice(thread.user?.id, thread.user?.name)
            else ThreadPost(apolloClient, thread, onProfile)
        }
        item {
            Row(
                Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CatalogHeading("Comments")
                Text(
                    "${totalComments?.takeIf { it > 0 } ?: comments.size}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.weight(1f))
                if (thread.isLocked == true) LockedLabel()
            }
        }
        error?.let {
            item { Text(it, color = MaterialTheme.colorScheme.error) }
        }
        if (comments.isEmpty() && error == null) item {
            Text("No comments yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        items(shown, key = Comment::id) { comment ->
            Column(
                Modifier.fillMaxWidth().clip(FeatureShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp)
            ) { CommentTree(apolloClient, thread.id, comment, 0, onProfile, onReply) }
        }
        if (isLoadingMoreComments || (loadMoreError != null && hasMoreComments)) item(key = "more") {
            PageAction(isLoadingMoreComments, loadMoreError != null, onLoadMore,
                Modifier.fillMaxWidth().padding(vertical = 12.dp))
        }
    }
}

@Composable
private fun ThreadPost(apolloClient: ApolloClient, thread: ThreadDetail, onProfile: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        thread.title.usable()?.let {
            Text(
                it, color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.6).sp
            )
        }
        AuthorLine(
            thread.user, thread.createdAt?.let { postedOn(it) }, Modifier.fillMaxWidth(),
            Reportable("thread", "$ANILIST_THREAD_URL${thread.id}"), onProfile
        )
        RichText(thread.body.orEmpty())
        thread.id?.let { id ->
            LikePill(id, thread.isLiked == true, thread.likesCount ?: 0) {
                togglethreadCommentLike(apolloClient, id)
            }
        }
    }
}

@Composable
internal fun LockedLabel() {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Lock, null, Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Locked", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
    }
}

/** A comment and its replies. Replies sit in the same card, set off by a line on the left. */
@Composable
private fun CommentTree(
    apolloClient: ApolloClient,
    threadId: Int?,
    comment: Comment,
    depth: Int,
    onProfile: (Int) -> Unit,
    onReply: ((Comment) -> Unit)?
) {
    // Only still here because someone else replied to it.
    if (LocalModeration.current.hides(comment.user.id)) Text(
        "Comment by someone you blocked", color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium
    ) else Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AuthorLine(
            comment.user, comment.createdAt?.let { postedOn(it) }, Modifier.fillMaxWidth(),
            Reportable("comment", "$ANILIST_THREAD_URL$threadId/comment/${comment.id}"), onProfile
        )
        RichText(comment.comment.orEmpty(), style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            LikePill(comment.id, comment.isLiked == true, comment.likeCount ?: 0) {
                togglethreadCommentLike(apolloClient, comment.id, LikeableType.THREAD_COMMENT)
            }
            if (comment.isLocked == true) LockedLabel()
            else if (onReply != null) ActionPill(Icons.AutoMirrored.Filled.Reply, "Reply", null) { onReply(comment) }
        }
    }
    val line = MaterialTheme.colorScheme.outlineVariant
    comment.childComments.forEach { child ->
        // Deep replies stop moving right, so the text keeps a readable width.
        val nested = if (depth < 3) Modifier
            .drawBehind {
                val x = 1.dp.toPx()
                drawLine(line, Offset(x, 0f), Offset(x, size.height), strokeWidth = 2.dp.toPx())
            }
            .padding(start = 14.dp) else Modifier
        Column(Modifier.padding(top = 14.dp).then(nested)) {
            CommentTree(apolloClient, threadId, child, depth + 1, onProfile, onReply)
        }
    }
}

@Composable
internal fun CommentComposer(
    text: String,
    onTextChange: (String) -> Unit,
    isPosting: Boolean,
    error: String?,
    onSend: () -> Unit,
    replyingTo: Comment? = null,
    onCancelReply: () -> Unit = {},
    hint: String = if (replyingTo != null) "Write a reply…" else "Write a comment…"
) {
    val colors = MaterialTheme.colorScheme
    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.65f))
    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)) {
        replyingTo?.let {
            Row(
                Modifier.padding(start = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.AutoMirrored.Filled.Reply, null, Modifier.size(16.dp), tint = colors.primary)
                Text(
                    "Replying to ${it.user.name}", Modifier.weight(1f), color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                IconButton(onClick = onCancelReply) {
                    Icon(Icons.Filled.Close, "Cancel reply", Modifier.size(18.dp), tint = colors.onSurfaceVariant)
                }
            }
        }
        error?.let {
            Text(it, Modifier.padding(start = 8.dp, bottom = 6.dp), color = colors.error,
                style = MaterialTheme.typography.labelMedium)
        }
        TextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(hint) },
            enabled = !isPosting,
            maxLines = 5,
            shape = RoundedCornerShape(28.dp),
            colors = TextFieldDefaults.colors(
                focusedTextColor = colors.onBackground, unfocusedTextColor = colors.onBackground,
                focusedContainerColor = colors.surfaceContainer, unfocusedContainerColor = colors.surfaceContainer,
                disabledContainerColor = colors.surfaceContainer,
                focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            ),
            trailingIcon = {
                if (isPosting) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                else IconButton(onClick = onSend, enabled = text.isNotBlank()) {
                    Icon(Icons.AutoMirrored.Filled.Send, "Send",
                        tint = if (text.isNotBlank()) colors.primary else colors.onSurfaceVariant)
                }
            }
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
