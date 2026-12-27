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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.myani.data.response.MediaList
import com.example.myani.data.user.datastore.User
import com.example.myani.helper.LoadingScreen
import com.example.myani.ui.EmptyListMessage
import com.example.myani.ui.items.CatalogHeading
import com.example.myani.ui.items.ListSelectionDialog
import com.example.myani.ui.items.MangaListCard
import com.example.myani.ui.lists.ListSort
import com.example.myani.ui.lists.MyListTopBar
import com.example.myani.ui.lists.rows
import com.example.myani.ui.navbar.BottomNavBar
import kotlinx.coroutines.flow.drop

@Composable
fun MangaListScreen(
    viewModel: MangaListViewModel,
    navController: NavHostController,
    user: User
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.loadMangaListIfNeeded()
    }

    val context = LocalContext.current
    LaunchedEffect(viewModel) {
        viewModel.messages.collect { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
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

    val pullRefreshState = rememberPullRefreshState(
        refreshing = refreshing.value,
        onRefresh = {
            refreshing.value = true

            Toast.makeText(context, "Refreshing.", Toast.LENGTH_SHORT).show()

            viewModel.fetchMangaListRefresh()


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
                    viewModel = viewModel
                )

                PullRefreshIndicator(
                    refreshing = isRefreshing.value,
                    state = pullRefreshState,
                    modifier = Modifier.align(Alignment.TopCenter),
                    backgroundColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            }
        else -> com.example.myani.ui.ErrorScreen("Error loading manga list\n${uiState.error}", viewModel::loadMangaListIfNeeded)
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
    viewModel: MangaListViewModel
) {

    val backgroundColor = MaterialTheme.colorScheme.background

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
    var query by rememberSaveable { mutableStateOf("") }
    var sort by rememberSaveable { mutableStateOf(ListSort.UPDATED) }
    val searching = query.isNotBlank()
    val rows = remember(animeList, listIndex, query, sort) { animeList.rows(listIndex, query, sort) }

    LaunchedEffect(lazyListState) {
        snapshotFlow { Triple(rememberListIndex.intValue, query, sort) }
            .drop(1) // Keeps the scroll position when coming back to this screen.
            .collect { lazyListState.scrollToItem(0) }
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
            selected = listIndex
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
                        containerColor = MaterialTheme.colorScheme.onSurface,
                        contentColor = Color(250,250,250)
                    ),
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(imageVector = Icons.Default.Done, contentDescription = "Save Progresses")
                }
            }
        },
        topBar = {
            MyListTopBar(
                title = lists.getOrNull(listIndex) ?: "Manga list",
                searchHint = "Search your manga",
                query = query,
                onQueryChange = { query = it },
                sort = sort,
                onSortChange = { sort = it },
                onPickList = { isListsPressed.value = lists.isNotEmpty() },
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
            if (rows.isEmpty()) item {
                EmptyListMessage(if (searching) "No titles match “${query.trim()}”" else "Nothing here yet")
            }
            items(rows.size) { index ->
                val row = rows[index]
                // Results come from every list, so say which one.
                if (searching && row.list != rows.getOrNull(index - 1)?.list) {
                    CatalogHeading(lists[row.list], Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                }
                MangaListCard(
                    anime = row.entry,
                    navController = navController,
                    onPlusOne = {
                        viewModel.enableSaveButton()
                        viewModel.nextEpisodeButton(
                            row.list,
                            row.position,
                            row.entry.media.mediaListEntry?.id!!
                        )
                    },
                    user = user,
                    viewModel = viewModel,
                    listIndex = row.list,
                    entryIndex = row.position,
                    onUpdateList = {
                        viewModel.fetchMangaListRefresh()
                    }
                )
            }
        }
    }
}
