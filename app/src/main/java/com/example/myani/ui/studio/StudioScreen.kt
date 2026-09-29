package com.example.myani.ui.studio

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.apollographql.apollo.ApolloClient
import com.example.myani.data.response.StudioDetails
import com.example.myani.helper.toggleAnimeFavorite
import com.example.myani.ui.items.StaffMediaCard
import com.example.myani.utils.mediaCoverImageWidth
import kotlinx.coroutines.launch

// ── Color palette (matches StaffScreenRewrite) ────────────────────────────────
private val Accent = Color(0xFF5B8DEE)
private val TextSec = Color(0xFF6B7280)
private val TextTert = Color(0xFF9CA3AF)
private val FavRed = Color(0xFFFF5050)

private val gradientPool = listOf(
    Brush.linearGradient(listOf(Color(0xFF667EEA), Color(0xFF764BA2))),
    Brush.linearGradient(listOf(Color(0xFF4FACFE), Color(0xFF00F2FE))),
    Brush.linearGradient(listOf(Color(0xFFF093FB), Color(0xFFF5576C))),
    Brush.linearGradient(listOf(Color(0xFF43E97B), Color(0xFF38F9D7))),
)

@Composable
fun StudioScreen(
    studioId: Int,
    viewModel: StudioViewModel,
    apolloClient: ApolloClient,
    navController: NavController,
    onBack: () -> Unit = { navController.popBackStack() },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(studioId) { viewModel.load(studioId) }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        val details = uiState.details
        when {
            uiState.isLoading -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = Accent
            )

            details == null -> Column(
                modifier = Modifier.align(Alignment.Center).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Error: ${uiState.error ?: "Studio not found"}",
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(12.dp))
                CtaButton("Go back", Modifier.width(140.dp), selected = true, onClick = onBack)
            }

            else -> StudioContent(
                details = details,
                uiState = uiState,
                viewModel = viewModel,
                apolloClient = apolloClient,
                navController = navController,
                onBack = onBack
            )
        }
    }
}

@Composable
private fun StudioContent(
    details: StudioDetails,
    uiState: StudioUIState,
    viewModel: StudioViewModel,
    apolloClient: ApolloClient,
    navController: NavController,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isFavourite by remember(details.id, details.isFavourite) {
        mutableStateOf(details.isFavourite)
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(mediaCoverImageWidth),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 120.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // ── Top bar ────────────────────────────────────────────────────────────
        item(span = { GridItemSpan(maxLineSpan) }) {
            Box(modifier = Modifier.fillMaxWidth().height(96.dp)) {
                IconButton(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 4.dp, top = 48.dp)
                        .size(20.dp),
                    onClick = onBack
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 4.dp, top = 48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        formatCount(details.favourites),
                        color = TextSec,
                        fontSize = 12.sp
                    )
                    IconButton(
                        onClick = {
                            scope.launch {
                                if (toggleAnimeFavorite(apolloClient, details.id, "STUDIO")) {
                                    isFavourite = !isFavourite
                                }
                            }
                        },
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            if (isFavourite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Favourite",
                            tint = if (isFavourite) FavRed else MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    IconButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, details.siteUrl)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share studio"))
                        },
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            Icons.Filled.Share,
                            contentDescription = "Share",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        // ── Profile card ───────────────────────────────────────────────────────
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .shadow(8.dp, RoundedCornerShape(12.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .background(gradientPool[details.id.mod(gradientPool.size)]),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        initials(details.name),
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        details.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        if (details.isAnimationStudio) "Animation studio" else "Production company",
                        fontSize = 12.sp,
                        color = TextSec,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CtaButton(
                            label = "Main works",
                            modifier = Modifier.weight(1f),
                            selected = uiState.mainOnly,
                            onClick = { viewModel.setMainOnly(true) }
                        )
                        CtaButton(
                            label = "All works",
                            modifier = Modifier.weight(1f),
                            selected = !uiState.mainOnly,
                            onClick = { viewModel.setMainOnly(false) }
                        )
                    }
                }
            }
        }

        // ── Info grid ──────────────────────────────────────────────────────────
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                InfoCell("Type", if (details.isAnimationStudio) "Animation" else "Other", Modifier.weight(1f))
                InfoCell("Favourites", formatCount(details.favourites), Modifier.weight(1f))
                InfoCell(
                    if (uiState.mainOnly) "Main works" else "Works",
                    uiState.totalWorks.toString(),
                    Modifier.weight(1f)
                )
            }
        }

        // ── Works ──────────────────────────────────────────────────────────────
        if (uiState.works.isEmpty() && !uiState.isLoadingMore) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No works found", fontSize = 13.sp, color = TextTert)
                }
            }
        }

        itemsIndexed(
            items = uiState.works,
            key = { index, edge -> "${edge.node.id}-$index" }
        ) { index, edge ->
            val label = listOfNotNull(
                edge.seasonYear?.toString(),
                edge.node.format.replace('_', ' ').takeIf { it.isNotBlank() }
            ).joinToString(" • ")

            StaffMediaCard(
                anime = edge.node,
                navController = navController,
                context = context,
                staffRole = label
            )

            if (index >= uiState.works.size - 6) {
                LaunchedEffect(uiState.works.size) { viewModel.loadNextPage() }
            }
        }

        if (uiState.isLoadingMore) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(32.dp),
                        color = Accent,
                        strokeWidth = 2.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(vertical = 10.dp)) {
        Text(
            label.uppercase(),
            fontSize = 10.sp,
            color = TextTert,
            letterSpacing = 0.5.sp
        )
        Text(
            value,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
private fun CtaButton(
    label: String,
    modifier: Modifier = Modifier,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) Accent else MaterialTheme.colorScheme.surfaceVariant)
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Up to two-letter initials from a name. */
private fun initials(name: String): String =
    name.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifEmpty { "?" }

private fun formatCount(count: Int): String = when {
    count >= 1_000_000 -> "${"%.1f".format(count / 1_000_000f)}M"
    count >= 1_000 -> "${"%.1f".format(count / 1_000f)}k"
    else -> count.toString()
}
