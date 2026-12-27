package com.example.myani.ui.activity

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.apollographql.apollo.ApolloClient
import com.example.myani.helper.LoadingScreen
import com.example.myani.helper.navigateToAnimeDetails
import com.example.myani.ui.ErrorScreen
import com.example.myani.ui.items.ActionPill
import com.example.myani.ui.items.AuthorLine
import com.example.myani.ui.items.CatalogGutter
import com.example.myani.ui.items.CatalogHeading
import com.example.myani.ui.items.FeatureShape
import com.example.myani.ui.items.LikePill
import com.example.myani.ui.items.PageFrame
import com.example.myani.ui.items.RichText
import com.example.myani.ui.moderation.BlockedNotice
import com.example.myani.ui.moderation.LocalModeration
import com.example.myani.ui.moderation.Reportable
import com.example.myani.ui.thread.CommentComposer
import com.example.myani.ui.thread.LockedLabel
import com.example.myani.ui.thread.ResizeForKeyboard
import com.example.myani.ui.thread.togglethreadCommentLike
import com.example.myani.utils.ANILIST_ACTIVITY_URL
import com.example.myani.utils.ContextUtils.openActionView
import com.example.type.LikeableType

@Composable
fun ActivityScreen(navController: NavController, apolloClient: ApolloClient, viewModel: ActivityViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var reply by rememberSaveable { mutableStateOf("") }
    val activity = state.activity
    val moderation = LocalModeration.current
    val replies = remember(state.replies, moderation) { state.replies.filterNot { moderation.hides(it.user?.id) } }
    val openProfile = { id: Int -> navController.navigate("profile2/$id") }

    ShowMessages(viewModel.messages)
    ResizeForKeyboard()

    var deletingActivity by rememberSaveable { mutableStateOf(false) }
    var deletingReply by rememberSaveable { mutableStateOf<Int?>(null) }
    val closeDelete = {
        deletingActivity = false
        deletingReply = null
        viewModel.clearDeleteError()
    }
    if (deletingActivity || deletingReply != null) ConfirmDelete(
        what = when {
            deletingReply != null -> "reply"
            activity?.recipient != null -> "message"
            else -> "activity"
        },
        isDeleting = state.isDeleting,
        error = state.deleteError,
        onDelete = {
            deletingReply?.let { viewModel.deleteReply(it, closeDelete) } ?: viewModel.deleteActivity {
                closeDelete()
                navController.popBackStack()
            }
        },
        onClose = closeDelete
    )

    PageFrame(
        label = if (activity?.recipient != null) "Message" else "Activity",
        onBack = { navController.popBackStack() },
        actions = {
            if (state.isOwn) IconButton(onClick = { deletingActivity = true }) {
                Icon(Icons.Outlined.Delete, "Delete", tint = MaterialTheme.colorScheme.onBackground)
            }
            IconButton(onClick = { context.openActionView("$ANILIST_ACTIVITY_URL${viewModel.activityId}") }) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, "Open on AniList",
                    tint = MaterialTheme.colorScheme.onBackground)
            }
        }
    ) {
        when {
            activity != null -> {
                val listState = rememberLazyListState()
                // Shows your reply once it's posted, but stays at the top when the page opens.
                var shown by rememberSaveable { mutableStateOf(replies.size) }
                LaunchedEffect(replies.size) {
                    if (replies.size > shown) listState.animateScrollToItem(replies.size + 1)
                    shown = replies.size
                }
                LazyColumn(
                    Modifier.fillMaxWidth().weight(1f),
                    state = listState,
                    contentPadding = PaddingValues(
                        start = CatalogGutter, end = CatalogGutter, top = 8.dp, bottom = 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        if (moderation.hides(activity.user?.id)) BlockedNotice(activity.user?.id, activity.user?.name)
                        else Post(activity, openProfile, { navigateToAnimeDetails(it, navController) }, viewModel::toggleLike)
                    }
                    item { RepliesHeading(replies.size, activity.locked) }
                    items(replies, key = { it.id }) { item ->
                        val own = state.viewerId != null && item.user?.id == state.viewerId
                        Reply(item, activity.report("reply"), apolloClient, openProfile, if (own) ({ deletingReply = item.id }) else null)
                    }
                }
                if (state.canReply) CommentComposer(
                    text = reply,
                    onTextChange = {
                        reply = it
                        if (state.postError != null) viewModel.clearPostError()
                    },
                    hint = "Write a reply…",
                    isPosting = state.isPosting,
                    error = state.postError,
                    onSend = { viewModel.reply(reply) { reply = "" } }
                )
            }
            state.error != null -> ErrorScreen(state.error, viewModel::load)
            else -> LoadingScreen()
        }
    }
}

@Composable
private fun Post(activity: ActivityItem, onProfile: (Int) -> Unit, onMedia: (Int) -> Unit, onLike: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        val sent = activity.recipient?.name?.let { "To $it  ·  " }.orEmpty()
        val private = if (activity.isPrivate) "  ·  Private" else ""
        AuthorLine(
            activity.user, sent + activityTime(activity.createdAt) + private, Modifier.fillMaxWidth(),
            activity.report(), onProfile
        )
        if (activity.text != null) RichText(activity.text) else ListUpdate(activity, onMedia)
        ActivityLike(activity, onLike)
    }
}

@Composable
private fun RepliesHeading(count: Int, locked: Boolean) {
    Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            CatalogHeading("Replies")
            Text(
                "$count", Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.titleMedium
            )
            if (locked) LockedLabel()
        }
        if (count == 0) Text("No replies yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ConfirmDelete(
    what: String,
    isDeleting: Boolean,
    error: String?,
    onDelete: () -> Unit,
    onClose: () -> Unit
) = AlertDialog(
    onDismissRequest = { if (!isDeleting) onClose() },
    title = { Text("Delete this $what?") },
    text = {
        Text(
            error ?: "It will be removed from AniList. This can’t be undone.",
            color = if (error != null) MaterialTheme.colorScheme.error else Color.Unspecified
        )
    },
    confirmButton = {
        TextButton(onClick = onDelete, enabled = !isDeleting) {
            Text(
                if (isDeleting) "Deleting…" else "Delete",
                color = if (isDeleting) Color.Unspecified else MaterialTheme.colorScheme.error
            )
        }
    },
    dismissButton = { TextButton(onClick = onClose, enabled = !isDeleting) { Text("Cancel") } }
)

@Composable
private fun Reply(
    reply: ActivityReply,
    report: Reportable,
    client: ApolloClient,
    onProfile: (Int) -> Unit,
    onDelete: (() -> Unit)?
) {
    Column(
        Modifier.fillMaxWidth().clip(FeatureShape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AuthorLine(reply.user, activityTime(reply.createdAt), Modifier.fillMaxWidth(), report, onProfile)
        RichText(reply.text, style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LikePill(reply.id, reply.liked, reply.likes) {
                togglethreadCommentLike(client, reply.id, LikeableType.ACTIVITY_REPLY)
            }
            if (onDelete != null) ActionPill(Icons.Outlined.Delete, "Delete", null, onClick = onDelete)
        }
    }
}
