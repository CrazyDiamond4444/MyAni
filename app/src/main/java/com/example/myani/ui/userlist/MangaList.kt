package com.example.myani.ui.userlist

import android.annotation.SuppressLint
import android.content.res.Configuration
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.myani.data.response.MediaList
import com.example.myani.helper.LoadingScreen
import com.example.myani.helper.sortBy
import com.example.myani.ui.EmptyListMessage
import com.example.myani.ui.adult.LocalAdultContent
import com.example.myani.ui.items.AnimeListTopBar
import com.example.myani.ui.items.ListSelectionDialog
import com.example.myani.ui.items.UserMangaListCard
import com.example.myani.ui.lists.mangalist.MangaList
import com.example.myani.ui.moderation.LocalModeration


@Composable
fun UserMangaListScreen(
    viewModel: UserMangaListViewModel,
    navController: NavHostController,
    userId: Int,
    profileColor: String
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // From an effect, not from composition: a failed load recomposes, which would refetch forever.
    LaunchedEffect(viewModel, userId) {
        if (viewModel.uiState.value.mangaList == null) viewModel.fetchMangaList(userId = userId)
    }

    MangaListContent(
        uiState = uiState,
        navController = navController,
        userId = userId,
        viewModel = viewModel,
        profileColor = profileColor
    )
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun MangaListContent(
    uiState: MangaList,
    navController: NavHostController,
    userId: Int,
    viewModel: UserMangaListViewModel,
    profileColor: String,
) {
    val lazyListState = rememberLazyListState()

    val onSortByUpdated = rememberSaveable {
        mutableStateOf(true)
    }

    val showAdult = LocalAdultContent.current.allowed || userId == LocalModeration.current.viewerId
    val shown = remember(uiState.mangaList, showAdult) {
        if (showAdult) uiState.mangaList else uiState.mangaList?.withoutAdult()
    }

    when {
        uiState.mangaList == null && uiState.error == null -> {
            LoadingScreen()
        }
        shown != null ->
            Box {
                MangaListLayout(
                    animeList = shown,
                    lazyListState = lazyListState,
                    navController = navController,
                    profileColor = profileColor,
                    viewModel = viewModel,
                    onSortByUpdated = onSortByUpdated,
                    onBackClick = { navController.popBackStack() },
                    userId = userId
                )
            }
        else -> com.example.myani.ui.ErrorScreen("Error loading manga list\n${uiState.error}") {
            viewModel.fetchMangaList(userId = userId)
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter", "MutableCollectionMutableState")
@Composable
fun MangaListLayout(
    animeList: MediaList,
    lazyListState: LazyListState,
    navController: NavHostController,
    profileColor: String,
    viewModel: UserMangaListViewModel,
    onSortByUpdated: MutableState<Boolean>,
    onBackClick: () -> Unit,
    userId: Int
) {

    val backgroundColor = MaterialTheme.colorScheme.background
    val isAtTop by remember { derivedStateOf {
        lazyListState.firstVisibleItemIndex == 0 && lazyListState.firstVisibleItemScrollOffset < 380
    }}

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val isVisible = remember { mutableStateOf(true) }

    LaunchedEffect(lazyListState) {
        var previousFirstVisibleItem = 0
        var previousScrollOffset = 0

        snapshotFlow {
            Pair(
                lazyListState.firstVisibleItemIndex,
                lazyListState.firstVisibleItemScrollOffset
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

    val lists: ArrayList<String> = ArrayList()

    for (i in animeList.lists) {
        lists.add(i.name)
    }

    val rememberListIndex = rememberSaveable {
        mutableIntStateOf(0)
    }

    // There may be no lists at all, or the selected one may have disappeared in a refresh.
    val listIndex = rememberListIndex.intValue.takeIf { it in animeList.lists.indices } ?: 0
    val entries = animeList.lists.getOrNull(listIndex)?.entries.orEmpty()

    val isListsPressed = remember {
        mutableStateOf(false)
    }



    if (isListsPressed.value == true) {
        ListSelectionDialog(
            items = lists,
            onDismiss = { isListsPressed.value = false },
            onItemSelected = {
                rememberListIndex.intValue = it
                isListsPressed.value = false
            },
            selected = listIndex
        )
    }

    Scaffold(
        topBar = {
            AnimeListTopBar(
                sortOption = {
                    onSortByUpdated.value = !onSortByUpdated.value
                    viewModel.fetchMangaList(
                        userId = userId,
                        sort = sortBy(onSortByUpdated.value)
                    )
                },
                onListChange = { isListsPressed.value = lists.isNotEmpty() },
                currentList = listIndex,
                currentListTitle = lists.getOrNull(listIndex) ?: "Manga list",
                backgroundColor = backgroundColor,
                isAtTop = isAtTop,
                currentSort = onSortByUpdated.value,
                onBackClick = onBackClick
            )
        }
    ) {

        LazyColumn(
            state = lazyListState,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = it.calculateTopPadding() + 4.dp)
                .background(backgroundColor),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (entries.isEmpty()) item { EmptyListMessage() }
            items(entries.size) { index ->
                UserMangaListCard(
                    anime = entries[index],
                    navController = navController,
                    profileColor = profileColor
                )
            }
        }
    }
}