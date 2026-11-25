package com.example.myani.ui.seasonal

//noinspection UsingMaterialAndMaterial3Libraries
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.myani.data.response.Media
import com.example.myani.helper.LoadingScreen
import com.example.myani.helper.navigateToAnimeDetails
import com.example.myani.ui.ErrorScreen
import com.example.myani.ui.items.SeasonalCard
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun SeasonalView(
    navController: NavHostController,
    s: String,
    viewModel: SeasonalViewModel,
) {

    viewModel.loadMoreAnimeSeason(s)

    val seasonalAnime by viewModel.seasonAnime.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val listState = rememberLazyListState()


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (seasonalAnime.isEmpty() && isLoading) {
            LoadingScreen()
        } else {
            if(seasonalAnime.isEmpty())
                ErrorScreen("Error loading seasonal section. Try again later.")
            else {
                SeasonalHeader(navController, seasonalAnime, s)
                SeasonalAnimeList(seasonalAnime, navController, listState, viewModel, s)
            }
        }
    }
}

@Composable
fun SeasonalHeader(
    navController: NavHostController,
    seasonalAnimes: List<Media>,
    s: String = "this",
) {
    val (title, subtitle) = when (s) {
        "next" -> "Next Season" to "Get ready for next season's anime"
        "trending" -> "Trending Now" to "What everyone is watching right now"
        else -> "Seasonal Anime" to "Discover this season's top anime"
    }

    val banners : List<Pair<String, Int>> = rememberSaveable {
        seasonalAnimes.filter { it.bannerImage?.isNotBlank() == true }.map { it.bannerImage!! to it.id!! }
    }
    var currentBannerIndex by rememberSaveable { mutableIntStateOf(0) }

    // Use this to trigger a new animation cycle
    var animationKey by remember { mutableIntStateOf(0) }

    val transition = rememberInfiniteTransition(label = "")

    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale$animationKey" // Use the key to force recomposition
    )

    LaunchedEffect(Unit) {
        while (true) {
            var newIndex: Int
            do {
                newIndex = Random.nextInt(banners.size)
            } while (newIndex == currentBannerIndex)
            delay(10000) // Wait for 10 seconds
            currentBannerIndex = newIndex
            animationKey++ // Increment to reset the animation
        }
    }


    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(0.dp))
    ) {
        Crossfade(
            targetState = currentBannerIndex,
            animationSpec = tween(durationMillis = 1000), label = ""
        ) { index ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale
                    )
            ) {
                AsyncImage(
                    model = banners[index].first,
                    contentDescription = "Seasonal Anime Banner",
                    modifier = Modifier.fillMaxSize().clickable { navigateToAnimeDetails(banners[index].second, navController) },
                    contentScale = ContentScale.Crop,
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, MaterialTheme.colorScheme.background),
                        startY = 100f
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.tertiary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.tertiaryContainer
            )
        }
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 48.dp, start = 16.dp)
                .size(20.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.White
            )
        }
    }
}

@Composable
fun SeasonalAnimeList(
    animeList: List<Media>,
    navController: NavHostController,
    listState: LazyListState,
    viewModel: SeasonalViewModel,
    s: String,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            state = listState
        ) {
            items(animeList, key = { it.id!! }) { anime ->
                SeasonalCard(anime, navController)
            }
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { lastIndex ->
                if (lastIndex != null && lastIndex >= animeList.size - 2) {
                    viewModel.loadMoreAnimeSeason(s)
                }
            }
    }
}