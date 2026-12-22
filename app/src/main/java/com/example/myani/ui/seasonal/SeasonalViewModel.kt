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
import com.example.myani.data.network.failureMessage
import com.example.myani.data.response.Media
import com.example.myani.helper.getNextSeason
import com.example.myani.helper.getSeason
import com.example.myani.helper.getSeasonYear
import com.example.type.MediaSeason
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SeasonalViewModel(private val apolloClient: ApolloClient, private val isAdultBool: Boolean) : ViewModel() {
    private val _seasonAnime = MutableStateFlow<List<Media>>(emptyList())
    val seasonAnime: StateFlow<List<Media>> = _seasonAnime.asStateFlow()

    /** Why the last page couldn't be loaded; no more pages load until [retry] is called. */
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var isLoading = false
    private var currentPage = 1
    private var hasNextPage = true

    fun loadMoreAnimeSeason(s: String) {
        if (isLoading || !hasNextPage || _error.value != null) return
        isLoading = true
        viewModelScope.launch {
            try {
                val page = if (s == "trending") fetchTrending() else fetchSeason(if (s == "next") getNextSeason() else getSeason())
                // The order can shift between page requests, so skip titles we already have.
                val known = _seasonAnime.value.mapTo(HashSet()) { it.id }
                _seasonAnime.value += page.media.filter { it.id !in known }
                hasNextPage = page.hasNextPage
                currentPage++
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = e.message ?: "Couldn’t load this from AniList."
            } finally {
                isLoading = false
            }
        }
    }

    fun retry(s: String) {
        _error.value = null
        loadMoreAnimeSeason(s)
    }

    private class AnimePage(val media: List<Media>, val hasNextPage: Boolean)

    // Only filter adult titles out when they aren't allowed.
    private fun adultFilter() = if (isAdultBool) Optional.absent() else Optional.present(false)

    private suspend fun fetchSeason(season: MediaSeason): AnimePage {
        val response = apolloClient.query(
            SearchSeasonalQuery(
                page = Optional.present(currentPage),
                perPage = Optional.present(PAGE_SIZE),
                season = season,
                seasonYear = getSeasonYear(season),
                isAdult = adultFilter()
            )
        ).execute()
        val data = response.data ?: error(response.failureMessage())
        return AnimePage(data.convert().orEmpty(), data.Page?.pageInfo?.hasNextPage == true)
    }

    private suspend fun fetchTrending(): AnimePage {
        val response = apolloClient.query(
            SearchAnimeTrendQuery(
                page = Optional.present(currentPage),
                perPage = Optional.present(PAGE_SIZE),
                isAdult = adultFilter()
            )
        ).execute()
        val page = (response.data ?: error(response.failureMessage())).convert()
        return AnimePage(page?.media.orEmpty(), page?.pageInfo?.hasNextPage == true)
    }

    private companion object {
        /** AniList's maximum; bigger pages mean fewer requests against the rate limit. */
        const val PAGE_SIZE = 50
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