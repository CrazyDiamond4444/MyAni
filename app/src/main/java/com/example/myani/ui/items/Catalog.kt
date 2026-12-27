package com.example.myani.ui.items

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.myani.data.response.Title
import com.example.myani.ui.theme.appColors

internal val CatalogGutter = 20.dp
internal val FeatureShape = RoundedCornerShape(24.dp)
internal val PosterShape = RoundedCornerShape(14.dp)

internal fun String?.usable(): String? = this?.trim()?.takeUnless {
    it.isEmpty() || it.equals("null", ignoreCase = true) || it == "Unknown"
}

internal fun Title?.displayTitle(): String =
    this?.userPreferred.usable() ?: this?.romaji.usable() ?: this?.english.usable()
    ?: this?.native.usable() ?: "Untitled"

internal fun String?.formatLabel(): String? = when (val format = usable()) {
    "TV_SHORT" -> "TV short"
    "ONE_SHOT" -> "One-shot"
    "TV", "OVA", "ONA" -> format
    else -> format?.lowercase()?.replaceFirstChar { it.uppercase() }
}

@Composable
internal fun CatalogHeading(title: String, modifier: Modifier = Modifier) {
    Text(
        title, modifier, style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp
    )
}

@Composable
internal fun Artwork(
    url: String?,
    name: String,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.Center
) {
    Box(
        modifier.background(Brush.linearGradient(listOf(
            MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.surfaceContainerHigh
        ))),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name.split(' ').filter { it.isNotBlank() }.take(2)
                .joinToString("") { it.first().uppercase() },
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold
        )
        url.usable()?.let {
            AsyncImage(
                model = it, contentDescription = null, modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop, alignment = alignment
            )
        }
    }
}

@Composable
internal fun ScoreBadge(score: Int?, modifier: Modifier = Modifier) {
    if (score == null || score <= 0) return
    Row(
        modifier.clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.appColors.imageScrim)
            .padding(horizontal = 6.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Star, "Score", Modifier.size(13.dp), tint = MaterialTheme.appColors.scoreStar)
        Text("$score%", color = MaterialTheme.appColors.onImage,
            style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
    }
}

/** Width is supplied by the grid or shelf. Keep the title outside the image in both layouts. */
@Composable
internal fun CatalogPoster(
    title: String,
    image: String?,
    modifier: Modifier = Modifier,
    caption: String? = null,
    score: Int? = null,
    rank: Int? = null,
    /** 2 keeps a shelf's height the same while titles of different lengths scroll by. */
    minTitleLines: Int = 1,
    onClick: () -> Unit
) {
    Column(modifier.clip(PosterShape).clickable(onClick = onClick).padding(bottom = 4.dp)) {
        Box(Modifier.fillMaxWidth().aspectRatio(0.7f).clip(PosterShape)) {
            Artwork(image, title, Modifier.matchParentSize(), Alignment.TopCenter)
            ScoreBadge(score, Modifier.align(Alignment.TopEnd).padding(7.dp))
            if (rank != null) {
                Text(
                    "#$rank", Modifier.align(Alignment.BottomStart)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(topEnd = 12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Black
                )
            }
        }
        Text(
            title, Modifier.padding(top = 8.dp), minLines = minTitleLines, maxLines = 2, overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold
        )
        caption.usable()?.let {
            Text(
                it, Modifier.padding(top = 2.dp), maxLines = 2, overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
internal fun PageAction(
    loading: Boolean,
    failed: Boolean,
    onLoad: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier, contentAlignment = Alignment.Center) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(26.dp), strokeWidth = 2.dp)
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (failed) Text("Couldn’t load results", color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall)
                OutlinedButton(onClick = onLoad) { Text(if (failed) "Retry" else "Load more") }
            }
        }
    }
}
