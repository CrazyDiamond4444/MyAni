package com.example.myani.ui.media


import android.widget.Toast
import androidx.lifecycle.viewModelScope
import com.example.GetAnimeDetailsQuery
import com.example.myani.data.converter.convert
import com.example.myani.data.response.MediaDetails
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.MediaReviewsQuery
import com.example.myani.data.response.MediaReview
import com.example.myani.data.response.MediaReviewEdge
import com.example.type.ReviewSort
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AnimeDetailsUiState(
    val mediaDetails: MediaDetails? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

data class MediaReviewsUiState(
    val mediaReviews: MediaReview? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class AnimeDetailsViewModel(
    private val apolloClient: ApolloClient
) : ViewModel() {
    private val _uiState = MutableStateFlow(AnimeDetailsUiState())
    val uiState: StateFlow<AnimeDetailsUiState> = _uiState.asStateFlow()

    private val _mediaReviews = MutableStateFlow<List<MediaReviewEdge>>(emptyList())
    val mediaReviews: StateFlow<List<MediaReviewEdge>> = _mediaReviews.asStateFlow()

    private val _isReviewLoading = MutableStateFlow(false)
    val isReviewLoading: StateFlow<Boolean> = _isReviewLoading.asStateFlow()

    private val _ReviewError = MutableStateFlow("")
    val ReviewError: StateFlow<String?> = _ReviewError.asStateFlow()

    private val _hasNextPage = MutableStateFlow(false)
    val hasNextPage: StateFlow<Boolean> = _hasNextPage.asStateFlow()

    private var reviewPage = 1

    fun fetchAnimeDetails(animeId: Int) {
        if (_uiState.value.mediaDetails == null) {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }
                try {
                    apolloClient.query(GetAnimeDetailsQuery(id = animeId, version = Optional.present(2))).execute().let { response ->
                        _uiState.update {
                            it.copy(
                                mediaDetails = response.data?.convert(),
                                isLoading = false
                            )
                        }
                        println(response.data?.Media?.mediaListEntry)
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

    fun fetchMediaReviews(animeId: Int, sort: ReviewSort) {
        val listSort = listOf(sort)

        viewModelScope.launch {
            _mediaReviews.value = emptyList()
            _isReviewLoading.value = true
            reviewPage = 1
            try {
                apolloClient.query(
                    MediaReviewsQuery(
                        mediaId = animeId,
                        sort = Optional.presentIfNotNull(listSort),
                        perPage = Optional.present(50)
                    )
                ).execute().let { response ->
                    _mediaReviews.value += response.data?.convert()?.edge ?: emptyList()
                    _hasNextPage.value = response.data?.convert()?.pageInfo?.hasNextPage ?: false
                }
            } catch (e: Exception) {
                _ReviewError.value = e.localizedMessage ?: "Unknown error"
            } finally {
                reviewPage++
                _isReviewLoading.value = false
            }
        }
    }

    fun fetchMediaReviewsNextPages(animeId: Int, sort: ReviewSort) {
        val listSort = listOf(sort)
        viewModelScope.launch {
            _isReviewLoading.value = true
            try {
                apolloClient.query(
                    MediaReviewsQuery(
                        mediaId = animeId,
                        page = Optional.presentIfNotNull(reviewPage),
                        sort = Optional.presentIfNotNull(listSort),
                        perPage = Optional.present(50)
                    )
                ).execute().let { response ->
                    _mediaReviews.value += response.data?.convert()?.edge ?: emptyList()
                    _hasNextPage.value = response.data?.convert()?.pageInfo?.hasNextPage ?: false
                }
            } catch (e: Exception) {
                _ReviewError.value = e.localizedMessage ?: "Unknown error"
            } finally {
                reviewPage++
                _isReviewLoading.value = false
            }
        }
    }
}


class AnimeDetailsViewModelFactory(private val apolloClient: ApolloClient) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AnimeDetailsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AnimeDetailsViewModel(apolloClient) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}