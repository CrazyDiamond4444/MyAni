package com.example.myani.ui.home

import com.example.myani.data.user.datastore.BannerTextColor
import androidx.lifecycle.ViewModel
import com.apollographql.apollo.api.Optional
import com.example.SearchAnimeTrendQuery
import com.example.myani.data.converter.convert
import com.example.myani.data.response.Media
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.example.AiringAnimeQuery
import com.example.AiringOnMyListQuery
import com.example.HomeQueriesQuery
import com.example.SearchSeasonalQuery
import com.example.myani.data.converter.AiringSchedule
import com.example.myani.data.converter.toAiringSchedules
import kotlinx.coroutines.flow.distinctUntilChanged
import com.example.myani.data.user.datastore.User
import com.example.myani.data.user.datastore.UserSettingsRepository

import com.example.myani.helper.getNextSeason
import com.example.myani.helper.getSeason
import com.example.myani.helper.getSeasonYear
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.toString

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

    private val _errorMessage = MutableStateFlow("")
    val errorMessage: StateFlow<String> = _errorMessage.asStateFlow()


    init {
        fetchAll()
        // (Re)load the on-list schedule each time the switch is turned on.
        viewModelScope.launch {
            settingsRepository.getAiringOnlyMyListFlow()
                .distinctUntilChanged()
                .collect { onlyMyList -> if (onlyMyList) fetchMyListAiring() }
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
                result += response.data?.toAiringSchedules().orEmpty()
                val hasNext = response.data?.Page?.pageInfo?.hasNextPage == true
                page++
            } while (hasNext && page <= MAX_MY_LIST_PAGES)

            _myListAiring.value = result
                .filter { (it.airingAt ?: 0) > now }
                .sortedBy { it.airingAt }
        } catch (e: Exception) {
            _errorMessage.value = e.localizedMessage.toString()
        }
    }

    private companion object {
        // Matches the size of the global list (perPage2) so the pager dots still fit.
        const val AIRING_LIMIT = 21
        const val MAX_MY_LIST_PAGES = 4
    }


    /*
    private fun fetchTrendingAnime() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                when(isAdult) {
                    true -> {
                        apolloClient.query(
                            SearchAnimeTrendQuery(
                                page = Optional.present(1),
                                perPage = Optional.present(25)
                            )
                        ).execute().let {
                            _trendingAnime.value = it.data?.convert() ?: emptyList()
                        }
                    }

                    else -> {
                        apolloClient.query(
                            SearchAnimeTrendQuery(
                                page = Optional.present(1),
                                perPage = Optional.present(25),
                                isAdult = Optional.present(false)
                            )
                        ).execute().let {
                            _trendingAnime.value = it.data?.convert() ?: emptyList()
                        }
                    }
                }

            } catch (e: Exception) {
                // Handle error
                println("Error fetching trending anime: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }


     */
    /*
    private fun fetchSeasonAnime() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val season = getSeason()
                val seasonYear = getSeasonYear(getSeason())

                val currentUser = user.filterNotNull().first()

                when(currentUser.displayAdultContent.toString().toBoolean()) {
                    true -> {
                        val query = apolloClient.query(
                            SearchSeasonalQuery(
                                page = Optional.present(1),
                                perPage = Optional.present(25),
                                season = season,
                                seasonYear = seasonYear,
                            )
                        ).execute()
                        _seasonAnime.value = query.data?.convert() ?: emptyList()
                    }
                    else -> {
                        val query = apolloClient.query(
                            SearchSeasonalQuery(
                                page = Optional.present(1),
                                perPage = Optional.present(25),
                                season = season,
                                seasonYear = seasonYear,
                                isAdult = Optional.present(false)
                            )
                        ).execute()
                        _seasonAnime.value = query.data?.convert() ?: emptyList()
                    }
                }
            } catch (e: Exception) {
                // Handle error
                println("Error fetching trending anime: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }
    */

    /*

    private fun fetchAiringAnime() {

        viewModelScope.launch {

            val airingAtGreater: Long = System.currentTimeMillis() / 1000

            _isLoading.value = true
            try {
                val query = apolloClient.query(
                    AiringAnimeQuery(
                        page = Optional.present(1),
                        perPage = Optional.present(21),
                        airingAtGreater = Optional.presentIfNotNull(airingAtGreater.toInt())
                    )
                ).execute()
                if (isAdult == true) _airingAnime.value = (query.data?.convert() ?: emptyList())
                else _airingAnime.value = (query.data?.convert() ?: emptyList()).filter { !it.media.isAdult!! }

            } catch (e: Exception) {
                // Handle error
                println("Error fetching airing anime: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }
    */
    /*
    private fun fetchNextSeason() {
        viewModelScope.launch {
            _isLoading.value = true

            try {

                val nextSeason = getNextSeason()
                val seasonYear = getSeasonYear(nextSeason)

                when(isAdult) {
                    true -> {
                        val query = apolloClient.query(
                            SearchSeasonalQuery(
                                page = Optional.present(1),
                                perPage = Optional.present(25),
                                season = nextSeason,
                                seasonYear = seasonYear,
                            )
                        ).execute()
                        _nextSeason.value = query.data?.convert() ?: emptyList()
                    }
                    else -> {
                        val query = apolloClient.query(
                            SearchSeasonalQuery(
                                page = Optional.present(1),
                                perPage = Optional.present(25),
                                season = nextSeason,
                                seasonYear = seasonYear,
                                isAdult = Optional.present(false)
                            )
                        ).execute()
                        _nextSeason.value = query.data?.convert() ?: emptyList()
                    }
                }
            } catch (e: Exception) {
                println("Error fetching trending anime: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }
    */


    private fun fetchAll() {
        viewModelScope.launch {
            _isLoading.value = true
            try {

                val season = getSeason()
                val seasonYear = getSeasonYear(getSeason())
                val nextSeason = getNextSeason()
                val nextSeasonYear = getSeasonYear(getNextSeason())

                val airingAtGreater: Long = System.currentTimeMillis() / 1000

                val currentUser = user.filterNotNull().firstOrNull()


                when(currentUser?.displayAdultContent.toString().toBoolean()) {
                    true -> {
                        val response = apolloClient.query(
                            HomeQueriesQuery(
                                page = Optional.presentIfNotNull(1),
                                perPage = Optional.presentIfNotNull(25),
                                perPage2 = Optional.presentIfNotNull(21),
                                season = Optional.presentIfNotNull(season),
                                seasonYear = Optional.presentIfNotNull(seasonYear),
                                seasonNext = Optional.presentIfNotNull(nextSeason),
                                seasonYearNext = Optional.presentIfNotNull(nextSeasonYear),
                                airingAtGreater = Optional.presentIfNotNull(airingAtGreater.toInt())
                            )
                        ).execute()
                        _trendingAnime.value = response.data?.MediaTrend?.convert() ?: emptyList()
                        _seasonAnime.value = response.data?.Seasonal?.convert() ?: emptyList()
                        _nextSeason.value = response.data?.NextSeason?.convert() ?: emptyList()
                        _airingAnime.value = response.data?.Airing?.convert() ?: emptyList()
                    }
                    else -> {

                        val response = apolloClient.query(
                            HomeQueriesQuery(
                                page = Optional.presentIfNotNull(1),
                                perPage = Optional.presentIfNotNull(25),
                                perPage2 = Optional.presentIfNotNull(21),
                                season = Optional.presentIfNotNull(season),
                                seasonYear = Optional.presentIfNotNull(seasonYear),
                                seasonNext = Optional.presentIfNotNull(nextSeason),
                                seasonYearNext = Optional.presentIfNotNull(nextSeasonYear),
                                airingAtGreater = Optional.presentIfNotNull(airingAtGreater.toInt()),
                                isAdult = Optional.present(false)
                            )
                        ).execute()
                        _trendingAnime.value = response.data?.MediaTrend?.convert() ?: emptyList()
                        _seasonAnime.value = response.data?.Seasonal?.convert() ?: emptyList()
                        _nextSeason.value = response.data?.NextSeason?.convert() ?: emptyList()
                        _airingAnime.value = response.data?.Airing?.convert() ?: emptyList()
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = e.localizedMessage.toString()
            } finally {
                _isLoading.value = false
            }
        }
    }
}