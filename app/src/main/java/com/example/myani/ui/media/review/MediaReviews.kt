package com.example.myani.ui.media.review

import com.example.myani.ui.theme.appColors
import android.widget.Toast
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.apollographql.apollo.ApolloClient
import com.example.myani.R
import com.example.myani.data.response.MediaReviewEdge
import com.example.myani.data.response.MediaThread
import com.example.myani.helper.LikeDiscussion
import com.example.myani.helper.RateReview
import com.example.myani.helper.detectPressAndNavigate
import com.example.myani.ui.media.SegmentedButton
import com.example.myani.ui.media.SegmentedButtonItem
import com.example.myani.ui.profile.TopBar
import com.example.type.ReviewRating
import com.example.type.ReviewSort
import com.example.type.ThreadSort
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewsSection(
    viewModel: MediaReviewViewModel,
    animeId: Int,
    apolloClient: ApolloClient,
    navController: NavController
) {

    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedOption by rememberSaveable { mutableStateOf("Newest") }
    var selectedOption2 by rememberSaveable { mutableStateOf("Newest") }
    val reviewScrollState = rememberLazyStaggeredGridState()
    val discussionScrollState = rememberLazyStaggeredGridState()

    LaunchedEffect(animeId) {
        viewModel.loadMediaIfNeeded(animeId)
    }


    val reviews by viewModel.mediaReviews.collectAsState()
    val isLoading by viewModel.isReviewLoading.collectAsState()
    val error by viewModel.ReviewError.collectAsState()
    val hasNextPage by viewModel.hasNextPage.collectAsState()

    val discussions by viewModel.mediaDiscussions.collectAsState()
    val discussionsLoading by viewModel.isDiscussionLoading.collectAsState()
    val discussionsError by viewModel.discussionError.collectAsState()
    val discussionsHasNextPage by viewModel.hasNextDiscussionPage.collectAsState()

    if (error != "") {
        Toast.makeText(LocalContext.current, error, Toast.LENGTH_SHORT).show()
    }
    else {
        Scaffold(
            topBar = {
                TopBar(onBackPress = { navController.popBackStack() }, title = when(selectedIndex) {
                    0 -> "Reviews"
                    else -> "Discussion"
                })
            },
            modifier = Modifier.fillMaxSize()
        ) {
            Column(Modifier.padding(it)) {
                SegmentedButton(
                    modifier = Modifier.padding(16.dp),
                    items = listOf(
                        SegmentedButtonItem(R.drawable.ic_reviews, "Reviews"),
                        SegmentedButtonItem(R.drawable.ic_profile, "Discussion")
                    ),
                    selectedItemIndex = selectedIndex,
                    onItemSelected = { selectedIndex = it }
                )

                SortReviews(
                    options =
                        if (selectedIndex == 0) {
                            listOf(
                                "Newest",
                                "Oldest",
                                "Highest Score",
                                "Lowest Score",
                                "Highest Rated",
                                "Lowest Rated"
                            )
                        } else {
                            listOf(
                                "Newest",
                                "Oldest",
                                "Replied Newest",
                                "Replied Oldest",
                                "View Count Desc.",
                                "View Count Asc."
                            )
                        },
                    selectedOption = if (selectedIndex == 0) selectedOption else selectedOption2,
                    onOptionSelected = {
                        if (selectedIndex == 0) {
                            selectedOption = it
                            reviewSortFunc(viewModel, animeId, selectedOption)
                        }
                        else {
                            selectedOption2 = it
                            discussionSortFunc(viewModel, animeId, selectedOption2)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (isLoading && reviews.isEmpty()) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
                else if (selectedIndex == 0) {
                    LazyVerticalStaggeredGrid(
                        columns = StaggeredGridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalItemSpacing = 12.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        state = reviewScrollState
                    ) {
                        items(reviews.size) {
                            ReviewCard(review = reviews[it], apolloClient, navController)

                            if (it == reviews.size - 4 && !isLoading && hasNextPage) {
                                reviewSortFuncNextPages(viewModel, animeId, selectedOption)
                            }
                        }
                    }
                }
                else if (selectedIndex == 1) {

                    if (discussionsLoading && discussions.isEmpty()) {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    } else {
                        LazyVerticalStaggeredGrid(
                            columns = StaggeredGridCells.Fixed(2),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalItemSpacing = 12.dp,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                            state = discussionScrollState
                        ) {
                            items(discussions.size) {
                                DiscussionCard(discussion = discussions[it], apolloClient, navController)

                                if (it == discussions.size - 4 && !discussionsLoading && discussionsHasNextPage) {
                                    discussionSortFuncNextPages(viewModel, animeId, selectedOption2)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun SortReviews(options: List<String>, selectedOption: String, onOptionSelected: (String) -> Unit) {

    var expanded by remember { mutableStateOf(false) }


    Column(modifier = Modifier
        .wrapContentWidth()
        .padding(vertical = 4.dp, horizontal = 16.dp)) {
        Text(text = "Sort By", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Box(modifier = Modifier.wrapContentWidth()) {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier
                    .wrapContentWidth()
                    .height(40.dp)
            ) {
                Text(
                    selectedOption,
                    textAlign = TextAlign.Start,
                    fontSize = 14.sp
                )
                Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(20.dp))
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .wrapContentWidth()
                    .heightIn(max = 200.dp)
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option, fontSize = 14.sp) },
                        onClick = {
                            onOptionSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ReviewCard(review: MediaReviewEdge, apolloClient: ApolloClient, navController: NavController) {

    val isPressed = remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed.value) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 300f),
        label = "card_scale"
    )

    val elevation by animateDpAsState(
        targetValue = if (isPressed.value) 2.dp else 8.dp,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 300f),
        label = "card_elevation"
    )

    val reviewId = remember { review.id }

    var userRating by remember {
        mutableStateOf(review.userRating)
    }

    var upVotes by remember {
        mutableIntStateOf(review.rating)
    }

    var downVotes by remember {
        mutableIntStateOf(review.ratingAmount - review.rating)
    }

    val appColors = MaterialTheme.appColors
    val getScoreColor: (Int) -> Color = { score ->
        when(score) {
            in 90..100 -> appColors.scoreExcellent
            in 76..89 -> appColors.scoreGood
            in 70..75 -> appColors.scoreAverage
            in 60..69 -> appColors.scoreMixed
            else -> appColors.scorePoor
        }
    }

    Card(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .fillMaxWidth()
            .wrapContentHeight()
            .detectPressAndNavigate(
                onPress = { isPressed.value = true },
                onRelease = { isPressed.value = false }
            ) {
                navController.navigate("review_detail/${reviewId}")
            },
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.appColors.cardContainer
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.appColors.cardBorder)
    ) {
        Column(
            Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxSize()
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .clickable(
                        indication = ripple(color = MaterialTheme.appColors.cardHighlight),
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        navController.navigate("profile2/${review.user.id}")
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = review.user.avatar?.medium,
                    contentDescription = "user avatar",
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .border(2.dp, MaterialTheme.appColors.cardHighlight, CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    review.user.name?.let {
                        Text(
                            text = it,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.appColors.textStrong,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = formatCreatedAt(review.createdAt),
                        color = MaterialTheme.appColors.textMuted,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = review.summary,
                color = MaterialTheme.appColors.textNormal,
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 20.sp,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Voting section
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Voting buttons
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Upvote section
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(
                                if (userRating?.rawValue == "UP_VOTE")
                                    MaterialTheme.appColors.positiveContainer
                                else
                                    Color.Transparent,
                                RoundedCornerShape(20.dp)
                            )
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(
                                indication = ripple(
                                    bounded = false,
                                    radius = 20.dp,
                                    color = MaterialTheme.appColors.positive
                                ),
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                CoroutineScope(Dispatchers.IO).launch {
                                    if (userRating?.rawValue != "UP_VOTE") {
                                        if (RateReview(
                                                review.id,
                                                ReviewRating.UP_VOTE,
                                                apolloClient
                                            )
                                        ) {
                                            if (userRating?.rawValue == "DOWN_VOTE") {
                                                downVotes--
                                            }
                                            userRating = ReviewRating.UP_VOTE
                                            upVotes++
                                        }
                                    } else {
                                        if (RateReview(
                                                review.id,
                                                ReviewRating.NO_VOTE,
                                                apolloClient
                                            )
                                        ) {
                                            userRating = ReviewRating.NO_VOTE
                                            upVotes--
                                        }
                                    }
                                }
                            }
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ThumbUp,
                            contentDescription = "Helpful",
                            tint = if (userRating?.rawValue == "UP_VOTE")
                                MaterialTheme.appColors.positive
                            else
                                MaterialTheme.appColors.textMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = formatCount(upVotes),
                            color = if (userRating?.rawValue == "UP_VOTE")
                                MaterialTheme.appColors.positive
                            else
                                MaterialTheme.appColors.textMuted,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (userRating?.rawValue == "UP_VOTE")
                                FontWeight.Medium
                            else
                                FontWeight.Normal
                        )
                    }

                    // Downvote section
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(
                                if (userRating?.rawValue == "DOWN_VOTE")
                                    MaterialTheme.appColors.negativeContainer
                                else
                                    Color.Transparent,
                                RoundedCornerShape(20.dp)
                            )
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(
                                indication = ripple(
                                    bounded = false,
                                    radius = 20.dp,
                                    color = MaterialTheme.appColors.negative
                                ),
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                CoroutineScope(Dispatchers.IO).launch {
                                    if (userRating?.rawValue != "DOWN_VOTE") {
                                        if (RateReview(
                                                review.id,
                                                ReviewRating.DOWN_VOTE,
                                                apolloClient
                                            )
                                        ) {
                                            if (userRating?.rawValue == "UP_VOTE") {
                                                upVotes--
                                            }
                                            userRating = ReviewRating.DOWN_VOTE
                                            downVotes++
                                        }
                                    } else {
                                        if (RateReview(
                                                review.id,
                                                ReviewRating.NO_VOTE,
                                                apolloClient
                                            )
                                        ) {
                                            userRating = ReviewRating.NO_VOTE
                                            downVotes--
                                        }
                                    }
                                }
                            }
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_thumb_down),
                            contentDescription = "Not helpful",
                            tint = if (userRating?.rawValue == "DOWN_VOTE")
                                MaterialTheme.appColors.negative
                            else
                                MaterialTheme.appColors.textMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = formatCount(downVotes),
                            color = if (userRating?.rawValue == "DOWN_VOTE")
                                MaterialTheme.appColors.negative
                            else
                                MaterialTheme.appColors.textMuted,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (userRating?.rawValue == "DOWN_VOTE")
                                FontWeight.Medium
                            else
                                FontWeight.Normal
                        )
                    }
                }
                // Score badge
                Box(
                    modifier = Modifier
                        .background(
                            getScoreColor(review.score).copy(alpha = 0.15f),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${review.score}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = getScoreColor(review.score),
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DiscussionCard(
    discussion: MediaThread,
    apolloClient: ApolloClient,
    navController: NavController
) {
    val isPressed = remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed.value) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 300f),
        label = "card_scale"
    )

    val elevation by animateDpAsState(
        targetValue = if (isPressed.value) 2.dp else 8.dp,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 300f),
        label = "card_elevation"
    )

    var likeCount by remember {
        mutableStateOf(discussion.likeCount)
    }
    var commentCount by remember {
        mutableStateOf(discussion.totalReplies)
    }
    var isLiked by remember {
        mutableStateOf(discussion.isLiked)
    }

    Card(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .fillMaxWidth()
            .wrapContentHeight()
            .detectPressAndNavigate(
                onPress = { isPressed.value = true },
                onRelease = { isPressed.value = false }
            ) {
                navController.navigate("thread/${discussion.id}")
            },
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.appColors.cardContainer // Dark background
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.appColors.cardBorder)
    ) {
        Column(
            Modifier
                .padding(16.dp)
                .fillMaxSize()
        ) {
            // User info section
            Row(
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .clickable {
                        navController.navigate("profile2/${discussion.user.id}")
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = discussion.user.avatar?.medium,
                    contentDescription = "user avatar",
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .border(2.dp, MaterialTheme.appColors.cardHighlight, CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    discussion.user.name?.let {
                        Text(
                            text = it,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.appColors.textStrong,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = formatCreatedAt(discussion.createdAt),
                        color = MaterialTheme.appColors.textMuted,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Title and body section
            Text(
                text = discussion.title,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.appColors.textStrong,
                style = MaterialTheme.typography.titleMedium,
                lineHeight = 20.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = discussion.body,
                color = MaterialTheme.appColors.textNormal,
                style = MaterialTheme.typography.bodySmall,
                lineHeight = 16.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Stats and actions section
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                // View and reply counts
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_visibility),
                        contentDescription = "Views",
                        tint = MaterialTheme.appColors.textMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = formatCount(discussion.viewCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.appColors.textMuted
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Icon(
                        painter = painterResource(R.drawable.ic_reply),
                        contentDescription = "Replies",
                        tint = MaterialTheme.appColors.textMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = formatCount(commentCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.appColors.textMuted
                    )
                }

                // Like section
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = formatCount(likeCount),
                        color = if (isLiked) MaterialTheme.appColors.liked else MaterialTheme.appColors.textMuted,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isLiked) FontWeight.Medium else FontWeight.Normal
                    )

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable(
                                indication = ripple(
                                    bounded = false,
                                    radius = 16.dp,
                                    color = MaterialTheme.appColors.liked
                                ),
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                CoroutineScope(Dispatchers.IO).launch {
                                    if (LikeDiscussion(discussion.id, apolloClient)) {
                                        if (isLiked) {
                                            likeCount--
                                        } else {
                                            likeCount++
                                        }
                                        isLiked = !isLiked
                                    }
                                }
                            }
                            .background(
                                if (isLiked) MaterialTheme.appColors.likedContainer else Color.Transparent,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (isLiked) MaterialTheme.appColors.liked else MaterialTheme.appColors.textMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

fun formatCreatedAt(timestamp: Int): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val netDate = Date(timestamp.toLong() * 1000)
    return sdf.format(netDate)
}

// Helper function to format large numbers
fun formatCount(count: Int): String {
    return when {
        count >= 1000000 -> "${count / 1000000}M"
        count >= 1000 -> "${count / 1000}K"
        else -> count.toString()
    }
}


fun reviewSortFunc(viewModel: MediaReviewViewModel, animeId: Int, selectedOption : String) {
    when(selectedOption) {
        "Newest" -> { viewModel.fetchMediaReviews(animeId, ReviewSort.CREATED_AT_DESC, notNewSort = false)}
        "Oldest" -> { viewModel.fetchMediaReviews(animeId, ReviewSort.CREATED_AT, notNewSort = false)}
        "Highest Rated" ->  { viewModel.fetchMediaReviews(animeId, ReviewSort.RATING_DESC, notNewSort = false)}
        "Lowest Rated" -> { viewModel.fetchMediaReviews(animeId, ReviewSort.RATING, notNewSort = false)}
        "Highest Score" -> { viewModel.fetchMediaReviews(animeId, ReviewSort.SCORE_DESC, notNewSort = false)}
        "Lowest Score" -> { viewModel.fetchMediaReviews(animeId, ReviewSort.SCORE, notNewSort = false) }
        else -> { viewModel.fetchMediaReviews(animeId, ReviewSort.CREATED_AT_DESC, notNewSort = false)}
    }
}

fun reviewSortFuncNextPages(viewModel: MediaReviewViewModel, animeId: Int, selectedOption : String) {
    when(selectedOption) {
        "Newest" -> { viewModel.fetchMediaReviewsNextPages(animeId, ReviewSort.CREATED_AT_DESC)}
        "Oldest" -> { viewModel.fetchMediaReviewsNextPages(animeId, ReviewSort.CREATED_AT)}
        "Highest Rated" ->  { viewModel.fetchMediaReviewsNextPages(animeId, ReviewSort.RATING_DESC)}
        "Lowest Rated" -> { viewModel.fetchMediaReviewsNextPages(animeId, ReviewSort.RATING)}
        "Highest Score" -> { viewModel.fetchMediaReviewsNextPages(animeId, ReviewSort.SCORE_DESC)}
        "Lowest Score" -> { viewModel.fetchMediaReviewsNextPages(animeId, ReviewSort.SCORE) }
        else -> { viewModel.fetchMediaReviewsNextPages(animeId, ReviewSort.CREATED_AT_DESC)}
    }
}

fun discussionSortFunc(viewModel: MediaReviewViewModel, animeId: Int, selectedOption : String) {
    when(selectedOption) {
        "Newest" -> { viewModel.fetchMediaDiscussions(animeId, ThreadSort.CREATED_AT_DESC, notNewSort = false)}
        "Oldest" -> { viewModel.fetchMediaDiscussions(animeId, ThreadSort.CREATED_AT, notNewSort = false)}
        "Replied Newest" ->  { viewModel.fetchMediaDiscussions(animeId, ThreadSort.REPLIED_AT_DESC, notNewSort = false)}
        "Replied Oldest" -> { viewModel.fetchMediaDiscussions(animeId, ThreadSort.REPLIED_AT, notNewSort = false)}
        "View Count Desc." -> { viewModel.fetchMediaDiscussions(animeId, ThreadSort.VIEW_COUNT_DESC, notNewSort = false)}
        "View Count Asc." -> { viewModel.fetchMediaDiscussions(animeId, ThreadSort.VIEW_COUNT, notNewSort = false)}
        else -> { viewModel.fetchMediaDiscussions(animeId, ThreadSort.CREATED_AT_DESC, notNewSort = false)}
    }

}

fun discussionSortFuncNextPages(viewModel: MediaReviewViewModel, animeId: Int, selectedOption : String) {
    when(selectedOption) {
        "Newest" -> { viewModel.fetchMediaDiscussionsNextPages(animeId, ThreadSort.CREATED_AT_DESC)}
        "Oldest" -> { viewModel.fetchMediaDiscussionsNextPages(animeId, ThreadSort.CREATED_AT)}
        "Replied Newest" ->  { viewModel.fetchMediaDiscussionsNextPages(animeId, ThreadSort.REPLIED_AT_DESC)}
        "Replied Oldest" -> { viewModel.fetchMediaDiscussionsNextPages(animeId, ThreadSort.REPLIED_AT)}
        "View Count Desc." -> { viewModel.fetchMediaDiscussionsNextPages(animeId, ThreadSort.VIEW_COUNT_DESC)}
        "View Count Asc." -> { viewModel.fetchMediaDiscussionsNextPages(animeId, ThreadSort.VIEW_COUNT)}
        else -> { viewModel.fetchMediaDiscussionsNextPages(animeId, ThreadSort.CREATED_AT_DESC)}
    }

}
