package com.example.myani.ui.media.review

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.apollographql.apollo.ApolloClient
import com.example.myani.data.response.MediaReviewEdge
import com.example.myani.data.response.MediaThread
import com.example.myani.helper.LikeDiscussion
import com.example.myani.ui.ErrorScreen
import com.example.myani.ui.items.*
import com.example.myani.ui.moderation.LocalModeration
import com.example.myani.ui.moderation.ModerationMenu
import com.example.myani.ui.moderation.Reportable
import com.example.myani.utils.ANILIST_REVIEW_URL
import com.example.myani.utils.ANILIST_THREAD_URL
import com.example.type.ReviewSort
import com.example.type.ThreadSort

private val reviewSorts = listOf(
    "Newest" to ReviewSort.CREATED_AT_DESC,
    "Oldest" to ReviewSort.CREATED_AT,
    "Highest score" to ReviewSort.SCORE_DESC,
    "Lowest score" to ReviewSort.SCORE,
    "Most helpful" to ReviewSort.RATING_DESC,
    "Least helpful" to ReviewSort.RATING
)

private val threadSorts = listOf(
    "Newest" to ThreadSort.CREATED_AT_DESC,
    "Oldest" to ThreadSort.CREATED_AT,
    "Latest reply" to ThreadSort.REPLIED_AT_DESC,
    "Oldest reply" to ThreadSort.REPLIED_AT,
    "Most viewed" to ThreadSort.VIEW_COUNT_DESC,
    "Least viewed" to ThreadSort.VIEW_COUNT
)

@Composable
fun ReviewsSection(
    viewModel: MediaReviewViewModel,
    animeId: Int,
    apolloClient: ApolloClient,
    navController: NavController
) {
    var showReviews by rememberSaveable { mutableStateOf(true) }
    var reviewSort by rememberSaveable { mutableIntStateOf(0) }
    var threadSort by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(animeId) { viewModel.loadMediaIfNeeded(animeId) }

    val reviews by viewModel.mediaReviews.collectAsStateWithLifecycle()
    val reviewsLoading by viewModel.isReviewLoading.collectAsStateWithLifecycle()
    val reviewsError by viewModel.ReviewError.collectAsStateWithLifecycle()
    val moreReviews by viewModel.hasNextPage.collectAsStateWithLifecycle()

    val threads by viewModel.mediaDiscussions.collectAsStateWithLifecycle()
    val threadsLoading by viewModel.isDiscussionLoading.collectAsStateWithLifecycle()
    val threadsError by viewModel.discussionError.collectAsStateWithLifecycle()
    val moreThreads by viewModel.hasNextDiscussionPage.collectAsStateWithLifecycle()

    val openProfile: (Int) -> Unit = { navController.navigate("profile2/$it") }

    PageFrame("Community", onBack = { navController.popBackStack() }) {
        Row(
            Modifier.fillMaxWidth().padding(start = CatalogGutter, end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(showReviews, { showReviews = true }, { Text("Reviews") })
            FilterChip(!showReviews, { showReviews = false }, { Text("Discussions") })
            Spacer(Modifier.weight(1f))
            if (showReviews) SortMenu(reviewSorts.map { it.first }, reviewSort) {
                reviewSort = it
                viewModel.fetchMediaReviews(animeId, reviewSorts[it].second, notNewSort = false)
            } else SortMenu(threadSorts.map { it.first }, threadSort) {
                threadSort = it
                viewModel.fetchMediaDiscussions(animeId, threadSorts[it].second, notNewSort = false)
            }
        }
        // Keyed so each list keeps its own scroll position.
        val saved = rememberSaveableStateHolder()
        val moderation = LocalModeration.current
        saved.SaveableStateProvider(showReviews) {
            if (showReviews) PostList(
                posts = reviews, id = { it.id }, hidden = { moderation.hides(it.user.id) },
                loading = reviewsLoading, error = reviewsError, hasMore = moreReviews,
                empty = "No reviews yet.",
                onRetry = { viewModel.fetchMediaReviews(animeId, reviewSorts[reviewSort].second, notNewSort = false) },
                onMore = { viewModel.fetchMediaReviewsNextPages(animeId, reviewSorts[reviewSort].second) }
            ) { review ->
                ReviewCard(review, apolloClient, openProfile) { navController.navigate("review_detail/${review.id}") }
            } else PostList(
                posts = threads, id = { it.id }, hidden = { moderation.hides(it.user.id) },
                loading = threadsLoading, error = threadsError, hasMore = moreThreads,
                empty = "No discussions yet.",
                onRetry = { viewModel.fetchMediaDiscussions(animeId, threadSorts[threadSort].second, notNewSort = false) },
                onMore = { viewModel.fetchMediaDiscussionsNextPages(animeId, threadSorts[threadSort].second) }
            ) { thread ->
                ThreadCard(thread, apolloClient, openProfile) { navController.navigate("thread/${thread.id}") }
            }
        }
    }
}

@Composable
private fun <T> PostList(
    posts: List<T>,
    id: (T) -> Int,
    /** By someone you blocked. */
    hidden: (T) -> Boolean,
    loading: Boolean,
    error: String?,
    hasMore: Boolean,
    empty: String,
    onRetry: () -> Unit,
    onMore: () -> Unit,
    card: @Composable (T) -> Unit
) {
    val grid = rememberLazyStaggeredGridState()
    // A post can move to the next page while you scroll and arrive twice.
    val unique = remember(posts) { posts.distinctBy(id) }.filterNot(hidden)
    val nearEnd by remember {
        derivedStateOf {
            val info = grid.layoutInfo
            val last = info.visibleItemsInfo.maxOfOrNull { it.index }
            last != null && last >= info.totalItemsCount - 4
        }
    }
    // With everything hidden there is no end to scroll to.
    val wantsMore = nearEnd || unique.isEmpty()
    LaunchedEffect(wantsMore, posts.size, hasMore) {
        if (wantsMore && hasMore && posts.isNotEmpty() && !loading) onMore()
    }

    when {
        posts.isEmpty() && loading ->
            PageAction(loading = true, failed = false, onLoad = {}, modifier = Modifier.fillMaxSize())
        posts.isEmpty() && !error.isNullOrEmpty() -> ErrorScreen(error, onRetry)
        unique.isEmpty() && !hasMore -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(empty, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        else -> LazyVerticalStaggeredGrid(
            // One column on phones, more where there's room.
            columns = StaggeredGridCells.Adaptive(320.dp),
            modifier = Modifier.fillMaxSize(),
            state = grid,
            contentPadding = PaddingValues(start = CatalogGutter, end = CatalogGutter, top = 8.dp, bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalItemSpacing = 12.dp
        ) { items(unique, key = { id(it) }) { card(it) } }
    }
}

@Composable
private fun SortMenu(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { expanded = true }) {
            Text(options[selected])
            Icon(Icons.Filled.ArrowDropDown, "Change sorting", Modifier.size(20.dp))
        }
        DropdownMenu(expanded, { expanded = false }) {
            options.forEachIndexed { index, option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            option, fontWeight = if (index == selected) FontWeight.Bold else null,
                            color = if (index == selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onBackground
                        )
                    },
                    onClick = {
                        expanded = false
                        if (index != selected) onSelect(index)
                    }
                )
            }
        }
    }
}

@Composable
private fun PostCard(onOpen: () -> Unit, content: @Composable ColumnScope.() -> Unit) = Column(
    Modifier.fillMaxWidth().clip(FeatureShape).background(MaterialTheme.colorScheme.surfaceContainerLow)
        .clickable(onClick = onOpen).padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
    content = content
)

@Composable
private fun ReviewCard(
    review: MediaReviewEdge,
    apolloClient: ApolloClient,
    onProfile: (Int) -> Unit,
    onOpen: () -> Unit
) = PostCard(onOpen) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        AuthorLine(review.user, postedOn(review.createdAt), Modifier.weight(1f), onOpen = onProfile)
        ScorePill(review.score)
        ModerationMenu(
            review.user, Reportable("review", "$ANILIST_REVIEW_URL${review.id}"), Modifier.offset(x = 12.dp)
        )
    }
    Text(
        remember(review.summary) { review.summary.plainPreview() },
        color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.bodyLarge,
        maxLines = 4, overflow = TextOverflow.Ellipsis
    )
    VoteButtons(review.id, review.userRating, review.rating, review.ratingAmount, apolloClient)
}

@Composable
private fun ThreadCard(
    thread: MediaThread,
    apolloClient: ApolloClient,
    onProfile: (Int) -> Unit,
    onOpen: () -> Unit
) = PostCard(onOpen) {
    AuthorLine(
        thread.user, postedOn(thread.createdAt), Modifier.fillMaxWidth(),
        Reportable("thread", "$ANILIST_THREAD_URL${thread.id}"), onProfile
    )
    Text(
        thread.title, color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold, maxLines = 3, overflow = TextOverflow.Ellipsis
    )
    remember(thread.body) { thread.body.plainPreview() }.usable()?.let {
        Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium,
            maxLines = 3, overflow = TextOverflow.Ellipsis)
    }
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LikePill(thread.id, thread.isLiked, thread.likeCount) { LikeDiscussion(thread.id, apolloClient) }
        Stat(Icons.Outlined.ChatBubbleOutline, "Replies", thread.totalReplies)
        Stat(Icons.Outlined.Visibility, "Views", thread.viewCount)
    }
}

@Composable
private fun Stat(icon: ImageVector, label: String, count: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, label, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(formatCount(count), color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge)
    }
}

// Helper function to format large numbers
fun formatCount(count: Int): String {
    return when {
        count >= 1000000 -> "${count / 1000000}M"
        count >= 1000 -> "${count / 1000}K"
        else -> count.toString()
    }
}
