package com.example.myani.ui.animeitems


import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Scale
import coil.size.Size
import com.example.myani.R
import com.example.myani.data.converter.AiringSchedule
import com.example.myani.helper.airingAt
import com.example.myani.helper.colorFromString
import com.example.myani.helper.navigateToAnimeDetails

@SuppressLint("DefaultLocale")
@Composable
fun AiringAnimeCard(
    animeSchedule: AiringSchedule,
    navController: NavHostController,
    context: Context
) {
    val calendarIcon = painterResource(id = R.drawable.ic_calendar)
    val clockIcon = painterResource(id = R.drawable.ic_clock)

    val media = animeSchedule.media

    val readableDate = animeSchedule.airingAt?.let {
        airingAt(it)
    }

    val animeColor = remember(media.coverImage?.color) {
        val colorString = media.coverImage?.color?.takeIf { it.isNotBlank() && it != "null" } ?: ""
        colorFromString(colorString).takeIf { colorString.isNotEmpty() } ?: Color.LightGray
    }

    val imageRequest = ImageRequest.Builder(context)
        .data(media.coverImage?.large ?: media.coverImage?.medium)
        .crossfade(true)
        .build()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(horizontal = 4.dp)
            .clickable { media.id?.let { navigateToAnimeDetails(it, navController) } },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = imageRequest,
                contentDescription = "Anime Cover",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(140.dp)
                    .fillMaxHeight(),
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = media.title?.userPreferred.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = animeColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 32.dp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Episode: ${animeSchedule.episode}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(modifier = Modifier.padding(top = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = calendarIcon,
                            contentDescription = "Calendar Icon",
                            modifier = Modifier
                                .requiredSize(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (readableDate != null) {
                            Text(
                                text = String.format(" : %02d/%02d ", readableDate.dayOfMonth, readableDate.monthValue),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(modifier = Modifier.padding(top = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = clockIcon,
                            contentDescription = "Calendar Icon",
                            modifier = Modifier
                                .requiredSize(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (readableDate != null) {
                            Text(
                                text = String.format(" : %02d:%02d", readableDate.hour, readableDate.minute),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if(media.meanScore != 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "Rating",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${media.meanScore}%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PageIndicator(
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    inactiveColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
    indicatorWidth: Dp = 8.dp,
    indicatorHeight: Dp = 8.dp,
    spacing: Dp = 8.dp
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        repeat(pagerState.pageCount) { index ->
            val isSelected = index == pagerState.currentPage
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isSelected) activeColor else inactiveColor)
                    .width(if (isSelected) indicatorWidth * 3 else indicatorWidth)
                    .height(indicatorHeight)
            )
        }
    }
}
