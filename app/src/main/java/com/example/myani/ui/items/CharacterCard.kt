package com.example.myani.ui.items

import com.example.myani.ui.theme.appColors
import android.content.Context
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.apollographql.apollo.ApolloClient
import com.example.myani.data.response.CharacterNode
import com.example.myani.helper.detectPressAndNavigate
import com.example.myani.helper.formatNumberToK
import com.example.myani.helper.toggleAnimeFavorite
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun CharacterCard(
    character: CharacterNode,
    navController: NavController,
    imageLoader: ImageLoader,
    context: Context,
    apolloClient: ApolloClient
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
        .fillMaxWidth()
        .aspectRatio(145f / 210f) // Maintain the original aspect ratio
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            shadowElevation = elevation.toPx()
        }

    val imageRequest = ImageRequest.Builder(context)
        .data(character.image.large)
        .crossfade(true)
        .build()

    Card(
        modifier = cardModifier.detectPressAndNavigate(
            onPress = { isPressed.value = true },
            onRelease = { isPressed.value = false }
        ) {
            navController.navigate("character/${character.id}")
        },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            CharacterImage(imageRequest, imageLoader)
            GradientOverlay()
            CharacterInfo(character,apolloClient)
        }
    }
}

@Composable
private fun CharacterImage(imageRequest: ImageRequest, imageLoader: ImageLoader) {
    AsyncImage(
        model = imageRequest,
        imageLoader = imageLoader,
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
private fun CharacterInfo(character: CharacterNode, apolloClient: ApolloClient) {

    var isFavorite by rememberSaveable { mutableStateOf(character.isFavourite) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.BottomStart)
        ) {
            Text(
                text = character.name.userPreferred ?: "",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(
            modifier = Modifier.align(Alignment.TopEnd),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DarkLabelOverlay(text = formatNumberToK(character.favourites))
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(onClick = {
                CoroutineScope(Dispatchers.IO).launch {
                    if (toggleAnimeFavorite(apolloClient, character.id, "CHARACTER")) isFavorite = !isFavorite
                }
            }, Modifier.size(12.dp)) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) MaterialTheme.appColors.favorite else Color.White
                )
            }
        }
    }
}