package com.cineverse.app.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.cineverse.app.ui.screens.CatalogScreen
import com.cineverse.app.ui.screens.DetailScreen
import com.cineverse.app.ui.screens.FavoritesScreen
import com.cineverse.app.ui.screens.GenresScreen
import com.cineverse.app.ui.screens.HomeScreen
import com.cineverse.app.ui.screens.SearchScreen
import com.cineverse.app.ui.screens.TopRatedScreen
import com.cineverse.app.ui.screens.UpcomingScreen

private val CinemaNavBg = Color(0xFF160C28)
private val CinemaGold = Color(0xFFD4AF37)
private val CinemaGoldBright = Color(0xFFF3D06B)
private val CinemaMuted = Color(0xFFB8A9D4)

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
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = CinemaGold.copy(alpha = 0.45f)
                )

                NavigationBar(
                    containerColor = CinemaNavBg,
                    tonalElevation = 0.dp
                ) {
                    val currentRoute = navController.currentBackStackEntryAsState()
                        .value?.destination?.route

                    items.forEach { (route, label, icon) ->
                        val isSelected = currentRoute == route

                        NavigationBarItem(
                            selected = isSelected,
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
                                    contentDescription = label,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = label,
                                    maxLines = 1,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CinemaGoldBright,
                                selectedTextColor = CinemaGoldBright,
                                indicatorColor = Color.Transparent,
                                unselectedIconColor = CinemaMuted,
                                unselectedTextColor = CinemaMuted
                            )
                        )
                    }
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
                val movieId = backStackEntry.arguments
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