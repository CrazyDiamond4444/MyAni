package com.example.myani.ui.lists.animelist

import android.annotation.SuppressLint
import android.content.res.Configuration
import androidx.collection.mutableIntSetOf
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.myani.data.response.Lists
import com.example.myani.data.response.MediaList
import com.example.myani.data.user.datastore.User
import com.example.myani.helper.LoadingScreen
import com.example.myani.ui.animeitems.AnimeListCard
import com.example.myani.ui.animeitems.AnimeListTopBar
import com.example.myani.ui.navbar.BottomNavBar

@Composable
fun AnimeListScreen(
    viewModel: AnimeListViewModel,
    navController: NavHostController,
    user: User
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AnimeListContent(
        uiState = uiState,
        navController = navController,
        user = user
    )
}

@Composable
fun AnimeListContent(uiState: AnimeList, navController: NavHostController, user: User) {
    val lazyListState = rememberLazyListState()

    when {
        uiState.isLoading -> LoadingScreen()
        uiState.animeList != null -> AnimeListLayout(
            animeList = uiState.animeList,
            lazyListState = lazyListState,
            navController = navController,
            onHomeClick = { navController.navigate("home") },
            user = user
        )
        else -> com.example.myani.ui.ErrorScreen("Error loading anime list\n${uiState.error}")
    }
}

@OptIn(ExperimentalAnimationApi::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter", "MutableCollectionMutableState")
@Composable
fun AnimeListLayout(animeList: MediaList, lazyListState: LazyListState, navController: NavHostController, onHomeClick: () -> Unit, user: User) {

    val backgroundColor = MaterialTheme.colorScheme.background
    val isAtTop by remember { derivedStateOf {
        lazyListState.firstVisibleItemIndex == 0 && lazyListState.firstVisibleItemScrollOffset < 380
    }}

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val isVisible = remember { mutableStateOf(true) }

    LaunchedEffect(lazyListState) {
        var previousScrollOffset = 0
        snapshotFlow { lazyListState.firstVisibleItemScrollOffset }
            .collect { currentScrollOffset ->
                isVisible.value = when {
                    currentScrollOffset > previousScrollOffset -> false // Scrolling down
                    currentScrollOffset < previousScrollOffset -> true  // Scrolling up
                    else -> isVisible.value
                }
                previousScrollOffset = currentScrollOffset
            }
    }

    val lists: ArrayList<String> = ArrayList()

    for (i in animeList.lists) {
        lists.add(i.name)
    }

    val rememberLists by rememberSaveable {
        mutableStateOf(lists)
    }

    val rememberListIndex = rememberSaveable {
        mutableIntStateOf(0)
    }

    val isListsPressed = remember {
        mutableStateOf(false)
    }
    if (isListsPressed.value == true) {
        DropdownMenu(
            expanded = isListsPressed.value,
            onDismissRequest = { isListsPressed.value = false }
        ) {
            rememberLists.forEachIndexed { index, s ->
                DropdownMenuItem(
                    text = { Text(text = s) },
                    onClick = {
                        rememberListIndex.intValue = index
                        isListsPressed.value = false
                    }
                )
            }
        }
    }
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
        topBar = {
            AnimeListTopBar(
                onMoreOptionsClick = { /*TODO*/ },
                onListChange = { isListsPressed.value = !isListsPressed.value  },
                currentList = rememberListIndex.intValue,
                currentListTitle = rememberLists[rememberListIndex.intValue],
                backgroundColor = backgroundColor,
                isAtTop = isAtTop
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
                AnimeListCard(
                    anime = animeList.lists[rememberListIndex.intValue].entries[index],
                    navController = navController,
                    onPlusOne = { /*TODO*/ },
                    user = user
                )
            }
        }
    }
}