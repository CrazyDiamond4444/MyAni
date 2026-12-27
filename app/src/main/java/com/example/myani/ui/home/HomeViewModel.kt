package com.example.myani.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.AiringOnMyListQuery
import com.example.HomeQueriesQuery
import com.example.myani.data.converter.AiringSchedule
import com.example.myani.data.converter.convert
import com.example.myani.data.converter.toAiringSchedules
import com.example.myani.data.response.Media
import com.example.myani.data.user.datastore.BannerTextColor
import com.example.myani.data.user.datastore.User
import com.example.myani.data.user.datastore.UserSettingsRepository
import com.example.myani.helper.getNextSeason
import com.example.myani.helper.getSeason
import com.example.myani.helper.getSeasonYear
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val apolloClient: ApolloClient,
    private val userFlow: Flow<User>,
    private val settingsRepository: UserSettingsRepository
) : ViewModel() {

    val user: StateFlow<User?> = userFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000), // Keep subscribed for 5s after last collector
            initialValue = null // Or a default User object
        )

    private val _trendingAnime = MutableStateFlow<List<Media>>(emptyList())
    val trendingAnime: StateFlow<List<Media>> = _trendingAnime.asStateFlow()

    private val _seasonAnime = MutableStateFlow<List<Media>>(emptyList())
    val seasonAnime: StateFlow<List<Media>> = _seasonAnime.asStateFlow()

    private val _nextSeason = MutableStateFlow<List<Media>>(emptyList())
    val nextSeason: StateFlow<List<Media>> = _nextSeason.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Raw "Airing Soon" list straight from the API (global schedule, unfiltered).
    private val _airingAnime = MutableStateFlow<List<AiringSchedule>>(emptyList())

    // Next episode of each releasing show on the viewer's list, soonest first.
    // Only fetched while the "only my list" switch is on; null until the first fetch succeeds.
    private val _myListAiring = MutableStateFlow<List<AiringSchedule>?>(null)

    // What the Home screen actually shows: picks the source and filters by the Settings switches.
    // Reacts live when the user flips a switch in Settings.
    val airingAnime: StateFlow<List<AiringSchedule>> = combine(
        _airingAnime,
        _myListAiring,
        settingsRepository.getAiringOnlyMyListFlow(),
        settingsRepository.getAiringShowAdultFlow(),
        user
    ) { raw, myList, onlyMyList, showAdult, currentUser ->
        val accountAllowsAdult = currentUser?.displayAdultContent?.toBoolean() == true
        val includeAdult = showAdult && accountAllowsAdult
        (if (onlyMyList) myList.orEmpty() else raw)
            .filter { includeAdult || it.media.isAdult != true }
            .take(AIRING_LIMIT)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // True when "only my list" is on, the list has loaded, and nothing on it is airing,
    // so the Home screen can say so instead of showing a blank section.
    val airingMyListEmpty: StateFlow<Boolean> = combine(
        settingsRepository.getAiringOnlyMyListFlow(),
        _myListAiring,
        airingAnime
    ) { onlyMyList, myList, shown ->
        onlyMyList && myList != null && shown.isEmpty()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val bannerTextColor: StateFlow<BannerTextColor> = settingsRepository.getBannerTextColorFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BannerTextColor.AUTO)

    private val homeFailed = MutableStateFlow(false)
    private val listFailed = MutableStateFlow(false)
    val loadFailed = combine(homeFailed, listFailed) { home, list -> home || list }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        fetchAll()
        // (Re)load the on-list schedule each time the switch is turned on.
        viewModelScope.launch {
            settingsRepository.getAiringOnlyMyListFlow()
                .distinctUntilChanged()
                .collectLatest { onlyMyList ->
                    listFailed.value = false
                    if (onlyMyList) fetchMyListAiring()
                }
        }
    }

    /**
     * AniList's airingSchedules() can't filter by list, so query the viewer's releasing /
     * upcoming anime with media(onList: true) and use each one's nextAiringEpisode.
     */
    private suspend fun fetchMyListAiring() {
        try {
            val now = System.currentTimeMillis() / 1000
            val result = mutableListOf<AiringSchedule>()
            var page = 1
            do {
                val response = apolloClient.query(
                    AiringOnMyListQuery(page = Optional.present(page), perPage = Optional.present(50))
                ).execute()
                checkNotNull(response.data?.Page)
                result += response.data?.toAiringSchedules().orEmpty()
                val hasNext = response.data?.Page?.pageInfo?.hasNextPage == true
                page++
            } while (hasNext && page <= MAX_MY_LIST_PAGES)

            _myListAiring.value = result
                .filter { (it.airingAt ?: 0) > now }
                .sortedBy { it.airingAt }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            listFailed.value = true
        }
    }

    private companion object {
        const val AIRING_LIMIT = 21
        const val MAX_MY_LIST_PAGES = 4
    }

    fun retry() {
        if (homeFailed.value) fetchAll()
        if (listFailed.value) {
            listFailed.value = false
            viewModelScope.launch { fetchMyListAiring() }
        }
    }

    /** Loads everything again. What is shown stays until the new answers arrive. */
    fun refresh() {
        if (_isLoading.value) return
        fetchAll()
        viewModelScope.launch {
            if (!settingsRepository.getAiringOnlyMyListFlow().first()) return@launch
            listFailed.value = false
            fetchMyListAiring()
        }
    }

    private fun fetchAll() {
        viewModelScope.launch {
            _isLoading.value = true
            homeFailed.value = false
            try {
                val season = getSeason()
                val nextSeason = getNextSeason()
                val adult = user.filterNotNull().first().displayAdultContent.toBoolean()
                val response = apolloClient.query(
                    HomeQueriesQuery(
                        page = Optional.present(1),
                        perPage = Optional.present(25),
                        perPage2 = Optional.present(AIRING_LIMIT),
                        season = Optional.present(season),
                        seasonYear = Optional.present(getSeasonYear(season)),
                        seasonNext = Optional.present(nextSeason),
                        seasonYearNext = Optional.present(getSeasonYear(nextSeason)),
                        airingAtGreater = Optional.present((System.currentTimeMillis() / 1000).toInt()),
                        isAdult = if (adult) Optional.absent() else Optional.present(false)
                    )
                ).execute()
                val data = checkNotNull(response.data)
                _trendingAnime.value = data.MediaTrend?.convert()?.media.orEmpty()
                _seasonAnime.value = data.Seasonal?.convert()?.media.orEmpty()
                _nextSeason.value = data.NextSeason?.convert()?.media.orEmpty()
                _airingAnime.value = data.Airing?.convert()?.airingSchedules.orEmpty()
                homeFailed.value = response.hasErrors()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                homeFailed.value = true
            } finally {
                _isLoading.value = false
            }
        }
    }
}
