package com.example.myani.ui.items


//noinspection UsingMaterialAndMaterial3Libraries
//noinspection UsingMaterialAndMaterial3Libraries
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Chip
import androidx.compose.material.ChipDefaults
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.myani.data.response.Media
import com.example.myani.helper.navigateToAnimeDetails
import com.example.myani.ui.theme.darkTextColor
import com.example.myani.utils.mediaCoverImageWidth

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun SeasonalCard(anime: Media, navController: NavHostController) {

    val isAiring =
        anime.nextAiringEpisode?.episode != 0 && anime.nextAiringEpisode?.episode != null && anime.status == "RELEASING"
    val episodeInfo = if (isAiring) {
        "Episodes: ${anime.nextAiringEpisode.episode - 1}/${anime.episodes ?: "??"}"
    } else {
        "Episodes: ${anime.episodes ?: "??"}"
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { navigateToAnimeDetails(anime?.id!!, navController) },
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background,
        ),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        ) {
            AsyncImage(
                model = anime.coverImage?.large,
                contentDescription = "Anime Cover",
                modifier = Modifier
                    .width(mediaCoverImageWidth * 16/21)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp)),
                contentScale = ContentScale.Crop,
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp)
            ) {
                Text(
                    text = anime.title?.userPreferred ?: "",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onBackground.copy(0.8f)
                )
                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = episodeInfo,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(0.8f)
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Score: ${anime.meanScore?.let { "$it%" } ?: "N/A"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(0.8f)
                )
                Spacer(modifier = Modifier.weight(1f))

                if (anime.genres.size<3) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        anime.genres.forEach { genre->
                            Chip(
                                onClick = { },
                                content = {
                                    Text(text = genre.toString(), fontSize = 10.sp,maxLines = 1,overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onBackground.copy(0.8f))
                                },
                                colors = ChipDefaults.chipColors(
                                    backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            )
                        }
                    }

                } else {
                    anime.genres.take(3).let { genres ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            genres.forEach { genre ->
                                Chip(
                                    onClick = { },
                                    content = {
                                        if (genre != null) {
                                            Text(text = genre, fontSize = 10.sp,maxLines = 1,overflow = TextOverflow.Ellipsis,
                                                color = MaterialTheme.colorScheme.onBackground.copy(0.8f))
                                        }
                                    },
                                    colors = ChipDefaults.chipColors(
                                        backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}