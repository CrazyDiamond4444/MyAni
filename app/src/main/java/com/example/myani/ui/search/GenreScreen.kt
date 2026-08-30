package com.example.myani.ui.search

import android.annotation.SuppressLint
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.material.Scaffold
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.myani.data.user.datastore.UserPreferencesRepository

@SuppressLint("UnusedMaterialScaffoldPaddingParameter")
@Composable
fun GenreScreen(
    userPreferencesRepository: UserPreferencesRepository,
    viewModel: SearchViewModel,
    onNavigateBack: () -> Unit,
) {
    val genreBackgrounds = userPreferencesRepository.getGenre().collectAsState(initial = null).value
    val selectedGenresViewModel = viewModel.selectedGenre.collectAsState().value
    val genres = viewModel.genres
    var selectedGenres by remember {
        if (selectedGenresViewModel?.isEmpty() == true || selectedGenresViewModel == null)
            mutableStateOf(setOf())
        else
            mutableStateOf(
                selectedGenresViewModel.toSet()
            )
    }

    BackHandler(enabled = true) {
        onNavigateBack()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopBar(
                onNavigateBack = onNavigateBack,
                viewModel = viewModel,
                selectedGenres
            )
        }
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            items(genres.size) { index ->
                val genre = genres[index]
                val backgroundImage = when (genre) {
                    "Action" -> genreBackgrounds?.action
                    "Adventure" -> genreBackgrounds?.adventure
                    "Comedy" -> genreBackgrounds?.comedy
                    "Drama" -> genreBackgrounds?.drama
                    "Ecchi" -> genreBackgrounds?.ecchi
                    "Fantasy" -> genreBackgrounds?.fantasy
                    "Hentai" -> genreBackgrounds?.hentai
                    "Horror" -> genreBackgrounds?.horror
                    "Mahou Shoujo" -> genreBackgrounds?.mahouShoujo
                    "Mecha" -> genreBackgrounds?.mecha
                    "Music" -> genreBackgrounds?.music
                    "Mystery" -> genreBackgrounds?.mystery
                    "Psychological" -> genreBackgrounds?.psychological
                    "Romance" -> genreBackgrounds?.romance
                    "Sci-Fi" -> genreBackgrounds?.sciFi
                    "Slice of Life" -> genreBackgrounds?.sliceOfLife
                    "Sports" -> genreBackgrounds?.sports
                    "Supernatural" -> genreBackgrounds?.supernatural
                    "Thriller" -> genreBackgrounds?.thriller
                    else -> ""
                }
                GenreCard(
                    image = backgroundImage ?: "",
                    text = genre,
                    isSelected = selectedGenres.contains(genre),
                    onSelect = {
                        selectedGenres = if (it) {
                            selectedGenres + genre
                        } else {
                            selectedGenres - genre
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun TopBar(
    onNavigateBack: () -> Unit,
    viewModel: SearchViewModel,
    selectedGenres: Set<String>,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primary,
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack, modifier = Modifier.padding(top = 32.dp)) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
            Text(
                text = "Select Genres",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 32.dp)
            )
            Button(
                onClick = {
                    viewModel.setGenre(selectedGenres.takeIf { it.isNotEmpty() }?.toList())
                    viewModel.applyFilters()
                    onNavigateBack()
                },
                modifier = Modifier.padding(top = 32.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("Apply")
            }
        }
    }
}

@Composable
private fun GenreCard(
    image: String,
    text: String,
    isSelected: Boolean,
    onSelect: (Boolean) -> Unit,
) {
    Card(
        modifier = Modifier
            .padding(8.dp)
            .aspectRatio(1.5f)
            .clickable { onSelect(!isSelected) },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        border = BorderStroke(
            width = if (isSelected) 3.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(
                alpha = 0.12f
            )
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(image)
                    .crossfade(true)
                    .build(),
                contentDescription = "Genre Image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
            )

            Text(
                text = text,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.Center)
            )
        }
    }
}