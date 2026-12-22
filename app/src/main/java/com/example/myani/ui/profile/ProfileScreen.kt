package com.example.myani.ui.profile

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings // Added import for Settings icon
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import coil.transform.CircleCropTransformation
import com.example.myani.R
import com.example.myani.data.response.FollowersSection
import com.example.myani.data.response.ViewerDetails
import com.example.myani.helper.FullscreenImageViewer
import com.example.myani.helper.LoadingScreen
import com.example.myani.helper.airingAt
import com.example.myani.helper.copyToClipboard
import com.example.myani.helper.getColorHex
import com.example.myani.helper.htmlToSpanned
import com.example.myani.ui.ErrorScreen
import com.example.myani.ui.items.AnimeCardFavorite
import com.example.myani.ui.home.ShimmerAnimationBanner
import com.example.myani.ui.staff.EmptyStateMessage


@Composable
fun ProfileScreen(
    viewModel: ProfileScreenViewModel,
    navController: NavController,
    authUserId: Int,
    isViewer: Boolean,
) {


    val fetchUser = remember {
        { viewModel.fetchViewerInformation() }
    }

    LaunchedEffect(fetchUser) {
        fetchUser()
    }

    val state = viewModel.uiState.collectAsState()


    val context = LocalContext.current

    when {
        state.value.isLoading -> {
            LoadingScreen()
        }
        state.value.error != null -> {
            ErrorScreen(errorMessage = state.value.error, onRetry = fetchUser)
        }
        state.value.viewer != null -> {
            ProfileScreenContent(
                viewer = state.value.viewer!!,
                context,
                navController,
                viewModel,
                isViewer,
                state.value.viewer?.options?.profileColor,
                authUserId
            )
        }
    }
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun ProfileScreenContent(
    viewer: ViewerDetails,
    context: Context,
    navController: NavController,
    viewModel: ProfileScreenViewModel,
    isViewer: Boolean,
    profileColor: String? = null,
    authUserId: Int
) {

    var onFollowersClick by remember { mutableStateOf(false) }
    var onFollowingClick by remember { mutableStateOf(false) }

    val followersUIState = viewModel.followers.collectAsState()
    val followingUIState = viewModel.following.collectAsState()
    val loadingFavorites = viewModel.uiState.collectAsState().value.loadingFavorites


    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopBar(onBackPress = { navController.popBackStack() }, title = null)
        }
    ) {
        LazyColumn {
            item {
                ProfileTop(viewer, context)
            }
            item {
                ProfileDetails(viewer, context, navController, isViewer)
            }
            item {
                ListsSection(
                    onAnimeListClicked = { navController.navigate("anime_list/$authUserId/$profileColor") },
                    onMangaListClicked = { navController.navigate("manga_list/$authUserId/$profileColor") }
                )
            }
            item {
                FollowersSection(
                    onFollowersClicked = { onFollowersClick = true },
                    onFollowingClicked = { onFollowingClick = true }
                )
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
            item {
                FavoritesSection(
                    viewer, context, navController,
                    loadingCategories = loadingFavorites,
                    onLoadMore = viewModel::loadMoreFavorites
                )
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (viewer.about != null)
                item { Description(viewer.about) }
        }
        LaunchedEffect(onFollowersClick) {
            if (onFollowersClick) viewModel.fetchFollowers(userId = authUserId)
        }
        LaunchedEffect(onFollowingClick) {
            if (onFollowingClick) viewModel.fetchFollowing(userId = authUserId)
        }
        if (onFollowersClick) {
            if (followersUIState.value.followers != null) {
                FollowersScreen(
                    onDismiss = { onFollowersClick = false },
                    followers = followersUIState.value,
                    navController = navController,
                    viewModel = viewModel
                )
            }
        }
        if (onFollowingClick) {
            if (followingUIState.value.followers != null) {
                FollowersScreen(
                    onDismiss = { onFollowingClick = false },
                    followers = followingUIState.value,
                    navController = navController,
                    viewModel = viewModel
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FollowersScreen(
    onDismiss: () -> Unit,
    followers: FollowersUIState,
    navController: NavController,
    viewModel: ProfileScreenViewModel
) {
    ModalBottomSheet(
        onDismissRequest = { onDismiss() },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.wrapContentHeight(),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) }

    ) {

        if(followers.followers?.followers?.size == 0) {
            EmptyStateMessage(message = "No followers found")
        }
        else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.height(180.dp)
            ) {
                items(followers.followers?.followers?.size ?: 0) { index ->
                    FollowCard(
                        followers = followers.followers?.followers!![index],
                        navController = navController,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
fun FollowCard(followers: FollowersSection, navController: NavController, viewModel: ProfileScreenViewModel) {

    val followersId = followers.id

    Box(modifier = Modifier
        .wrapContentWidth()
        .height(180.dp)
        .clickable {
            navController.navigate("profile2/$followersId")
        }
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(followers.avatar.large)
                    .transformations(listOf(CircleCropTransformation()))
                    .build(),
                contentDescription = "Follow Card",
                modifier = Modifier
                    .size(100.dp)
                    .clip(RectangleShape),
                contentScale = ContentScale.Crop,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = followers.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun FollowersSection(
    onFollowersClicked: () -> Unit,
    onFollowingClicked: () -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp)) {
        OutlinedButton(
            onClick = onFollowersClicked,
            shape = RoundedCornerShape(92.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                "Followers",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        OutlinedButton(
            onClick = onFollowingClicked,
            shape = RoundedCornerShape(92.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                "Following",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}


@Composable
fun ProfileTop(viewer: ViewerDetails, context: Context) {

    var showFullscreenBanner by remember { mutableStateOf(false) }

    Box(modifier = Modifier
        .height(150.dp)
        .fillMaxWidth()
    ) {
        if(viewer.bannerImage != null) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(viewer.bannerImage)
                    .crossfade(true)
                    .build(),
                contentDescription = "Banner Image",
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.67f)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent, MaterialTheme.colorScheme.background
                        ), startY = 0f, endY = Float.POSITIVE_INFINITY
                    )
                )
        )
    }

    if (showFullscreenBanner)
        viewer.bannerImage?.let { FullscreenImageViewer(it, onDismiss = {showFullscreenBanner = false}) }

}

@Composable
fun ProfileDetails(
    viewer: ViewerDetails,
    context: Context,
    navController: NavController,
    isViewer: Boolean,
    notAuth: Boolean = false,
    onFollowClick: () -> Unit = {},
    isTogglingFollow: Boolean = false
) {

    var showFullscreenAvatar by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
        ) {
            Row(modifier = Modifier.align(Alignment.TopStart), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(viewer.avatar?.large ?: viewer.avatar?.medium)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Avatar",
                    modifier = Modifier
                        .background(Color.White, CircleShape)
                        .align(Alignment.CenterVertically)
//                        .border(
//                            2.dp, MaterialTheme.colorScheme.onBackground, CircleShape
//                        )
                        .clip(CircleShape)
                        .size(72.dp)
                        .clickable { showFullscreenAvatar = true }
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = viewer.name.toString(),
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    if (notAuth) {
                        FollowButton(
                            isFollowing = viewer.isFollowing == true,
                            isLoading = isTogglingFollow,
                            onClick = onFollowClick
                        )
                    }
                }
            }

            Row(modifier = Modifier.align(Alignment.CenterEnd), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, viewer.siteUrl)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share profile"))
                }, modifier = Modifier.size(24.dp)) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "Share",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(20.dp)
                    )
                }
                if(isViewer) {
                    Spacer(modifier = Modifier.width(12.dp))

                    IconButton(
                        onClick = { navController.navigate("settings") },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Box(modifier = Modifier.padding(end = 8.dp)) {
                        IconButton(
                            onClick = { navController.navigate("notifications") },
                            modifier = Modifier.size(24.dp)
                        ) {
                            when (viewer.unreadNotificationCount) {
                                0 -> Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = "Notifications",
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                                else -> Icon(
                                    imageVector = Icons.Filled.Notifications,
                                    contentDescription = "Notifications",
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }

                        if (viewer.unreadNotificationCount != null && viewer.unreadNotificationCount > 0) {
                            val badgeText = if (viewer.unreadNotificationCount <= 99)
                                viewer.unreadNotificationCount.toString() else "99+"

                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 6.dp, y = (-4).dp)
                                    .size(16.dp)
                                    .background(
                                        getColorHex(viewer.options?.profileColor.toString()),
                                        CircleShape
                                    )
                                    .border(1.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = badgeText,
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    style = TextStyle(
                                        lineHeight = 10.sp,
                                        platformStyle = PlatformTextStyle(
                                            includeFontPadding = false
                                        ),
                                        lineHeightStyle = LineHeightStyle(
                                            alignment = LineHeightStyle.Alignment.Center,
                                            trim = LineHeightStyle.Trim.Both
                                        )
                                    ),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    if (showFullscreenAvatar)
        viewer.avatar?.large?.let { FullscreenImageViewer(it, onDismiss = {showFullscreenAvatar = false}) }
}

@Composable
private fun FollowButton(
    isFollowing: Boolean,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    val containerColor = if (isFollowing)
        MaterialTheme.colorScheme.surfaceVariant
    else
        MaterialTheme.colorScheme.primary
    val contentColor = if (isFollowing)
        MaterialTheme.colorScheme.onSurfaceVariant
    else
        MaterialTheme.colorScheme.onPrimary

    Button(
        onClick = onClick,
        enabled = !isLoading,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.7f),
            disabledContentColor = contentColor.copy(alpha = 0.7f)
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
        modifier = Modifier.height(36.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = contentColor
            )
        } else {
            Icon(
                imageVector = if (isFollowing) Icons.Filled.Check else Icons.Filled.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isFollowing) "Following" else "Follow",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ListsSection(onAnimeListClicked: () -> Unit, onMangaListClicked: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp)) {
        OutlinedButton(
            onClick = onAnimeListClicked,
            shape = RoundedCornerShape(92.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                "Anime List",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        OutlinedButton(
            onClick = onMangaListClicked,
            shape = RoundedCornerShape(92.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                "Manga List",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}


@Composable
fun FavoritesSection(
    viewer: ViewerDetails,
    context: Context,
    navController: NavController,
    loadingCategories: Set<FavoriteCategory> = emptySet(),
    onLoadMore: (FavoriteCategory) -> Unit = {}
) {

    val scrollState = rememberLazyListState()
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }

    val selectedCategory = FavoriteCategory.entries[selectedIndex]
    val hasMore = viewer.favourites?.hasMore(selectedCategory) == true
    val isLoadingMore = selectedCategory in loadingCategories

    // Request the next page once the user scrolls within a few cards of the end of the row.
    val nearEnd by remember {
        derivedStateOf {
            val info = scrollState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: return@derivedStateOf false
            lastVisible >= info.totalItemsCount - 4
        }
    }
    LaunchedEffect(nearEnd, hasMore, selectedCategory, scrollState.layoutInfo.totalItemsCount) {
        if (nearEnd && hasMore) onLoadMore(selectedCategory)
    }

    // Determine if scrolled based on horizontal scroll position
    val isScrolled = remember {
        derivedStateOf {
            scrollState.firstVisibleItemIndex > 0 ||
                    (scrollState.firstVisibleItemScrollOffset > 10 && scrollState.firstVisibleItemIndex == 0)
        }
    }

    Box {
        Column {
            Text(
                text = "Favorites",
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Medium,
                fontSize = 20.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                // Pill button that collapses on scroll
                VerticalPillSegmentedButton(
                    modifier = Modifier.padding(start = 16.dp, end = 8.dp),
                    items = listOf(
                        SegmentedButtonItem2(R.drawable.ic_film, "Anime"),
                        SegmentedButtonItem2(R.drawable.ic_chapter, "Manga"),
                        SegmentedButtonItem2(R.drawable.ic_profile, "Character"),
                        SegmentedButtonItem2(R.drawable.ic_voice, "Staff")
                    ),
                    selectedItemIndex = selectedIndex,
                    onItemSelected = { selectedIndex = it },
                    isCollapsed = isScrolled.value
                )

                // Content
                LazyRow(
                    state = scrollState,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    when(selectedIndex) {
                        0 -> {
                            if (viewer.favourites?.animeFavorites?.nodes?.size != 0)
                                items(count = viewer.favourites?.animeFavorites?.nodes?.size!!) {
                                    AnimeCardFavorite(
                                        title = viewer.favourites.animeFavorites.nodes[it].title?.userPreferred,
                                        coverImage = viewer.favourites.animeFavorites.nodes[it].coverImage?.large,
                                        navController = navController,
                                        context = context,
                                        id = viewer.favourites.animeFavorites.nodes[it].id!!,
                                        type = "ANIME",
                                    )
                                }
                            else
                                item {
                                    EmptyStateMessage(message = "No favorite anime found")
                                }
                        }
                        1 -> {
                            if (viewer.favourites?.mangaFavorites?.nodes?.size != 0)
                                items(count = viewer.favourites?.mangaFavorites?.nodes?.size!!) {
                                    AnimeCardFavorite(
                                        title = viewer.favourites.mangaFavorites.nodes[it].title?.userPreferred,
                                        coverImage = viewer.favourites.mangaFavorites.nodes[it].coverImage?.large,
                                        navController = navController,
                                        context = context,
                                        id = viewer.favourites.mangaFavorites.nodes[it].id!!,
                                        type = "MANGA",
                                    )
                                }
                            else
                                item {
                                    EmptyStateMessage(message = "No favorite manga found")
                                }
                        }
                        2 -> {
                            if (viewer.favourites?.charactersFavorites?.nodes?.size != 0)
                                items(count = viewer.favourites?.charactersFavorites?.nodes?.size!!) {
                                    AnimeCardFavorite(
                                        title = viewer.favourites.charactersFavorites.nodes[it].name.userPreferred,
                                        navController = navController,
                                        context = context,
                                        coverImage = viewer.favourites.charactersFavorites.nodes[it].image.large,
                                        id = viewer.favourites.charactersFavorites.nodes[it].id,
                                        type = "CHARACTER"
                                    )
                                }
                            else
                                item {
                                    EmptyStateMessage(message = "No favorite characters found")
                                }
                        }
                        3 -> {
                            if (viewer.favourites?.staffFavorites?.nodes?.size != 0)
                                items(count = viewer.favourites?.staffFavorites?.nodes?.size!!) {
                                    AnimeCardFavorite(
                                        title = viewer.favourites.staffFavorites.nodes[it]?.name,
                                        coverImage = viewer.favourites.staffFavorites.nodes[it]?.image?.large,
                                        navController = navController,
                                        context = context,
                                        id = viewer.favourites.staffFavorites.nodes[it]?.id!!,
                                        type = "STAFF"
                                    )
                                }
                            else
                                item {
                                    EmptyStateMessage(message = "No favorite staff found")
                                }
                        }
                    }
                    if (isLoadingMore) {
                        item(key = "favorites_loading_more") {
                            Box(
                                Modifier
                                    .height(160.dp)
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) { CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 2.5.dp) }
                        }
                    }
                }
            }

        }
    }

}



data class SegmentedButtonItem2(
    val icon: Int,
    val label: String
)

@Composable
fun VerticalPillSegmentedButton(
    modifier: Modifier = Modifier,
    items: List<SegmentedButtonItem2>,
    selectedItemIndex: Int,
    onItemSelected: (Int) -> Unit,
    isCollapsed: Boolean,
    primaryColor: Color = Color(0xFF6C63FF),
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    showLabels: Boolean = true
) {
    // Animate width change for collapsing effect
    val buttonWidth by animateDpAsState(
        targetValue = if (isCollapsed) 0.dp else 64.dp,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "button width"
    )

    // Animate alpha for smooth fade in/out
    val alpha by animateFloatAsState(
        targetValue = if (isCollapsed) 0f else 1f,
        animationSpec = tween(300),
        label = "button alpha"
    )

    Box(
        modifier = modifier
            .width(buttonWidth)
            .height(210.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(backgroundColor)
            .alpha(alpha)

    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {
            val maxHeight = this.maxHeight
            val itemHeight = maxHeight / items.size

            // Animated pill indicator
            val indicatorOffset by animateDpAsState(
                targetValue = (itemHeight * selectedItemIndex),
                animationSpec = tween(
                    durationMillis = 300,
                    easing = FastOutSlowInEasing
                ),
                label = "pill offset"
            )

            Box(
                modifier = Modifier
                    .offset(y = indicatorOffset)
                    .height(itemHeight)
                    .fillMaxWidth()
                    .shadow(elevation = 3.dp, shape = RectangleShape)
                    .background(primaryColor)
                    .zIndex(1f)
            )

            // Items
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(2f)
            ) {
                items.forEachIndexed { index, item ->
                    val isSelected = index == selectedItemIndex

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onItemSelected(index) }),
                        contentAlignment = Alignment.Center
                    ) {
                        if (showLabels && isSelected) {
                            Icon(
                                painter = painterResource(id = item.icon),
                                contentDescription = item.label,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Icon(
                                painter = painterResource(id = item.icon),
                                contentDescription = item.label,
                                tint = if (isSelected) Color.White else Color.DarkGray,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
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
