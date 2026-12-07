
package com.cineverse.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.cineverse.app.ui.screens.*

private val CinemaNavBg = Color(0xFF1A0F2E)
private val CinemaGold = Color(0xFFD4AF37)
private val CinemaTextSecondary = Color(0xFFD6CCE8)

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    // SOLAMENTE CINCO OPCIONES EN LA BARRA INFERIOR
    val items = listOf(
        Triple("home", "Inicio", Icons.Filled.Home),
        Triple("catalog", "Catálogo", Icons.Filled.Movie),
        Triple("genres", "Géneros", Icons.Filled.Category),
        Triple("toprated", "Top", Icons.Filled.Star),
        Triple("upcoming", "Estrenos", Icons.Filled.CalendarMonth)
    )

    Scaffold(
        bottomBar = {

            NavigationBar(
                containerColor = CinemaNavBg
            ) {

                val currentRoute =
                    navController.currentBackStackEntryAsState()
                        .value?.destination?.route

                items.forEach { (route, label, icon) ->

                    NavigationBarItem(
                        selected = currentRoute == route,

                        onClick = {
                            navController.navigate(route) {
                                popUpTo(
                                    navController.graph.findStartDestination().id
                                ) {
                                    saveState = true
                                }

                                launchSingleTop = true
                                restoreState = true
                            }
                        },

                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = label
                            )
                        },

                        label = {
                            Text(
                                text = label,
                                maxLines = 1
                            )
                        },

                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CinemaGold,
                            selectedTextColor = CinemaGold,
                            indicatorColor = Color(0xFF2C1A4D),
                            unselectedIconColor = CinemaTextSecondary,
                            unselectedTextColor = CinemaTextSecondary
                        )
                    )
                }
            }
        }

    ) { padding ->

        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {

            // INICIO
            composable("home") {
                HomeScreen(
                    onExploreClick = {
                        navController.navigate("catalog")
                    },
                    onSearchClick = {
                        navController.navigate("search")
                    },
                    onFavoritesClick = {
                        navController.navigate("favorites")
                    }
                )
            }

            // CATÁLOGO
            composable("catalog") {
                CatalogScreen()
            }

            // GÉNEROS
            composable("genres") {
                GenresScreen(
                    onMovieClick = { movieId ->
                        navController.navigate("detail/$movieId")
                    }
                )
            }

            // FAVORITOS
            composable("favorites") {
                FavoritesScreen(
                    onMovieClick = { movieId ->
                        navController.navigate("detail/$movieId")
                    }
                )
            }

            // BÚSQUEDA
            composable("search") {
                SearchScreen(
                    onMovieClick = { movieId ->
                        navController.navigate("detail/$movieId")
                    }
                )
            }

            // PRÓXIMOS ESTRENOS
            composable("upcoming") {
                UpcomingScreen(
                    onMovieClick = { movieId ->
                        navController.navigate("detail/$movieId")
                    }
                )
            }

            // MEJOR VALORADAS
            composable("toprated") {
                TopRatedScreen(
                    onMovieClick = { movieId ->
                        navController.navigate("detail/$movieId")
                    }
                )
            }

            // DETALLES DE PELÍCULA
            composable("detail/{movieId}") { backStackEntry ->

                val movieId =
                    backStackEntry.arguments
                        ?.getString("movieId")
                        ?.toIntOrNull() ?: 0

                DetailScreen(
                    movieId = movieId,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
