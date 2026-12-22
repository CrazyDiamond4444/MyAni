package com.example.myani.ui.staff

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.cache.normalized.FetchPolicy
import com.apollographql.apollo.cache.normalized.fetchPolicy
import com.example.StaffCharactersQuery
import com.example.StaffDetailsQuery
import com.example.StaffMediaQuery
import com.example.myani.data.converter.convert
import com.example.myani.data.response.StaffCharacters
import com.example.myani.data.response.StaffDetails
import com.example.myani.data.response.StaffMedia
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StaffUIState(
    val staffDetails: StaffDetails? = null,
    val staffMedia: StaffMedia? = null,
    val staffCharacters: StaffCharacters? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val loadingRoles: Boolean = false,
    val loadingWorks: Boolean = false,
    val rolesFailed: Boolean = false,
    val worksFailed: Boolean = false
)

class StaffDetailViewModel(private val apolloClient: ApolloClient): ViewModel() {
    private val _uiState = MutableStateFlow(StaffUIState())
    val uiState : StateFlow<StaffUIState> = _uiState.asStateFlow()

    fun fetchStaffDetails(staffId: Int) {
        val state = uiState.value
        if (state.staffDetails != null || state.isLoading) return
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                val response = apolloClient.query(StaffDetailsQuery(staffId = Optional.present(staffId)))
                    .fetchPolicy(if (state.error == null) FetchPolicy.CacheFirst else FetchPolicy.NetworkOnly)
                    .execute()
                val data = checkNotNull(response.data)
                checkNotNull(data.Staff)
                _uiState.update { it.copy(staffDetails = data.convert(), isLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update { it.copy(error = "Unable to load staff", isLoading = false) }
            }
        }
    }

    fun fetchStaffMedia(staffId: Int, page: Int = 1) {
        val state = uiState.value
        if (state.loadingWorks || page <= (state.staffMedia?.pageInfo?.currentPage ?: 0)) return
        _uiState.update { it.copy(loadingWorks = true, worksFailed = false) }
        viewModelScope.launch {
            try {
                val response = apolloClient.query(
                    StaffMediaQuery(
                        staffId = Optional.present(staffId),
                        page = Optional.present(page),
                        perPage = Optional.present(25)
                    )
                ).fetchPolicy(if (state.worksFailed) FetchPolicy.NetworkOnly else FetchPolicy.CacheFirst).execute()
                val data = checkNotNull(response.data)
                checkNotNull(data.Staff?.staffMedia)
                val result = data.convert()
                val all = state.staffMedia?.edges.orEmpty() + result.edges
                _uiState.update {
                    it.copy(
                        staffMedia = result.copy(edges = all.distinctBy { edge -> edge.node.id to edge.staffRole }),
                        loadingWorks = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update { it.copy(loadingWorks = false, worksFailed = true) }
            }
        }
    }

    fun fetchStaffCharacters(staffId: Int, page: Int = 1) {
        val state = uiState.value
        if (state.loadingRoles || page <= (state.staffCharacters?.pageInfo?.currentPage ?: 0)) return
        _uiState.update { it.copy(loadingRoles = true, rolesFailed = false) }
        viewModelScope.launch {
            try {
                val response = apolloClient.query(
                    StaffCharactersQuery(
                        staffId = Optional.present(staffId),
                        page = Optional.present(page),
                        perPage = Optional.present(25)
                    )
                ).fetchPolicy(if (state.rolesFailed) FetchPolicy.NetworkOnly else FetchPolicy.CacheFirst).execute()
                val data = checkNotNull(response.data)
                checkNotNull(data.Staff?.characterMedia)
                val result = data.convert()
                val all = state.staffCharacters?.edges.orEmpty() + result.edges
                _uiState.update { it.copy(staffCharacters = result.copy(edges = all), loadingRoles = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update { it.copy(loadingRoles = false, rolesFailed = true) }
            }
        }
    }
}

class StaffDetailViewModelFactory(private val apolloClient: ApolloClient) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StaffDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StaffDetailViewModel(apolloClient) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
