package com.example.myani.ui.userlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.MangaListCollectionQuery
import com.example.myani.data.converter.convert
import com.example.myani.ui.lists.mangalist.MangaList
import com.example.type.MediaListSort
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class UserMangaListViewModel(
    private val apolloClient: ApolloClient,
    private val user: Int,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MangaList())
    val uiState: StateFlow<MangaList> = _uiState.asStateFlow()

    fun fetchMangaList(userId: Int? = null, sort: List<MediaListSort> = listOf(MediaListSort.UPDATED_TIME_DESC)) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                apolloClient.query(
                    MangaListCollectionQuery(
                        userId = Optional.presentIfNotNull(
                            userId
                        ), sort = Optional.presentIfNotNull(sort)
                    )
                ).execute().let { response ->
                    _uiState.update {
                        it.copy(
                            mangaList = response.data?.convert(),
                            isLoading = false,
                            error = response.exception?.toString()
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

class UserMangaListViewModelFactory(private val apolloClient: ApolloClient, private val userId: Int) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserMangaListViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UserMangaListViewModel(apolloClient, userId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}