package com.example.myani.ui.items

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
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.myani.data.response.StudioSearchResult
import com.example.myani.helper.detectPressAndNavigate
import com.example.myani.helper.formatNumberToK
import com.example.myani.helper.toggleAnimeFavorite
import kotlinx.coroutines.launch

private val fallbackGradients = listOf(
    Brush.linearGradient(listOf(Color(0xFF667EEA), Color(0xFF764BA2))),
    Brush.linearGradient(listOf(Color(0xFF4FACFE), Color(0xFF00F2FE))),
    Brush.linearGradient(listOf(Color(0xFFF093FB), Color(0xFFF5576C))),
    Brush.linearGradient(listOf(Color(0xFF43E97B), Color(0xFF38F9D7))),
)

@Composable
fun StudioCard(
    studio: StudioSearchResult,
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

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(148f / 210f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                shadowElevation = elevation.toPx()
            }
            .detectPressAndNavigate(
                onPress = { isPressed.value = true },
                onRelease = { isPressed.value = false }
            ) {
                navController.navigate("studio/${studio.id}")
            },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(fallbackGradients[studio.id.mod(fallbackGradients.size)])
        ) {
            if (studio.coverImage != null) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(studio.coverImage)
                        .crossfade(true)
                        .build(),
                    imageLoader = imageLoader,
                    contentDescription = studio.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f)),
                            startY = 100f
                        )
                    )
            )
            StudioInfo(studio, apolloClient)
        }
    }
}

@Composable
private fun StudioInfo(studio: StudioSearchResult, apolloClient: ApolloClient) {
    var isFavorite by rememberSaveable { mutableStateOf(studio.isFavourite) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Column(modifier = Modifier.align(Alignment.BottomStart)) {
            Text(
                text = studio.name,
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
            DarkLabelOverlay(text = formatNumberToK(studio.favourites))
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(
                onClick = {
                    scope.launch {
                        if (toggleAnimeFavorite(apolloClient, studio.id, "STUDIO")) {
                            isFavorite = !isFavorite
                        }
                    }
                },
                modifier = Modifier.size(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) Color.Red else Color.White
                )
            }
        }
    }
}
