package com.example.myani.ui.reviews

import android.content.Context
import android.content.Intent
import android.widget.Toast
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.apollographql.apollo.ApolloClient
import com.example.myani.R
import com.example.myani.data.response.Review
import com.example.myani.helper.FullscreenImageViewer
import com.example.myani.helper.LinkDirectDialog
import com.example.myani.helper.RateReview
import com.example.myani.helper.copyToClipboard
import com.example.myani.helper.provideMarkDownTextStyle
import com.example.myani.ui.character.ErrorScreen
import com.example.myani.ui.character.SpoilerDialog
import com.example.myani.ui.media.review.formatCount
import com.example.myani.ui.media.review.formatCreatedAt
import com.example.myani.utils.MarkDownUtils.formatCompatibleMarkdown
import com.example.myani.utils.MarkDownUtils.onMarkdownLinkClicked
import com.example.type.ReviewRating
import dev.jeziellago.compose.markdowntext.MarkdownText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewView(
    reviewId: Int,
    viewModel: ReviewsViewModel,
    apolloClient: ApolloClient,
    navController: NavController
) {
    val reviewsUiState by viewModel.reviewsUiState.collectAsState()
    val context = LocalContext.current


    LaunchedEffect(reviewId) {
        viewModel.fetchReview(reviewId)
    }

    if (reviewsUiState.error.isNotEmpty()) {
        Toast.makeText(context, reviewsUiState.error, Toast.LENGTH_SHORT).show()
    }

    var navigateToFullscreenImage by remember { mutableStateOf(false) }
    var showFullScreenImageLink by remember { mutableStateOf("") }
    var directionToLink by remember { mutableStateOf(false) }
    var selectedLink by remember { mutableStateOf("") }



    if (navigateToFullscreenImage)
        FullscreenImageViewer(
            imageUrl = showFullScreenImageLink,
            onDismiss = { navigateToFullscreenImage = false }
        )

    if (directionToLink)
        LinkDirectDialog(
            selectedLink = selectedLink,
            onDismiss = { directionToLink = false }
        )

    when(reviewsUiState.isLoading) {
        true -> {
            Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
                content = { CircularProgressIndicator() }
            )
        }
        false -> {
            when(reviewsUiState.reviews) {
                null -> {
                    ErrorScreen()
                }
                else -> {
                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Text(
                                        reviewsUiState.reviews?.user?.name.toString()+"'s Review",
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.padding(start = 4.dp)
                                    )
                                },
                                navigationIcon = {
                                    IconButton(
                                        onClick = { navController.popBackStack() }
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Close",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                },
                                actions = {
                                    reviewsUiState.reviews?.let { review ->
                                        IconButton(
                                            onClick = {
                                                review.siteUrl.let { url ->
                                                    val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                                                    context.startActivity(intent)
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                                contentDescription = "Open in browser",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            )
                        },
                        modifier = Modifier.fillMaxSize()
                    ) { paddingValues ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(paddingValues)
                        ) {
                            ReviewContent(
                                review = reviewsUiState.reviews!!,
                                apolloClient = apolloClient,
                                navController = navController,
                                navigateToFullscreenImage = {
                                    navigateToFullscreenImage = true
                                    showFullScreenImageLink = it
                                },
                                directionToLinkDialog = {
                                    directionToLink = true
                                    selectedLink = it
                                },
                                context
                            )
                        }
                    }
                }
            }

        }
    }
}

@Composable
fun ReviewContent(
    review: Review,
    apolloClient: ApolloClient,
    navController: NavController,
    navigateToFullscreenImage: (String) -> Unit,
    directionToLinkDialog: (String) -> Unit,
    context: Context
) {
    var userRating by remember { mutableStateOf(review.userRating) }
    var upVotes by remember { mutableIntStateOf(review.rating) }
    var downVotes by remember { mutableIntStateOf(review.ratingAmount - review.rating) }

    val getScoreColor: (Int) -> Color = { score ->
        when(score) {
            in 90..100 -> Color(0xFF00E5FF) // Bright cyan
            in 76..89 -> Color(0xFF4CAF50)  // Green
            in 70..75 -> Color(0xFFFFEB3B)  // Yellow
            in 60..69 -> Color(0xFF9E9E9E)  // Light gray
            else -> Color(0xFFFF5252)       // Red
        }
    }

    var showSpoilerDialog by remember { mutableStateOf(false) }

    var spoilerText by remember { mutableStateOf<String?>(null) }

    spoilerText?.let {
        SpoilerDialog(
            text = it,
            onDismiss = {
                spoilerText = null
            }
        )
    }

    if(showSpoilerDialog) {
        SpoilerDialog(
            text = spoilerText!!,
            onDismiss = { showSpoilerDialog = false }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        // Header Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(16.dp),
//                border = BorderStroke(1.dp, Color(0xFF2A2A2A))
            ) {
                Column(
                    modifier = Modifier.padding(8.dp)
                ) {
                    // User Info Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                indication = ripple(color = Color(0xFF3A3A3A)),
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                navController.navigate("profile2/${review.user.id}")
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = review.user.avatar?.large ?: review.user.avatar?.medium,
                            contentDescription = "User avatar",
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .border(3.dp, getScoreColor(review.score), CircleShape),
                            contentScale = ContentScale.Crop
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            review.user.name?.let { name ->
                                Text(
                                    text = name,
                                    color = Color(0xFFE0E0E0),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = "Date",
                                    tint = Color(0xFF9E9E9E),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = formatCreatedAt(review.createdAt),
                                    color = Color(0xFF9E9E9E),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            if (review.createdAt != review.updatedAt) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Updated",
                                        tint = Color(0xFF9E9E9E),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Updated ${formatCreatedAt(review.updatedAt)}",
                                        color = Color(0xFF9E9E9E),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }

                        // Score Badge
                        Box(
                            modifier = Modifier
                                .background(
                                    getScoreColor(review.score).copy(alpha = 0.15f),
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${review.score}",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = getScoreColor(review.score),
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }

        // Summary Section
        if (review.summary.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    shape = RoundedCornerShape(16.dp),
//                    border = BorderStroke(1.dp, Color(0xFF2A2A2A))
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Done,
                                contentDescription = "Summary",
                                tint = getScoreColor(review.score),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Summary",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = getScoreColor(review.score)
                                )
                            )


                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        MarkdownText(
                            markdown = review.summary.formatCompatibleMarkdown(),
                            linkColor = Color.Blue,
                            onLinkClicked = { link ->
                                link.onMarkdownLinkClicked(
                                    onSpoilerClicked = {
                                        showSpoilerDialog = true
                                        spoilerText = it
                                    },
                                    onImageClicked = {
                                        navigateToFullscreenImage(it)
                                        println("clickedImage: $it")
                                    },
                                    onLinkClicked = { directionToLinkDialog(it) }
                                )
                            },
                            linkifyMask = 0,
                            style = provideMarkDownTextStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                }
            }
        }

        // Review Body Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(16.dp),
//                border = BorderStroke(1.dp, Color(0xFF2A2A2A))
            ) {
                Column(
                    modifier = Modifier.padding(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Review",
                            tint = getScoreColor(review.score),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Full Review",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = getScoreColor(review.score)
                            )
                        )
                        Spacer(modifier = Modifier.weight(1f))

                        IconButton(onClick = { copyToClipboard(context, review.body) }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_copy),
                                contentDescription = "Copy",
                                tint = getScoreColor(review.score),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    MarkdownText(
                        markdown = review.body.formatCompatibleMarkdown(),
                        linkColor = Color.Blue,
                        onLinkClicked = { link ->
                            link.onMarkdownLinkClicked(
                                onSpoilerClicked = {
                                    showSpoilerDialog = true
                                    spoilerText = it
                                },
                                onImageClicked = { navigateToFullscreenImage(it) },
                                onLinkClicked = { directionToLinkDialog(it) }
                            )
                        },
                        linkifyMask = 0,
                        style = provideMarkDownTextStyle(color = MaterialTheme.colorScheme.onBackground),
                    )
                }
            }
        }


        // Voting Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(16.dp),
//                border = BorderStroke(1.dp, Color(0xFF2A2A2A))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Was this helpful?",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE0E0E0)
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Upvote Button
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(
                                    indication = ripple(color = Color(0xFF4CAF50)),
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
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (userRating?.rawValue == "UP_VOTE")
                                    Color(0xFF1B4332)
                                else
                                    Color(0xFF2A2A2A)
                            ),
                            border = BorderStroke(
                                2.dp,
                                if (userRating?.rawValue == "UP_VOTE")
                                    Color(0xFF4CAF50)
                                else
                                    Color(0xFF3A3A3A)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ThumbUp,
                                    contentDescription = "Helpful",
                                    tint = if (userRating?.rawValue == "UP_VOTE")
                                        Color(0xFF4CAF50)
                                    else
                                        Color(0xFF9E9E9E),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = formatCount(upVotes),
                                    color = if (userRating?.rawValue == "UP_VOTE")
                                        Color(0xFF4CAF50)
                                    else
                                        Color(0xFF9E9E9E),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            }
                        }

                        // Downvote Button
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(
                                    indication = ripple(color = Color(0xFFFF5252)),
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
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (userRating?.rawValue == "DOWN_VOTE")
                                    Color(0xFF4A1A1A)
                                else
                                    Color(0xFF2A2A2A)
                            ),
                            border = BorderStroke(
                                2.dp,
                                if (userRating?.rawValue == "DOWN_VOTE")
                                    Color(0xFFFF5252)
                                else
                                    Color(0xFF3A3A3A)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_thumb_down),
                                    contentDescription = "Not helpful",
                                    tint = if (userRating?.rawValue == "DOWN_VOTE")
                                        Color(0xFFFF5252)
                                    else
                                        Color(0xFF9E9E9E),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = formatCount(downVotes),
                                    color = if (userRating?.rawValue == "DOWN_VOTE")
                                        Color(0xFFFF5252)
                                    else
                                        Color(0xFF9E9E9E),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}