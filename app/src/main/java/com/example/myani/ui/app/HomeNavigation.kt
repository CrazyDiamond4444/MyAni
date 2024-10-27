package com.example.myani.ui.app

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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil.ImageLoader
import coil.request.CachePolicy
import com.apollographql.apollo.ApolloClient
import com.example.myani.data.genrebanners.UpdateGenre
import com.example.myani.data.user.datastore.User
import com.example.myani.data.user.datastore.UserInfoViewModel
import com.example.myani.data.user.datastore.UserInfoViewModelFactory
import com.example.myani.data.user.datastore.UserPreferencesRepository
import com.example.myani.data.user.datastore.UserViewModel
import com.example.myani.data.user.datastore.dataStore
import com.example.myani.data.user.query.updateViewer
import com.example.myani.ui.login.LoginView
import com.example.myani.ui.calendar.CalendarView
import com.example.myani.ui.character.CharacterDetailScreen
import com.example.myani.ui.character.CharacterDetailViewModel
import com.example.myani.ui.character.CharacterDetailViewModelFactory
import com.example.myani.ui.home.HomeView
import com.example.myani.ui.media.AnimeDetailsViewModel
import com.example.myani.ui.media.AnimeDetailsViewModelFactory
import com.example.myani.ui.media.MediaDetailsScreen
import com.example.myani.ui.reviews.ReviewsView
import com.example.myani.ui.search.GenreScreen
import com.example.myani.ui.search.SearchScreen
import com.example.myani.ui.search.SearchViewModel
import com.example.myani.ui.search.SearchViewModelFactory
import com.example.myani.ui.seasonal.SeasonalView
import com.example.myani.ui.seasonal.SeasonalViewModel
import com.example.myani.ui.seasonal.SeasonalViewModelFactory
import com.example.myani.ui.staff.StaffDetailViewModel
import com.example.myani.ui.staff.StaffDetailViewModelFactory
import com.example.myani.ui.staff.StaffScreen


@Composable
fun AppContent(windowInsetsController: WindowInsetsControllerCompat) {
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

    ProvideApolloClient(user, imageLoader, userPreferencesRepository)

}


@Composable
fun ProvideApolloClient(
    user: User?,
    imageLoader: ImageLoader,
    userPreferencesRepository: UserPreferencesRepository,
) {
    val apolloClient: ApolloClient = when (user?.token) {
        null -> ApolloClient.Builder()
            .serverUrl("https://graphql.anilist.co")
            .build()

        else -> ApolloClient.Builder()
            .serverUrl("https://graphql.anilist.co")
            .addHttpHeader("Authorization", "Bearer ${user.token}")
            .build()
    }

    val userViewModel = viewModel<UserViewModel>()

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        if (user != null) {
            if (user.token != null) {
                if (userPreferencesRepository.hasOneYearPassed(context = context)) {
                    userPreferencesRepository.clearViewer()
                    Toast.makeText(
                        context,
                        "Token expired. Please log in again.",
                        Toast.LENGTH_SHORT
                    ).show()
                } else
                    updateViewer(userViewModel, apolloClient)
            }
        }
    }


    MyApp(
        apolloClient = apolloClient,
        imageLoader = imageLoader,
        user = user,
        userPreferencesRepository = userPreferencesRepository
    )
}


@Composable
fun MyApp(
    apolloClient: ApolloClient,
    imageLoader: ImageLoader,
    user: User?,
    userPreferencesRepository: UserPreferencesRepository,
) {
    val navController = rememberNavController()


    val isAdult = user?.displayAdultContent.toString().toBoolean()

    val updateGenre = UpdateGenre(userPreferencesRepository, apolloClient)

    LaunchedEffect(Unit) {
        updateGenre.doWork()
    }

    val searchViewModel: SearchViewModel = viewModel(
        factory = SearchViewModelFactory(apolloClient)
    )

    if (user != null) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            NavHost(navController = navController, startDestination = "home") {

                composable(
                    route = "home",
                    enterTransition = {
                        fadeIn(animationSpec = tween(300))
                    },
                    exitTransition = {
                        fadeOut(animationSpec = tween(300))
                    }
                ) {
                    HomeView(
                        navController = navController,
                        imageLoader = imageLoader,
                        apolloClient = apolloClient,
                        isAdult = isAdult,
                        user = user
                    )
                }
                composable(
                    route = "anime",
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
                    }
                ) {

                }
                composable(
                    route = "manga",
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
                    }
                ) {
                    // Manga screen content
                }
                composable(
                    route = "login",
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
                    }
                ) {
                    LoginView(navController)
                }
                composable(
                    route = "character/{characterId}",
                    arguments = listOf(navArgument("characterId") { type = NavType.IntType }),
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
                    }
                ) { backStackEntry ->
                    val viewModel: CharacterDetailViewModel = viewModel(
                        factory = CharacterDetailViewModelFactory(apolloClient)
                    )
                    val characterId =
                        remember { backStackEntry.arguments?.getInt("characterId") ?: 0 }
                    CharacterDetailScreen(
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
                    }
                ) { backStackEntry ->
                    val viewModel: StaffDetailViewModel = viewModel(
                        factory = StaffDetailViewModelFactory(apolloClient)
                    )
                    val staffId = remember { backStackEntry.arguments?.getInt("staffId") ?: 0 }
                    StaffScreen(
                        viewModel = viewModel,
                        apolloClient = apolloClient,
                        staffId = staffId,
                        onBackPress = { navController.popBackStack() },
                        navController = navController
                    )
                }
                composable("seasonal",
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
                    }) {

                    val viewModel: SeasonalViewModel = viewModel(
                        factory = SeasonalViewModelFactory(apolloClient, isAdult)
                    )

                    SeasonalView(
                        navController,
                        "this",
                        viewModel
                    )
                }
                composable("nextSeasonal",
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
                    }) {

                    val viewModel: SeasonalViewModel = viewModel(
                        factory = SeasonalViewModelFactory(apolloClient, isAdult)
                    )

                    SeasonalView(
                        navController,
                        "next",
                        viewModel
                    )
                }
                composable("explore",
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
                    }) {
                    SearchScreen(
                        navController,
                        apolloClient,
                        imageLoader,
                        searchViewModel
                    )
                }
                composable("reviews",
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
                    }) { ReviewsView(navController) }
                composable("calendar",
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
                    }) { CalendarView(navController) }
                composable(
                    route = "animeDetails/{animeId}",
                    arguments = listOf(navArgument("animeId") { type = NavType.IntType }),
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
                    }
                ) { backStackEntry ->

                    val viewModel: AnimeDetailsViewModel = viewModel(
                        factory = AnimeDetailsViewModelFactory(apolloClient)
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
                composable(route = "genre") {
                    GenreScreen(
                        userPreferencesRepository,
                        searchViewModel,
                        onNavigateBack = { navController.popBackStack() },
                    )
                }
            }
        }

    }

}