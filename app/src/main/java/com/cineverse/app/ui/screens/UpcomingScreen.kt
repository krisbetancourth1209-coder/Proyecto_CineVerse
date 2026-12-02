package com.cineverse.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.cineverse.app.data.MovieRepository
import com.cineverse.app.data.model.Movie

private val UpcomingBg = Color(0xFF140B24)
private val UpcomingCard = Color(0xFF22133B)
private val UpcomingGold = Color(0xFFD4AF37)
private val UpcomingBright = Color(0xFFF3D06B)
private val UpcomingText = Color(0xFFF8F5FF)
private val UpcomingSecondary = Color(0xFFD6CCE8)

@Composable
fun UpcomingScreen(onMovieClick: (Int) -> Unit) {

    val repository = remember { MovieRepository() }

    var movies by remember { mutableStateOf<List<Movie>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            movies = repository.getUpcomingMovies()
        } catch (e: Exception) {
            errorMessage = "Error al cargar próximos estrenos."
        } finally {
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(UpcomingBg)
            .padding(16.dp)
    ) {

        Text(
            text = "Próximos estrenos",
            color = UpcomingBright,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Descubre las películas que llegarán próximamente.",
            color = UpcomingSecondary,
            modifier = Modifier.padding(top = 6.dp, bottom = 18.dp)
        )

        when {
            isLoading -> {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = UpcomingGold)
                }
            }

            errorMessage != null -> {
                Text(errorMessage!!, color = Color.Red)
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(movies, key = { it.id }) { movie ->

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onMovieClick(movie.id) },
                            color = UpcomingCard,
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp, UpcomingGold.copy(alpha = 0.55f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AsyncImage(
                                    model = movie.posterPath?.let {
                                        "https://image.tmdb.org/t/p/w500$it"
                                    },
                                    contentDescription = movie.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .width(105.dp)
                                        .height(150.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(150.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            movie.title,
                                            color = UpcomingBright,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleMedium
                                        )

                                        Spacer(Modifier.height(8.dp))

                                        Text(
                                            "Estreno: ${movie.releaseDate ?: "Por confirmar"}",
                                            color = UpcomingSecondary,
                                            style = MaterialTheme.typography.bodySmall
                                        )

                                        Spacer(Modifier.height(8.dp))

                                        Text(
                                            movie.overview.ifBlank {
                                                "Sin sinopsis disponible."
                                            },
                                            color = UpcomingText,
                                            maxLines = 3,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }

                                    Text(
                                        "★ ${String.format("%.1f", movie.voteAverage)} / 10",
                                        color = UpcomingGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
