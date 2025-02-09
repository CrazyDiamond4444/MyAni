package com.example.myani.ui.lists.animelist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.AnimeListCollectionQuery
import com.example.myani.data.converter.convert
import com.example.myani.data.response.MediaList
import com.example.myani.data.user.datastore.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class AnimeList(
    val animeList: MediaList? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class AnimeListViewModel(
    private val apolloClient: ApolloClient,
    private val user: User
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnimeList())
    val uiState: StateFlow<AnimeList> = _uiState.asStateFlow()


    init {
        fetchAnimeList()
    }

    private fun fetchAnimeList() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                apolloClient.query(AnimeListCollectionQuery(userId = Optional.presentIfNotNull(user.id?.toInt()))).execute().let { response ->
                    _uiState.update {
                        it.copy(
                            animeList = response.data?.convert(),
                            isLoading = false,
                            error = response.errors?.toString()
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        error = e.localizedMessage,
                        isLoading = false
                    )
                }
            }
        }
    }
}


class AnimeListViewModelFactory(private val apolloClient: ApolloClient, private val user: User) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AnimeListViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AnimeListViewModel(apolloClient, user) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}