package com.example.myani.ui.activity

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.myani.helper.LoadingScreen
import com.example.myani.helper.navigateToAnimeDetails
import com.example.myani.ui.EmptyListMessage
import com.example.myani.ui.ErrorScreen
import com.example.myani.ui.adult.LocalAdultContent
import com.example.myani.ui.items.ActionPill
import com.example.myani.ui.items.Artwork
import com.example.myani.ui.items.AuthorLine
import com.example.myani.ui.items.BackToTop
import com.example.myani.ui.items.CatalogGutter
import com.example.myani.ui.items.FeatureShape
import com.example.myani.ui.items.PageAction
import com.example.myani.ui.items.PageFrame
import com.example.myani.ui.items.plainPreview
import com.example.myani.ui.items.usable
import com.example.myani.ui.media.review.formatCount
import com.example.myani.ui.moderation.LocalModeration
import com.example.myani.ui.moderation.Reportable
import com.example.myani.ui.theme.appColors
import com.example.myani.utils.ANILIST_ACTIVITY_URL
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

@Composable
fun ActivityFeedScreen(navController: NavController, viewModel: ActivityFeedViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ShowMessages(viewModel.messages)
    val write = statusWriter(state, viewModel)
    ActivityFeedContent(
        state,
        onWrite = write,
        onBack = { navController.popBackStack() },
        onTab = viewModel::select,
        onRefresh = viewModel::refresh,
        onLoadMore = viewModel::loadMore,
        onLike = viewModel::toggleLike,
        onOpen = { navController.navigate("activity/$it") },
        onProfile = { navController.navigate("profile2/$it") },
        onMedia = { navigateToAnimeDetails(it, navController) }
    )
}

/** The dialog for writing a status. Returns what opens it. */
@Composable
internal fun statusWriter(state: FeedState, viewModel: ActivityFeedViewModel): () -> Unit {
    // Closing the dialog keeps what was written until it is posted.
    var writing by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf("") }
    if (writing) WriteStatus(
        text = draft,
        onTextChange = {
            draft = it
            if (state.postError != null) viewModel.clearPostError()
        },
        isPosting = state.isPosting,
        error = state.postError,
        onPost = {
            viewModel.post(draft) {
                draft = ""
                writing = false
            }
        },
        onClose = { writing = false }
    )
    return { writing = true }
}

@Composable
internal fun ShowMessages(messages: Flow<String>) {
    val context = LocalContext.current
    LaunchedEffect(messages) {
        messages.collect { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ActivityFeedContent(
    state: FeedState,
    onWrite: () -> Unit,
    onBack: () -> Unit,
    onTab: (FeedTab) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onLike: (Int) -> Unit,
    onOpen: (Int) -> Unit,
    onProfile: (Int) -> Unit,
    onMedia: (Int) -> Unit
) {
    val feed = state.feed.withoutBlocked()
    val items = feed.items
    // Each tab keeps its own scroll position.
    val scrollPositions = rememberSaveableStateHolder()
    PageFrame("Activity", onBack, {
        if (state.canPost) IconButton(onClick = onWrite) {
            Icon(Icons.Outlined.Edit, "Write a status", tint = MaterialTheme.colorScheme.onBackground)
        }
    }) {
        FeedTabs(state, onTab)
        when {
            items == null && feed.error != null -> ErrorScreen(feed.error, onLoadMore)
            items == null -> LoadingScreen()
            else -> scrollPositions.SaveableStateProvider(state.tab.name) {
                PullToRefreshBox(feed.isRefreshing, onRefresh, Modifier.fillMaxSize()) {
                    FeedList(feed, items, state.tab, onLoadMore, onLike, onOpen, onProfile, onMedia)
                }
            }
        }
    }
}

/** Following or Global. Nothing when there is nothing to choose. */
@Composable
internal fun FeedTabs(state: FeedState, onTab: (FeedTab) -> Unit) {
    if (state.tabs.isNotEmpty()) Row(
        Modifier.padding(horizontal = CatalogGutter),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        state.tabs.forEach { tab ->
            FilterChip(
                selected = tab == state.tab,
                onClick = { onTab(tab) },
                label = { Text(if (tab == FeedTab.FOLLOWING) "Following" else "Global") }
            )
        }
    }
}

internal fun emptyFeedMessage(tab: FeedTab) =
    if (tab == FeedTab.FOLLOWING) "Nothing yet. Follow people to see what they watch and read."
    else "No activity to show"

@Composable
private fun WriteStatus(
    text: String,
    onTextChange: (String) -> Unit,
    isPosting: Boolean,
    error: String?,
    onPost: () -> Unit,
    onClose: () -> Unit
) {
    val focus = remember { FocusRequester() }
    AlertDialog(
        onDismissRequest = { if (!isPosting) onClose() },
        title = { Text("Write a status") },
        text = {
            LaunchedEffect(Unit) { focus.requestFocus() }
            OutlinedTextField(
                value = text, onValueChange = onTextChange, enabled = !isPosting,
                modifier = Modifier.fillMaxWidth().focusRequester(focus), minLines = 3, maxLines = 8,
                isError = error != null,
                supportingText = { Text(error ?: "Anyone on AniList can see this.") }
            )
        },
        confirmButton = {
            TextButton(onClick = onPost, enabled = text.isNotBlank() && !isPosting) {
                Text(if (isPosting) "Posting…" else "Post")
            }
        },
        dismissButton = { TextButton(onClick = onClose, enabled = !isPosting) { Text("Cancel") } }
    )
}

@Composable
private fun FeedList(
    feed: Feed,
    items: List<ActivityItem>,
    tab: FeedTab,
    onLoadMore: () -> Unit,
    onLike: (Int) -> Unit,
    onOpen: (Int) -> Unit,
    onProfile: (Int) -> Unit,
    onMedia: (Int) -> Unit
) {
    val listState = rememberLazyListState()
    // Otherwise the list stays at the activity that used to be first, with the new ones hidden above it.
    var seen by rememberSaveable { mutableIntStateOf(feed.newOnTop) }
    LaunchedEffect(feed.newOnTop) {
        if (seen != feed.newOnTop) listState.scrollToItem(0)
        seen = feed.newOnTop
    }
    LoadMoreNearEnd(feed, listState, onLoadMore = onLoadMore)
    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(start = CatalogGutter, end = CatalogGutter, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (items.isEmpty()) item {
                EmptyListMessage(emptyFeedMessage(tab))
            }
            items(items, key = { it.id }) { activity ->
                ActivityCard(activity, onLike, onOpen, onMedia, onProfile)
            }
            feedEnd(feed, onLoadMore)
        }
        BackToTop(listState)
    }
}

/** The feed as it is shown, without the people you blocked. */
@Composable
internal fun Feed.withoutBlocked(): Feed {
    val moderation = LocalModeration.current
    return remember(this, moderation) { copy(items = items?.filterNot { moderation.hides(it.user?.id) }) }
}

/** Where to report an activity, or a reply to it. */
internal fun ActivityItem.report(what: String = if (recipient != null) "message" else "post") =
    Reportable(what, "$ANILIST_ACTIVITY_URL$id")

/** Asks for the next page once the end of [feed], which starts after [itemsBefore] other items, is near. */
@Composable
internal fun LoadMoreNearEnd(feed: Feed, listState: LazyListState, itemsBefore: Int = 0, onLoadMore: () -> Unit) {
    LaunchedEffect(feed, itemsBefore) {
        if (!feed.hasMore || !feed.autoLoad || feed.isLoading || feed.error != null) return@LaunchedEffect
        snapshotFlow {
            val info = listState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            // Until the page that just arrived is laid out, the old end would ask for another one.
            info.totalItemsCount >= itemsBefore + (feed.items?.size ?: 0) &&
                // The first page waits until the feed itself comes into view.
                last >= if (feed.items == null) itemsBefore else info.totalItemsCount - 4
        }.first { it }
        onLoadMore()
    }
}

/** What comes after the last activity: a spinner, a retry button or nothing. */
internal fun LazyListScope.feedEnd(feed: Feed, onLoadMore: () -> Unit) {
    if (feed.items?.isEmpty() == true && !feed.hasMore) return
    if (feed.isLoading && !feed.isRefreshing || feed.error != null || (feed.hasMore && !feed.autoLoad)) {
        item(key = "more") {
            PageAction(
                feed.isLoading, feed.error != null, onLoadMore,
                Modifier.fillMaxWidth().padding(vertical = 12.dp)
            )
        }
    }
}

/** Without [onProfile] the author is left out, for a page where everything is by the same person. */
@Composable
internal fun ActivityCard(
    activity: ActivityItem,
    onLike: (Int) -> Unit,
    onOpen: (Int) -> Unit,
    onMedia: (Int) -> Unit,
    onProfile: ((Int) -> Unit)?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier.fillMaxWidth().clip(FeatureShape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .clickable(onClickLabel = "Open activity") { onOpen(activity.id) }
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (onProfile != null) {
            AuthorLine(
                activity.user, activityTime(activity.createdAt), Modifier.fillMaxWidth(), activity.report(), onProfile
            )
        }
        if (activity.text != null) Text(
            // The full post, with its images and spoilers, is on the activity's own page.
            remember(activity.text) { activity.text.plainPreview() }.ifEmpty { "Image or video" },
            color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.bodyLarge,
            maxLines = 6, overflow = TextOverflow.Ellipsis
        ) else ListUpdate(activity, onMedia)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            ActivityLike(activity) { onLike(activity.id) }
            ActionPill(Icons.Outlined.ChatBubbleOutline, formatCount(activity.replies), "Replies") {
                onOpen(activity.id)
            }
            if (onProfile == null) Text(
                activityTime(activity.createdAt), Modifier.weight(1f), textAlign = TextAlign.End,
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

/** "Watched episode 5 of" and the title, with its cover. Tapping it opens the title. */
@Composable
internal fun ListUpdate(activity: ActivityItem, onMedia: (Int) -> Unit) {
    val media = activity.media
    val title = media?.title ?: "a title that was removed"
    val cover = media?.cover.takeIf { media?.adult != true || LocalAdultContent.current.allowed }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
            .clickable(enabled = media != null, onClickLabel = "Open title") { media?.let { onMedia(it.id) } },
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Artwork(cover.usable(), title, Modifier.size(width = 52.dp, height = 74.dp).clip(RoundedCornerShape(10.dp)))
        Text(
            buildAnnotatedString {
                append(activity.action.orEmpty())
                append(' ')
                withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)) {
                    append(title)
                }
            },
            Modifier.weight(1f), color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.bodyLarge, maxLines = 4, overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun ActivityLike(activity: ActivityItem, onLike: () -> Unit) = ActionPill(
    if (activity.liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
    formatCount(activity.likes),
    if (activity.liked) "Unlike" else "Like",
    iconTint = if (activity.liked) MaterialTheme.appColors.favorite else null,
    onClick = onLike
)
