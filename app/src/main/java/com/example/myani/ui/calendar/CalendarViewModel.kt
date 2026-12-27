package com.example.myani.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.AiringCalendarQuery
import com.example.myani.data.network.failureMessage
import com.example.myani.data.response.Title
import com.example.myani.data.user.datastore.User
import com.example.myani.data.user.datastore.UserSettingsRepository
import com.example.myani.ui.items.displayTitle
import com.example.myani.ui.items.usable
import com.example.myani.ui.lists.ListEdits
import com.example.type.MediaListStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AiringEpisode(
    val id: Int,
    val mediaId: Int,
    val title: String,
    val cover: String?,
    val episode: Int,
    val episodes: Int?,
    /** Seconds since the epoch. */
    val airingAt: Int,
    val adult: Boolean,
    val status: MediaListStatus?,
    val progress: Int?
)

data class CalendarState(
    val today: LocalDate,
    val day: LocalDate = today,
    /** Null until the day has loaded. */
    val episodes: List<AiringEpisode>? = null,
    val error: String? = null,
    val loggedIn: Boolean = false,
    val onlyMyList: Boolean = false
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val apolloClient: ApolloClient,
    userFlow: Flow<User>,
    settings: UserSettingsRepository
) : ViewModel() {
    private val today = LocalDate.now()
    private val day = MutableStateFlow(today)
    private val loaded = MutableStateFlow<Map<LocalDate, List<AiringEpisode>>>(emptyMap())
    private val error = MutableStateFlow<String?>(null)

    /** Null follows the "only from my list" switch in Settings. */
    private val onlyMyList = MutableStateFlow<Boolean?>(null)

    private class Filter(val loggedIn: Boolean, val onlyMyList: Boolean, val adult: Boolean)

    private val filter = combine(
        userFlow, onlyMyList, settings.getAiringOnlyMyListFlow(), settings.getAiringShowAdultFlow()
    ) { user, chosen, setting, showAdult ->
        val loggedIn = user.isLoggedIn == true
        Filter(loggedIn, loggedIn && (chosen ?: setting), showAdult && user.displayAdultContent.toBoolean())
    }

    val state: StateFlow<CalendarState> = combine(day, loaded, error, filter) { day, loaded, error, filter ->
        CalendarState(
            today = today,
            day = day,
            episodes = loaded[day]?.filter {
                (filter.adult || !it.adult) && (!filter.onlyMyList || it.status != null)
            },
            error = error,
            loggedIn = filter.loggedIn,
            onlyMyList = filter.onlyMyList
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CalendarState(today))

    private var request: Job? = null
    private var seenEdits = ListEdits.anime.value

    init {
        load()
    }

    /** Days load when they are opened, not a week at a time: AniList allows few requests a minute. */
    fun select(newDay: LocalDate) {
        if (newDay == day.value) return
        day.value = newDay
        load()
    }

    fun retry() = load()

    fun setOnlyMyList(enabled: Boolean) {
        onlyMyList.value = enabled
    }

    /** Coming back from a title's page, where its list status may have been changed. */
    fun refreshIfEdited() {
        if (ListEdits.anime.value == seenEdits) return
        seenEdits = ListEdits.anime.value
        // The open day stays on screen until its replacement arrives.
        loaded.update { days -> days.filterKeys { it == day.value } }
        load(force = true)
    }

    private fun load(force: Boolean = false) {
        request?.cancel()
        error.value = null
        val wanted = day.value
        if (!force && wanted in loaded.value) return
        request = viewModelScope.launch {
            try {
                val episodes = fetch(wanted)
                loaded.update { it + (wanted to episodes) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error.value = e.message ?: "Couldn’t load this from AniList."
            }
        }
    }

    private suspend fun fetch(day: LocalDate): List<AiringEpisode> {
        // Both limits are exclusive.
        val after = day.startsAt() - 1
        val before = day.plusDays(1).startsAt()
        val episodes = mutableListOf<AiringEpisode>()
        var page = 1
        do {
            val response = apolloClient.query(
                AiringCalendarQuery(Optional.present(page), Optional.present(after), Optional.present(before))
            ).execute()
            val result = response.data?.Page ?: error(response.failureMessage())
            result.airingSchedules.orEmpty().mapNotNullTo(episodes) { it?.toEpisode() }
        } while (result.pageInfo?.hasNextPage == true && page++ < MAX_PAGES)
        return episodes.distinctBy { it.id }
    }

    private fun LocalDate.startsAt(): Int = atStartOfDay(ZoneId.systemDefault()).toEpochSecond().toInt()

    private fun AiringCalendarQuery.AiringSchedule.toEpisode(): AiringEpisode? {
        val media = media ?: return null
        return AiringEpisode(
            id = id,
            mediaId = media.id,
            title = media.title?.let { Title(it.romaji, it.english, it.native, it.userPreferred) }.displayTitle(),
            cover = media.coverImage?.run { large.usable() ?: medium },
            episode = episode,
            episodes = media.episodes,
            airingAt = airingAt,
            adult = media.isAdult == true,
            status = media.mediaListEntry?.status,
            progress = media.mediaListEntry?.progress
        )
    }

    private companion object {
        const val MAX_PAGES = 4
    }
}
