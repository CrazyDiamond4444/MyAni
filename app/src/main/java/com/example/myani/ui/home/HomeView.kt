package com.example.myani.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.*
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.ImageLoader
import coil.compose.AsyncImage
import com.apollographql.apollo.ApolloClient
import com.example.myani.data.converter.AiringSchedule
import com.example.myani.data.response.Media
import com.example.myani.data.user.datastore.BannerTextColor
import com.example.myani.data.user.datastore.User
import com.example.myani.helper.*
import com.example.myani.ui.items.*
import com.example.myani.ui.navbar.BottomNavBar
import com.example.myani.utils.mediaCoverImageHeight
import com.example.myani.utils.mediaCoverImageWidth
import com.example.type.MediaSeason

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun HomeView(
    navController: NavHostController,
    imageLoader: ImageLoader,
    user: User,
    apolloClient: ApolloClient,
    viewModel: HomeViewModel
) {
    val trending by viewModel.trendingAnime.collectAsStateWithLifecycle()
    val seasonal by viewModel.seasonAnime.collectAsStateWithLifecycle()
    val upcoming by viewModel.nextSeason.collectAsStateWithLifecycle()
    val airing by viewModel.airingAnime.collectAsStateWithLifecycle()
    val listEmpty by viewModel.airingMyListEmpty.collectAsStateWithLifecycle()
    val loading by viewModel.isLoading.collectAsStateWithLifecycle()
    val failed by viewModel.loadFailed.collectAsStateWithLifecycle()
    val textColor by viewModel.bannerTextColor.collectAsStateWithLifecycle()
    val list = rememberLazyListState()
    val showBar by remember { derivedStateOf { !list.lastScrolledForward || !list.canScrollBackward } }
    val bottomBarHeight = 80.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val openMedia: (Int) -> Unit = { navigateToAnimeDetails(it, navController) }

    var editingId by rememberSaveable { mutableStateOf<Int?>(null) }
    var editSession by rememberSaveable { mutableIntStateOf(0) }
    val editMedia: (Int) -> Unit = {
        if (user.isLoggedIn == true) {
            editSession++
            editingId = it
        } else navController.navigate("login")
    }
    editingId?.let { id -> HomeListEditor(id, editSession, apolloClient, user) { editingId = null } }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            AnimatedVisibility(
                visible = showBar,
                enter = slideInVertically { it },
                exit = slideOutVertically { it }
            ) { BottomNavBar(navController, user.isLoggedIn) }
        }
    ) { insets ->
        LazyColumn(
            state = list,
            // Draw behind the bottom bar: padding the list by the bar's height would leave an empty
            // panel in its place until it has finished sliding away.
            modifier = Modifier.fillMaxSize().padding(top = insets.calculateTopPadding()),
            // Room to scroll the last shelf clear of the bar. Constant, so the list doesn't jump
            // when the bar comes and goes.
            contentPadding = PaddingValues(bottom = bottomBarHeight + 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item(key = "header") {
                HomeHeader(user, textColor, imageLoader) { navController.navigate(it) }
            }
            if (failed && !loading) item(key = "error") {
                PageAction(false, true, viewModel::retry, Modifier.fillMaxWidth())
            }
            if (loading || airing.isNotEmpty() || listEmpty) item(key = "airing") {
                AiringSection(
                    airing, listEmpty,
                    onSettings = { navController.navigate("settings") },
                    onOpen = openMedia, onEdit = editMedia
                )
            }
            if (loading || seasonal.isNotEmpty()) item(key = "season") {
                AnimeShelf(
                    title = "This season", subtitle = seasonLabel(getSeason()),
                    media = seasonal, loading = loading, onOpen = openMedia, onEdit = editMedia,
                    onAll = { navController.navigate("seasonal") }
                )
            }
            if (loading || trending.isNotEmpty()) item(key = "trending") {
                AnimeShelf(
                    title = "Trending now",
                    media = trending, loading = loading, onOpen = openMedia, onEdit = editMedia,
                    onAll = { navController.navigate("trending") }
                )
            }
            if (loading || upcoming.isNotEmpty()) item(key = "next") {
                AnimeShelf(
                    title = "Next season", subtitle = seasonLabel(getNextSeason()),
                    media = upcoming, loading = loading, onOpen = openMedia, onEdit = editMedia,
                    onAll = { navController.navigate("nextSeasonal") }
                )
            }
        }
    }
}

private fun seasonLabel(season: MediaSeason) =
    "${season.name.lowercase().replaceFirstChar { it.uppercase() }} ${getSeasonYear(season)}"

@Composable
private fun HomeHeader(
    user: User,
    textColor: BannerTextColor,
    imageLoader: ImageLoader,
    navigate: (String) -> Unit
) {
    val theme = MaterialTheme.colorScheme
    val banner = user.bannerImage.usable()
    var fullscreen by rememberSaveable { mutableStateOf(false) }
    Column(
        Modifier.fillMaxWidth().padding(horizontal = CatalogGutter).padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (user.isLoggedIn == true) {
            val ink = when {
                banner == null -> theme.onBackground
                textColor == BannerTextColor.WHITE -> Color.White
                textColor == BannerTextColor.BLACK -> Color.Black
                else -> theme.onBackground
            }
            val wash = if (ink.luminance() > 0.5f) Color.Black else Color.White
            Box(Modifier.fillMaxWidth().clip(FeatureShape).background(theme.surfaceContainerLow)) {
                if (banner != null) {
                    AsyncImage(
                        model = banner, contentDescription = "View profile banner", imageLoader = imageLoader,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize().clickable { fullscreen = true }
                    )
                    Box(Modifier.matchParentSize().background(Brush.horizontalGradient(
                        listOf(wash.copy(alpha = 0.82f), wash.copy(alpha = 0.58f), wash.copy(alpha = 0.22f))
                    )))
                }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 22.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Artwork(
                        user.avatar, user.name.usable() ?: "Me",
                        Modifier.size(54.dp).clip(CircleShape)
                            .border(2.dp, getColorHex(user.profileColor.orEmpty(), theme.primary), CircleShape)
                            .clickable(onClickLabel = "Open profile") { navigate("profile") }
                    )
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            user.name.usable() ?: "MyAni", color = ink, fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        val stats = listOfNotNull(
                            user.animeEpisodesWatched.usable()?.let { "${formatNumber(it)} episodes" },
                            user.mangaChaptersRead.usable()?.let { "${formatNumber(it)} chapters" }
                        )
                        if (stats.isNotEmpty()) Text(
                            stats.joinToString("  ·  "), style = MaterialTheme.typography.labelMedium, color = ink
                        )
                    }
                    IconButton(
                        onClick = { navigate("notifications") },
                        modifier = Modifier.background(wash.copy(alpha = 0.66f), CircleShape)
                    ) { Icon(Icons.Outlined.Notifications, "Notifications", tint = ink) }
                }
            }
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    buildAnnotatedString {
                        append("My")
                        withStyle(SpanStyle(color = theme.primary)) { append("Ani") }
                    },
                    Modifier.weight(1f), style = MaterialTheme.typography.headlineLarge,
                    color = theme.onBackground, letterSpacing = (-1.6).sp, fontWeight = FontWeight.Black
                )
                TextButton(onClick = { navigate("login") }) { Text("Sign in") }
                IconButton(onClick = { navigate("settings") }) {
                    Icon(Icons.Outlined.Settings, "Settings", tint = theme.onBackground)
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().clip(CircleShape)
                .background(theme.surfaceContainer)
                .clickable(role = Role.Button) { navigate("explore") }
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Search, null, tint = theme.primary)
            Text(
                "Search anime, manga, studios…", Modifier.weight(1f), color = theme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(18.dp), tint = theme.primary)
        }
    }
    if (fullscreen && banner != null) FullscreenImageViewer(banner) { fullscreen = false }
}

@Composable
private fun AiringSection(
    schedule: List<AiringSchedule>,
    listEmpty: Boolean,
    onSettings: () -> Unit,
    onOpen: (Int) -> Unit,
    onEdit: (Int) -> Unit
) {
    val pager = rememberPagerState { schedule.size }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = CatalogGutter),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CatalogHeading("Airing soon", Modifier.weight(1f))
            if (schedule.size > 1) {
                val position = (pager.currentPage + 1).coerceAtMost(schedule.size)
                Box(Modifier.width(56.dp).height(4.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth(position.toFloat() / schedule.size)
                        .background(MaterialTheme.colorScheme.primary))
                }
                Text(
                    "$position / ${schedule.size}", color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
        when {
            listEmpty -> Column(
                Modifier.padding(horizontal = CatalogGutter).fillMaxWidth().clip(FeatureShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow).padding(18.dp)
            ) {
                Text("Nothing from your list is airing soon.", color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = onSettings) { Text("Change airing preferences") }
            }
            schedule.isEmpty() -> Box(
                Modifier.fillMaxWidth().height(AiringCardHeight).padding(horizontal = CatalogGutter).clip(AiringCardShape)
            ) { ShimmerAnimationBanner() }
            else -> BoxWithConstraints(Modifier.fillMaxWidth()) {
                val available = maxWidth - CatalogGutter * 2
                val count = if (available >= 640.dp && schedule.size > 1) 2 else 1
                HorizontalPager(
                    state = pager,
                    pageSize = PageSize.Fixed((available - 12.dp * (count - 1)) / count),
                    pageSpacing = 12.dp,
                    contentPadding = PaddingValues(horizontal = CatalogGutter)
                ) { index ->
                    val entry = schedule[index]
                    AiringAnimeCard(entry, onLongClick = { entry.media.id?.let(onEdit) }) {
                        entry.media.id?.let(onOpen)
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimeShelf(
    title: String,
    media: List<Media>,
    loading: Boolean,
    subtitle: String? = null,
    onAll: () -> Unit,
    onOpen: (Int) -> Unit,
    onEdit: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(start = CatalogGutter, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                CatalogHeading(title)
                subtitle?.let {
                    Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall)
                }
            }
            TextButton(onClick = onAll) {
                Text("See all")
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, Modifier.size(19.dp))
            }
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = CatalogGutter)
        ) {
            if (loading && media.isEmpty()) {
                items(4) {
                    Box(
                        Modifier.size(mediaCoverImageWidth, mediaCoverImageHeight).clip(RoundedCornerShape(12.dp))
                    ) { ShimmerAnimationBanner() }
                }
            } else {
                items(media) { anime ->
                    AnimeCard(
                        coverImage = anime.coverImage?.large.usable() ?: anime.coverImage?.medium,
                        title = anime.title.displayTitle(),
                        score = anime.meanScore?.takeIf { it > 0 } ?: anime.averageScore,
                        onLongClick = { anime.id?.let(onEdit) }
                    ) { anime.id?.let(onOpen) }
                }
            }
        }
    }
}

@Composable
fun ShimmerAnimationBanner() {
    val transition = rememberInfiniteTransition(label = "Loading")
    val alpha by transition.animateFloat(
        initialValue = 0.35f, targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(850), RepeatMode.Reverse),
        label = "Placeholder opacity"
    )
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = alpha)))
}
