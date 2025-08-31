package com.example.myani.ui.reviews

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.ReviewQuery
import com.example.myani.data.converter.converter
import com.example.myani.data.response.Review
import com.example.myani.data.user.datastore.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

data class ReviewsUiState(
    val reviews: Review? = null,
    val isLoading: Boolean = false,
    val error: String = ""
)

class ReviewsViewModel(private val apolloClient: ApolloClient) : ViewModel() {

    private val _reviewsUiState = MutableStateFlow(ReviewsUiState())
    val reviewsUiState: MutableStateFlow<ReviewsUiState> = _reviewsUiState

    fun fetchReview(reviewId: Int) {
        viewModelScope.launch {
            _reviewsUiState.value = ReviewsUiState(isLoading = true)
            try {
                val response =
                    apolloClient.query(ReviewQuery(Optional.presentIfNotNull(reviewId))).execute()
                val reviews = response.data?.converter()
                _reviewsUiState.value = ReviewsUiState(reviews = reviews)
            } catch (e: Exception) {
                _reviewsUiState.value = ReviewsUiState(error = e.message ?: "Unknown error")
            } finally {
                _reviewsUiState.value = ReviewsUiState(isLoading = false)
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