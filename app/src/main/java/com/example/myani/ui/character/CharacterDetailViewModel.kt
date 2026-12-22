package com.example.myani.ui.character

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.cache.normalized.FetchPolicy
import com.apollographql.apollo.cache.normalized.fetchPolicy
import com.example.GetCharacterWithIdQuery
import com.example.myani.data.converter.convert
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CharacterDetailsUiState(
    val characterDetails: com.example.myani.data.response.Character? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val page: Int = 0,
    val hasMore: Boolean = true
)

class CharacterDetailViewModel(private val apolloClient: ApolloClient): ViewModel() {
    private val _uiState = MutableStateFlow(CharacterDetailsUiState())
    val uiState : StateFlow<CharacterDetailsUiState> = _uiState.asStateFlow()

    fun fetchCharacterDetails(characterId: Int) {
        if (uiState.value.characterDetails == null) loadPage(characterId)
    }

    fun loadPage(characterId: Int) {
        val current = uiState.value
        if (current.isLoading || !current.hasMore) return
        _uiState.value = current.copy(isLoading = true, error = null)
        viewModelScope.launch {
            try {
                val query = GetCharacterWithIdQuery(characterId, Optional.present(current.page + 1))
                val response = apolloClient.query(query)
                    .fetchPolicy(if (current.error == null) FetchPolicy.CacheFirst else FetchPolicy.NetworkOnly)
                    .execute()
                val data = checkNotNull(response.data)
                val character = checkNotNull(data.Character)
                val details = data.convert()
                val media = (current.characterDetails?.media.orEmpty() + details.media).distinctBy { it.id }
                _uiState.value = CharacterDetailsUiState(
                    characterDetails = (current.characterDetails ?: details).copy(media = media),
                    page = current.page + 1,
                    hasMore = character.media?.pageInfo?.hasNextPage == true
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.value = current.copy(error = "Unable to load character")
            }
        }
    }
}

class CharacterDetailViewModelFactory(private val apolloClient: ApolloClient) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CharacterDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CharacterDetailViewModel(apolloClient) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
