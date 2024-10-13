package com.example.myani.ui.media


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
import com.example.SaveMediaListEntryMutation
import com.example.myani.data.response.DateNullable
import com.example.myani.data.response.MediaReview
import com.example.myani.data.response.MediaReviewEdge
import com.example.myani.helper.NameBooleanPair
import com.example.myani.helper.parseCustomList
import com.example.myani.helper.parseDateTriple
import com.example.myani.helper.parseMultiplePairs
import com.example.type.FuzzyDateInput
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

    private var progress: Int? = null
    private var progressVolumes: Int? = null
    private var status: String? = ""
    private var score: Double? = null
    private var repeat: Int? = null
    private var private: Boolean? = null
    private var hiddenFromStatusLists: Boolean?= null
    private var customLists : NameBooleanPair? = NameBooleanPair(null, null)
    private var startedAt: GetAnimeDetailsQuery.StartedAt? = null
    private var completedAt : GetAnimeDetailsQuery.CompletedAt? = null
    private var createdAt: Int? = null
    private var updatedAt: Int? = null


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

                        progress = response.data?.Media?.mediaListEntry?.progress ?: 0
                        progressVolumes = response.data?.Media?.mediaListEntry?.progressVolumes ?: 0
                        status = (response.data?.Media?.mediaListEntry?.status ?: "").toString()
                        score = response.data?.Media?.mediaListEntry?.score ?: 0.0
                        repeat = response.data?.Media?.mediaListEntry?.repeat ?: 0
                        private = response.data?.Media?.mediaListEntry?.private ?: false
                        hiddenFromStatusLists = response.data?.Media?.mediaListEntry?.hiddenFromStatusLists ?: false
                        customLists = _uiState.value.mediaDetails?.mediaListEntry?.customLists?.let { parseCustomList(it) }
                        startedAt = response.data?.Media?.mediaListEntry?.startedAt.let {
                            GetAnimeDetailsQuery.StartedAt(
                                day = it?.day ?: 0,
                                month = it?.month ?: 0,
                                year = it?.year ?: 0
                            )
                        }
                        completedAt = response.data?.Media?.mediaListEntry?.completedAt.let {
                            GetAnimeDetailsQuery.CompletedAt(
                                day = it?.day ?: 0,
                                month = it?.month ?: 0,
                                year = it?.year ?: 0
                            )
                        }
                        createdAt = response.data?.Media?.mediaListEntry?.createdAt ?: 0
                        updatedAt = response.data?.Media?.mediaListEntry?.updatedAt ?: 0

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


    fun setStatus(status: String) {

        val mediaStatus = when(status) {
            "CURRENT" -> com.example.type.MediaListStatus.CURRENT
            "PLANNING" -> com.example.type.MediaListStatus.PLANNING
            "COMPLETED" -> com.example.type.MediaListStatus.COMPLETED
            "DROPPED" -> com.example.type.MediaListStatus.DROPPED
            "PAUSED" -> com.example.type.MediaListStatus.PAUSED
            "REPEATING" -> com.example.type.MediaListStatus.REPEATING
            else -> null
        }

        _uiState.update {
            it.copy(
                mediaDetails = it.mediaDetails?.copy(
                    mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                        status = mediaStatus?.rawValue
                    )
                )
            )
        }
    }

    fun setProgress(progress: Int?, limit: Int?) {

        if (canChangeProgressTo(progress, limit)) {
            _uiState.update {
                it.copy(
                    mediaDetails = it.mediaDetails?.copy(
                        mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                            progress = progress
                        )
                    )
                )
            }
        }
    }

    fun setProgressMinus(limit: Int?) {
        if (_uiState.value.mediaDetails?.mediaListEntry?.progress == null) {
            _uiState.update {
                it.copy(
                    mediaDetails = it.mediaDetails?.copy(
                        mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                            progress = 0
                        )
                    )
                )
            }
        }
        else if (canChangeProgressTo(_uiState.value.mediaDetails?.mediaListEntry?.progress?.minus(1), limit)) {
            _uiState.update {
                it.copy(
                    mediaDetails = it.mediaDetails?.copy(
                        mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                            progress = _uiState.value.mediaDetails?.mediaListEntry?.progress?.minus(1)!!
                        )
                    )
                )
            }
        }
        else {
            _uiState.update {
                it.copy(
                    mediaDetails = it.mediaDetails?.copy(
                        mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                            progress = 0
                        )
                    )
                )
            }
        }
    }

    fun setProgressPlus(limit: Int?) {

        if (_uiState.value.mediaDetails?.mediaListEntry?.progress == null) {
            _uiState.update {
                it.copy(
                    mediaDetails = it.mediaDetails?.copy(
                        mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                            progress = 1
                        )
                    )
                )
            }
        }
        else if (canChangeProgressTo(_uiState.value.mediaDetails?.mediaListEntry?.progress?.plus(1), limit)) {
            _uiState.update {
                it.copy(
                    mediaDetails = it.mediaDetails?.copy(
                        mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                            progress = _uiState.value.mediaDetails?.mediaListEntry?.progress?.plus(1)
                        )
                    )
                )
            }
        }
    }

    fun setScore100(score: Int) {
        _uiState.update {
            it.copy(
                mediaDetails = it.mediaDetails?.copy(
                    mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                        score = score.toDouble()
                    )
                )
            )
        }
    }

    fun setScore10Decimal(score: Double) {
        _uiState.update {
            it.copy(
                mediaDetails = it.mediaDetails?.copy(
                    mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                        score = score
                    )
                )
            )
        }
    }

    fun setScore10(score: Int) {
        _uiState.update {
            it.copy(
                mediaDetails = it.mediaDetails?.copy(
                    mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                        score = score.toDouble()
                    )
                )
            )
        }
    }

    fun setScore5(score: Int) {
        _uiState.update {
            it.copy(
                mediaDetails = it.mediaDetails?.copy(
                    mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                        score = score.toDouble()
                    )
                )
            )
        }
    }

    fun setScore3(score: Int) {
        _uiState.update {
            it.copy(
                mediaDetails = it.mediaDetails?.copy(
                    mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                        score = score.toDouble()
                    )
                )
            )
        }
    }


    fun cancel() {
        _uiState.update {
            it.copy(
                mediaDetails = it.mediaDetails?.copy(
                    mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                        progress = progress,
                        progressVolumes = progressVolumes,
                        status = status,
                        score = score,
                        repeat = repeat,
                        private = private,
                        completedAt = DateNullable(
                            day = completedAt?.day,
                            month = completedAt?.month,
                            year = completedAt?.year
                        ),
                        startedAt = DateNullable(
                            day = startedAt?.day,
                            month = startedAt?.month,
                            year = startedAt?.year
                        ),
                        customLists = customLists,
                        hiddenFromStatusLists = hiddenFromStatusLists,
                        createdAt = createdAt,
                        updatedAt = updatedAt,
                    )
                )
            )
        }
    }

    fun save() {
        viewModelScope.launch {
            apolloClient.mutation(
                SaveMediaListEntryMutation(
                    saveMediaListEntryId = Optional.presentIfNotNull(
                        _uiState.value.mediaDetails?.mediaListEntry?.id
                    ),
                    status = Optional.presentIfNotNull(
                        _uiState.value.mediaDetails?.mediaListEntry?.status?.let {
                            com.example.type.MediaListStatus.safeValueOf(it)
                        }
                    ),
                    scoreRaw = Optional.presentIfNotNull(
                        _uiState.value.mediaDetails?.mediaListEntry?.score?.toInt()
                    ),
                    progress = Optional.presentIfNotNull(
                        _uiState.value.mediaDetails?.mediaListEntry?.progress
                    ),
                    progressVolumes = Optional.presentIfNotNull(
                        _uiState.value.mediaDetails?.mediaListEntry?.progressVolumes
                    ),
                    repeat = Optional.presentIfNotNull(
                        _uiState.value.mediaDetails?.mediaListEntry?.repeat
                    ),
                    private = Optional.presentIfNotNull(
                        _uiState.value.mediaDetails?.mediaListEntry?.private
                    ),
                    hiddenFromStatusLists = Optional.presentIfNotNull(
                        _uiState.value.mediaDetails?.mediaListEntry?.hiddenFromStatusLists
                    ),
                    customLists = Optional.presentIfNotNull(
                        customListsFilter(parseMultiplePairs(_uiState.value.mediaDetails?.mediaListEntry?.customLists))
                    ),
                    startedAt = Optional.presentIfNotNull(
                        FuzzyDateInput(
                            day = Optional.presentIfNotNull(_uiState.value.mediaDetails?.mediaListEntry?.startedAt?.day),
                            month = Optional.presentIfNotNull(_uiState.value.mediaDetails?.mediaListEntry?.startedAt?.month),
                            year = Optional.presentIfNotNull(_uiState.value.mediaDetails?.mediaListEntry?.startedAt?.year)
                        )

                    ),
                    completedAt = Optional.presentIfNotNull(
                        FuzzyDateInput(
                            day = Optional.presentIfNotNull(_uiState.value.mediaDetails?.mediaListEntry?.completedAt?.day),
                            month = Optional.presentIfNotNull(_uiState.value.mediaDetails?.mediaListEntry?.completedAt?.month),
                            year = Optional.presentIfNotNull(_uiState.value.mediaDetails?.mediaListEntry?.completedAt?.year)
                        )
                    )
                )
            ).execute().let {
                println(it.data)
            }
        }
    }

    private fun customListsFilter(n: List<NameBooleanPair>): ArrayList<String> {

        lateinit var list : ArrayList<String>

        for (item in n) {
            if (item.value == true)
                list.add(item.name!!)
        }
        return list
    }


    private fun canChangeProgressTo(value: Int?, limit: Int?) = when {
        value == null -> true //allow to set empty
        value < 0 -> false //progress must be positive
        value == 0 -> true //allow set to 0
        limit == null -> true //no limitations
        limit <= 0 -> true //no limitations
        value <= limit -> true //progress must be below total
        else -> false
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