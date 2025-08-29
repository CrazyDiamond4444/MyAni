package com.example.myani.ui.media

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.apollographql.apollo.ApolloClient
import com.example.myani.R
import com.example.myani.data.response.CharacterEdge
import com.example.myani.data.response.ExternalLink
import com.example.myani.data.response.MediaDetails
import com.example.myani.data.response.MediaRecommendationEdge
import com.example.myani.data.response.MediaReviewEdge
import com.example.myani.data.response.MediaThread
import com.example.myani.data.response.Recommendation
import com.example.myani.data.response.RelatedMedia
import com.example.myani.data.response.RelatedMediaEdge
import com.example.myani.data.response.Staff2
import com.example.myani.data.response.StaffEdge
import com.example.myani.data.response.StreamingEpisode
import com.example.myani.data.response.Tag
import com.example.myani.data.response.VoiceActorNode
import com.example.myani.data.user.datastore.User
import com.example.myani.helper.FullscreenImageViewer
import com.example.myani.helper.LikeDiscussion
import com.example.myani.helper.LoadingScreen
import com.example.myani.helper.RateReview
import com.example.myani.helper.StreamingEpisodeCard
import com.example.myani.helper.YouTubeThumbnail
import com.example.myani.helper.colorFromString
import com.example.myani.helper.copyToClipboard
import com.example.myani.helper.detectPressAndNavigate
import com.example.myani.helper.formatNumber
import com.example.myani.helper.htmlToSpanned
import com.example.myani.helper.navigateToAnimeDetails
import com.example.myani.helper.timeConverter
import com.example.myani.helper.toggleAnimeFavorite
import com.example.myani.ui.ErrorScreen
import com.example.myani.ui.items.AnimatedStatusDot
import com.example.myani.ui.items.DarkLabelOverlay
import com.example.myani.ui.items.ListEditor
import com.example.myani.utils.ContextUtils.openActionView
import com.example.myani.utils.mediaCoverImageHeight
import com.example.myani.utils.mediaCoverImageWidth
import com.example.type.MediaListStatus
import com.example.type.ReviewRating
import com.example.type.ReviewSort
import com.example.type.ThreadSort
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@Composable
fun MediaDetailsScreen(
    viewModel: AnimeDetailsViewModel,
    animeId: Int,
    navController: NavHostController,
    apolloClient: ApolloClient,
    user: User
) {
    val fetchAnimeDetails = remember(animeId) {
        { viewModel.fetchAnimeDetails(animeId) }
    }

    LaunchedEffect(fetchAnimeDetails) {
        fetchAnimeDetails()
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MediaDetailsContent(
        uiState = uiState,
        navController = navController,
        apolloClient = apolloClient,
        viewModel = viewModel,
        animeId = animeId,
        user = user
    )
}

@Composable
private fun MediaDetailsContent(
    uiState: AnimeDetailsUiState,
    navController: NavHostController,
    apolloClient: ApolloClient,
    viewModel: AnimeDetailsViewModel,
    animeId: Int,
    user: User
) {
    val lazyListState = rememberLazyListState()

    when {
        uiState.isLoading -> LoadingScreen()
        uiState.mediaDetails != null -> MediaDetailsLayout(
            media = uiState.mediaDetails,
            navController = navController,
            lazyListState = lazyListState,
            apolloClient = apolloClient,
            viewModel = viewModel,
            animeId = animeId,
            user = user
        )
        else -> ErrorScreen("Error loading anime details")
    }
}


@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
private fun MediaDetailsLayout(
    media: MediaDetails,
    navController: NavHostController,
    lazyListState: LazyListState,
    apolloClient: ApolloClient,
    viewModel: AnimeDetailsViewModel,
    animeId: Int,
    user: User
) {

    val fullSizeModifier = Modifier.fillMaxSize()
    val backgroundColor = MaterialTheme.colorScheme.background
    val isAtTop by remember { derivedStateOf {
        lazyListState.firstVisibleItemIndex == 0 && lazyListState.firstVisibleItemScrollOffset < 380
    }}

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    var showStaff by remember { mutableStateOf(false) }
    var showEpisodes by remember { mutableStateOf(false) }
    var showOpeningAndEndings by remember { mutableStateOf(false) }
    var showReviews by remember { mutableStateOf(false) }

    val context = LocalContext.current

    Scaffold(topBar = {
        TopBar(
            headerInfo = media,
            onBackPress = { navController.popBackStack() },
            apolloClient = apolloClient,
            backgroundColor = if (isAtTop) Color.Transparent else MaterialTheme.colorScheme.background,
            isAtTop = isAtTop
        )
    },
        floatingActionButton = {
            FloatingMediaButton(
                media = media,
                viewModel = viewModel,
                user = user,
                navController = navController
            )
        }
    )
    {
        LazyColumn(
            state = lazyListState,
            modifier = fullSizeModifier
                .background(backgroundColor)
        ) {
            item {
                HeaderSection(media, isLandscape, onShowStaff = {
                    showStaff = !showStaff
                    showEpisodes = false
                    showOpeningAndEndings = false
                    showReviews = false
                    if (media.staff?.edges?.isEmpty() == true) Toast.makeText(
                        context,
                        "No staff to show",
                        Toast.LENGTH_SHORT
                    ).show()
                }, onShowEpisodes = {
                    showEpisodes = !showEpisodes
                    showStaff = false
                    showOpeningAndEndings = false
                    showReviews = false
                    if (media.streamingEpisodes.isNullOrEmpty()) Toast.makeText(
                        context,
                        "No episodes to show",
                        Toast.LENGTH_SHORT
                    ).show()
                }, onShowOpeningAndEndings = {
                    showOpeningAndEndings = !showOpeningAndEndings
                    showStaff = false
                    showEpisodes = false
                    showReviews = false
                }, onShowReviews = {
                    showReviews = !showReviews
                    showStaff = false
                    showEpisodes = false
                    showOpeningAndEndings = false
                })
            }
            if (showStaff && media.staff?.edges?.isNotEmpty() == true) item {
                StaffModalBottomSheet(
                    media.staff,
                    navController,
                    onDismissStaff = { showStaff = false }
                )
            }
            if (showEpisodes && media.streamingEpisodes?.isNotEmpty() == true) item {
                StreamingEpisodes(
                    media.streamingEpisodes,
                    onDismissEpisodes = { showEpisodes = false }
                )
            }

            if (showReviews) {
                item {
                    ReviewsSection(
                        viewModel,
                        onDismissReviews = { showReviews = false },
                        animeId,
                        apolloClient,
                        navController
                    )
                }
            }

            item { EpisodeInfo(media) }
            item { GenreChips(media.genres) }
            item { Description(media.description) }
            item { OverviewSection(media) }
            item { TagsSection(media.tags) }
            item { CharactersSection(media, navController) }
            item { RelationsSection(media.relatedMedia, navController) }
            item { RecommendationsSection(media.recommendations, navController)}
            item { media.trailer?.let { it1 -> TrailerSection(media.trailer.thumbnail, it1.site) } }
            item { StreamingLinksSection(media.externalLinks) }
        }
    }
}


@Composable
private fun HeaderSection(
    media: MediaDetails,
    isLandscape: Boolean,
    onShowStaff: () -> Unit,
    onShowEpisodes: () -> Unit,
    onShowOpeningAndEndings: () -> Unit,
    onShowReviews: () -> Unit
) {

    val headerInfo = remember(media) {
        HeaderInfo(
            title = media.title.userPreferred ?: media.title.romaji ?: "",
            yearFormat = "${media.startDate.year} • ${media.format}",
            coverImage = media.coverImage.extraLarge ?: media.coverImage.large ?: media.coverImage.medium ?: "",
            siteUrl = media.siteUrl ?: "",
            isFavorite = media.isFavourite,
            bannerImage = media.bannerImage,
            id = media.id,
            mediaType = media.type,
            popularity = media.popularity.toString(),
            favorites = media.favorites.toString(),
            averageScore = media.averageScore.toString(),
            meanScore = media.meanScore.toString(),
            status = media.status,
            color = media.coverImage.color?.let { colorFromString(it) }
        )
    }

    HeaderContent(
        headerInfo,
        isLandscape,
        onShowStaff,
        onShowEpisodes,
        onShowOpeningAndEndings,
        onShowReviews
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
    headerInfo: MediaDetails,
    onBackPress: () -> Unit,
    apolloClient: ApolloClient,
    backgroundColor: Color,
    isAtTop: Boolean
) {

    val context = LocalContext.current
    var isFavorite by remember { mutableStateOf(headerInfo.isFavourite) }

    TopAppBar(
        title = {
            Box(modifier = Modifier.height(24.dp)) {
                val transition = updateTransition(targetState = isAtTop, label = "titleTransition")
                val yOffset by transition.animateFloat(
                    label = "yOffset",
                    transitionSpec = { tween(300) }
                ) { atTop ->
                    if (atTop) -40f else 0f
                }
                val alpha by transition.animateFloat(
                    label = "alpha",
                    transitionSpec = { tween(300) }
                ) { atTop ->
                    if (atTop) 0f else 1f
                }

                Text(
                    text = headerInfo.title.userPreferred ?: "",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.offset(y = yOffset.dp),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = alpha)
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = onBackPress) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        },
        actions = {
            IconButton(onClick = {
                if (isFavorite != null) {
                    CoroutineScope(Dispatchers.IO).launch {
                        if (toggleAnimeFavorite(apolloClient, headerInfo.id, headerInfo.type)) isFavorite = !isFavorite!!
                    }
                }
            }) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = "Favorite",
                    tint = if (isFavorite == true) Color.Red else MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(onClick = {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, headerInfo.siteUrl)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share image"))
            }) {
                Icon(Icons.Filled.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(20.dp))
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = backgroundColor,
            titleContentColor = if (isAtTop) Color.Transparent else MaterialTheme.colorScheme.onBackground
        ),
    )
}


data class Stat(val value: Any, val label: String)

@Composable
private fun HeaderContent(
    headerInfo: HeaderInfo?,
    isLandscape: Boolean,
    onShowStaff: () -> Unit,
    onShowEpisodes: () -> Unit,
    onShowOpeningAndEndings: () -> Unit,
    onShowReviews: () -> Unit
) {

    var showFullscreenBanner by remember { mutableStateOf(false) }
    var showFullscreenCover by remember { mutableStateOf(false) }


    val context = LocalContext.current

    val statsData = when(headerInfo?.status) {
        "NOT_YET_RELEASED" -> {
            listOf(
                Stat(headerInfo.popularity, "Popularity"),
                Stat(headerInfo.favorites, "Favorites")
            )
        }
        else -> {
            listOf(
                Stat("${headerInfo?.meanScore ?: 0}%", "Mean Score"),
                Stat("${headerInfo?.averageScore ?: 0}%", "Average Score"),
                Stat(headerInfo?.popularity ?: "0", "Popularity"),
                Stat(headerInfo?.favorites ?: "0", "Favorites")
            )
        }
    }

    val buttons = listOf(
        ButtonInfo(Icons.Filled.Person, "staff"),
        ButtonInfo(Icons.Filled.PlayArrow, "episodes"),
        ButtonInfo(painterResource(id = R.drawable.ic_music_note), "opening and endings"),
        ButtonInfo(painterResource(id = R.drawable.ic_reviews), "reviews")
    )

    Box(
        modifier = Modifier
            .height(365.dp)
            .fillMaxWidth()
    ) {
        // Banner Image or Background
        if (headerInfo?.bannerImage != null) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(headerInfo.bannerImage)
                    .crossfade(true)
                    .build(),
                contentDescription = "Banner Image",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(125.dp)
                    .clickable {
                        showFullscreenBanner = true
                    },
                contentScale = ContentScale.Crop,
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(125.dp)
                    .background(headerInfo?.color ?: MaterialTheme.colorScheme.background)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(125.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, MaterialTheme.colorScheme.background),
                        startY = 80f,
                        endY = Float.POSITIVE_INFINITY
                    )
                )
        )

        Card(
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
                .size(width = mediaCoverImageWidth, height = mediaCoverImageHeight)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(headerInfo?.coverImage)
                    .crossfade(true)
                    .build(),
                contentDescription = "Cover Image",
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { showFullscreenCover = true },
                contentScale = ContentScale.Crop
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 178.dp, end = 16.dp, top = 20.dp)
        ) {
            Text(
                text = headerInfo?.title ?: "",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = headerInfo?.yearFormat ?: "",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

        }


        Column(
            modifier = Modifier
                .padding(start = 170.dp, bottom = 16.dp)
                .align(Alignment.BottomStart)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {

                buttons.forEachIndexed { index, buttonInfo ->
                    key(index) {
                        AnimatedButton(
                            buttonInfo,
                            index,
                            onShowStaff,
                            onShowEpisodes,
                            onShowOpeningAndEndings,
                            onShowReviews
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))
            if(statsData.size == 4 && !isLandscape) {
                Row(
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    statsData.forEachIndexed { index, stat ->
                        StatItem(stat = stat)
                        if (index < statsData.size - 1) {
                            Spacer(modifier = Modifier.width(16.dp))
                            HorizontalDivider(
                                modifier = Modifier
                                    .width(1.dp)
                                    .align(Alignment.CenterVertically),
                                thickness = 40.dp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                }
            }
            else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    statsData.forEachIndexed { index, stat ->
                        StatItem(stat = stat)
                        if (index < statsData.size - 1) {
                            Spacer(modifier = Modifier.width(16.dp))
                            HorizontalDivider(
                                modifier = Modifier
                                    .width(1.dp)
                                    .align(Alignment.CenterVertically),
                                thickness = 40.dp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                }
            }
        }

    }

    if (showFullscreenBanner) {
        FullscreenImageViewer(
            imageUrl = headerInfo?.bannerImage ?: "",
            onDismiss = { showFullscreenBanner = false }
        )
    }
    if (showFullscreenCover) {
        FullscreenImageViewer(
            imageUrl = headerInfo?.coverImage ?: "",
            onDismiss = { showFullscreenCover = false }
        )
    }
}

@SuppressLint("UseOfNonLambdaOffsetOverload")
@Composable
fun AnimatedButton(
    buttonInfo: ButtonInfo,
    index: Int,
    onShowStaff: () -> Unit,
    onShowEpisodes: () -> Unit,
    onShowOpeningAndEndings: () -> Unit, //TODO: Add opening and endings
    onShowReviews: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    val offsetX by animateFloatAsState(
        targetValue = if (visible) 0f else 100f,
        animationSpec = tween(durationMillis = 360, delayMillis = index * 80, easing = EaseOutBack),
        label = ""
    )

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        visible = true
    }

    Box(
        modifier = Modifier
            .offset(x = offsetX.dp)
            .size(36.dp)
            .clip(CircleShape)
            .border(1.dp, MaterialTheme.colorScheme.onBackground, CircleShape)
    ) {
        IconButton(
            onClick = {
                when(buttonInfo.contentDescription) {
                    "staff" -> onShowStaff ()
                    "episodes" -> onShowEpisodes()
                    "opening and endings" -> Toast.makeText(context, "Under Constructions", Toast.LENGTH_SHORT).show()
                    "reviews" -> onShowReviews()
                }
            },
            modifier = Modifier.fillMaxSize()
        ) {
            when (buttonInfo.icon) {
                is ImageVector -> Icon(
                    imageVector = buttonInfo.icon,
                    contentDescription = buttonInfo.contentDescription,
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(20.dp)
                )
                is Painter -> Icon(
                    painter = buttonInfo.icon,
                    contentDescription = buttonInfo.contentDescription,
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffModalBottomSheet(staff: Staff2, navController: NavHostController, onDismissStaff: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = { onDismissStaff() },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.wrapContentHeight(),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) }
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
        ) {
            items(staff.edges.size,key = {index -> index}) { index ->
                StaffCardMediaDetails(staff = staff.edges[index], navController = navController)
            }
        }
    }
}

@Composable
fun StaffCardMediaDetails(staff: StaffEdge, navController: NavController) {

    Card(
        modifier = Modifier
            .width(150.dp)
            .clickable {
                navController.navigate("staff/${staff.node.id}")
            },
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .height(200.dp)
                .fillMaxWidth()
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(staff.node.image.large)
                    .crossfade(true)
                    .build(),
                contentDescription = "Character Image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = staff.node.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = staff.role,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StreamingEpisodes(streamingEpisodes: List<StreamingEpisode>, onDismissEpisodes: () -> Unit) {

    val context = LocalContext.current

    ModalBottomSheet(
        onDismissRequest = { onDismissEpisodes() },
        modifier = Modifier.wrapContentHeight(),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) }
    ) {
        Row {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
            ) {
                items(streamingEpisodes.size, key = {index -> index}) { index ->
                    StreamingEpisodeCard(
                        episode = streamingEpisodes[index],
                        onClick = { context.openActionView(streamingEpisodes[index].url) }
                    )
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewsSection(
    viewModel: AnimeDetailsViewModel,
    onDismissReviews: () -> Unit,
    animeId: Int,
    apolloClient: ApolloClient,
    navController: NavController
) {

    var selectedIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf("Newest") }
    var selectedOption2 by remember { mutableStateOf("Newest") }
    val scrollState = rememberLazyStaggeredGridState()


    viewModel.fetchMediaReviews(animeId, ReviewSort.CREATED_AT_DESC)
    viewModel.fetchMediaDiscussions(animeId, ThreadSort.CREATED_AT_DESC)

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
        ModalBottomSheet(
            onDismissRequest = { onDismissReviews() },
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) }
        ) {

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
                        discussionSortFunc(viewModel, animeId, selectedOption)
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
                    state = scrollState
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
                        state = scrollState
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

fun reviewSortFunc(viewModel: AnimeDetailsViewModel, animeId: Int, selectedOption : String) {
    when(selectedOption) {
        "Newest" -> { viewModel.fetchMediaReviews(animeId, ReviewSort.CREATED_AT_DESC)}
        "Oldest" -> { viewModel.fetchMediaReviews(animeId, ReviewSort.CREATED_AT)}
        "Highest Rated" ->  { viewModel.fetchMediaReviews(animeId, ReviewSort.RATING_DESC)}
        "Lowest Rated" -> { viewModel.fetchMediaReviews(animeId, ReviewSort.RATING)}
        "Highest Score" -> { viewModel.fetchMediaReviews(animeId, ReviewSort.SCORE_DESC)}
        "Lowest Score" -> { viewModel.fetchMediaReviews(animeId, ReviewSort.SCORE) }
        else -> { viewModel.fetchMediaReviews(animeId, ReviewSort.CREATED_AT_DESC)}
    }
}

fun reviewSortFuncNextPages(viewModel: AnimeDetailsViewModel, animeId: Int, selectedOption : String) {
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

fun discussionSortFunc(viewModel: AnimeDetailsViewModel, animeId: Int, selectedOption : String) {
    when(selectedOption) {
        "Newest" -> { viewModel.fetchMediaDiscussions(animeId, ThreadSort.CREATED_AT_DESC)}
        "Oldest" -> { viewModel.fetchMediaDiscussions(animeId, ThreadSort.CREATED_AT)}
        "Replied Newest" ->  { viewModel.fetchMediaDiscussions(animeId, ThreadSort.REPLIED_AT_DESC)}
        "Replied Oldest" -> { viewModel.fetchMediaDiscussions(animeId, ThreadSort.REPLIED_AT)}
        "View Count Desc." -> { viewModel.fetchMediaDiscussions(animeId, ThreadSort.VIEW_COUNT_DESC)}
        "View Count Asc." -> { viewModel.fetchMediaDiscussions(animeId, ThreadSort.VIEW_COUNT)}
        else -> { viewModel.fetchMediaDiscussions(animeId, ThreadSort.CREATED_AT_DESC)}
    }

}

fun discussionSortFuncNextPages(viewModel: AnimeDetailsViewModel, animeId: Int, selectedOption : String) {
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

    var userRating by remember {
        mutableStateOf(review.userRating)
    }

    var upVotes by remember {
        mutableIntStateOf(review.rating)
    }

    var downVotes by remember {
        mutableIntStateOf(review.ratingAmount - review.rating)
    }

    val getScoreColor: (Int) -> Color = { score ->
        when(score) {
            in 90..100 -> Color(0xFF00E5FF) // Bright cyan
            in 76..89 -> Color(0xFF4CAF50)  // Green
            in 70..75 -> Color(0xFFFFEB3B)  // Yellow
            in 60..69 -> Color(0xFF9E9E9E)  // Light gray
            else -> Color(0xFFFF5252)       // Red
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
                // Navigate to review detail
            },
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1E1E1E)
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFF2A2A2A))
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
                        indication = ripple(color = Color(0xFF3A3A3A)),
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
                        .border(2.dp, Color(0xFF3A3A3A), CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    review.user.name?.let {
                        Text(
                            text = it,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFE0E0E0),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = formatCreatedAt(review.createdAt),
                        color = Color(0xFF9E9E9E),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = review.summary,
                color = Color(0xFFB0B0B0),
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
                                    Color(0xFF1B4332)
                                else
                                    Color.Transparent,
                                RoundedCornerShape(20.dp)
                            )
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(
                                indication = ripple(
                                    bounded = false,
                                    radius = 20.dp,
                                    color = Color(0xFF4CAF50)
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
                                Color(0xFF4CAF50)
                            else
                                Color(0xFF9E9E9E),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = formatCount(upVotes),
                            color = if (userRating?.rawValue == "UP_VOTE")
                                Color(0xFF4CAF50)
                            else
                                Color(0xFF9E9E9E),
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
                                    Color(0xFF4A1A1A)
                                else
                                    Color.Transparent,
                                RoundedCornerShape(20.dp)
                            )
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(
                                indication = ripple(
                                    bounded = false,
                                    radius = 20.dp,
                                    color = Color(0xFFFF5252)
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
                                Color(0xFFFF5252)
                            else
                                Color(0xFF9E9E9E),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = formatCount(downVotes),
                            color = if (userRating?.rawValue == "DOWN_VOTE")
                                Color(0xFFFF5252)
                            else
                                Color(0xFF9E9E9E),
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
//                navController.navigate("thread/${discussion.id}")
            },
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1E1E1E) // Dark background
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFF2A2A2A))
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
                        .border(2.dp, Color(0xFF3A3A3A), CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    discussion.user.name?.let {
                        Text(
                            text = it,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFE0E0E0),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = formatCreatedAt(discussion.createdAt),
                        color = Color(0xFF9E9E9E),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Title and body section
            Text(
                text = discussion.title,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                lineHeight = 20.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = discussion.body,
                color = Color(0xFFB0B0B0),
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
                        tint = Color(0xFF9E9E9E),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = formatCount(discussion.viewCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF9E9E9E)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Icon(
                        painter = painterResource(R.drawable.ic_reply),
                        contentDescription = "Replies",
                        tint = Color(0xFF9E9E9E),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = formatCount(commentCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF9E9E9E)
                    )
                }

                // Like section
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = formatCount(likeCount),
                        color = if (isLiked) Color(0xFFFF6B6B) else Color(0xFF9E9E9E),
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
                                    color = Color(0xFFFF6B6B)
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
                                if (isLiked) Color(0xFF2A1A1A) else Color.Transparent,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (isLiked) Color(0xFFFF6B6B) else Color(0xFF9E9E9E),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun formatCreatedAt(timestamp: Int): String {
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


data class SegmentedButtonItem(val icon: Int, val s: String)


@Composable
fun SegmentedButton(
    modifier: Modifier = Modifier,
    items: List<SegmentedButtonItem>,
    selectedItemIndex: Int,
    onItemSelected: (Int) -> Unit
) {

    Row(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF2C2C2E))
    ) {
        items.forEachIndexed { index, item ->
            val isSelected = index == selectedItemIndex

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                // Selection background - only visible for selected item
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF7C7CF5))
                    )
                }

                // Icon button
                IconButton(
                    onClick = { onItemSelected(index) },
                    modifier = Modifier.fillMaxSize()
                ) {
                    val scale by animateFloatAsState(
                        targetValue = if (isSelected) 1.2f else 1f,
                        animationSpec = spring(
                            dampingRatio = 0.7f,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "icon scale"
                    )

                    Icon(
                        painter = painterResource(id = item.icon),
                        contentDescription = item.s,
                        tint = Color.White,
                        modifier = Modifier.graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                    )
                }
            }
        }
    }
}


data class ButtonInfo(
    val icon: Any,
    val contentDescription: String
)

@Composable
fun StatItem(stat: Stat) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stat.label,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            fontSize = 12.sp,
        )
        Text(
            text = formatNumber(stat.value.toString()),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
    }
}


@Immutable
data class HeaderInfo(
    val title: String,
    val yearFormat: String,
    val siteUrl: String,
    val isFavorite: Boolean?,
    val id: Int,
    val mediaType: String,
    val coverImage: String,
    val popularity: String,
    val favorites: String,
    val averageScore: String? = null,
    val meanScore: String? = null,
    val status: String? = null,
    val bannerImage: String?,
    val color: Color? = null
)


@Composable
private fun EpisodeInfo(anime: MediaDetails) {
    val isAiring =
        anime.nextAiringEpisode?.episode != 0 && anime.nextAiringEpisode?.episode != null && anime.status == "RELEASING"

    val episodeInfo : String = when(anime.type) {
        "ANIME" -> {
            if (isAiring)
                "Episodes: ${(anime.nextAiringEpisode.episode).minus(1)}/${anime.episodes ?: "??"}"
            else
                "Episodes: ${anime.episodes ?: "??"}"
        }
        else -> {
            "Chapters: ${anime.chapters ?: "??"}"
        }
    }


    val startDate = anime.startDate.let { "Start Date: ${it.day}/${it.month}/${it.year}" }

    val nextEpisodeInfo = remember(anime.nextAiringEpisode) {
        if (isAiring) {
            val (timeUntil, type) = timeConverter(anime.nextAiringEpisode.timeUntilAiring.toLong())
            when (type) {
                "day" -> "Next Episode: $timeUntil days"
                "hour" -> "Next Episode: $timeUntil hours"
                else -> "Next Episode: $timeUntil minutes"
            }
        } else {
            null
        }
    }

    if (isAiring) {
        Column(modifier = Modifier.padding(end = 16.dp, start = 16.dp, bottom = 16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = episodeInfo,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = startDate,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiaryContainer
                )

            }

            nextEpisodeInfo?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 16.dp, start = 16.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = episodeInfo,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.tertiary
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = startDate,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.tertiaryContainer
            )
        }
    }
}


@Composable
private fun GenreChips(
    genre: List<String>
) {

    if (genre.isNotEmpty()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
//            items(genre.size, key = { it }) { index ->
//                GenreCard(image = when(genre[index]) {
//                    "Action" -> genres.value?.action
//                    "Adventure" -> genres.value?.adventure
//                    "Comedy" -> genres.value?.comedy
//                    "Drama" -> genres.value?.drama
//                    "Ecchi" -> genres.value?.ecchi
//                    "Fantasy" -> genres.value?.fantasy
//                    "Hentai" -> genres.value?.hentai
//                    "Horror" -> genres.value?.horror
//                    "Mahou Shoujo" -> genres.value?.mahouShoujo
//                    "Mecha" -> genres.value?.mecha
//                    "Music" -> genres.value?.music
//                    "Mystery" -> genres.value?.mystery
//                    "Psychological" -> genres.value?.psychological
//                    "Romance" -> genres.value?.romance
//                    "Sci-Fi" -> genres.value?.sciFi
//                    "Slice of Life" -> genres.value?.sliceOfLife
//                    "Sports" -> genres.value?.sports
//                    "Supernatural" -> genres.value?.supernatural
//                    "Thriller" -> genres.value?.thriller
//                    else -> ""
//                } ?: "", text = genre[index] )

                items(genre.size, key = {it}) {
                    AssistChip(
                        label = {
                            Text(
                                text = genre[it],
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        },
                        onClick = {/*TODO*/ },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            labelColor = MaterialTheme.colorScheme.tertiary
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }

        }
    }
}


@SuppressLint("ServiceCast")
@Composable
private fun Description(description: String?) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    val htmlText = description?.trimIndent()

    Column(
        modifier = Modifier
            .padding(16.dp)
            .animateContentSize()
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Description",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.tertiary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                painter = painterResource(id = R.drawable.ic_copy),
                contentDescription = "Copy",
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier
                    .size(20.dp)
                    .clickable {
                        if (description != null) {
                            copyToClipboard(context, description)
                        }
                    }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = htmlText?.let { htmlToSpanned(it) }?.toString() ?: "No description available.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.tertiaryContainer,
            maxLines = if (expanded) Int.MAX_VALUE else 5,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.clickable { expanded = !expanded }
        )
        if (!expanded) {
            TextButton(onClick = { expanded = true }) {
                Text("Show More")
            }
        }
    }
}


@Composable
private fun CharactersSection(
    anime: MediaDetails,
    navController: NavHostController
) {

    if (anime.characters.edges?.isNotEmpty() == true) {
        Column(modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)) {
            Text(
                text = "Characters",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.tertiary ,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp)
            ) {
                items(anime.characters.edges, key = { it.node?.id ?: 0 }) { character ->
                    CharacterCard(character = character, navController = navController)
                }
            }
        }
    }
}

@Composable
private fun CharacterCard(
    character: CharacterEdge,
    navController: NavHostController
) {

    val voiceActors = remember { character.voiceActors ?: emptyList() }
    val pagerState = rememberPagerState(pageCount = { voiceActors.size })

    val coroutineScope = rememberCoroutineScope()

    Card(
        modifier = Modifier
            .width(150.dp)
            .clickable {
                character.node?.id?.let { characterId ->
                    navController.navigate("character/$characterId")
                }
            },
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .height(200.dp)
                    .fillMaxWidth()
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(character.node?.image?.large)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Character Image",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = character.node?.name?.userPreferred ?: "Unknown",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = character.role.toString(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (voiceActors.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        VoiceActorItem(voiceActor = voiceActors[page], navController)
                    }

                    // Left navigation arrow
                    if (pagerState.currentPage > 0) {
                        IconButton(
                            onClick = {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                }
                            },
                            modifier = Modifier.align(Alignment.BottomStart)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Previous Voice Actor",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Right navigation arrow
                    if (pagerState.currentPage < voiceActors.size - 1) {
                        IconButton(
                            onClick = {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            },
                            modifier = Modifier.align(Alignment.BottomEnd)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Next Voice Actor",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceActorItem(voiceActor: VoiceActorNode, navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { navController.navigate("staff/${voiceActor.id}") },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(voiceActor.image?.medium)
                .crossfade(true)
                .build(),
            contentDescription = "Voice Actor Image",
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(4.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = voiceActor.name?.userPreferred ?: "Unknown",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = voiceActor.languageV2 ?: "Unknown Language",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}


@Composable
private fun OverviewSection(anime: MediaDetails) {

    val preparedData = remember(anime) {
        PreparedAnimeData(
            romaji = anime.title.romaji ?: "N/A",
            english = anime.title.english ?: "N/A",
            duration = "${anime.duration ?: "?"} min per ep",
            status = anime.status ?: "N/A",
            season = "${anime.season} ${anime.seasonYear}",
            startDate = anime.startDate.let { "${it.day}/${it.month}/${it.year}" },
            studioList = anime.studios?.nodes?.filterNotNull()
                ?.filter { it.isAnimationStudio }?.joinToString(", ") { it.name } ?: "",
            synonyms = anime.synonyms ?: emptyList()
        )
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Overview",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.tertiary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        with(preparedData) {
            OverviewItem("Romaji", romaji)
            if (english != "N/A") OverviewItem("English", english)
            if (synonyms != null) OverviewItem("Synonyms", synonyms.joinToString("\n"))
            OverviewItem("Duration", duration)
            OverviewItem("Status", status, showStatusDot = true, status = anime.status)
            OverviewItem("Season", season)
            OverviewItem("Start Date", startDate)
            OverviewItem("Studios", studioList)
        }
    }
}

@Immutable
data class PreparedAnimeData(
    val romaji: String,
    val english: String,
    val synonyms: List<String?>?,
    val duration: String,
    val status: String,
    val season: String,
    val startDate: String,
    val studioList: String
)



@Composable
fun OverviewItem(label: String, value: String, showStatusDot: Boolean = false, status: String? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color =MaterialTheme.colorScheme.tertiaryContainer, modifier = Modifier.weight(1f))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Text(text = value, color = MaterialTheme.colorScheme.tertiary)
            if (showStatusDot && status == "RELEASING") {
                Spacer(modifier = Modifier.width(4.dp))
                AnimatedStatusDot()
            }
        }
    }
}


@Composable
private fun TagsSection(tagList: List<Tag>?) {

    val tags = remember(tagList) {
        tagList?.sortedByDescending { it.rank } ?: emptyList()
    }

    if (tags.isNotEmpty()) {
        Column(modifier = Modifier.padding(bottom = 12.dp)) {
            Text(
                text = "Tags",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.tertiary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(contentPadding = PaddingValues(start = 16.dp, end = 16.dp)) {
                items(tags.size, key = { it }) { index ->
                    AssistChip(
                        onClick = { },
                        label = { Text("${tags[index].name} : ${tags[index].rank}%" , color = MaterialTheme.colorScheme.tertiary) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            labelColor = MaterialTheme.colorScheme.tertiary
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }
        }
    }
}




@Composable
private fun RelationsSection(
    relatedMedia: RelatedMedia?,
    navController: NavHostController,
) {

    val context = LocalContext.current

    if (relatedMedia != null) {
        if (relatedMedia.edge.isNotEmpty()) {
            Column(modifier = Modifier.padding(bottom = 16.dp)) {
                Text(
                    text = "Relations",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp)
                ) {
                    items(relatedMedia.edge) { node ->
                        AnimeCardRelations(node, navController, context)
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimeCardRelations(
    media: RelatedMediaEdge,
    navController: NavController,
    context: Context,
) {
    val isPressed = remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed.value) 0.98f else 1f,
        animationSpec = tween(durationMillis = 150),
        label = ""
    )
    val elevation by animateDpAsState(
        targetValue = if (isPressed.value) 3.dp else 5.dp,
        animationSpec = tween(durationMillis = 150),
        label = ""
    )

    val cardModifier = Modifier
        .size(width = mediaCoverImageWidth, height = mediaCoverImageHeight)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            shadowElevation = elevation.toPx()
        }

    val imageRequest = ImageRequest.Builder(context)
        .data(media.node.coverImage.large)
        .crossfade(true)
        .build()

    Card(
        modifier = cardModifier.detectPressAndNavigate(
            onPress = { isPressed.value = true },
            onRelease = { isPressed.value = false }
        ) {
            navigateToAnimeDetails(media.node.id, navController)
        },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AnimeImage(imageRequest)
            GradientOverlay()
            AnimeInfoRelations(media)
        }
    }
}

@Composable
private fun AnimeImage(imageRequest: ImageRequest) {
    AsyncImage(
        model = imageRequest,
        contentDescription = "Anime Cover Image",
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop
    )
}

@Composable
private fun GradientOverlay() {
    val gradientBrush = Brush.verticalGradient(
        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f)),
        startY = 100f
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradientBrush)
    )
}

@Composable
private fun AnimeInfoRelations(media: RelatedMediaEdge) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Surface(modifier = Modifier.align(Alignment.TopStart), color = Color.Transparent) {
            if (media.node.format?.isNotBlank() == true) {
                DarkLabelOverlay(text = media.node.format)
            }
        }

        Column(
            modifier = Modifier.align(Alignment.BottomStart)
        ) {
            Text(
                text = media.node.title.userPreferred ?: "",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = media.relationType.toString(),
                style = MaterialTheme.typography.bodySmall.copy(color = media.node.coverImage.color?.let { colorFromString(it)} ?: Color.White)
            )
            if (media.node.meanScore != 0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = Color.Yellow,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${media.node.meanScore}%",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.White)
                    )
                }
            }
        }
    }
}

@Composable
private fun RecommendationsSection(
    recommendations: Recommendation,
    navController: NavHostController,
) {
    val context = LocalContext.current


    if (recommendations.edges.isNotEmpty()) {
        Column(modifier = Modifier.padding(bottom = 16.dp)) {
            Text(
                text = "Recommendations",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.tertiary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp)
            ) {
                items(recommendations.edges) { node ->
                    AnimeCardRecommendations(node, navController, context)
                }
            }
        }
    }
}

@Composable
private fun AnimeCardRecommendations(
    media: MediaRecommendationEdge,
    navController: NavController,
    context: Context
) {
    val isPressed = remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed.value) 0.98f else 1f,
        animationSpec = tween(durationMillis = 150),
        label = ""
    )
    val elevation by animateDpAsState(
        targetValue = if (isPressed.value) 3.dp else 5.dp,
        animationSpec = tween(durationMillis = 150),
        label = ""
    )

    val cardModifier = Modifier
        .size(width = mediaCoverImageWidth, height = mediaCoverImageHeight)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            shadowElevation = elevation.toPx()
        }

    val imageRequest = ImageRequest.Builder(context)
        .data(media.node.coverImage.large)
        .crossfade(true)
        .build()

    Card(
        modifier = cardModifier.detectPressAndNavigate(
            onPress = { isPressed.value = true },
            onRelease = { isPressed.value = false }
        ) {
            navigateToAnimeDetails(media.node.id, navController)
        },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AnimeImage(imageRequest)
            GradientOverlay()
            AnimeInfoRecommendations(media)
        }
    }
}

@Composable
fun AnimeInfoRecommendations(media: MediaRecommendationEdge) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Surface(modifier = Modifier.align(Alignment.TopStart), color = Color.Transparent) {
            if (media.node.format.isNotBlank()) {
                DarkLabelOverlay(text = media.node.format)
            }
        }

        Column(
            modifier = Modifier.align(Alignment.BottomStart)
        ) {
            Text(
                text = media.node.title.userPreferred ?: "",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (media.node.meanScore != 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = Color.Yellow,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${media.node.meanScore}%",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Color.White)
                        )
                    }
                }

                Row (verticalAlignment = Alignment.CenterVertically){
                    Icon(
                        imageVector = Icons.Default.ThumbUp,
                        contentDescription = "Recommendation count",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${media.node.rating}",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.White)
                    )
                }
            }
        }

    }
}

@Composable
fun TrailerSection(thumbnail: String?, site: String) {
    if(!thumbnail.isNullOrEmpty() && site.isNotEmpty()) {
        Column {
            Text(
                text = "Trailer",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.tertiary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            YouTubeThumbnail(thumbnail = thumbnail)

        }
    }
}


@Composable
private fun StreamingLinksSection(links: List<ExternalLink>?) {

    val streamingLinks = remember { links?.filter { it.type == "STREAMING" } ?: emptyList() }
    val otherLinks = remember { links?.filter { it.type != "STREAMING" } ?: emptyList() }

    val context = LocalContext.current

    if (streamingLinks.isNotEmpty()) {
        Column{
            Text(
                text = "Streaming Links",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.tertiary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            LazyRow(
                contentPadding = PaddingValues(bottom = 16.dp, start = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                items(streamingLinks.size, key = { it }) { index ->
                    AssistChip(
                        onClick = { streamingLinks[index].url.let { context.openActionView(it) } },
                        label = {
                            Text(text = streamingLinks[index].site, color = MaterialTheme.colorScheme.tertiary)
                        },
                        leadingIcon = {
                            if (streamingLinks[index].icon.isNotEmpty()) {
                                AsyncImage(
                                    model = streamingLinks[index].icon,
                                    contentDescription = "Icons",
                                    modifier = Modifier.size(20.dp),
                                    colorFilter = ColorFilter.tint(colorFromString(streamingLinks[index].color))
                                )
                            }
                        }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }
        }
    }

    if (otherLinks.isNotEmpty()) {
        Column{
            Text(
                text = "Other Links",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.tertiary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            LazyRow(
                contentPadding = PaddingValues(bottom = 24.dp, start = 16.dp, end = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {

                items(otherLinks.size, key = { it }) { index ->
                    AssistChip(
                        onClick = { otherLinks[index].url.let { context.openActionView(it) } },
                        label = {
                            Text(text = otherLinks[index].site, color = MaterialTheme.colorScheme.tertiary)
                            if (otherLinks[index].language == "Japanese") Text(text = "\tJP", color = Color.Cyan)
                        },
                        leadingIcon = {
                            if(otherLinks[index].icon.isNotEmpty()) {
                                AsyncImage(
                                    model = otherLinks[index].icon,
                                    contentDescription = "Icons",
                                    modifier = Modifier.size(20.dp),
                                    colorFilter = when (otherLinks[index].site) {
                                        "Twitter" -> ColorFilter.tint(MaterialTheme.colorScheme.onBackground)
                                        else -> ColorFilter.tint(colorFromString(otherLinks[index].color))
                                    })
                            }
                        }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }
        }
    }
}


@Composable
fun FloatingMediaButton(
    media: MediaDetails,
    viewModel: AnimeDetailsViewModel,
    user: User,
    navController: NavHostController
) {

    var show by remember { mutableStateOf(false) }


    val (icon, backgroundColor) = when (media.mediaListEntry?.status) {
        MediaListStatus.CURRENT -> Icons.Filled.PlayArrow to Color(0xFF2F8133)
        MediaListStatus.PLANNING -> painterResource(id = R.drawable.ic_planning) to Color(0xFFC59A00)
        MediaListStatus.COMPLETED -> Icons.Filled.Check to Color.Blue
        MediaListStatus.DROPPED -> Icons.Filled.Close to Color.Red
        MediaListStatus.PAUSED -> painterResource(id = R.drawable.ic_stop) to Color(0xFFB2C000)
        MediaListStatus.REPEATING -> Icons.Filled.Refresh to Color.Magenta
        else -> when(media.mediaListEntry?.id) {
            null -> Icons.Filled.Add to Color.White
            else -> Icons.Filled.Create to Color.LightGray
        }
    }

    FloatingActionButton(
        onClick ={ show = true },
        containerColor = backgroundColor,
        shape = CircleShape,
    ) {
        when (icon) {
            is ImageVector -> {
                Icon(
                    imageVector = icon,
                    contentDescription = "Status: ${media.mediaListEntry?.status}"
                )
            }

            else -> {
                Icon(
                    painter = icon as Painter,
                    contentDescription = "Status: ${media.mediaListEntry?.status}"
                )
            }
        }
    }

    if (show) {
        if (user.isLoggedIn == true) {
            viewModel.modalBottomSheetLaunched()
            ListEditor(media = media, viewModel = viewModel) {
                show = false
            }
        }
        else
            navController.navigate("login")
    }
}