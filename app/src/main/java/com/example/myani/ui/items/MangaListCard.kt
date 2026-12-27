package com.example.myani.ui.items

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.myani.data.response.Entry
import com.example.myani.data.user.datastore.User
import com.example.myani.helper.navigateToAnimeDetails
import com.example.myani.ui.lists.mangalist.MangaListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MangaListCard(
    anime: Entry,
    navController: NavHostController,
    onPlusOne: () -> Unit,
    user: User,
    viewModel: MangaListViewModel,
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
            .pointerInput(anime.media.id, listIndex, entryIndex) {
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
                        profileColor = user.profileColor.toString(),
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

                    Text(
                        text = anime.media?.status!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }

                Column {
                    AnimeProgressControls(
                        progress = progress,
                        totalEpisodes = totalEpisodes,
                        onPlusOne = onPlusOne,
                        type = "manga"
                    )
                }
            }
        }
    }
}

