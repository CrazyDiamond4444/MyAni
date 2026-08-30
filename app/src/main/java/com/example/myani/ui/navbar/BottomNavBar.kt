package com.example.myani.ui.navbar

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.myani.R

@ExperimentalAnimationApi
@Composable
fun BottomNavBar(
    navController: NavHostController,
    isLoggedIn: Boolean?
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination?.route


    Surface(modifier = Modifier.shadow(16.dp)) {
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.background
        ) {
            NavigationBarItem(
                colors = NavigationBarItemColors(
                    MaterialTheme.colorScheme.background,
                    MaterialTheme.colorScheme.onSurface,
                    MaterialTheme.colorScheme.onSurface,
                    MaterialTheme.colorScheme.onSurface,
                    MaterialTheme.colorScheme.onSurface,
                    MaterialTheme.colorScheme.onSurface,
                    MaterialTheme.colorScheme.onSurface
                ),
                icon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_anime),
                        contentDescription = "Anime"
                    )
                },
                label = { Text("Anime") },
                selected = currentDestination == "anime",
                onClick = {
                    when {
                        isLoggedIn == true && currentDestination != "anime" -> {
                            navController.navigateTopLevel("anime")
                        }
                        isLoggedIn == true && currentDestination == "anime" -> {
                            //refresh the screen
                        }
                        else -> navController.navigate("login")
                    }
                }
            )
            NavigationBarItem(
                colors = NavigationBarItemColors(
                    MaterialTheme.colorScheme.background,
                    MaterialTheme.colorScheme.onSurface,
                    MaterialTheme.colorScheme.onSurface,
                    MaterialTheme.colorScheme.onSurface,
                    MaterialTheme.colorScheme.onSurface,
                    MaterialTheme.colorScheme.onSurface,
                    MaterialTheme.colorScheme.onSurface
                ),
                icon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_home),
                        contentDescription = "Home"
                    )
                },
                label = { Text("Home") },
                selected = currentDestination == "home",
                onClick = {
                    if(currentDestination != "home")
                        navController.navigateTopLevel("home")
                }
            )
            NavigationBarItem(
                colors = NavigationBarItemColors(
                    MaterialTheme.colorScheme.background,
                    MaterialTheme.colorScheme.onSurface,
                    MaterialTheme.colorScheme.onSurface,
                    MaterialTheme.colorScheme.onSurface,
                    MaterialTheme.colorScheme.onSurface,
                    MaterialTheme.colorScheme.onSurface,
                    MaterialTheme.colorScheme.onSurface
                ),
                icon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_manga),
                        contentDescription = "Manga"
                    )
                },
                label = { Text("Manga") },
                selected = currentDestination == "manga",
                onClick = {
                    when {
                        isLoggedIn == true && currentDestination != "manga" -> {
                            navController.navigateTopLevel("manga")
                        }
                        isLoggedIn == true && currentDestination == "manga" -> {
                            //refresh the screen
                        }
                        else -> navController.navigate("login")
                    }
                }
            )
        }
    }

}

/**
 * Top-level destinations behave as independent tabs. Their back stack,
 * ViewModel and Compose saveable state are restored when switching tabs.
 */
private fun NavHostController.navigateTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
