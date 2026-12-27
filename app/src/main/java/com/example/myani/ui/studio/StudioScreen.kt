package com.example.myani.ui.studio

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.apollographql.apollo.ApolloClient
import com.example.SearchStudioQuery
import com.example.StudioDetailsQuery
import com.example.myani.helper.formatNumberToK
import com.example.myani.helper.navigateToAnimeDetails
import com.example.myani.ui.items.*
import com.example.myani.ui.theme.appColors

private fun studioType(animation: Boolean) = if (animation) "Animation studio" else "Production company"

@Composable
internal fun StudioResults(
    studios: List<SearchStudioQuery.Studio>,
    popular: Boolean,
    loadingMore: Boolean,
    hasMore: Boolean,
    failed: Boolean,
    onLoad: () -> Unit,
    onOpen: (Int) -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (popular && studios.isNotEmpty()) item {
            CatalogHeading("Popular studios", Modifier.padding(bottom = 4.dp))
        }
        items(studios, key = { it.id }) { studio ->
            Row(
                Modifier.fillMaxWidth().clip(PosterShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .clickable { onOpen(studio.id) }.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(44.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (studio.isAnimationStudio) Icons.Outlined.Movie else Icons.Outlined.Business,
                        null, tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        studio.name, color = MaterialTheme.colorScheme.onBackground,
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                        maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                    Text(studioType(studio.isAnimationStudio), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                studio.favourites?.let {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.FavoriteBorder, "Favourites", Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatNumberToK(it), style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.primary)
            }
        }
        if (hasMore || failed) item {
            PageAction(loadingMore, failed, onLoad, Modifier.fillMaxWidth().padding(12.dp))
        }
    }
}

@Composable
internal fun StudioScreen(
    viewModel: StudioViewModel,
    apolloClient: ApolloClient,
    navController: NavController,
    showAdult: Boolean
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val studio = state.studio
    DetailScaffold(
        label = "Studio",
        actions = studio?.let { DetailActions(it.id, "STUDIO", it.siteUrl, it.favourites, it.isFavourite) },
        client = apolloClient,
        onBack = { navController.popBackStack() },
        failed = state.failed,
        onRetry = viewModel::loadPage
    ) {
        if (studio != null) {
            val works = remember(state.works, showAdult) { state.visibleWorks(showAdult) }
            key(state.order) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(104.dp),
                    contentPadding = PaddingValues(horizontal = CatalogGutter, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        StudioBanner(studio, works.firstNotNullOfOrNull { it.bannerImage.usable() })
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        FlowRow(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            itemVerticalAlignment = Alignment.CenterVertically
                        ) {
                            CatalogHeading("Works", Modifier.weight(1f))
                            StudioOrder.entries.forEach { order ->
                                FilterChip(
                                    selected = order == state.order,
                                    onClick = { viewModel.orderBy(order) },
                                    label = { Text(order.label) }
                                )
                            }
                        }
                    }
                    items(works, key = { it.id }) { work ->
                        CatalogPoster(
                            title = work.title?.userPreferred.usable() ?: work.title?.romaji.usable()
                                ?: work.title?.english.usable() ?: "Untitled",
                            image = work.coverImage?.large,
                            caption = listOfNotNull(work.format?.name.formatLabel(), work.startDate?.year)
                                .joinToString("  ·  "),
                            score = work.averageScore
                        ) { navigateToAnimeDetails(work.id, navController) }
                    }
                    if (works.isEmpty() && !state.loading && !state.failed) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Text(
                                if (state.hasMore) "No visible titles on this page." else "No titles available.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (state.hasMore) item(span = { GridItemSpan(maxLineSpan) }) {
                        PageAction(state.loading, state.failed, viewModel::loadPage,
                            Modifier.fillMaxWidth().padding(vertical = 12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioBanner(studio: StudioDetailsQuery.Studio, banner: String?) {
    val colors = MaterialTheme.appColors
    Box(
        Modifier.fillMaxWidth().heightIn(min = 176.dp).clip(FeatureShape)
            .background(colors.bannerFallback),
        contentAlignment = Alignment.BottomStart
    ) {
        if (banner != null) {
            AsyncImage(banner, null, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
        }
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(
            colors.imageScrim.copy(alpha = 0.1f), colors.imageScrim.copy(alpha = 0.92f)
        ))))
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(studioType(studio.isAnimationStudio).uppercase(), style = MaterialTheme.typography.labelMedium,
                letterSpacing = 1.4.sp, color = colors.onImage)
            Text(studio.name, style = MaterialTheme.typography.headlineMedium,
                color = colors.onImage, fontWeight = FontWeight.ExtraBold)
        }
    }
}
