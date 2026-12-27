package com.example.myani.ui.studio

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.cache.normalized.FetchPolicy
import com.apollographql.apollo.cache.normalized.fetchPolicy
import com.example.StudioDetailsQuery
import com.example.type.MediaSort
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal enum class StudioOrder(val label: String, val sort: MediaSort) {
    POPULAR("Popular", MediaSort.POPULARITY_DESC),
    NEWEST("Newest", MediaSort.START_DATE_DESC)
}

internal data class StudioState(
    val studio: StudioDetailsQuery.Studio? = null,
    val works: List<StudioDetailsQuery.Node> = emptyList(),
    val order: StudioOrder = StudioOrder.POPULAR,
    val page: Int = 0,
    val hasMore: Boolean = true,
    val loading: Boolean = false,
    val failed: Boolean = false
) {
    fun withPage(result: StudioDetailsQuery.Studio): StudioState {
        val media = checkNotNull(result.media)
        return copy(
            studio = studio ?: result.copy(media = null),
            works = (works + checkNotNull(media.nodes).filterNotNull()).distinctBy { it.id },
            page = page + 1,
            hasMore = media.pageInfo?.hasNextPage == true,
            loading = false,
            failed = false
        )
    }

    fun visibleWorks(showAdult: Boolean) = works.filter { showAdult || it.isAdult != true }
}

@HiltViewModel
internal class StudioViewModel @Inject constructor(
    private val apolloClient: ApolloClient,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val studioId = checkNotNull(savedStateHandle.get<Int>("studioId"))
    private val _state = MutableStateFlow(StudioState())
    val state = _state.asStateFlow()
    private var request: Job? = null

    init { loadPage() }

    fun orderBy(order: StudioOrder) {
        if (order == state.value.order) return
        request?.cancel()
        _state.value = StudioState(studio = state.value.studio, order = order)
        loadPage()
    }

    fun loadPage() {
        val current = state.value
        if (current.loading || !current.hasMore) return
        _state.value = current.copy(loading = true, failed = false)
        request = viewModelScope.launch {
            try {
                val query = StudioDetailsQuery(studioId, current.page + 1, listOf(current.order.sort))
                val response = apolloClient.query(query)
                    .fetchPolicy(if (current.failed) FetchPolicy.NetworkOnly else FetchPolicy.CacheFirst)
                    .execute()
                ensureActive()
                _state.value = current.withPage(checkNotNull(response.data?.Studio))
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                ensureActive()
                _state.value = current.copy(failed = true)
            }
        }
    }
}
