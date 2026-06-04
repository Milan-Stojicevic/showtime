package rs.edu.raf.rma.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import rs.edu.raf.rma.movies.ui.detail.MovieDetailScreen
import rs.edu.raf.rma.movies.ui.detail.MovieDetailViewModel
import rs.edu.raf.rma.movies.ui.list.MoviesListScreen

// ── Route constants ───────────────────────────────────────────────────────────

const val MOVIES_LIST_ROUTE = "movies"
const val MOVIE_DETAIL_ROUTE = "movies/{${MovieDetailViewModel.MOVIE_ID_ARG}}"
const val FAVORITES_ROUTE = "favorites"
const val QUIZ_ROUTE = "quiz"
const val PROFILE_ROUTE = "profile"

fun movieDetailRoute(imdbId: String) = "movies/$imdbId"

// ── Tab definition ────────────────────────────────────────────────────────────

private data class TabItem(
    val route: String,
    val label: String,
    val icon: @Composable () -> Unit,
)

private val tabs = listOf(
    TabItem(MOVIES_LIST_ROUTE, "Movies") { Icon(Icons.Default.Movie, contentDescription = null) },
    TabItem(FAVORITES_ROUTE, "Favorites") { Icon(Icons.Default.Favorite, contentDescription = null) },
    TabItem(QUIZ_ROUTE, "Quiz") { Icon(Icons.Default.Quiz, contentDescription = null) },
    TabItem(PROFILE_ROUTE, "Profile") { Icon(Icons.Default.Person, contentDescription = null) },
)

// ── Main navigation ───────────────────────────────────────────────────────────

@Composable
fun MainNavigation() {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    // Bottom bar is hidden on detail screens
    val showBottomBar = currentRoute in tabs.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                if (currentRoute != tab.route) {
                                    navController.navigate(tab.route) {
                                        popUpTo(MOVIES_LIST_ROUTE) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = tab.icon,
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        MainNavHost(
            navController = navController,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        )
    }
}

@Composable
private fun MainNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = MOVIES_LIST_ROUTE,
        modifier = modifier,
    ) {
        // ── Movies ────────────────────────────────────────────────────────────
        composable(MOVIES_LIST_ROUTE) {
            MoviesListScreen(
                onMovieClick = { imdbId ->
                    navController.navigate(movieDetailRoute(imdbId))
                },
                modifier = Modifier.fillMaxSize(),
            )
        }

        composable(
            route = MOVIE_DETAIL_ROUTE,
            arguments = listOf(
                navArgument(MovieDetailViewModel.MOVIE_ID_ARG) { type = NavType.StringType },
            ),
        ) {
            MovieDetailScreen(
                onNavigateBack = { navController.navigateUp() },
                modifier = Modifier.fillMaxSize(),
            )
        }

        // ── Favorites (placeholder) ───────────────────────────────────────────
        composable(FAVORITES_ROUTE) {
            PlaceholderScreen("Favorites — coming soon")
        }

        // ── Quiz (placeholder) ────────────────────────────────────────────────
        composable(QUIZ_ROUTE) {
            PlaceholderScreen("Quiz — coming soon")
        }

        // ── Profile ───────────────────────────────────────────────────────────
        composable(PROFILE_ROUTE) {
            rs.edu.raf.rma.profile.ProfileScreen(modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun PlaceholderScreen(text: String) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.Center,
    ) {
        Text(text)
    }
}
