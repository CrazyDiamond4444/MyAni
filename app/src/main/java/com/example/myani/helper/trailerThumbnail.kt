package com.example.myani.helper

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.myani.data.response.StreamingEpisode
import com.example.myani.utils.ContextUtils.openActionView

fun extractVideoId(url: String): String? {
    return when {
        url.contains("youtu.be/") -> url.split("youtu.be/")[1]
        url.contains("watch?v=") -> url.split("watch?v=")[1].split("&")[0]
        else -> null
    }
}

@Composable
fun YouTubeThumbnail(thumbnail: String) {

    val context = LocalContext.current

    Box(
        modifier = Modifier
            .padding(16.dp)
            .size(240.dp, 135.dp)
            .clip(
                RoundedCornerShape(
                    topStart = 12.dp,
                    topEnd = 12.dp,
                    bottomStart = 12.dp,
                    bottomEnd = 12.dp
                )
            )
            .clickable {
                context.openActionView(url = convertThumbnailToVideoLink(thumbnail))
            }) {
        AsyncImage(
            model = thumbnail,
            contentDescription = "Video thumbnail",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.25f)
                )
        )

        Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = "Play button",
            modifier = Modifier
                .size(60.dp)
                .align(Alignment.Center),
            tint = Color.White.copy(alpha = 0.9f)
        )
    }
}

fun convertThumbnailToVideoLink(thumbnailUrl: String): String {
    val regex = Regex("/vi/([\\w-]+)/")
    val matchResult = regex.find(thumbnailUrl)

    return matchResult?.let { result ->
        val videoId = result.groupValues[1]
        "https://www.youtube.com/watch?v=$videoId"
    } ?: "Invalid thumbnail URL"
}

@Composable
fun StreamingEpisodeCard(episode: StreamingEpisode, onClick: () -> Unit) {
    Column(modifier = Modifier
        .wrapContentSize()
        .clickable { onClick() }
    ) {

        Text(
            text = episode.title,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 12.dp, start = 12.dp, end = 12.dp, bottom = 8.dp).width(192.dp),
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold
            )
        )

        Box(modifier = Modifier
            .padding(12.dp)
            .requiredSize(192.dp, 108.dp)
            .clip(
                RoundedCornerShape(
                    topStart = 12.dp,
                    topEnd = 12.dp,
                    bottomStart = 12.dp,
                    bottomEnd = 12.dp
                )
            )
        ) {
            AsyncImage(
                model = episode.thumbnail,
                contentDescription = "Video thumbnail",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.25f)
                    )
            )

            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = "Play button",
                modifier = Modifier
                    .size(48.dp)
                    .align(Alignment.Center),
                tint = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}