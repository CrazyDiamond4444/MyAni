package com.example.myani.ui.userlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.AnimeListCollectionQuery
import com.example.myani.data.converter.convert
import com.example.myani.data.network.failureMessage
import com.example.myani.ui.lists.animelist.AnimeList
import com.example.type.MediaListSort
import dagger.assisted.Assisted
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class UserAnimeListViewModel(
    private val apolloClient: ApolloClient,
    private val user: Int,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnimeList())
    val uiState: StateFlow<AnimeList> = _uiState.asStateFlow()

    fun fetchAnimeList(userId: Int? = null, sort: List<MediaListSort> = listOf(MediaListSort.UPDATED_TIME_DESC)) {
        if (_uiState.value.isLoading && _uiState.value.animeList == null) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                apolloClient.query(
                    AnimeListCollectionQuery(
                        userId = Optional.presentIfNotNull(
                            userId
                        ), sort = Optional.presentIfNotNull(sort)
                    )
                ).execute().let { response ->
                    _uiState.update {
                        it.copy(
                            animeList = response.data?.convert() ?: it.animeList,
                            isLoading = false,
                            error = if (response.data == null) response.failureMessage() else null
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

class UserAnimeListViewModelFactory(private val apolloClient: ApolloClient, private val userId: Int) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserAnimeListViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UserAnimeListViewModel(apolloClient, userId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}