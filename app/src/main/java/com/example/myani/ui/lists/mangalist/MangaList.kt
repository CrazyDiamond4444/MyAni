package com.example.myani.ui.lists.mangalist

import android.annotation.SuppressLint
import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.myani.data.response.MediaList
import com.example.myani.data.user.datastore.User
import com.example.myani.helper.LoadingScreen
import com.example.myani.helper.sortBy
import com.example.myani.ui.animeitems.AnimeListTopBar
import com.example.myani.ui.animeitems.ListSelectionDialog
import com.example.myani.ui.animeitems.MangaListCard
import com.example.myani.ui.navbar.BottomNavBar
import com.example.myani.utils.listSortOptions
import com.example.type.MediaListSort

@Composable
fun MangaListScreen(
    viewModel: MangaListViewModel,
    navController: NavHostController,
    user: User
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.mangaList == null) {
        viewModel.fetchMangaList()
    }

    MangaListContent(
        uiState = uiState,
        navController = navController,
        user = user,
        viewModel = viewModel
    )
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun MangaListContent(
    uiState: MangaList,
    navController: NavHostController,
    user: User,
    viewModel: MangaListViewModel,
) {
    val lazyListState = rememberLazyListState()
    var refreshing = remember { mutableStateOf(false) }
    val isRefreshing = viewModel.isRefreshing.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val onSortByUpdated = rememberSaveable {
        mutableStateOf(true)
    }

    val pullRefreshState = rememberPullRefreshState(
        refreshing = refreshing.value,
        onRefresh = {
            refreshing.value = true

            Toast.makeText(context, "Refreshing.", Toast.LENGTH_SHORT).show()

            viewModel.fetchMangaListRefresh(sortBy(onSortByUpdated.value))


            if(!isRefreshing.value)
                refreshing.value = false
        }
    )

    when {
        uiState.isLoading && uiState.mangaList == null -> {
            LoadingScreen()
        }
        uiState.mangaList != null ->
            Box(Modifier.pullRefresh(pullRefreshState)) {
                MangaList(
                    animeList = uiState.mangaList,
                    lazyListState = lazyListState,
                    navController = navController,
                    onBackClick = { navController.popBackStack() },
                    user = user,
                    viewModel = viewModel,
                    onSortByUpdated = onSortByUpdated
                )

                PullRefreshIndicator(
                    refreshing = isRefreshing.value,
                    state = pullRefreshState,
                    modifier = Modifier.align(Alignment.TopCenter),
                    backgroundColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            }
        else -> com.example.myani.ui.ErrorScreen("Error loading anime list\n${uiState.error}")
    }
}

@OptIn(ExperimentalAnimationApi::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter", "MutableCollectionMutableState")
@Composable
fun MangaList(
    animeList: MediaList,
    lazyListState: LazyListState,
    navController: NavHostController,
    onBackClick: () -> Unit,
    user: User,
    viewModel: MangaListViewModel,
    onSortByUpdated: MutableState<Boolean>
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
            selected = rememberListIndex.intValue
        )

//        DropdownMenu(
//            expanded = isListsPressed.value,
//            onDismissRequest = { isListsPressed.value = false }
//        ) {
//            rememberLists.forEachIndexed { index, s ->
//                DropdownMenuItem(
//                    text = { Text(text = s) },
//                    onClick = {
//                        rememberListIndex.intValue = index
//                        isListsPressed.value = false
//                    }
//                )
//            }
//        }
    }


//    if (onShowSortOptions.value) {
//        ListSelectionDialog(
//            items = listSortOptions,
//            onDismiss = { onShowSortOptions.value = false },
//            onItemSelected = {
//                if (listSortOptions[it] == "Media Title") {
//                    when(user.titleLanguage) {
//                        "ROMAJI" -> viewModel.fetchMangaListRefresh(listOf(MediaListSort.MEDIA_TITLE_ROMAJI))
//                        "ENGLISH" -> viewModel.fetchMangaListRefresh(listOf(MediaListSort.MEDIA_TITLE_ENGLISH))
//                        "NATIVE" -> viewModel.fetchMangaListRefresh(listOf(MediaListSort.MEDIA_TITLE_NATIVE))
//                    }
//                }
//                else if (listSortOptions[it] == "Score") {
//                    viewModel.fetchMangaListRefresh(listOf(MediaListSort.SCORE_DESC, MediaListSort.UPDATED_TIME_DESC))
//                }
//                else  {
//                    viewModel.fetchMangaListRefresh(listOf(MediaListSort.UPDATED_TIME_DESC))
//                }
//
//                rememberSortOption.intValue = it
//            },
//            selected = rememberSortOption.intValue
//        )
//    }

    val showSaveButton = viewModel.isSaveButtonEnabled.collectAsStateWithLifecycle()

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
        floatingActionButton = {
            if (showSaveButton.value) {
                IconButton(
                    onClick = { viewModel.saveButtonClicked() },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(imageVector = Icons.Default.Done, contentDescription = "Save Progresses")
                }
            }
        },
        topBar = {
            AnimeListTopBar(
                sortOption = {
                    onSortByUpdated.value = !onSortByUpdated.value
                    viewModel.fetchMangaListRefresh(sortBy(onSortByUpdated.value))

                },
                onListChange = { isListsPressed.value = !isListsPressed.value  },
                currentList = rememberListIndex.intValue,
                currentListTitle = lists[rememberListIndex.intValue],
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
            items(animeList.lists[rememberListIndex.intValue].entries.size) { index ->
                MangaListCard(
                    anime = animeList.lists[rememberListIndex.intValue].entries[index],
                    navController = navController,
                    onPlusOne = {
                        viewModel.enableSaveButton()
                        viewModel.nextEpisodeButton(
                            rememberListIndex.intValue,
                            index,
                            animeList.lists[rememberListIndex.intValue].entries[index].media.mediaListEntry?.id!!
                        )
                    },
                    user = user,
                    viewModel = viewModel,
                    listIndex = rememberListIndex.intValue,
                    entryIndex = index,
                    onUpdateList = {
                        viewModel.fetchMangaListRefresh(sortBy(onSortByUpdated.value))
                    }
                )
            }
        }
    }
}
