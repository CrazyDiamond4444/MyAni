package com.example.myani.ui.app

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil.ImageLoader
import coil.request.CachePolicy
import com.apollographql.apollo.ApolloClient
import com.example.myani.data.genrebanners.updateGenre
import com.example.myani.data.notification.NotificationPermissionScreen
import com.example.myani.data.user.datastore.User
import com.example.myani.data.user.datastore.UserInfoViewModel
import com.example.myani.data.user.datastore.UserInfoViewModelFactory
import com.example.myani.data.user.datastore.UserPreferencesRepository
import com.example.myani.data.user.datastore.UserViewModel
import com.example.myani.data.user.datastore.dataStore
import com.example.myani.data.user.query.updateViewer
import com.example.myani.ui.calendar.CalendarView
import com.example.myani.ui.character.CharacterDetailScreenRewrite
import com.example.myani.ui.character.CharacterDetailViewModel
import com.example.myani.ui.character.CharacterDetailViewModelFactory
import com.example.myani.ui.home.HomeView
import com.example.myani.ui.home.HomeViewModel
import com.example.myani.ui.lists.animelist.AnimeListScreen
import com.example.myani.ui.lists.animelist.AnimeListViewModel
import com.example.myani.ui.lists.mangalist.MangaListScreen
import com.example.myani.ui.lists.mangalist.MangaListViewModel
import com.example.myani.ui.login.LoginView
import com.example.myani.ui.media.AnimeDetailsViewModel
import com.example.myani.ui.media.AnimeDetailsViewModelFactory
import com.example.myani.ui.media.MediaDetailsScreen
import com.example.myani.ui.media.review.MediaReviewViewModel
import com.example.myani.ui.media.review.MediaReviewsViewModelFactory
import com.example.myani.ui.media.review.ReviewsSection
import com.example.myani.ui.notification.NotificationScreenFetch
import com.example.myani.ui.notification.NotificationScreenViewModel
import com.example.myani.ui.notification.NotificationScreenViewModelFactory
import com.example.myani.ui.profile.Profile2Screen
import com.example.myani.ui.profile.Profile2ScreenViewModel
import com.example.myani.ui.profile.Profile2ScreenViewModelFactory
import com.example.myani.ui.profile.ProfileScreen
import com.example.myani.ui.profile.ProfileScreenViewModel
import com.example.myani.ui.profile.ProfileScreenViewModelFactory
import com.example.myani.ui.reviews.ReviewView
import com.example.myani.ui.reviews.ReviewsViewModel
import com.example.myani.ui.reviews.ReviewsViewModelFactory
import com.example.myani.ui.search.GenreScreen
import com.example.myani.ui.search.SearchScreenRewrite
import com.example.myani.ui.search.SearchViewModel
import com.example.myani.ui.seasonal.SeasonalView
import com.example.myani.ui.seasonal.SeasonalViewModel
import com.example.myani.ui.seasonal.SeasonalViewModelFactory
import com.example.myani.ui.settings.SettingsView
import com.example.myani.ui.settings.SettingsViewModel
import com.example.myani.ui.staff.StaffDetailViewModel
import com.example.myani.ui.staff.StaffDetailViewModelFactory
import com.example.myani.ui.staff.StaffScreenRewrite
import com.example.myani.ui.studio.StudioScreen
import com.example.myani.ui.studio.StudioViewModel
import com.example.myani.ui.studio.StudioViewModelFactory
import com.example.myani.ui.thread.ThreadView
import com.example.myani.ui.thread.ThreadViewModel
import com.example.myani.ui.thread.ThreadViewModelFactory
import com.example.myani.ui.userlist.UserAnimeListScreen
import com.example.myani.ui.userlist.UserAnimeListViewModel
import com.example.myani.ui.userlist.UserAnimeListViewModelFactory
import com.example.myani.ui.userlist.UserMangaListScreen
import com.example.myani.ui.userlist.UserMangaListViewModel
import com.example.myani.ui.userlist.UserMangaListViewModelFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


// Route for the search/explore screen. Kept as a constant so the screen that needs
// to share its SearchViewModel (the genre picker) can resolve the exact same back stack entry.
private const val EXPLORE_ROUTE = "explore?genre={genre}&tag={tag}&type={type}"

@Composable
fun AppContent(
    windowInsetsController: WindowInsetsControllerCompat,
    settingsViewModel: SettingsViewModel,
    pendingDeepLinkRoute: String?,
    onDeepLinkHandled: () -> Unit
) {
    val context = LocalContext.current
    val imageLoader = ImageLoader.Builder(context)
        .crossfade(true)
        .memoryCachePolicy(CachePolicy.ENABLED)
        .diskCachePolicy(CachePolicy.ENABLED)
        .build()

    val userPreferencesRepository = UserPreferencesRepository(context.dataStore)

    val userInfoViewModel = viewModel<UserInfoViewModel>(
        factory = UserInfoViewModelFactory(userRepository = userPreferencesRepository)
    )
    val user = userInfoViewModel.user.collectAsState().value

    windowInsetsController.isAppearanceLightStatusBars = !isSystemInDarkTheme()

    if (user != null)
        ProvideApolloClient(
            user,
            imageLoader,
            userPreferencesRepository,
            settingsViewModel,
            pendingDeepLinkRoute,
            onDeepLinkHandled
        )
}


@SuppressLint("CoroutineCreationDuringComposition")
@Composable
fun ProvideApolloClient(
    user: User,
    imageLoader: ImageLoader,
    userPreferencesRepository: UserPreferencesRepository,
    settingsViewModel: SettingsViewModel,
    pendingDeepLinkRoute: String?,
    onDeepLinkHandled: () -> Unit
) {

    val userViewModel = viewModel<UserViewModel>()

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        if (user.token != null) {
            if (userPreferencesRepository.hasOneYearPassed(context = context)) {
                userPreferencesRepository.clearViewer()
                Toast.makeText(
                    context,
                    "Token expired. Please log in again.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }


    val apolloClient: ApolloClient = remember(user.token) {
        when (user.token) {
            null -> ApolloClient.Builder()
                .serverUrl("https://graphql.anilist.co")
                .build()

            else -> ApolloClient.Builder()
                .serverUrl("https://graphql.anilist.co")
                .addHttpHeader("Authorization", "Bearer ${user.token}")
                .build()
        }
    }


    CoroutineScope(Dispatchers.IO).launch {
        if (userPreferencesRepository.checkIfGenreNull())
            updateGenre(context, apolloClient, userPreferencesRepository)
    }



    LaunchedEffect(Unit) {
        if (user.token != null) {
            updateViewer(userViewModel, apolloClient)
        }
    }



    MyApp(
        imageLoader = imageLoader,
        user = user,
        apolloClient = apolloClient,
        userPreferencesRepository = userPreferencesRepository,
        settingsViewModel = settingsViewModel,
        pendingDeepLinkRoute = pendingDeepLinkRoute,
        onDeepLinkHandled = onDeepLinkHandled
    )
}


@Composable
fun MyApp(
    imageLoader: ImageLoader,
    user: User,
    apolloClient: ApolloClient,
    userPreferencesRepository: UserPreferencesRepository,
    settingsViewModel: SettingsViewModel,
    pendingDeepLinkRoute: String?,
    onDeepLinkHandled: () -> Unit
) {
    val navController = rememberNavController()

    LaunchedEffect(pendingDeepLinkRoute) {
        pendingDeepLinkRoute?.let { route ->
            navController.navigate(route) { launchSingleTop = true }
            onDeepLinkHandled()
        }
    }

    val isAdult = user.displayAdultContent.toString().toBoolean()


    val authUserId = user.id?.toInt() ?: 0

    val context = LocalContext.current


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NavHost(
            navController = navController,
            startDestination = "home",
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                ) + fadeIn(animationSpec = tween(300))
            },
            exitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(300)
                ) + fadeOut(animationSpec = tween(300))
            },
            popEnterTransition = {
                fadeIn()
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(300),
                ) + fadeOut(animationSpec = tween(300))
            }
        ) {

            composable(route = "notification_demo") {
                if(user.isLoggedIn == true) {
                    NotificationPermissionScreen()
                }
                else
                    navController.navigate("home")
            }
            composable(
                route = "home",
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() },
                popEnterTransition = { fadeIn() },
                popExitTransition = { fadeOut() },
            ) {

                val homeViewModel: HomeViewModel = hiltViewModel()

                HomeView(
                    navController = navController,
                    imageLoader = imageLoader,
                    isAdult = isAdult,
                    user = user,
                    viewModel = homeViewModel
                )
            }
            composable(// Only for after log in so that Toast will appear
                route = "home1",
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() },
                popEnterTransition = { fadeIn() },
                popExitTransition = { fadeOut() },
            ) {

                Toast.makeText(context, "Please restart the app after log in", Toast.LENGTH_SHORT).show()

                val homeViewModel: HomeViewModel = hiltViewModel()

                HomeView(
                    navController = navController,
                    imageLoader = imageLoader,
                    isAdult = isAdult,
                    user = user,
                    viewModel = homeViewModel
                )
            }
            composable(
                route = "anime",
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() },
                popEnterTransition = { fadeIn() },
                popExitTransition = { fadeOut() },
            ) {

                val animeListViewModel: AnimeListViewModel = hiltViewModel()

                AnimeListScreen(
                    viewModel = animeListViewModel,
                    navController = navController,
                    user = user
                )
            }
            composable(
                route = "manga",
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() },
                popEnterTransition = { fadeIn() },
                popExitTransition = { fadeOut() },
            ) {

                val mangaListViewModel: MangaListViewModel = hiltViewModel()

                MangaListScreen(
                    viewModel = mangaListViewModel,
                    navController = navController,
                    user = user
                )
            }

            composable(
                route = "anime_list/{userId}/{profileColor}",
                arguments = listOf(navArgument("userId") { type = NavType.IntType }),
            ) { backStackEntry ->
                val userId = remember { backStackEntry.arguments?.getInt("userId") ?: 0 }
                val profileColor = remember { backStackEntry.arguments?.getString("profileColor") }

                val viewModel: UserAnimeListViewModel = viewModel(
                    factory = UserAnimeListViewModelFactory(apolloClient, userId)
                )

                UserAnimeListScreen(
                    viewModel = viewModel,
                    navController = navController,
                    userId = userId,
                    profileColor = profileColor.toString()
                )
            }

            composable(
                route = "manga_list/{userId}/{profileColor}",
                arguments = listOf(navArgument("userId") { type = NavType.IntType }),
            ) { backStackEntry ->
                val userId = remember { backStackEntry.arguments?.getInt("userId") ?: 0 }
                val profileColor = remember { backStackEntry.arguments?.getString("profileColor") }

                val viewModel: UserMangaListViewModel = viewModel(
                    factory = UserMangaListViewModelFactory(apolloClient, userId)
                )

                UserMangaListScreen(
                    viewModel = viewModel,
                    navController = navController,
                    userId = userId,
                    profileColor = profileColor.toString()
                )
            }

            composable(
                route = "login",
            ) {
                LoginView(navController)
            }

            composable(
                route = "character/{characterId}",
                arguments = listOf(navArgument("characterId") { type = NavType.IntType }),
            ) { backStackEntry ->
                val viewModel: CharacterDetailViewModel = viewModel(
                    factory = CharacterDetailViewModelFactory(apolloClient)
                )
                val characterId =
                    remember { backStackEntry.arguments?.getInt("characterId") ?: 0 }
                CharacterDetailScreenRewrite(
                    viewModel = viewModel,
                    characterId = characterId,
                    onBackPress = { navController.popBackStack() },
                    navController = navController,
                    apolloClient = apolloClient,
                )
            }

            composable(
                route = "staff/{staffId}",
                arguments = listOf(navArgument("staffId") { type = NavType.IntType }),
            ) { backStackEntry ->
                val viewModel: StaffDetailViewModel = viewModel(
                    factory = StaffDetailViewModelFactory(apolloClient)
                )
                val staffId = remember { backStackEntry.arguments?.getInt("staffId") ?: 0 }
                StaffScreenRewrite(
                    viewModel = viewModel,
                    apolloClient = apolloClient,
                    staffId = staffId,
                    onBack = { navController.popBackStack() },
                    navController = navController
                )
            }

            composable(
                route = "studio/{studioId}",
                arguments = listOf(navArgument("studioId") { type = NavType.IntType }),
            ) { backStackEntry ->
                val viewModel: StudioViewModel = viewModel(
                    factory = StudioViewModelFactory(apolloClient)
                )
                val studioId = remember { backStackEntry.arguments?.getInt("studioId") ?: 0 }
                StudioScreen(
                    studioId = studioId,
                    viewModel = viewModel,
                    apolloClient = apolloClient,
                    navController = navController
                )
            }

            composable("seasonal") {

                val viewModel: SeasonalViewModel = viewModel(
                    factory = SeasonalViewModelFactory(apolloClient, isAdult)
                )

                SeasonalView(
                    navController,
                    "this",
                    viewModel
                )
            }

            composable("nextSeasonal") {

                val viewModel: SeasonalViewModel = viewModel(
                    factory = SeasonalViewModelFactory(apolloClient, isAdult)
                )

                SeasonalView(
                    navController,
                    "next",
                    viewModel
                )
            }

            composable(
                route = EXPLORE_ROUTE,
                arguments = listOf(
                    navArgument("genre") {
                        type = NavType.StringType
                        defaultValue = ""
                    },
                    navArgument("tag") {
                        type = NavType.StringType
                        defaultValue = ""
                    },
                    navArgument("type") {
                        type = NavType.StringType
                        defaultValue = "ANIME"
                    }
                )
            ) { backStackEntry ->
                val searchViewModel: SearchViewModel = hiltViewModel()

                val genreArg = backStackEntry.arguments?.getString("genre").orEmpty()
                val tagArg = backStackEntry.arguments?.getString("tag").orEmpty()
                val typeArg = backStackEntry.arguments?.getString("type").orEmpty()
                // Apply the genre/tag coming from the nav argument only ONCE per back stack entry.
                // Otherwise returning from the genre picker re-runs this and overwrites the
                // user's new selection with the original one. rememberSaveable survives
                // navigating away and back, but resets when a fresh "explore" entry is created.
                var appliedInitialFilter by rememberSaveable { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    if (!appliedInitialFilter && (genreArg.isNotEmpty() || tagArg.isNotEmpty())) {
                        if (genreArg.isNotEmpty()) searchViewModel.setGenre(listOf(genreArg))
                        if (tagArg.isNotEmpty()) searchViewModel.setTag(listOf(tagArg))
                        searchViewModel.setSortOption2("Trending")
                        // setType(...) triggers the search with the filter applied
                        searchViewModel.setType(if (typeArg == "MANGA") "MANGA" else "ANIME")
                        appliedInitialFilter = true
                    }
                }

                SearchScreenRewrite(
                    navController,
                    apolloClient,
                    imageLoader,
                    searchViewModel
                )
            }

            composable("calendar") { CalendarView(navController) }

            composable(
                route = "animeDetails/{animeId}",
                arguments = listOf(navArgument("animeId") { type = NavType.IntType })
            ) { backStackEntry ->

                val viewModel: AnimeDetailsViewModel = viewModel(
                    factory = AnimeDetailsViewModelFactory(apolloClient, user)
                )
                val animeId = remember { backStackEntry.arguments?.getInt("animeId") ?: 0 }

                MediaDetailsScreen(
                    viewModel = viewModel,
                    animeId = animeId,
                    navController = navController,
                    apolloClient = apolloClient,
                    user = user
                )

            }

            composable(
                route = "profile",
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() },
                popEnterTransition = { fadeIn() },
                popExitTransition = { fadeOut() },
            ) { backStackEntry ->

                val viewModel: ProfileScreenViewModel = viewModel(
                    factory = ProfileScreenViewModelFactory(apolloClient)
                )

                ProfileScreen(viewModel, navController, authUserId, true )
            }

            composable(
                route = "profile2/{userId}",
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() },
                popEnterTransition = { fadeIn() },
                popExitTransition = { fadeOut() },
                arguments = listOf(navArgument("userId") { type = NavType.IntType })
            ) { backStackEntry ->

                val viewModel: Profile2ScreenViewModel = viewModel(
                    factory = Profile2ScreenViewModelFactory(apolloClient)
                )

                val userId = remember { backStackEntry.arguments?.getInt("userId") ?: 0}

                Profile2Screen(viewModel, navController, userId, false, authUserId)
            }

            composable(route = "settings") {
                SettingsView(
                    navController,
                    settingsViewModel,
                    canShowAdultAiring = user.displayAdultContent.toString().toBoolean()
                )
            }

            composable(route = "genre") { backStackEntry ->
                // Share the SAME SearchViewModel instance as the explore screen so that
                // genres picked here actually affect the search results.
                val exploreEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(EXPLORE_ROUTE)
                }
                val searchViewModel: SearchViewModel = hiltViewModel(exploreEntry)

                GenreScreen(
                    userPreferencesRepository,
                    searchViewModel,
                    onNavigateBack = { navController.popBackStack() },
                )
            }

            composable(route = "notifications") {

                val notificationViewModel: NotificationScreenViewModel = viewModel(
                    factory = NotificationScreenViewModelFactory(apolloClient)
                )

                NotificationScreenFetch(
                    viewModel = notificationViewModel,
                    navController = navController
                )
            }

            composable(
                "media_reviews/{mediaId}",
                arguments = listOf(navArgument("mediaId") { type = NavType.IntType })
            ) { backStackEntry ->

                val mediaId = backStackEntry.arguments?.getInt("mediaId") ?: 0


                val viewModel: MediaReviewViewModel = viewModel(
                    viewModelStoreOwner = backStackEntry,
                    key = "media-reviews-$mediaId",
                    factory = MediaReviewsViewModelFactory(apolloClient)
                )

                ReviewsSection(
                    viewModel = viewModel,
                    navController = navController,
                    apolloClient = apolloClient,
                    animeId = mediaId
                )
            }

            composable(
                "review_detail/{reviewId}",
                arguments = listOf(navArgument("reviewId") { type = NavType.IntType })
            ) { backStackEntry ->
                val reviewId = backStackEntry.arguments?.getInt("reviewId") ?: 0

                val viewModel: ReviewsViewModel = viewModel(
                    factory = ReviewsViewModelFactory(apolloClient)
                )

                ReviewView(
                    reviewId = reviewId,
                    viewModel = viewModel,
                    apolloClient = apolloClient,
                    navController = navController
                )
            }

            composable(
                route = "thread/{threadId}",
                arguments = listOf(navArgument("threadId") { type = NavType.IntType })
            ) { backStackEntry ->
                val threadId = backStackEntry.arguments?.getInt("threadId") ?: 0
                val viewModel: ThreadViewModel = viewModel(
                    factory = ThreadViewModelFactory(apolloClient)
                )
                ThreadView(
                    apolloClient = apolloClient,
                    threadId = threadId,
                    viewModel = viewModel,
                    navController = navController
                )
            }
        }
    }


}
