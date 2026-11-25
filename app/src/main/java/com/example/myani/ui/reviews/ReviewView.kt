package com.example.myani.ui.reviews

import com.example.myani.ui.theme.appColors
import android.content.Context
import android.content.Intent
import android.widget.Toast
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
import androidx.compose.material3.HorizontalDivider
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

    var spoilerText by remember { mutableStateOf<String?>(null) }

    spoilerText?.let {
        SpoilerDialog(
            text = it,
            onDismiss = { spoilerText = null }
        )
    }

    val cardColors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    )
    val cardShape = RoundedCornerShape(16.dp)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = cardColors,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                shape = cardShape
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            indication = ripple(),
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                            navController.navigate("profile2/${review.user.id}")
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = review.user.avatar?.large ?: review.user.avatar?.medium,
                        contentDescription = "User avatar",
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                        contentScale = ContentScale.Crop
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        review.user.name?.let { name ->
                            Text(
                                text = name,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = formatCreatedAt(review.createdAt),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        if (review.createdAt != review.updatedAt) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Updated ${formatCreatedAt(review.updatedAt)}",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }

                    // Score Badge
                    Box(
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.primaryContainer,
                                RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${review.score}",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }
        }

        // Summary Section
        if (review.summary.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = cardColors,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    shape = cardShape
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Done,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Summary",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )

                        MarkdownText(
                            markdown = review.summary.formatCompatibleMarkdown(),
                            linkColor = MaterialTheme.appColors.link,
                            onLinkClicked = { link ->
                                link.onMarkdownLinkClicked(
                                    onSpoilerClicked = { spoilerText = it },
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
                colors = cardColors,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                shape = cardShape
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Full Review",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = { copyToClipboard(context, review.body) }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_copy),
                                contentDescription = "Copy",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    MarkdownText(
                        markdown = review.body.formatCompatibleMarkdown(),
                        linkColor = MaterialTheme.appColors.link,
                        onLinkClicked = { link ->
                            link.onMarkdownLinkClicked(
                                onSpoilerClicked = { spoilerText = it },
                                onImageClicked = { navigateToFullscreenImage(it) },
                                onLinkClicked = { directionToLinkDialog(it) }
                            )
                        },
                        linkifyMask = 0,
                        style = provideMarkDownTextStyle(color = MaterialTheme.colorScheme.onSurface),
                    )
                }
            }
        }

        // Voting Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = cardColors,
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                shape = cardShape
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Was this helpful?",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val isUpVoted = userRating?.rawValue == "UP_VOTE"
                        val isDownVoted = userRating?.rawValue == "DOWN_VOTE"

                        // Upvote Button
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(
                                    indication = ripple(),
                                    interactionSource = remember { MutableInteractionSource() }
                                ) {
                                    CoroutineScope(Dispatchers.IO).launch {
                                        if (!isUpVoted) {
                                            if (RateReview(review.id, ReviewRating.UP_VOTE, apolloClient)) {
                                                if (userRating?.rawValue == "DOWN_VOTE") downVotes--
                                                userRating = ReviewRating.UP_VOTE
                                                upVotes++
                                            }
                                        } else {
                                            if (RateReview(review.id, ReviewRating.NO_VOTE, apolloClient)) {
                                                userRating = ReviewRating.NO_VOTE
                                                upVotes--
                                            }
                                        }
                                    }
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isUpVoted)
                                    MaterialTheme.colorScheme.primaryContainer
                                else
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                            ),
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ThumbUp,
                                    contentDescription = "Helpful",
                                    tint = if (isUpVoted)
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    else
                                        MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = formatCount(upVotes),
                                    color = if (isUpVoted)
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    else
                                        MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.titleSmall.copy(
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
                                    indication = ripple(),
                                    interactionSource = remember { MutableInteractionSource() }
                                ) {
                                    CoroutineScope(Dispatchers.IO).launch {
                                        if (!isDownVoted) {
                                            if (RateReview(review.id, ReviewRating.DOWN_VOTE, apolloClient)) {
                                                if (userRating?.rawValue == "UP_VOTE") upVotes--
                                                userRating = ReviewRating.DOWN_VOTE
                                                downVotes++
                                            }
                                        } else {
                                            if (RateReview(review.id, ReviewRating.NO_VOTE, apolloClient)) {
                                                userRating = ReviewRating.NO_VOTE
                                                downVotes--
                                            }
                                        }
                                    }
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDownVoted)
                                    MaterialTheme.colorScheme.errorContainer
                                else
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                            ),
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_thumb_down),
                                    contentDescription = "Not helpful",
                                    tint = if (isDownVoted)
                                        MaterialTheme.colorScheme.onErrorContainer
                                    else
                                        MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = formatCount(downVotes),
                                    color = if (isDownVoted)
                                        MaterialTheme.colorScheme.onErrorContainer
                                    else
                                        MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}