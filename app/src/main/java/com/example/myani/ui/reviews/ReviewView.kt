package com.example.myani.ui.reviews

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.apollographql.apollo.ApolloClient
import com.example.myani.data.response.Review
import com.example.myani.helper.copyToClipboard
import com.example.myani.helper.navigateToAnimeDetails
import com.example.myani.ui.ErrorScreen
import com.example.myani.ui.items.*
import com.example.myani.ui.moderation.BlockedNotice
import com.example.myani.ui.moderation.LocalModeration
import com.example.myani.ui.moderation.ModerationMenu
import com.example.myani.ui.moderation.Reportable
import com.example.myani.utils.ANILIST_REVIEW_URL
import com.example.myani.utils.ContextUtils.openActionView

@Composable
fun ReviewView(
    reviewId: Int,
    viewModel: ReviewsViewModel,
    apolloClient: ApolloClient,
    navController: NavController
) {
    val state by viewModel.reviewsUiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val review = state.reviews

    LaunchedEffect(reviewId) { viewModel.fetchReview(reviewId) }

    PageFrame(
        label = "Review",
        onBack = { navController.popBackStack() },
        actions = {
            review?.siteUrl.usable()?.let { url ->
                IconButton(onClick = { context.openActionView(url) }) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, "Open on AniList",
                        tint = MaterialTheme.colorScheme.onBackground)
                }
            }
        }
    ) {
        when {
            review != null && LocalModeration.current.hides(review.user.id) ->
                BlockedNotice(review.user.id, review.user.name)
            review != null -> ReviewContent(review, apolloClient, navController)
            state.error.isNotEmpty() && !state.isLoading ->
                ErrorScreen(state.error) { viewModel.fetchReview(reviewId) }
            else -> PageAction(loading = true, failed = false, onLoad = {}, modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun ReviewContent(review: Review, apolloClient: ApolloClient, navController: NavController) {
    val context = LocalContext.current
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = CatalogGutter, end = CatalogGutter, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item { ReviewHeader(review, navController) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CatalogHeading("Full review", Modifier.weight(1f))
                    IconButton(onClick = { copyToClipboard(context, review.body) }) {
                        Icon(Icons.Outlined.ContentCopy, "Copy review", Modifier.size(19.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                RichText(review.body)
            }
        }
        item {
            Column(
                Modifier.fillMaxWidth().clip(FeatureShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Was this review helpful?", color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                VoteButtons(review.id, review.userRating, review.rating, review.ratingAmount, apolloClient)
            }
        }
    }
}

@Composable
private fun ReviewHeader(review: Review, navController: NavController) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().clip(FeatureShape)
            .background(Brush.linearGradient(listOf(
                colors.primaryContainer.copy(alpha = 0.8f), colors.surfaceContainerLow, colors.surfaceContainerLow
            ))).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            val mediaId = review.mediaId
            val openMedia = Modifier.clickable(enabled = mediaId != null, onClickLabel = "Open title") {
                mediaId?.let { navigateToAnimeDetails(it, navController) }
            }
            if (review.mediaCover.usable() != null) {
                Artwork(review.mediaCover, review.mediaTitle.orEmpty(),
                    Modifier.width(84.dp).aspectRatio(0.7f).clip(PosterShape).then(openMedia))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                review.mediaTitle.usable()?.let {
                    Text(it, openMedia, color = colors.primary, style = MaterialTheme.typography.labelLarge)
                }
                Text(
                    review.summary.usable()?.plainPreview() ?: "${review.user.name.usable() ?: "A user"}’s review",
                    color = colors.onBackground, style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.4).sp
                )
            }
        }
        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.65f))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val posted = postedOn(review.createdAt)
            val edited = postedOn(review.updatedAt).takeIf { review.updatedAt > review.createdAt && it != posted }
            AuthorLine(
                review.user, listOfNotNull(posted, edited?.let { "edited $it" }).joinToString("  ·  "),
                Modifier.weight(1f)
            ) { navController.navigate("profile2/$it") }
            ScorePill(review.score, outOf100 = true)
            ModerationMenu(
                review.user, Reportable("review", "$ANILIST_REVIEW_URL${review.id}"), Modifier.offset(x = 12.dp)
            )
        }
    }
}
