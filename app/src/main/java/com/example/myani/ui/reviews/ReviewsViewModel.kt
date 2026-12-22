package com.example.myani.ui.reviews

import com.apollographql.apollo.cache.normalized.FetchPolicy
import com.apollographql.apollo.cache.normalized.fetchPolicy
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.ReviewQuery
import com.example.myani.data.converter.converter
import com.example.myani.data.network.failureMessage
import com.example.myani.data.response.Review
import com.example.myani.data.user.datastore.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReviewsUiState(
    var reviews: Review? = null,
    var isLoading: Boolean = false,
    var error: String = ""
)

class ReviewsViewModel(private val apolloClient: ApolloClient) : ViewModel() {

    private val _reviewsUiState = MutableStateFlow(ReviewsUiState())
    val reviewsUiState: MutableStateFlow<ReviewsUiState> = _reviewsUiState

    fun fetchReview(reviewId: Int) {
        if (_reviewsUiState.value.reviews != null || _reviewsUiState.value.isLoading) return
        viewModelScope.launch {
            _reviewsUiState.update {
                it.copy(isLoading = true, error = "")
            }
            try {
                apolloClient.query(ReviewQuery(Optional.presentIfNotNull(reviewId))).fetchPolicy(FetchPolicy.CacheFirst).execute().let { response ->
                    _reviewsUiState.update {
                        it.copy(
                            reviews = response.data?.converter(),
                            error = if (response.data == null) response.failureMessage() else ""
                        )
                    }
                }
            } catch (e: Exception) {
                _reviewsUiState.update {
                    it.copy(error = e.localizedMessage)
                }
            } finally {
                _reviewsUiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }
}

class ReviewsViewModelFactory(private val apolloClient: ApolloClient) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ReviewsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ReviewsViewModel(apolloClient) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}