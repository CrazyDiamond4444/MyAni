package com.example.myani.ui.media.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.MediaReviewsQuery
import com.example.MediaThreadsQuery
import com.example.myani.data.converter.convert
import com.example.myani.data.network.failureMessage
import com.example.myani.data.response.MediaReviewEdge
import com.example.myani.data.response.MediaThread
import com.example.type.ReviewSort
import com.example.type.ThreadSort
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MediaReviewViewModel(
    private val apolloClient: ApolloClient,
) : ViewModel() {

    private val _mediaReviews = MutableStateFlow<List<MediaReviewEdge>>(emptyList())
    val mediaReviews: StateFlow<List<MediaReviewEdge>> = _mediaReviews.asStateFlow()

    private val _isReviewLoading = MutableStateFlow(false)
    val isReviewLoading: StateFlow<Boolean> = _isReviewLoading.asStateFlow()

    private val _ReviewError = MutableStateFlow("")
    val ReviewError: StateFlow<String?> = _ReviewError.asStateFlow()

    private val _hasNextPage = MutableStateFlow(false)
    val hasNextPage: StateFlow<Boolean> = _hasNextPage.asStateFlow()

    private var reviewPage = 1

    private val _mediaDiscussions = MutableStateFlow<List<MediaThread>>(emptyList())
    val mediaDiscussions: StateFlow<List<MediaThread>> = _mediaDiscussions.asStateFlow()

    private val _isDiscussionLoading = MutableStateFlow(false)
    val isDiscussionLoading: StateFlow<Boolean> = _isDiscussionLoading.asStateFlow()

    private val _discussionError = MutableStateFlow("")
    val discussionError: StateFlow<String?> = _discussionError.asStateFlow()

    private val _hasNextDiscussionPage = MutableStateFlow(false)
    val hasNextDiscussionPage: StateFlow<Boolean> = _hasNextDiscussionPage.asStateFlow()

    private var discussionPage = 1
    private var loadedMediaId: Int? = null

    /**
     * Loads the initial review/discussion data only once for a media entry.
     * Returning from a detail destination must keep the existing lists and pages.
     */
    fun loadMediaIfNeeded(animeId: Int) {
        if (animeId <= 0 || loadedMediaId == animeId) return

        loadedMediaId = animeId
        _mediaReviews.value = emptyList()
        _mediaDiscussions.value = emptyList()
        reviewPage = 1
        discussionPage = 1

        fetchMediaReviews(animeId, ReviewSort.CREATED_AT_DESC)
        fetchMediaDiscussions(animeId, ThreadSort.CREATED_AT_DESC, notNewSort = true)
    }


    fun fetchMediaReviews(animeId: Int, sort: ReviewSort, notNewSort: Boolean = true) {
        loadedMediaId = animeId
        if (_mediaReviews.value.isEmpty() || !notNewSort) {
            val listSort = listOf(sort)

            viewModelScope.launch {
                _mediaReviews.value = emptyList()
                _isReviewLoading.value = true
                _ReviewError.value = ""
                reviewPage = 1
                try {
                    apolloClient.query(
                        MediaReviewsQuery(
                            mediaId = animeId,
                            sort = Optional.presentIfNotNull(listSort),
                            perPage = Optional.present(50)
                        )
                    ).execute().let { response ->
                        if (response.data == null) _ReviewError.value = response.failureMessage()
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

    fun fetchMediaDiscussions(animeId: Int, sort: ThreadSort, notNewSort: Boolean) {
        loadedMediaId = animeId
        if (_mediaDiscussions.value.isEmpty() || !notNewSort) {
            val listSort = listOf(sort)
            viewModelScope.launch {
                _mediaDiscussions.value = emptyList()
                _isDiscussionLoading.value = true
                _discussionError.value = ""
                discussionPage = 1
                try {
                    apolloClient.query(
                        MediaThreadsQuery(
                            mediaCategoryId = Optional.presentIfNotNull(animeId),
                            sort = Optional.presentIfNotNull(listSort),
                            page = Optional.present(discussionPage),
                            perPage = Optional.present(50)
                        )
                    ).execute().let { response ->
                        if (response.data == null) _discussionError.value = response.failureMessage()
                        _mediaDiscussions.value += response.data?.convert()?.threads ?: emptyList()
                        _hasNextDiscussionPage.value = response.data?.convert()?.pageInfo?.hasNextPage ?: false
                    }
                } catch (e: Exception) {
                    _discussionError.value = e.localizedMessage ?: "Unknown error"
                } finally {
                    discussionPage++
                    _isDiscussionLoading.value = false
                }
            }
        }
    }

    fun fetchMediaDiscussionsNextPages(animeId: Int, sort: ThreadSort) {
        val listSort = listOf(sort)
        viewModelScope.launch {
            _isDiscussionLoading.value = true
            try {
                apolloClient.query(
                    MediaThreadsQuery(
                        mediaCategoryId = Optional.presentIfNotNull(animeId),
                        sort = Optional.presentIfNotNull(listSort),
                        page = Optional.present(discussionPage),
                        perPage = Optional.present(50)
                    )
                ).execute().let { response ->
                    _mediaDiscussions.value += response.data?.convert()?.threads ?: emptyList()
                    _hasNextDiscussionPage.value =
                        response.data?.convert()?.pageInfo?.hasNextPage ?: false
                }
            } catch (e: Exception) {
                _discussionError.value = e.localizedMessage ?: "Unknown error"
            } finally {
                discussionPage++
                _isDiscussionLoading.value = false
            }
        }
    }
}


class MediaReviewsViewModelFactory(private val apolloClient: ApolloClient) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MediaReviewViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MediaReviewViewModel(apolloClient) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
