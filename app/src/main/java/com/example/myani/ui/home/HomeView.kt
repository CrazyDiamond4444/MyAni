package com.example.myani.ui.home


import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.myani.R
import com.example.myani.data.converter.AiringSchedule
import com.example.myani.data.response.Media
import com.example.myani.data.user.datastore.User
import com.example.myani.helper.FullscreenImageViewer
import com.example.myani.helper.airingAt
import com.example.myani.helper.colorFromString
import com.example.myani.helper.getColorHex
import com.example.myani.helper.navigateToAnimeDetails
import com.example.myani.ui.exploretab.IconGrid
import com.example.myani.ui.items.AiringAnimeCard
import com.example.myani.ui.items.AnimeCard
import com.example.myani.ui.items.PageIndicator
import com.example.myani.ui.navbar.BottomNavBar
import com.example.myani.ui.theme.LightBlue

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun HomeView(
    navController: NavHostController,
    imageLoader: ImageLoader,
    isAdult: Boolean = false,
    user: User,
    viewModel: HomeViewModel
) {

    val bannerImage = user.bannerImage
    val avatarImage = user.avatar
    val userName = user.name
    val animeEpisodesWatched = user.animeEpisodesWatched
    val mangaChaptersRead = user.mangaChaptersRead
    val profileColor = user.profileColor
    val userId = user.id?.toInt() ?: 0

    val trendingAnime by viewModel.trendingAnime.collectAsStateWithLifecycle()
    val seasonAnime by viewModel.seasonAnime.collectAsStateWithLifecycle()
    val airingAnime by viewModel.airingAnime.collectAsStateWithLifecycle()
    val nextSeasonAnime by viewModel.nextSeason.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    val context = LocalContext.current


    val listState = rememberLazyListState()
    val isVisible = remember { mutableStateOf(true) }

    LaunchedEffect(listState) {
        var previousFirstVisibleItem = 0
        var previousScrollOffset = 0

        snapshotFlow {
            Pair(
                listState.firstVisibleItemIndex,
                listState.firstVisibleItemScrollOffset
            )
        }.collect { (firstVisibleItem, scrollOffset) ->
            val isScrollingDown = when {
                firstVisibleItem > previousFirstVisibleItem -> true
                firstVisibleItem < previousFirstVisibleItem -> false
                scrollOffset > previousScrollOffset -> true
                scrollOffset < previousScrollOffset -> false
                else -> !isVisible.value
            }

            isVisible.value = !isScrollingDown
            previousFirstVisibleItem = firstVisibleItem
            previousScrollOffset = scrollOffset
        }
    }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = isVisible.value,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
            ) {
                BottomNavBar(navController, user.isLoggedIn)
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 8.dp)
        ) {

            if(userName != null) {
                item {
                    Profile(
                        navController,
                        bannerImage,
                        avatarImage!!,
                        imageLoader,
                        context,
                        userName,
                        userId = userId,
                        animeEpisodesWatched,
                        mangaChaptersRead,
                        profileColor
                    )
                }
            }


            item {
                if (isLandscape) {
                    AiringSectionLandscape(
                        airingAnime = airingAnime,
                        navController = navController,
                        context = context
                    )
                } else {
                    AiringSection(
                        airingAnime = airingAnime,
                        navController = navController,
                        context = context
                    )
                }
            }

            item {
                SimpleSearchBar(navController)
            }

            item {
                AnimeListSection(
                    title = "Seasonal Anime",
                    animeList = seasonAnime,
                    isLoading = isLoading,
                    navController = navController,
                    { navController.navigate("seasonal") },
                    context
                )
            }

            item {
                AnimeListSection(
                    title = "Trending Now",
                    animeList = trendingAnime,
                    isLoading = isLoading,
                    navController = navController,
                    { /* TODO:NOT YET IMPLEMENTED */ },
                    context
                )
            }

            item {
                AnimeListSection(
                    title = "Next Season",
                    animeList = nextSeasonAnime,
                    isLoading = isLoading,
                    navController = navController,
                    { navController.navigate("nextSeasonal") },
                    context = context
                )
            }
        }
    }

}

@Composable
fun Profile(
    navController: NavController,
    bannerImage: String?,
    avatarImage: String,
    imageLoader: ImageLoader,
    context: Context,
    userName: String?,
    userId: Int,
    animeEpisodesWatched: String?,
    mangaChaptersRead: String?,
    profileColor: String?
) {

    val profileColorHex = remember(profileColor) {
        profileColor.let { color ->
            color?.let { getColorHex(it) }
        }
    }

    var showFullscreenBanner by remember { mutableStateOf(false) }


    Box(
        modifier = Modifier
            .height(150.dp)
            .fillMaxWidth()
    ) {
        if(bannerImage != null) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(bannerImage)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .crossfade(true)
                    .build(),
                contentDescription = "Banner Image",
                imageLoader = imageLoader,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clickable {
                        showFullscreenBanner = true
                    },
                loading = {
                    ShimmerAnimationBanner()
                }
            )
        }

        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(avatarImage)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .crossfade(true)
                .build(),
            contentDescription = "Avatar",
            imageLoader = imageLoader,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 32.dp, end = 24.dp)
                .background(Color.White, CircleShape)
                .border(2.dp, MaterialTheme.colorScheme.onBackground, CircleShape)
                .clip(CircleShape)
                .size(50.dp)
                .clickable { navController.navigate("profile") }
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.67f)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, MaterialTheme.colorScheme.background),
                        startY = 0f,
                        endY = Float.POSITIVE_INFINITY
                    )
                )
        )
        Text(
            text = "$userName",
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 32.dp, start = 12.dp),
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Anime Episodes Watched:",
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 60.dp, start = 14.dp),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Light
            ),
            color = MaterialTheme.colorScheme.tertiary,
        )
        Text(
            text = "$animeEpisodesWatched",
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 60.dp, start = 180.dp),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium
            ),
            color = profileColorHex ?: MaterialTheme.colorScheme.tertiary,
        )
        Text(
            text = "\nManga Chapters Read:",
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 60.dp, start = 14.dp),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Light
            ),
            color = MaterialTheme.colorScheme.tertiary,
        )
        Text(
            text = "\n$mangaChaptersRead",
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 60.dp, start = 159.dp),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium
            ),
            color = profileColorHex ?: MaterialTheme.colorScheme.tertiary,
        )
    }

    if (showFullscreenBanner)
        bannerImage?.let { FullscreenImageViewer(it, onDismiss = {showFullscreenBanner = false}) }

}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AiringSection(
    airingAnime: List<AiringSchedule>,
    navController: NavHostController,
    context: Context
) {

    val pagerState = rememberPagerState(pageCount = { airingAnime.size })

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "Airing Soon",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp),
            color = MaterialTheme.colorScheme.onBackground
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            key(page) {
                AiringAnimeCard(airingAnime[page], navController, context)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            PageIndicator(pagerState = pagerState)
        }

    }
}

@Composable
fun AiringSectionLandscape(
    airingAnime: List<AiringSchedule>,
    navController: NavHostController,
    context: Context
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "Airing Soon",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp),
            color = MaterialTheme.colorScheme.onBackground
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(airingAnime.size) { index ->
                AiringAnimeCardLandscape(
                    animeSchedule = airingAnime[index],
                    navController = navController,
                    context = context
                )
            }
        }
    }
}

@SuppressLint("DefaultLocale")
@Composable
fun AiringAnimeCardLandscape(
    animeSchedule: AiringSchedule,
    navController: NavHostController,
    context: Context
) {
    val media = animeSchedule.media
    val imageRequest = ImageRequest.Builder(context)
        .data(media.coverImage?.large)
        .memoryCachePolicy(CachePolicy.ENABLED)
        .diskCachePolicy(CachePolicy.ENABLED)
        .crossfade(true)
        .build()

    val calendarIcon = painterResource(id = R.drawable.ic_calendar)
    val clockIcon = painterResource(id = R.drawable.ic_clock)

    val animeColor = remember(media.coverImage?.color) {
        val colorString = media.coverImage?.color?.takeIf { it.isNotBlank() && it != "null" } ?: ""
        colorFromString(colorString).takeIf { colorString.isNotEmpty() } ?: Color.LightGray
    }

    val readableDate = animeSchedule.airingAt?.let {
        airingAt(it)
    }

    Card(
        modifier = Modifier
            .width(300.dp)
            .height(180.dp)
            .clickable { media.id?.let { navigateToAnimeDetails(it, navController) } },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = imageRequest,
                contentDescription = "Anime Cover",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(140.dp)
                    .fillMaxHeight()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = media.title?.userPreferred.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = animeColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 32.dp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Episode: ${animeSchedule.episode}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(modifier = Modifier.padding(top = 3.dp)) {
                        Icon(
                            painter = calendarIcon,
                            contentDescription = "Calendar Icon",
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .requiredSize(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (readableDate != null) {
                            Text(
                                text = String.format(" : %02d/%02d ", readableDate.dayOfMonth, readableDate.monthValue),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(modifier = Modifier.padding(top = 3.dp)) {
                        Icon(
                            painter = clockIcon,
                            contentDescription = "Calendar Icon",
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .requiredSize(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (readableDate != null) {
                            Text(
                                text = String.format(" : %02d:%02d", readableDate.hour, readableDate.minute),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Rating",
                            tint = LightBlue,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${media.averageScore}%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SimpleSearchBar(navController: NavController) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(52.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            .clickable { navController.navigate("explore") }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search Icon",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Search for everything",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}


@Composable
fun AnimeListSection(
    title: String,
    animeList: List<Media>,
    isLoading: Boolean,
    navController: NavHostController,
    seeAllClick: () -> Unit,
    context: Context
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
            TextButton(onClick = seeAllClick) {
                Text("See All", color = MaterialTheme.colorScheme.onSurface)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        if (isLoading) {
            ShimmerAnimeLoadingList()
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    count = animeList.size,
                    key = { index -> animeList[index].id!! }
                ) { index ->
                    AnimeCard(
                        title = animeList[index].title?.userPreferred,
                        navController = navController,
                        context = context,
                        id = animeList[index].id!!,
                        coverImage = animeList[index].coverImage?.large,
                        score = animeList[index].meanScore
                    )
                }
            }
        }
    }
}

@Composable
fun ShimmerAnimeLoadingList() {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(5) {
            ShimmerAnimeLoadingCard()
        }
    }
}

@Composable
fun ShimmerAnimeLoadingCard() {
    Card(
        modifier = Modifier
            .width(140.dp)
            .height(220.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        ShimmerAnimation(modifier = Modifier.fillMaxSize())
    }
}

@Composable
fun ShimmerAnimation(
    modifier: Modifier = Modifier,
    durationMillis: Int = 1000,
    minAlpha: Float = 0.2f,
    maxAlpha: Float = 0.9f
) {
    val transition = rememberInfiniteTransition(label = "")
    val alpha by transition.animateFloat(
        initialValue = minAlpha,
        targetValue = maxAlpha,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis),
            repeatMode = RepeatMode.Reverse
        ), label = ""
    )
    Box(
        modifier = modifier
            .background(Color.LightGray.copy(alpha = alpha))
    )
}

@Composable
fun ShimmerAnimationBanner() {
    val shimmerColors = listOf(
        Color.LightGray.copy(alpha = 0.6f),
        Color.LightGray.copy(alpha = 0.2f),
        Color.LightGray.copy(alpha = 0.6f),
    )

    val transition = rememberInfiniteTransition(label = "")
    val translateAnim = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = ""
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset.Zero,
        end = Offset(x = translateAnim.value, y = translateAnim.value)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush)
    )
}