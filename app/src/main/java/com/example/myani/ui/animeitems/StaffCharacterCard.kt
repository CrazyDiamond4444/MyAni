package com.example.myani.ui.animeitems

import android.content.Context
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.myani.data.response.Media
import com.example.myani.helper.detectPressAndNavigate
import com.example.myani.helper.navigateToAnimeDetails
import com.example.myani.utils.mediaCoverImageHeight
import com.example.myani.utils.mediaCoverImageWidth

@Composable
fun StaffCharacterCard(
    characterId: Int,
    characterName: String,
    animeTitle: String?,
    navController: NavController,
    context: Context,
    coverImage: String,
) {
    val isPressed = remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed.value) 0.98f else 1f,
        animationSpec = tween(durationMillis = 150),
        label = ""
    )
    val elevation by animateDpAsState(
        targetValue = if (isPressed.value) 3.dp else 5.dp,
        animationSpec = tween(durationMillis = 150),
        label = ""
    )

    val cardModifier = Modifier
        .size(width = mediaCoverImageWidth, height = mediaCoverImageHeight)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            shadowElevation = elevation.toPx()
        }

    val imageRequest = ImageRequest.Builder(context)
        .data(coverImage)
        .crossfade(true)
        .build()

    Card(
        modifier = cardModifier.detectPressAndNavigate(
            onPress = { isPressed.value = true },
            onRelease = { isPressed.value = false }
        ) {
            navController.navigate("character/$characterId")
        },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AnimeImage(imageRequest)
            GradientOverlay()
            AnimeInfo(characterName, animeTitle)
        }
    }
}

@Composable
private fun AnimeImage(imageRequest: ImageRequest) {
    AsyncImage(
        model = imageRequest,
        contentDescription = "Anime Cover Image",
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop
    )
}

@Composable
private fun GradientOverlay() {
    val gradientBrush = Brush.verticalGradient(
        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f)),
        startY = 100f
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradientBrush)
    )
}

@Composable
private fun AnimeInfo(characterName: String, animeTitle: String?) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.BottomStart)
        ) {
            Text(
                text = characterName,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = animeTitle.toString(),
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}