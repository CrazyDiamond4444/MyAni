package com.example.myani.ui.character

import com.apollographql.apollo.cache.normalized.FetchPolicy
import com.apollographql.apollo.cache.normalized.fetchPolicy
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.example.GetCharacterWithIdQuery
import com.example.myani.data.converter.convert
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CharacterDetailsUiState(
    val characterDetails: com.example.myani.data.response.Character? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class CharacterDetailViewModel(private val apolloClient: ApolloClient): ViewModel() {
    private val _uiState = MutableStateFlow(CharacterDetailsUiState())
    val uiState : StateFlow<CharacterDetailsUiState> = _uiState.asStateFlow()


    fun fetchCharacterDetails(characterId: Int) {
        if (_uiState.value.characterDetails == null) {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }
                try {
                    apolloClient.query(GetCharacterWithIdQuery(characterId = characterId)).fetchPolicy(FetchPolicy.CacheFirst).execute()
                        .let { response ->
                            _uiState.update {
                                it.copy(
                                    characterDetails = response.data?.convert(),
                                    isLoading = false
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
