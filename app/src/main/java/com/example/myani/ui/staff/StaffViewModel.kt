package com.example.myani.ui.staff

import com.apollographql.apollo.cache.normalized.FetchPolicy
import com.apollographql.apollo.cache.normalized.fetchPolicy
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.StaffCharactersQuery
import com.example.StaffDetailsQuery
import com.example.StaffMediaQuery
import com.example.myani.data.converter.convert
import com.example.myani.data.response.StaffCharacters
import com.example.myani.data.response.StaffDetails
import com.example.myani.data.response.StaffMedia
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
    val error: String? = null
)

class StaffDetailViewModel(private val apolloClient: ApolloClient): ViewModel() {
    private val _uiState = MutableStateFlow(StaffUIState())
    val uiState : StateFlow<StaffUIState> = _uiState.asStateFlow()

    private val _isLoadingMoreCharacters = MutableStateFlow(false)
    val isLoadingMoreCharacters: StateFlow<Boolean> = _isLoadingMoreCharacters.asStateFlow()

    fun fetchStaffDetails(staffId: Int) {
        if (_uiState.value.staffDetails == null) {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }
                try {
                    apolloClient.query(StaffDetailsQuery(staffId = Optional.presentIfNotNull(staffId))).fetchPolicy(FetchPolicy.CacheFirst).execute()
                        .let { response ->
                            _uiState.update {
                                it.copy(
                                    staffDetails = response.data?.convert(),
                                    isLoading = false
                                )
                            }
                        }

                } catch (e : Exception) {
                    _uiState.update { it.copy(error = e.message, isLoading = false) }
                }
            }
        }
    }

    fun fetchStaffMedia(staffId: Int, page: Int = 1) {
        viewModelScope.launch {
            try {
                apolloClient.query(
                    StaffMediaQuery(
                        staffId = Optional.presentIfNotNull(staffId),
                        page = Optional.presentIfNotNull(page),
                        perPage = Optional.presentIfNotNull(50)
                    )
                ).fetchPolicy(FetchPolicy.CacheFirst).execute()
                    .let { response ->

                        val currentMedia = _uiState.value.staffMedia?.edges?.toMutableList() ?: mutableListOf()
                        val responseConverted = response.data?.convert()

                        currentMedia.addAll(responseConverted?.edges ?: emptyList())

                        val updatedStaffMedia = StaffMedia(
                            pageInfo = responseConverted?.pageInfo,
                            edges = currentMedia
                        )


                        _uiState.update {
                            it.copy(
                                staffMedia = updatedStaffMedia,
                                isLoading = false
                            )
                        }
                    }

            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun fetchStaffCharacters(staffId: Int, page: Int = 1) {
        viewModelScope.launch {
            try {
                println(page)
                apolloClient.query(
                    StaffCharactersQuery(
                        staffId = Optional.presentIfNotNull(
                            staffId
                        ),
                        page = Optional.presentIfNotNull(page),
                        perPage = Optional.presentIfNotNull(50)
                    )
                ).fetchPolicy(FetchPolicy.CacheFirst).execute()
                    .let { response ->
                        val currentMedia = _uiState.value.staffCharacters?.edges?.toMutableList() ?: mutableListOf()
                        val responseConverted = response.data?.convert()

                        currentMedia.addAll(responseConverted?.edges ?: emptyList())

                        val updatedStaffMedia = StaffCharacters(
                            edges = currentMedia,
                            pageInfo = responseConverted?.pageInfo
                        )

                        _uiState.update {
                            it.copy(
                                staffCharacters = updatedStaffMedia,
                                isLoading = false
                            )
                        }
                    }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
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