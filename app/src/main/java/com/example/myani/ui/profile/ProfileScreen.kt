package com.example.myani.ui.profile

import android.content.Intent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.myani.helper.FullscreenImageViewer
import com.example.myani.helper.LoadingScreen
import com.example.myani.helper.formatNumber
import com.example.myani.helper.getColorHex
import com.example.myani.helper.navigateToAnimeDetails
import com.example.myani.ui.EmptyListMessage
import com.example.myani.ui.ErrorScreen
import com.example.myani.ui.activity.ActivityCard
import com.example.myani.ui.activity.ActivityFeedViewModel
import com.example.myani.ui.activity.LoadMoreNearEnd
import com.example.myani.ui.activity.ShowMessages
import com.example.myani.ui.activity.feedEnd
import com.example.myani.ui.activity.statusWriter
import com.example.myani.ui.items.Artwork
import com.example.myani.ui.items.AuthorLine
import com.example.myani.ui.items.Biography
import com.example.myani.ui.items.CatalogGutter
import com.example.myani.ui.items.CatalogHeading
import com.example.myani.ui.items.CatalogPoster
import com.example.myani.ui.items.FeatureShape
import com.example.myani.ui.items.PageAction
import com.example.myani.ui.items.PosterShape
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import com.example.myani.data.response.User
import com.example.myani.data.user.datastore.BlockedUser
import com.example.myani.ui.adult.LocalAdultContent
import com.example.myani.ui.items.BackToTop
import com.example.myani.ui.moderation.BlockedNotice
import com.example.myani.ui.moderation.LocalModeration
import com.example.myani.ui.moderation.ModerationMenu
import com.example.myani.ui.moderation.Reportable
import com.example.myani.ui.moderation.userUrl

private val BannerHeight = 196.dp
private val AvatarSize = 96.dp

/** Your own profile and other people's. Their activity is the last part of the page and scrolls with it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel,
    activityViewModel: ActivityFeedViewModel
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val activity by activityViewModel.state.collectAsStateWithLifecycle()
    ShowMessages(viewModel.messages)
    ShowMessages(activityViewModel.messages)
    val profile = state.profile
    val listState = rememberLazyListState()
    val headerGone by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.layoutInfo.visibleItemsInfo.firstOrNull()
                ?.let { listState.firstVisibleItemScrollOffset > it.size / 2 } == true
        }
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        when {
            profile == null && state.error != null -> ErrorScreen(state.error, viewModel::load)
            profile == null -> LoadingScreen()
            else -> {
                val writeStatus = statusWriter(activity, activityViewModel)
                var people by rememberSaveable { mutableStateOf<PeopleKind?>(null) }
                // Kept here, as the favorites themselves are dropped while the activity is scrolled through.
                var favorites by rememberSaveable { mutableStateOf(FavoriteCategory.ANIME) }
                val feed = activity.feed
                val showAdult = state.isOwn || LocalAdultContent.current.allowed
                val shownFavorites = remember(profile.favorites, showAdult) {
                    if (showAdult) profile.favorites
                    else profile.favorites.mapValues { (_, list) -> list.copy(items = list.items.filter { !it.isAdult }) }
                }
                val isBlocked = !state.isOwn && LocalModeration.current.hides(profile.id)
                // Header, lists and favorites, then About when there is one, then the heading above the activity.
                val itemsBefore = if (profile.about != null) 5 else 4
                if (activity.ready && !isBlocked) {
                    LoadMoreNearEnd(feed, listState, itemsBefore, activityViewModel::loadMore)
                }
                PullToRefreshBox(
                    isRefreshing = state.isRefreshing || feed.isRefreshing,
                    onRefresh = {
                        viewModel.refresh()
                        if (feed.items != null) activityViewModel.refresh()
                    },
                    modifier = Modifier.fillMaxSize()
                ) {
                    LazyColumn(
                        Modifier.fillMaxSize(), state = listState,
                        contentPadding = PaddingValues(
                            bottom = 24.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                        )
                    ) {
                        item(key = "header") { ProfileHeader(profile, state, isBlocked, viewModel::toggleFollow) }
                        if (isBlocked) {
                            item(key = "blocked") { BlockedNotice(profile.id, profile.name) }
                            return@LazyColumn
                        }
                        item(key = "lists") {
                            ListsAndPeople(
                                profile,
                                onAnime = { navController.navigate("anime_list/${profile.id}/${profile.color}") },
                                onManga = { navController.navigate("manga_list/${profile.id}/${profile.color}") },
                                onPeople = { people = it }
                            )
                        }
                        item(key = "favorites") {
                            Favorites(
                                shownFavorites, favorites, { favorites = it }, state, viewModel::loadMoreFavorites
                            ) { category, id ->
                                when (category) {
                                    FavoriteCategory.ANIME, FavoriteCategory.MANGA -> navigateToAnimeDetails(id, navController)
                                    FavoriteCategory.CHARACTERS -> navController.navigate("character/$id")
                                    FavoriteCategory.STAFF -> navController.navigate("staff/$id")
                                    FavoriteCategory.STUDIOS -> navController.navigate("studio/$id")
                                }
                            }
                        }
                        if (profile.about != null) item(key = "about") {
                            Box(Modifier.padding(top = 20.dp)) { Biography(profile.about) }
                        }
                        item(key = "activity") {
                            Row(
                                Modifier.fillMaxWidth().padding(start = CatalogGutter, end = 8.dp, top = 20.dp)
                                    .heightIn(min = 48.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CatalogHeading("Activity", Modifier.weight(1f))
                                if (activity.canPost) IconButton(onClick = writeStatus) {
                                    Icon(Icons.Outlined.Edit, "Write a status", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                        if (feed.items?.isEmpty() == true) item(key = "no activity") {
                            EmptyListMessage("No activity to show")
                        }
                        items(feed.items.orEmpty(), key = { it.id }) {
                            ActivityCard(
                                it,
                                onLike = activityViewModel::toggleLike,
                                onOpen = { id -> navController.navigate("activity/$id") },
                                onMedia = { id -> navigateToAnimeDetails(id, navController) },
                                onProfile = null,
                                modifier = Modifier.padding(horizontal = CatalogGutter, vertical = 6.dp)
                            )
                        }
                        if (feed.items == null && feed.error == null && !feed.isLoading) item(key = "waiting") {
                            PageAction(true, false, {}, Modifier.fillMaxWidth().padding(vertical = 12.dp))
                        }
                        feedEnd(feed, activityViewModel::loadMore)
                    }
                    BackToTop(
                        listState, after = itemsBefore,
                        bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                    )
                }
                people?.let { kind ->
                    PeopleSheet(
                        kind, state.people[kind] ?: PeopleList(),
                        onLoad = { viewModel.loadPeople(kind) },
                        onClose = { people = null }
                    ) {
                        people = null
                        navController.navigate("profile2/$it")
                    }
                }
            }
        }
        ProfileTopBar(
            profile, state.isOwn, solid = profile == null || headerGone,
            onBack = { navController.popBackStack() },
            onNotifications = {
                viewModel.notificationsOpened()
                navController.navigate("notifications")
            },
            onSettings = { navController.navigate("settings") }
        )
    }
}

/** Lies on the banner, and turns into a normal bar with the name once the banner has scrolled away. */
@Composable
private fun ProfileTopBar(
    profile: ProfileDetails?,
    isOwn: Boolean,
    solid: Boolean,
    onBack: () -> Unit,
    onNotifications: () -> Unit,
    onSettings: () -> Unit
) {
    val context = LocalContext.current
    val solidness by animateFloatAsState(if (solid) 1f else 0f, label = "Top bar")
    val background = MaterialTheme.colorScheme.background
    Row(
        Modifier.fillMaxWidth().background(background.copy(alpha = solidness))
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .heightIn(min = 56.dp).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BarButton(Icons.AutoMirrored.Filled.ArrowBack, "Back", solidness, onClick = onBack)
        Text(
            if (solid) profile?.name.orEmpty() else "", Modifier.weight(1f).padding(start = 6.dp).alpha(solidness),
            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        if (profile != null) BarButton(Icons.Filled.Share, "Share", solidness) {
            val link = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, profile.siteUrl ?: "https://anilist.co/user/${profile.id}")
            }
            context.startActivity(Intent.createChooser(link, "Share profile"))
        }
        if (profile != null && !isOwn) {
            val user = User(profile.id, profile.name, null)
            ModerationMenu(user, Reportable("profile", userUrl(BlockedUser(profile.id, profile.name)))) { open ->
                BarButton(Icons.Filled.MoreVert, "More about this profile", solidness, onClick = open)
            }
        }
        if (isOwn) {
            if (profile != null) BarButton(
                Icons.Outlined.Notifications, "Notifications", solidness,
                badge = profile.unreadNotifications, onClick = onNotifications
            )
            // Also there when the profile can't load: logging out is in Settings, and may be what fixes it.
            BarButton(Icons.Outlined.Settings, "Settings", solidness, onClick = onSettings)
        }
    }
}

@Composable
private fun BarButton(
    icon: ImageVector,
    description: String,
    solidness: Float,
    badge: Int = 0,
    onClick: () -> Unit
) {
    BadgedBox(badge = {
        if (badge > 0) Badge(Modifier.offset(x = (-10).dp, y = 8.dp)) { Text(if (badge > 99) "99+" else "$badge") }
    }) {
        IconButton(onClick = onClick) {
            Box(
                Modifier.size(38.dp).background(
                    MaterialTheme.colorScheme.background.copy(alpha = 0.72f * (1 - solidness)), CircleShape
                ),
                contentAlignment = Alignment.Center
            ) { Icon(icon, description, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.onBackground) }
        }
    }
}

private val joined = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH)

@Composable
private fun ProfileHeader(
    profile: ProfileDetails,
    state: ProfileState,
    isBlocked: Boolean,
    onFollow: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val accent = getColorHex(profile.color.orEmpty(), colors.primary)
    var fullscreen by rememberSaveable { mutableStateOf<String?>(null) }
    Box {
        Box(
            Modifier.fillMaxWidth().height(BannerHeight)
                .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.55f), colors.primaryContainer)))
        ) {
            if (profile.banner != null) AsyncImage(
                model = profile.banner, contentDescription = "View profile banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize().clickable { fullscreen = profile.banner }
            )
            // Keeps the status bar readable on any banner, and lets the bottom run into the page.
            Box(Modifier.matchParentSize().background(Brush.verticalGradient(
                0f to colors.background.copy(alpha = 0.6f),
                0.35f to Color.Transparent,
                0.55f to Color.Transparent,
                1f to colors.background
            )))
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = CatalogGutter)
                .padding(top = BannerHeight - AvatarSize / 2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Artwork(
                profile.avatar, profile.name,
                Modifier.size(AvatarSize).clip(CircleShape).border(3.dp, accent, CircleShape)
                    .clickable(enabled = profile.avatar != null, onClickLabel = "View picture") {
                        fullscreen = profile.avatar
                    }
            )
            Column(Modifier.weight(1f).padding(top = 28.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    profile.name, color = colors.onBackground, style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.6).sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                val facts = listOfNotNull(
                    profile.createdAt?.let {
                        "Joined " + joined.format(Instant.ofEpochSecond(it.toLong()).atZone(ZoneId.systemDefault()))
                    },
                    "Follows you".takeIf { profile.followsYou && !state.isOwn }
                )
                if (facts.isNotEmpty()) Text(
                    facts.joinToString("  ·  "), color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (state.canFollow && !isBlocked) FollowButton(
                profile.isFollowing, state.isTogglingFollow, Modifier.padding(top = 28.dp), onFollow
            )
        }
    }
    fullscreen?.let { FullscreenImageViewer(it) { fullscreen = null } }
}

@Composable
private fun FollowButton(following: Boolean, busy: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Button(
        onClick = onClick, enabled = !busy, modifier = modifier,
        contentPadding = PaddingValues(horizontal = 18.dp),
        colors = if (following) ButtonDefaults.buttonColors(colors.surfaceContainerHigh, colors.onSurface)
        else ButtonDefaults.buttonColors()
    ) { Text(if (following) "Following" else "Follow") }
}

@Composable
private fun ListsAndPeople(
    profile: ProfileDetails,
    onAnime: () -> Unit,
    onManga: () -> Unit,
    onPeople: (PeopleKind) -> Unit
) {
    Column(
        Modifier.padding(horizontal = CatalogGutter).padding(top = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ListTile(
                Icons.Outlined.Movie, "Anime", profile.animeCount,
                "${number(profile.episodesWatched)} episodes", Modifier.weight(1f), onAnime
            )
            ListTile(
                Icons.AutoMirrored.Outlined.MenuBook, "Manga", profile.mangaCount,
                "${number(profile.chaptersRead)} chapters", Modifier.weight(1f), onManga
            )
        }
        Row(
            Modifier.fillMaxWidth().height(IntrinsicSize.Min).clip(FeatureShape)
                .background(MaterialTheme.colorScheme.surfaceContainerLow),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PeopleKind.entries.forEachIndexed { index, kind ->
                if (index > 0) VerticalDivider(
                    Modifier.padding(vertical = 14.dp), color = MaterialTheme.colorScheme.outlineVariant
                )
                Row(
                    Modifier.weight(1f).clickable(role = Role.Button) { onPeople(kind) }
                        .padding(start = 18.dp, end = 12.dp, top = 15.dp, bottom = 15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        kind.label, Modifier.weight(1f), color = MaterialTheme.colorScheme.onBackground,
                        style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight, null, Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

private fun number(value: Int) = formatNumber(value.toString())

@Composable
private fun ListTile(
    icon: ImageVector,
    label: String,
    count: Int,
    detail: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier.clip(FeatureShape)
            .background(colors.surfaceContainerLow)
            .clickable(onClickLabel = "Open $label list", role = Role.Button, onClick = onClick)
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, null, Modifier.size(20.dp), tint = colors.primary)
            Text(
                label, Modifier.weight(1f), color = colors.onBackground,
                style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold
            )
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, Modifier.size(20.dp), tint = colors.primary)
        }
        Text(
            number(count), Modifier.padding(top = 10.dp), color = colors.onBackground,
            style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1).sp
        )
        Text(detail, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun Favorites(
    favorites: Map<FavoriteCategory, FavoriteList>,
    chosen: FavoriteCategory,
    onChoose: (FavoriteCategory) -> Unit,
    state: ProfileState,
    onLoadMore: (FavoriteCategory) -> Unit,
    onOpen: (FavoriteCategory, Int) -> Unit
) {
    Column(Modifier.padding(top = 26.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CatalogHeading("Favorites", Modifier.padding(horizontal = CatalogGutter))
        val category = chosen.takeIf { it in favorites } ?: favorites.keys.firstOrNull()
        val list = favorites[category]
        if (category == null || list == null) {
            Text(
                "No favorites yet", Modifier.padding(horizontal = CatalogGutter),
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium
            )
            return@Column
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = CatalogGutter),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(favorites.keys.toList(), key = { it.name }) {
                FilterChip(selected = it == category, onClick = { onChoose(it) }, label = { Text(it.label) })
            }
        }
        val loading = category in state.loadingFavorites
        val failed = category in state.failedFavorites
        // Each category starts at its own beginning.
        key(category) {
            if (category == FavoriteCategory.STUDIOS) {
                Studios(list, loading, failed, { onLoadMore(category) }) { onOpen(category, it) }
            } else {
                Posters(list, loading, failed, { onLoadMore(category) }) { onOpen(category, it) }
            }
        }
    }
}

/** Asks for more when the last items come into view. Not after a failure, which has a retry button. */
@Composable
private fun LoadMoreFavorites(list: FavoriteList, idle: Boolean, lastVisible: () -> Int?, onLoadMore: () -> Unit) {
    val nearEnd by remember(list.items.size) {
        derivedStateOf { (lastVisible() ?: -1) >= list.items.size - 4 }
    }
    LaunchedEffect(nearEnd, list, idle) {
        if (nearEnd && idle && list.hasMore) onLoadMore()
    }
}

@Composable
private fun Posters(
    list: FavoriteList,
    loading: Boolean,
    failed: Boolean,
    onLoadMore: () -> Unit,
    onOpen: (Int) -> Unit
) {
    val row = rememberLazyListState()
    LoadMoreFavorites(list, !loading && !failed, { row.layoutInfo.visibleItemsInfo.lastOrNull()?.index }, onLoadMore)
    LazyRow(
        state = row,
        contentPadding = PaddingValues(horizontal = CatalogGutter),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(list.items, key = { it.id }) {
            CatalogPoster(it.name, it.image, Modifier.width(116.dp), minTitleLines = 2) { onOpen(it.id) }
        }
        if (loading || failed) item(key = "more") {
            PageAction(loading, failed, onLoadMore, Modifier.size(144.dp, 166.dp))
        }
    }
}

/** AniList has no pictures of studios, so they are name cards, three above each other. */
@Composable
private fun Studios(
    list: FavoriteList,
    loading: Boolean,
    failed: Boolean,
    onLoadMore: () -> Unit,
    onOpen: (Int) -> Unit
) {
    val grid = rememberLazyGridState()
    LoadMoreFavorites(list, !loading && !failed, { grid.layoutInfo.visibleItemsInfo.lastOrNull()?.index }, onLoadMore)
    val rows = list.items.size.coerceIn(1, 3)
    val cardHeight = 62.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
    val colors = MaterialTheme.colorScheme
    LazyHorizontalGrid(
        rows = GridCells.Fixed(rows), state = grid,
        modifier = Modifier.fillMaxWidth().height(cardHeight * rows + 10.dp * (rows - 1)),
        contentPadding = PaddingValues(horizontal = CatalogGutter),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        gridItems(list.items, key = { it.id }) { studio ->
            Row(
                Modifier.width(212.dp).fillMaxHeight().clip(PosterShape).background(colors.surfaceContainerLow)
                    .clickable(onClickLabel = "Open studio") { onOpen(studio.id) }.padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(38.dp).background(colors.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Outlined.Movie, null, Modifier.size(20.dp), tint = colors.onPrimaryContainer) }
                Text(
                    studio.name, Modifier.weight(1f), color = colors.onBackground,
                    style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold,
                    maxLines = 2, overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (loading || failed) item(key = "more") {
            PageAction(loading, failed, onLoadMore, Modifier.width(144.dp).fillMaxHeight())
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PeopleSheet(
    kind: PeopleKind,
    list: PeopleList,
    onLoad: () -> Unit,
    onClose: () -> Unit,
    onOpen: (Int) -> Unit
) {
    ModalBottomSheet(onDismissRequest = onClose, containerColor = MaterialTheme.colorScheme.background) {
        CatalogHeading(kind.label, Modifier.padding(horizontal = CatalogGutter).padding(bottom = 8.dp))
        val moderation = LocalModeration.current
        val people = list.people?.filterNot { moderation.hides(it.id) }
        val listState = rememberLazyListState()
        val nearEnd by remember(people?.size) {
            derivedStateOf {
                (listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1) >= (people?.size ?: 0) - 4
            }
        }
        LaunchedEffect(kind, list, nearEnd) {
            if ((people == null || nearEnd) && list.hasMore && !list.isLoading && !list.failed) onLoad()
        }
        LazyColumn(
            Modifier.fillMaxWidth(), state = listState,
            contentPadding = PaddingValues(start = CatalogGutter, end = CatalogGutter, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (people?.isEmpty() == true) item {
                EmptyListMessage(if (kind == PeopleKind.FOLLOWERS) "No followers yet" else "Not following anyone yet")
            }
            items(people.orEmpty()) { AuthorLine(it, null, Modifier.fillMaxWidth(), onOpen = onOpen) }
            if (people == null || list.isLoading || list.failed) item(key = "more") {
                PageAction(!list.failed, list.failed, onLoad, Modifier.fillMaxWidth().padding(12.dp))
            }
        }
    }
}
