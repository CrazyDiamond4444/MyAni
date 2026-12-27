package com.example.myani.ui.calendar

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.myani.helper.LoadingScreen
import com.example.myani.helper.navigateToAnimeDetails
import com.example.myani.ui.EmptyListMessage
import com.example.myani.ui.ErrorScreen
import com.example.myani.ui.items.Artwork
import com.example.myani.ui.items.CatalogGutter
import com.example.myani.ui.items.CatalogHeading
import com.example.myani.ui.items.PageFrame
import com.example.type.MediaListStatus
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

private const val DAYS_BACK = 7
private const val DAYS_AHEAD = 14

@Composable
fun CalendarView(navController: NavHostController, viewModel: CalendarViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) { viewModel.refreshIfEdited() }
    CalendarContent(
        state,
        onDay = viewModel::select,
        onOnlyMyList = viewModel::setOnlyMyList,
        onRetry = viewModel::retry,
        onBack = { navController.popBackStack() },
        onOpen = { navigateToAnimeDetails(it, navController) }
    )
}

@Composable
internal fun CalendarContent(
    state: CalendarState,
    onDay: (LocalDate) -> Unit,
    onOnlyMyList: (Boolean) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onOpen: (Int) -> Unit
) {
    PageFrame("Airing calendar", onBack) {
        DayStrip(state.today, state.day, onDay)
        Row(
            Modifier.fillMaxWidth().padding(horizontal = CatalogGutter).padding(top = 12.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val format = remember {
                DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(Locale.getDefault(), "EEEEdMMMM"))
            }
            CatalogHeading(state.day.format(format), Modifier.weight(1f))
            if (state.loggedIn) FilterChip(
                selected = state.onlyMyList,
                onClick = { onOnlyMyList(!state.onlyMyList) },
                label = { Text("My list") }
            )
        }
        val episodes = state.episodes
        when {
            episodes == null && state.error != null -> ErrorScreen(state.error, onRetry)
            episodes == null -> LoadingScreen()
            episodes.isEmpty() -> EmptyListMessage(
                if (state.onlyMyList) "Nothing from your list airs this day" else "Nothing airs this day"
            )
            else -> key(state.day) {
                LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(episodes, key = { it.id }) { EpisodeRow(it) { onOpen(it.mediaId) } }
                }
            }
        }
    }
}

@Composable
private fun DayStrip(today: LocalDate, selected: LocalDate, onDay: (LocalDate) -> Unit) {
    val days = remember(today) { (-DAYS_BACK..DAYS_AHEAD).map { today.plusDays(it.toLong()) } }
    val weekday = remember { DateTimeFormatter.ofPattern("EEE") }
    LazyRow(
        state = rememberLazyListState(initialFirstVisibleItemIndex = DAYS_BACK),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = CatalogGutter)
    ) {
        items(days) { day ->
            val chosen = day == selected
            val ink = if (chosen) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onBackground
            Column(
                Modifier.width(58.dp).clip(RoundedCornerShape(14.dp))
                    .background(if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer)
                    .selectable(chosen, role = Role.Tab) { onDay(day) }
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    if (day == today) "Today" else day.format(weekday), color = ink, maxLines = 1,
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    day.dayOfMonth.toString(), color = ink, fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun EpisodeRow(episode: AiringEpisode, onClick: () -> Unit) {
    val context = LocalContext.current
    // Follows the phone's 12 or 24 hour setting.
    val time = remember(episode.airingAt, context) {
        DateFormat.getTimeFormat(context).format(Date(episode.airingAt * 1000L))
    }
    val aired = episode.airingAt * 1000L < System.currentTimeMillis()
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick)
            .padding(horizontal = CatalogGutter, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.widthIn(min = 66.dp)) {
            Text(
                time, maxLines = 1, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
                color = if (aired) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
            )
            if (aired) Text(
                "Aired", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Artwork(
            episode.cover, episode.title,
            Modifier.size(width = 52.dp, height = 74.dp).clip(RoundedCornerShape(10.dp))
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                episode.title, maxLines = 2, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                "Episode ${episode.episode}" + episode.episodes?.let { " of $it" }.orEmpty(),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            episode.status.label()?.let { status ->
                val watched = episode.progress?.takeIf { it > 0 }?.let { "  ·  $it watched" }.orEmpty()
                Text(
                    status + watched, style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

private fun MediaListStatus?.label(): String? = when (this) {
    MediaListStatus.CURRENT -> "Watching"
    MediaListStatus.PLANNING -> "Planning"
    MediaListStatus.COMPLETED -> "Completed"
    MediaListStatus.PAUSED -> "Paused"
    MediaListStatus.DROPPED -> "Dropped"
    MediaListStatus.REPEATING -> "Rewatching"
    else -> null
}
