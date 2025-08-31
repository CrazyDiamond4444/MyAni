import android.content.Intent
import android.graphics.Color
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.apollographql.apollo.ApolloClient
import com.example.myani.data.response.Review
import com.example.myani.ui.reviews.ReviewsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewDetailScreen(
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

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { navController.popBackStack() },
                title = { Text("Review") },
                actions = {
                    reviewsUiState.reviews?.let { review ->
                        IconButton(
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, review.siteUrl)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share image"))
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Open in browser",
                                tint = Color(0xFFE0E0E0)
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
            when {
                reviewsUiState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Color(0xFF00E5FF)
                    )
                }
                reviewsUiState.reviews != null -> {
                    ReviewContent(
                        review = reviewsUiState.reviews,
                        apolloClient = apolloClient,
                        navController = navController
                    )
                }
                reviewsUiState.error.isNotEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = "Error",
                            tint = Color(0xFFFF5252),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Failed to load review",
                            color = Color(0xFFE0E0E0),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { viewModel.fetchReview(reviewId) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF00E5FF)
                            )
                        ) {
                            Text("Retry", color = Color.Black)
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
    navController: NavController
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

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1E1E1E)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFF2A2A2A))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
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
                                .border(3.dp, Color(0xFF00E5FF), CircleShape),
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
                                    imageVector = Icons.Default.Schedule,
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
                        containerColor = Color(0xFF1E1E1E)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFF2A2A2A))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.BookmarkBorder,
                                contentDescription = "Summary",
                                tint = Color(0xFF00E5FF),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Summary",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF00E5FF)
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = review.summary,
                            color = Color(0xFFB0B0B0),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                lineHeight = 24.sp
                            )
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
                    containerColor = Color(0xFF1E1E1E)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFF2A2A2A))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Article,
                            contentDescription = "Review",
                            tint = Color(0xFF00E5FF),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Full Review",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00E5FF)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Parse and display HTML content
                    // Note: You might need to use a library like Accompanist WebView or custom HTML parsing
                    Text(
                        text = review.body.replace(Regex("<[^>]*>"), ""), // Basic HTML tag removal
                        color = Color(0xFFE0E0E0),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            lineHeight = 26.sp
                        )
                    )
                }
            }
        }

        // Voting Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1E1E1E)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFF2A2A2A))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "Was this review helpful?",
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