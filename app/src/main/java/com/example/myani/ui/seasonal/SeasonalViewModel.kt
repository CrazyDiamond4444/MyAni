package com.example.myani.ui.seasonal

import com.example.SearchAnimeTrendQuery
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.SearchSeasonalQuery
import com.example.myani.R
import com.example.myani.data.converter.convert
import com.example.myani.data.response.Media
import com.example.myani.helper.getNextSeason
import com.example.myani.helper.getSeason
import com.example.myani.helper.getSeasonYear
import com.example.type.MediaSeason
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SeasonalViewModel(private val apolloClient: ApolloClient, private val isAdultBool: Boolean) : ViewModel() {
    private val _seasonAnime = MutableStateFlow<List<Media>>(emptyList())
    val seasonAnime: StateFlow<List<Media>> = _seasonAnime.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var currentPage = 1
    private var hasNextPage = true


    private fun fetchThisSeasonalAnime() {
        if (_isLoading.value || !hasNextPage) return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                if (isAdultBool) {
                    val season = getSeason()
                    val seasonYear = getSeasonYear(season)
                    val query = apolloClient.query(SearchSeasonalQuery(
                        page = Optional.presentIfNotNull(currentPage),
                        perPage = Optional.presentIfNotNull(25),
                        season = season,
                        seasonYear = seasonYear))
                        .execute()
                    _seasonAnime.value += query.data?.convert() ?: emptyList()
                    hasNextPage = query.data?.Page?.pageInfo?.hasNextPage ?: false
                    currentPage++
                }
                else {
                    val season = getSeason()
                    val seasonYear = getSeasonYear(season)
                    val query = apolloClient.query(SearchSeasonalQuery(
                        page = Optional.presentIfNotNull(currentPage),
                        perPage = Optional.presentIfNotNull(25),
                        season = season,
                        seasonYear = seasonYear,
                        isAdult = Optional.presentIfNotNull(isAdultBool)))
                        .execute()
                    _seasonAnime.value += query.data?.convert() ?: emptyList()
                    hasNextPage = query.data?.Page?.pageInfo?.hasNextPage ?: false
                    currentPage++
                }

            } catch (e: Exception) {
                // Handle error
                println("Error fetching seasonal anime: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun fetchNextSeasonalAnime() {
        if (_isLoading.value || !hasNextPage) return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                if (isAdultBool) {
                    val season = getNextSeason()
                    val seasonYear = getSeasonYear(season)
                    val query = apolloClient.query(
                        SearchSeasonalQuery(
                            page = Optional.presentIfNotNull(currentPage),
                            perPage = Optional.presentIfNotNull(25),
                            season = season,
                            seasonYear = seasonYear
                        )
                    ).execute()
                    _seasonAnime.value += query.data?.convert() ?: emptyList()
                    hasNextPage = query.data?.Page?.pageInfo?.hasNextPage ?: false
                    currentPage++
                }
                else {
                    val season = getNextSeason()
                    val seasonYear = getSeasonYear(season)
                    val query = apolloClient.query(
                        SearchSeasonalQuery(
                            page = Optional.presentIfNotNull(currentPage),
                            perPage = Optional.presentIfNotNull(25),
                            season = season,
                            seasonYear = seasonYear,
                            isAdult = Optional.presentIfNotNull(isAdultBool)
                        )
                    ).execute()
                    _seasonAnime.value += query.data?.convert() ?: emptyList()
                    hasNextPage = query.data?.Page?.pageInfo?.hasNextPage ?: false
                    currentPage++
                }
            } catch (e: Exception) {
                println("Error fetching seasonal anime: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun fetchTrendingAnime() {
        if (_isLoading.value || !hasNextPage) return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val query = apolloClient.query(
                    SearchAnimeTrendQuery(
                        page = Optional.presentIfNotNull(currentPage),
                        perPage = Optional.presentIfNotNull(25),
                        // Same rule as the seasonal lists: only filter adult titles out when not allowed.
                        isAdult = if (isAdultBool) Optional.absent() else Optional.present(false)
                    )
                ).execute()
                val page = query.data?.convert()
                // Trending order can shift between page requests, so skip titles we already have.
                val known = _seasonAnime.value.mapTo(HashSet()) { it.id }
                _seasonAnime.value += page?.media.orEmpty().filter { it.id !in known }
                hasNextPage = page?.pageInfo?.hasNextPage ?: false
                currentPage++
            } catch (e: Exception) {
                println("Error fetching trending anime: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadMoreAnimeSeason(s: String) {
        when(s) {
            "this" -> if (!_isLoading.value && hasNextPage) { fetchThisSeasonalAnime() }
            "next" -> if (!_isLoading.value && hasNextPage) { fetchNextSeasonalAnime() }
            "trending" -> if (!_isLoading.value && hasNextPage) { fetchTrendingAnime() }
        }
    }
}

@Composable
fun MediaSeason.localized() = when (this) {
    MediaSeason.WINTER -> stringResource(R.string.winter)
    MediaSeason.SPRING -> stringResource(R.string.spring)
    MediaSeason.SUMMER -> stringResource(R.string.summer)
    MediaSeason.FALL -> stringResource(R.string.fall)
    MediaSeason.UNKNOWN__ -> stringResource(R.string.unknown)
}

class SeasonalViewModelFactory(private val apolloClient: ApolloClient, private val isAdultBool: Boolean = false) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SeasonalViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SeasonalViewModel(apolloClient, isAdultBool) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}