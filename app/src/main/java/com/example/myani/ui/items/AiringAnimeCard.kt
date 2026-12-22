package com.example.myani.ui.items

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.myani.R
import com.example.myani.data.converter.AiringSchedule
import com.example.myani.helper.airingAt
import com.example.myani.helper.colorFromString
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

internal val AiringCardHeight = 200.dp
internal val AiringCardShape = RoundedCornerShape(16.dp)

internal fun airingDay(time: LocalDateTime): String =
    time.format(DateTimeFormatter.ofPattern("dd/MM", Locale.ENGLISH))

internal fun airingClock(time: LocalDateTime): String =
    time.format(DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH))

/** Cover on the left, title in the cover's own colour. Hold to edit the anime on your list. */
@Composable
internal fun AiringAnimeCard(
    schedule: AiringSchedule,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val media = schedule.media
    val title = media.title?.userPreferred.usable() ?: media.title?.romaji.usable()
        ?: media.title?.english.usable() ?: "Untitled"
    val time = schedule.airingAt?.let { airingAt(it) }
    val score = media.meanScore?.takeIf { it > 0 } ?: media.averageScore?.takeIf { it > 0 }
    val titleColor = remember(media.coverImage?.color) {
        media.coverImage?.color.usable()?.let { colorFromString(it) } ?: Color.LightGray
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(AiringCardHeight)
            .clip(AiringCardShape)
            .combinedClickable(
                onLongClickLabel = "Edit on your list",
                onLongClick = onLongClick,
                onClick = onClick
            ),
        shape = AiringCardShape,
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(Modifier.fillMaxSize()) {
            AsyncImage(
                model = media.coverImage?.large.usable() ?: media.coverImage?.medium,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.width(140.dp).fillMaxHeight()
            )
            Column(
                Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        title, Modifier.padding(end = 32.dp), color = titleColor,
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                        maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                    schedule.episode?.takeIf { it > 0 }?.let {
                        Text(
                            "Episode: $it", Modifier.padding(top = 4.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (time != null) {
                        AiringFact(painterResource(R.drawable.ic_calendar), "Date", airingDay(time))
                        AiringFact(painterResource(R.drawable.ic_clock), "Time", airingClock(time))
                    }
                }
                if (score != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Star, "Rating", Modifier.size(24.dp),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            "$score%", Modifier.padding(start = 4.dp),
                            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiringFact(icon: Painter, label: String, value: String) {
    Row(Modifier.padding(top = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, label, Modifier.requiredSize(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            " : $value", style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
