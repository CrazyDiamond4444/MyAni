package com.example.myani.ui.animeitems

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.myani.data.response.Entry
import com.example.myani.data.user.datastore.User
import com.example.myani.helper.airingAt
import com.example.myani.helper.getColorHex
import com.example.myani.helper.navigateToAnimeDetails
import com.example.myani.ui.lists.animelist.AnimeListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimeListCard(
    anime: Entry,
    navController: NavHostController,
    onPlusOne: () -> Unit,
    profileColor: String,
    viewModel: AnimeListViewModel,
    listIndex: Int,
    entryIndex: Int,
    onUpdateList: () -> Unit
) {
    val isAiring = anime.media.status == "RELEASING"
    val totalEpisodes = anime.media.episodes ?: 0
    val progress = anime.progress

    val showListEditor = remember { mutableStateOf(false) }

    if (showListEditor.value) {
        ListEditor(media = anime.media, viewModel = viewModel, onDismiss = { showListEditor.value = false }, onUpdateList = onUpdateList)
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()


    Card(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = {
                        viewModel.currentIndex(listIndex, entryIndex)
                        viewModel.modalBottomSheetLaunched()
                        showListEditor.value = true
                    },
                    onTap = {
                        navigateToAnimeDetails(anime.media?.id!!, navController)
                    }
                )
            },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(100.dp)
                    .height(150.dp)
            ) {
                AsyncImage(
                    model = anime.media.coverImage?.large,
                    contentDescription = "Anime Cover",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop,
                )

                if (anime.score != 0.0) {
                    RatingBadge(
                        rating = anime.score.toString(),
                        profileColor = profileColor,
                        modifier = Modifier.align(Alignment.BottomEnd).padding(end = 4.dp, bottom = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))
            Column (modifier = Modifier.fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Column {
                    Text(
                        text = anime.media.title?.userPreferred ?: "",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (isAiring && anime.media.nextAiringEpisode != null) {
                        Text(
                            text = "Ep ${anime.media.nextAiringEpisode.episode} airing ${airingAt(anime.media.nextAiringEpisode.airingAt)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Text(
                            text = anime.media.status!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }

                Column {
                    AnimeProgressControls(
                        progress = progress,
                        totalEpisodes = totalEpisodes,
                        onPlusOne = onPlusOne
                    )
                }
            }
        }
    }
}


@Composable
fun AnimeProgressControls(
    progress: Int,
    totalEpisodes: Int,
    onPlusOne: () -> Unit,
    modifier: Modifier = Modifier,
    type: String = "anime"
) {
    Column(
        modifier = modifier.wrapContentHeight(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LinearProgressIndicator(
            progress =  { if (totalEpisodes > 0) progress.toFloat() / totalEpisodes else 0f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(8.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = progress.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (type == "anime") {
                    Text(
                        text = "/ ${if (totalEpisodes > 0) totalEpisodes else "?"} eps",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
                else {
                    Text(
                        text = "/ ${if (totalEpisodes > 0) totalEpisodes else "?"} chp",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
            }

            Button(
                onClick = onPlusOne,
                enabled = progress < totalEpisodes || totalEpisodes == 0,
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Next Episode",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun RatingBadge(rating: String, profileColor: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                color = getColorHex(profileColor, MaterialTheme.colorScheme.background),
                shape = RoundedCornerShape(32.dp)
            )
            .padding(start = 8.dp, end = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = rating,
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "Rating Star",
                tint = Color.Black,
                modifier = Modifier.size(12.dp).padding(bottom = 1.dp)
            )
        }
    }
}