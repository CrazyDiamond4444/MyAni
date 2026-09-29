package com.example.myani.ui.studio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.StudioDetailsQuery
import com.example.myani.data.converter.convert
import com.example.myani.data.response.StudioDetails
import com.example.myani.data.response.StudioMediaEdge
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StudioUIState(
    val details: StudioDetails? = null,
    val works: List<StudioMediaEdge> = emptyList(),
    val totalWorks: Int = 0,
    val hasNextPage: Boolean = false,
    /** Only works where this studio is the main studio (excludes co-productions/assists). */
    val mainOnly: Boolean = true,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
)

class StudioViewModel(private val apolloClient: ApolloClient) : ViewModel() {
    private val _uiState = MutableStateFlow(StudioUIState())
    val uiState: StateFlow<StudioUIState> = _uiState.asStateFlow()

    private var studioId: Int? = null
    private var currentPage = 1
    private var fetchJob: Job? = null

    fun load(id: Int) {
        // Compose re-runs the LaunchedEffect on recomposition/navigation back; don't refetch.
        if (studioId == id && _uiState.value.details != null) return
        studioId = id
        fetch(page = 1, reset = true)
    }

    fun setMainOnly(mainOnly: Boolean) {
        if (_uiState.value.mainOnly == mainOnly) return
        _uiState.update { it.copy(mainOnly = mainOnly) }
        fetch(page = 1, reset = true)
    }

    fun loadNextPage() {
        val state = _uiState.value
        if (!state.hasNextPage || state.isLoadingMore || state.isLoading) return
        fetch(page = currentPage + 1, reset = false)
    }

    private fun fetch(page: Int, reset: Boolean) {
        val id = studioId ?: return
        // A filter change supersedes any request still in flight so a slow older response
        // can't overwrite the newer list.
        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            _uiState.update {
                if (reset) {
                    it.copy(
                        works = emptyList(),
                        hasNextPage = false,
                        isLoading = it.details == null,
                        isLoadingMore = it.details != null,
                        error = null
                    )
                } else {
                    it.copy(isLoadingMore = true)
                }
            }
            try {
                val response = apolloClient.query(
                    StudioDetailsQuery(
                        studioId = Optional.present(id),
                        // Absent (not false) for "all works": false could be read as "non-main only".
                        isMain = if (_uiState.value.mainOnly) Optional.present(true) else Optional.absent(),
                        page = Optional.present(page),
                        perPage = Optional.present(30)
                    )
                ).execute()

                val details = response.data?.convert()
                if (details == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoadingMore = false,
                            error = response.exception?.message
                                ?: response.errors?.firstOrNull()?.message
                                ?: "Studio not found"
                        )
                    }
                    return@launch
                }

                currentPage = page
                _uiState.update {
                    it.copy(
                        details = details,
                        works = if (reset) details.media.edges else it.works + details.media.edges,
                        totalWorks = details.media.pageInfo?.total ?: 0,
                        hasNextPage = details.media.pageInfo?.hasNextPage == true,
                        isLoading = false,
                        isLoadingMore = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, isLoadingMore = false, error = e.message) }
            }
        }
    }
}

class StudioViewModelFactory(private val apolloClient: ApolloClient) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StudioViewModel::class.java)) {
            return StudioViewModel(apolloClient) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
