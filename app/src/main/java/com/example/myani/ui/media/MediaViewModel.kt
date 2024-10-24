package com.example.myani.ui.media


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.DeleteMediaMutation
import com.example.GetAnimeDetailsQuery
import com.example.MediaReviewsQuery
import com.example.SaveMediaListEntryMutation
import com.example.myani.data.converter.convert
import com.example.myani.data.response.DateNullable
import com.example.myani.data.response.MediaDetails
import com.example.myani.data.response.MediaReviewEdge
import com.example.myani.helper.NameBooleanPair
import com.example.myani.helper.parseMultiplePairs
import com.example.type.FuzzyDateInput
import com.example.type.ReviewSort
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AnimeDetailsUiState(
    val mediaDetails: MediaDetails? = null,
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

    private var status: String? = ""
    private var progress: Int? = null
    private var progressVolumes: Int? = null
    private var score: Double? = null
    private var repeat: Int? = null
    private var private: Boolean? = null
    private var hiddenFromStatusLists: Boolean?= null
    private var customLists : List<NameBooleanPair>? = listOf(NameBooleanPair(null, null))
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

                        println(response.data?.Media?.mediaListEntry)
                        println("parsing test : ${parseMultiplePairs(_uiState.value.mediaDetails?.mediaListEntry?.customLists)}")
                        println("Custom lists test: ${customListsFilter(parseMultiplePairs(_uiState.value.mediaDetails?.mediaListEntry?.customLists))}")


                        progress = response.data?.Media?.mediaListEntry?.progress ?: 0
                        progressVolumes = response.data?.Media?.mediaListEntry?.progressVolumes ?: 0
                        status = (response.data?.Media?.mediaListEntry?.status ?: "").toString()
                        score = response.data?.Media?.mediaListEntry?.score ?: 0.0
                        repeat = response.data?.Media?.mediaListEntry?.repeat ?: 0
                        private = response.data?.Media?.mediaListEntry?.private ?: false
                        hiddenFromStatusLists = response.data?.Media?.mediaListEntry?.hiddenFromStatusLists ?: false
                        customLists = response.data?.Media?.mediaListEntry?.customLists?.let { parseMultiplePairs(it) }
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
                        status = mediaStatus?.rawValue ?: "PLANNING"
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

    fun setHiddenFromStatusList(value: Boolean) {
        _uiState.update {
            it.copy(
                mediaDetails = it.mediaDetails?.copy(
                    mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                        hiddenFromStatusLists = value
                    )
                )
            )
        }
    }

    fun setPrivate(value: Boolean) {
        _uiState.update {
            it.copy(
                mediaDetails = it.mediaDetails?.copy(
                    mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                        private = value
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

    private var savingState = MutableStateFlow(true)
    val isSaving = savingState.asStateFlow()

    fun modalBottomSheetLaunched() {
        savingState.value = true
    }

    fun save() {
        viewModelScope.launch {
            try {
                if(_uiState.value.mediaDetails?.mediaListEntry == null || _uiState.value.mediaDetails?.mediaListEntry?.id == null) {
                    apolloClient.mutation(
                        SaveMediaListEntryMutation(
                            mediaId = Optional.presentIfNotNull(
                                _uiState.value.mediaDetails?.id
                            ),
                            status = Optional.presentIfNotNull(
                                _uiState.value.mediaDetails?.mediaListEntry?.status?.let {
                                    com.example.type.MediaListStatus.safeValueOf(it)
                                }
                            ),
                            score = Optional.presentIfNotNull(
                                _uiState.value.mediaDetails?.mediaListEntry?.score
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
                    ).execute().let { it ->
                        _uiState.update {
                            it.copy(
                                mediaDetails = it.mediaDetails?.copy(
                                    mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                                        id = it.mediaDetails.id,
                                        status = it.mediaDetails.mediaListEntry.status,
                                        score = it.mediaDetails.mediaListEntry.score,
                                        progress = it.mediaDetails.mediaListEntry.progress,
                                        progressVolumes = it.mediaDetails.mediaListEntry.progressVolumes,
                                        repeat = it.mediaDetails.mediaListEntry.repeat,
                                        private = it.mediaDetails.mediaListEntry.private,
                                        hiddenFromStatusLists = it.mediaDetails.mediaListEntry.hiddenFromStatusLists,
                                        customLists = it.mediaDetails.mediaListEntry.customLists,
                                        startedAt = it.mediaDetails.mediaListEntry.startedAt,
                                        completedAt = it.mediaDetails.mediaListEntry.completedAt,
                                        createdAt = it.mediaDetails.mediaListEntry.createdAt,
                                        updatedAt = it.mediaDetails.mediaListEntry.updatedAt,
                                        userId = it.mediaDetails.mediaListEntry.userId,
                                        mediaId = it.mediaDetails.mediaListEntry.mediaId
                                    )
                                )
                            )
                        }

                        progress = it.data?.SaveMediaListEntry?.progress ?: 0
                        progressVolumes = it.data?.SaveMediaListEntry?.progressVolumes ?: 0
                        status = (it.data?.SaveMediaListEntry?.status ?: "").toString()
                        score = it.data?.SaveMediaListEntry?.score ?: 0.0
                        repeat = it.data?.SaveMediaListEntry?.repeat ?: 0
                        private = it.data?.SaveMediaListEntry?.private ?: false
                        hiddenFromStatusLists = it.data?.SaveMediaListEntry?.hiddenFromStatusLists ?: false
                        customLists = it.data?.SaveMediaListEntry?.customLists?.let { parseMultiplePairs(it) }
                        startedAt = it.data?.SaveMediaListEntry?.startedAt.let {
                            GetAnimeDetailsQuery.StartedAt(
                                day = it?.day ?: 0,
                                month = it?.month ?: 0,
                                year = it?.year ?: 0
                            )
                        }
                        completedAt = it.data?.SaveMediaListEntry?.completedAt.let {
                            GetAnimeDetailsQuery.CompletedAt(
                                day = it?.day ?: 0,
                                month = it?.month ?: 0,
                                year = it?.year ?: 0
                            )
                        }
                        createdAt = it.data?.SaveMediaListEntry?.createdAt ?: 0
                        updatedAt = it.data?.SaveMediaListEntry?.updatedAt ?: 0

                    }
                }
                else {
                    apolloClient.mutation(
                        SaveMediaListEntryMutation(
                            saveMediaListEntryId = Optional.presentIfNotNull(
                                _uiState.value.mediaDetails!!.mediaListEntry?.id
                            ),
                            status = Optional.presentIfNotNull(
                                _uiState.value.mediaDetails?.mediaListEntry?.status?.let {
                                    com.example.type.MediaListStatus.safeValueOf(it)
                                }
                            ),
                            score = Optional.presentIfNotNull(
                                _uiState.value.mediaDetails?.mediaListEntry?.score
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
                    ).execute().let { it ->
                        _uiState.update {
                            it.copy(
                                mediaDetails = it.mediaDetails?.copy(
                                    mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                                        id = it.mediaDetails.id,
                                        status = it.mediaDetails.mediaListEntry.status,
                                        score = it.mediaDetails.mediaListEntry.score,
                                        progress = it.mediaDetails.mediaListEntry.progress,
                                        progressVolumes = it.mediaDetails.mediaListEntry.progressVolumes,
                                        repeat = it.mediaDetails.mediaListEntry.repeat,
                                        private = it.mediaDetails.mediaListEntry.private,
                                        hiddenFromStatusLists = it.mediaDetails.mediaListEntry.hiddenFromStatusLists,
                                        customLists = it.mediaDetails.mediaListEntry.customLists,
                                        startedAt = it.mediaDetails.mediaListEntry.startedAt,
                                        completedAt = it.mediaDetails.mediaListEntry.completedAt,
                                        createdAt = it.mediaDetails.mediaListEntry.createdAt,
                                        updatedAt = it.mediaDetails.mediaListEntry.updatedAt,
                                        userId = it.mediaDetails.mediaListEntry.userId,
                                        mediaId = it.mediaDetails.mediaListEntry.mediaId
                                    )
                                )
                            )
                        }

                        progress = it.data?.SaveMediaListEntry?.progress ?: 0
                        progressVolumes = it.data?.SaveMediaListEntry?.progressVolumes ?: 0
                        status = (it.data?.SaveMediaListEntry?.status ?: "").toString()
                        score = it.data?.SaveMediaListEntry?.score ?: 0.0
                        repeat = it.data?.SaveMediaListEntry?.repeat ?: 0
                        private = it.data?.SaveMediaListEntry?.private ?: false
                        hiddenFromStatusLists = it.data?.SaveMediaListEntry?.hiddenFromStatusLists ?: false
                        customLists = it.data?.SaveMediaListEntry?.customLists?.let { parseMultiplePairs(it) }
                        startedAt = it.data?.SaveMediaListEntry?.startedAt.let {
                            GetAnimeDetailsQuery.StartedAt(
                                day = it?.day ?: 0,
                                month = it?.month ?: 0,
                                year = it?.year ?: 0
                            )
                        }
                        completedAt = it.data?.SaveMediaListEntry?.completedAt.let {
                            GetAnimeDetailsQuery.CompletedAt(
                                day = it?.day ?: 0,
                                month = it?.month ?: 0,
                                year = it?.year ?: 0
                            )
                        }
                        createdAt = it.data?.SaveMediaListEntry?.createdAt ?: 0
                        updatedAt = it.data?.SaveMediaListEntry?.updatedAt ?: 0

                    }
                }

            } catch (e: Exception) {
                println(e.localizedMessage)
            } finally {
                savingState.value = false
            }
        }
    }

    private fun customListsFilter(n: List<NameBooleanPair>): List<String?> {

        val list = ArrayList<String?>()
        n.forEach {
            it.value.let { it1 ->
                if (it1 == true)
                    list.add(it.name)
            }
        }
        return list.toList()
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

    fun changeVolumeProgress(progress: Int?, limit : Int?) {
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

    fun onChangeScore(score: Double?) {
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

    fun delete() {
        viewModelScope.launch {
            try {
                apolloClient.mutation(
                    DeleteMediaMutation(
                        deleteMediaListEntryId = Optional.presentIfNotNull(_uiState.value.mediaDetails?.mediaListEntry?.id)
                    )
                ).execute().let {
                    if (it.data?.DeleteMediaListEntry?.deleted == true) {
                        _uiState.update {
                            it.copy(
                                mediaDetails = it.mediaDetails?.copy(
                                    mediaListEntry = null
                                )
                            )
                        }
                    }
                }
            } catch(e: Exception) {
                println(e.localizedMessage)
            } finally {
                savingState.value = false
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