package com.example.myani.ui.app

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil.ImageLoader
import coil.request.CachePolicy
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.cache.normalized.apolloStore
import com.example.myani.data.notification.NotificationPermissionScreen
import com.example.myani.data.user.datastore.User
import com.example.myani.data.user.datastore.UserInfoViewModel
import com.example.myani.data.user.datastore.UserInfoViewModelFactory
import com.example.myani.data.user.datastore.UserPreferencesRepository
import com.example.myani.data.user.datastore.UserViewModel
import com.example.myani.data.user.datastore.dataStore
import com.example.myani.data.user.query.updateViewer
import com.example.myani.ui.activity.ActivityFeedScreen
import com.example.myani.ui.activity.ActivityScreen
import com.example.myani.ui.activity.HOME_ACTIVITY
import com.example.myani.ui.activity.OWN_ACTIVITY
import com.example.myani.ui.adult.AdultContent
import com.example.myani.ui.adult.LocalAdultContent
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
import com.example.myani.ui.moderation.ProvideModeration
import com.example.myani.ui.notification.NotificationScreenFetch
import com.example.myani.ui.notification.NotificationScreenViewModel
import com.example.myani.ui.notification.NotificationScreenViewModelFactory
import com.example.myani.ui.profile.ProfileScreen
import com.example.myani.ui.reviews.ReviewView
import com.example.myani.ui.reviews.ReviewsViewModel
import com.example.myani.ui.reviews.ReviewsViewModelFactory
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
import com.example.myani.ui.thread.ThreadView
import com.example.myani.ui.thread.ThreadViewModel
import com.example.myani.ui.thread.ThreadViewModelFactory
import com.example.myani.ui.userlist.UserAnimeListScreen
import com.example.myani.ui.userlist.UserAnimeListViewModel
import com.example.myani.ui.userlist.UserAnimeListViewModelFactory
import com.example.myani.ui.userlist.UserMangaListScreen
import com.example.myani.ui.userlist.UserMangaListViewModel
import com.example.myani.ui.userlist.UserMangaListViewModelFactory
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.launch
import androidx.lifecycle.compose.collectAsStateWithLifecycle


// Route for the search/explore screen. Kept as a constant so the screen that needs
// to share its SearchViewModel (the genre picker) can resolve the exact same back stack entry.
private const val EXPLORE_ROUTE = "explore?genre={genre}&tag={tag}&type={type}"

@Composable
fun AppContent(
    windowInsetsController: WindowInsetsControllerCompat,
    apolloClient: ApolloClient,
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


    if (user != null)
        ProvideApolloClient(
            user,
            apolloClient,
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
    apolloClient: ApolloClient,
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


    // The shared client reads the token per request; drop cached responses when the account changes.
    LaunchedEffect(user.token) {
        if (userViewModel.accountChanged(user.token)) apolloClient.apolloStore.clearAll()
    }





    LaunchedEffect(Unit) {
        if (user.token != null && !userViewModel.viewerRefreshed) {
            userViewModel.viewerRefreshed = true
            updateViewer(userViewModel, apolloClient)
        }
    }



    val scope = rememberCoroutineScope()
    val adultContent = remember(user.adultAccess) {
        AdultContent(user.adultAccess) { scope.launch { userPreferencesRepository.setAgeChecked(it) } }
    }
    CompositionLocalProvider(LocalAdultContent provides adultContent) {
        ProvideModeration(viewerId = user.id?.toIntOrNull().takeIf { user.isLoggedIn == true }) {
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
    }
}

/**
 * Opens a page from a notification or link. `launchSingleTop` doesn't work for this: it treats
 * "animeDetails/1" and "animeDetails/2" as the same screen and keeps showing the first one.
 * If exactly this page is already open it is replaced, so it shows what the notification is about.
 */
private fun NavHostController.openPage(route: String) {
    val current = currentBackStackEntry
    // Every page that takes an argument here takes a single integer id.
    val currentRoute = current?.destination?.route?.replace(Regex("\\{(\\w+)\\}")) {
        current.arguments?.getInt(it.groupValues[1]).toString()
    }
    navigate(route) {
        if (current != null && currentRoute == route) popUpTo(current.destination.id) { inclusive = true }
    }
}

/** Back to a fresh Home, dropping every open screen and the tabs saved in the background. */
private fun NavHostController.startOver() {
    listOf("anime", "manga", "profile").forEach { clearBackStack(it) }
    navigate("home") { popUpTo(graph.id) { inclusive = true } }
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

    // Open screens keep what they loaded in memory, so start over when the account changes.
    var shownAccount by rememberSaveable { mutableStateOf(user.id) }
    LaunchedEffect(user.id) {
        if (user.id != shownAccount) {
            shownAccount = user.id
            navController.startOver()
        }
    }

    LaunchedEffect(pendingDeepLinkRoute) {
        pendingDeepLinkRoute?.let { route ->
            navController.openPage(route)
            onDeepLinkHandled()
        }
    }

    val isAdult = user.displayAdultContent.toString().toBoolean()


    val context = LocalContext.current
    val scope = rememberCoroutineScope()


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
                arguments = listOf(navArgument(HOME_ACTIVITY) {
                    type = NavType.BoolType
                    defaultValue = true
                })
            ) {

                val homeViewModel: HomeViewModel = hiltViewModel()

                HomeView(
                    navController = navController,
                    imageLoader = imageLoader,
                    user = user,
                    apolloClient = apolloClient,
                    viewModel = homeViewModel,
                    activityViewModel = hiltViewModel()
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
                    showAdult = isAdult,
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
                    showAdult = isAdult,
                    onBack = { navController.popBackStack() },
                    navController = navController
                )
            }

            composable(
                route = "studio/{studioId}",
                arguments = listOf(navArgument("studioId") { type = NavType.IntType })
            ) {
                StudioScreen(
                    viewModel = hiltViewModel(),
                    apolloClient = apolloClient,
                    navController = navController,
                    showAdult = isAdult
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

            composable("trending") {

                val viewModel: SeasonalViewModel = viewModel(
                    factory = SeasonalViewModelFactory(apolloClient, isAdult)
                )

                SeasonalView(
                    navController,
                    "trending",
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

            composable("calendar") { CalendarView(navController, hiltViewModel()) }

            composable("activities") { ActivityFeedScreen(navController, hiltViewModel()) }

            composable(
                route = "activity/{activityId}",
                arguments = listOf(navArgument("activityId") { type = NavType.IntType })
            ) { ActivityScreen(navController, apolloClient, hiltViewModel()) }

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
                arguments = listOf(navArgument(OWN_ACTIVITY) {
                    type = NavType.BoolType
                    defaultValue = true
                })
            ) { ProfileScreen(navController, hiltViewModel(), hiltViewModel()) }

            composable(
                route = "profile2/{userId}",
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() },
                popEnterTransition = { fadeIn() },
                popExitTransition = { fadeOut() },
                arguments = listOf(navArgument("userId") { type = NavType.IntType })
            ) { ProfileScreen(navController, hiltViewModel(), hiltViewModel()) }

            composable(route = "settings") {
                SettingsView(
                    navController,
                    settingsViewModel,
                    viewerId = user.id?.toIntOrNull(),
                    viewerName = user.name,
                    onLogOut = if (user.isLoggedIn != true) null else ({
                        scope.launch {
                            NotificationManagerCompat.from(context).cancelAll()
                            userPreferencesRepository.clearViewer()
                        }
                    })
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
