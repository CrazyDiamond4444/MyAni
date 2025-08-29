package com.example.myani.ui.media


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.DeleteMediaMutation
import com.example.GetAnimeDetailsQuery
import com.example.MediaReviewsQuery
import com.example.MediaThreadsQuery
import com.example.SaveMediaListEntryMutation
import com.example.myani.data.converter.convert
import com.example.myani.data.response.DateNullable
import com.example.myani.data.response.MediaDetails
import com.example.myani.data.response.MediaReviewEdge
import com.example.myani.data.response.MediaThread
import com.example.myani.data.user.datastore.User
import com.example.myani.helper.NameBooleanPair
import com.example.myani.helper.canChangeProgressTo
import com.example.myani.helper.customListsMutate
import com.example.myani.helper.parseCustomListsFromDatastore
import com.example.myani.helper.parseMultiplePairs
import com.example.type.FuzzyDateInput
import com.example.type.MediaListStatus
import com.example.type.ReviewSort
import com.example.type.ThreadSort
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
    private val apolloClient: ApolloClient,
    private val user: User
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

    private val _mediaDiscussions = MutableStateFlow<List<MediaThread>>(emptyList())
    val mediaDiscussions: StateFlow<List<MediaThread>> = _mediaDiscussions.asStateFlow()

    private val _isDiscussionLoading = MutableStateFlow(false)
    val isDiscussionLoading: StateFlow<Boolean> = _isDiscussionLoading.asStateFlow()

    private val _discussionError = MutableStateFlow("")
    val discussionError: StateFlow<String?> = _discussionError.asStateFlow()

    private val _hasNextDiscussionPage = MutableStateFlow(false)
    val hasNextDiscussionPage: StateFlow<Boolean> = _hasNextDiscussionPage.asStateFlow()

    private var discussionPage = 1

    private var status: MediaListStatus? = null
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

                        if(response.data?.Media?.mediaListEntry?.customLists == null) { // I don't remember if this works or not, or if this is necessary or not
                            when(response.data?.Media?.type?.rawValue) {
                                "ANIME" -> {
                                    _uiState.update {
                                        it.copy(
                                            mediaDetails = it.mediaDetails?.copy(
                                                mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                                                    customLists = parseCustomListsFromDatastore(user.animeCustomLists)
                                                )
                                            )
                                        )
                                    }
                                }
                                "MANGA" -> {
                                    _uiState.update {
                                        it.copy(
                                            mediaDetails = it.mediaDetails?.copy(
                                                mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                                                    customLists = parseCustomListsFromDatastore(user.mangaCustomLists)
                                                )
                                            )
                                        )
                                    }
                                }
                            }
                        }


                        progress = response.data?.Media?.mediaListEntry?.progress
                        progressVolumes = response.data?.Media?.mediaListEntry?.progressVolumes
                        status = response.data?.Media?.mediaListEntry?.status
                        score = response.data?.Media?.mediaListEntry?.score
                        repeat = response.data?.Media?.mediaListEntry?.repeat
                        private = response.data?.Media?.mediaListEntry?.private
                        hiddenFromStatusLists = response.data?.Media?.mediaListEntry?.hiddenFromStatusLists
                        customLists = response.data?.Media?.mediaListEntry?.customLists?.let { parseMultiplePairs(it) }
                        startedAt = response.data?.Media?.mediaListEntry?.startedAt.let {
                            GetAnimeDetailsQuery.StartedAt(
                                day = it?.day,
                                month = it?.month,
                                year = it?.year
                            )
                        }
                        completedAt = response.data?.Media?.mediaListEntry?.completedAt.let {
                            GetAnimeDetailsQuery.CompletedAt(
                                day = it?.day,
                                month = it?.month,
                                year = it?.year
                            )
                        }
                        createdAt = response.data?.Media?.mediaListEntry?.createdAt
                        updatedAt = response.data?.Media?.mediaListEntry?.updatedAt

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

    fun fetchMediaDiscussions(animeId: Int, sort: ThreadSort) {
        val listSort = listOf(sort)
        viewModelScope.launch {
            _mediaDiscussions.value = emptyList()
            _isDiscussionLoading.value = true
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
                    _mediaDiscussions.value += response.data?.convert()?.threads ?: emptyList()
                    _hasNextDiscussionPage.value = response.data?.convert()?.pageInfo?.hasNextPage ?: false
                }
                println("mediaDiscussions: ${_mediaDiscussions.value}")
            } catch (e: Exception) {
                _discussionError.value = e.localizedMessage ?: "Unknown error"
            } finally {
                discussionPage++
                _isDiscussionLoading.value = false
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


    fun setStatus(status: String) {

        val mediaStatus = when(status) {
            "CURRENT" -> MediaListStatus.CURRENT
            "PLANNING" -> MediaListStatus.PLANNING
            "COMPLETED" -> MediaListStatus.COMPLETED
            "DROPPED" -> MediaListStatus.DROPPED
            "PAUSED" -> MediaListStatus.PAUSED
            "REPEATING" -> MediaListStatus.REPEATING
            else -> null
        }
        when(mediaStatus) {
            null -> {
                _uiState.update {
                    it.copy(
                        mediaDetails = it.mediaDetails?.copy(
                            mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                                status = null
                            )
                        )
                    )
                }
            }
            else -> {
                _uiState.update {
                    it.copy(
                        mediaDetails = it.mediaDetails?.copy(
                            mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                                status = mediaStatus
                            )
                        )
                    )
                }
            }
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
                val statusQuery = if (_uiState.value.mediaDetails?.mediaListEntry?.status != null) {
                    _uiState.value.mediaDetails?.mediaListEntry?.status!!
                }
                else
                    MediaListStatus.PLANNING

                if(_uiState.value.mediaDetails?.mediaListEntry == null || _uiState.value.mediaDetails?.mediaListEntry?.id == null) {
                    apolloClient.mutation(
                        SaveMediaListEntryMutation(
                            mediaId = Optional.presentIfNotNull(
                                _uiState.value.mediaDetails?.id
                            ),
                            status = Optional.presentIfNotNull(
                                statusQuery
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
                                _uiState.value.mediaDetails?.mediaListEntry?.customLists?.let {
                                    customListsMutate(
                                        it
                                    )
                                }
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
                    ).execute().let { response ->
                        _uiState.update {
                            it.copy(
                                mediaDetails = it.mediaDetails?.copy(
                                    mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                                        id = response.data?.SaveMediaListEntry?.id,
                                        status = response.data?.SaveMediaListEntry?.status,
                                        score = response.data?.SaveMediaListEntry?.score,
                                        progress = response.data?.SaveMediaListEntry?.progress,
                                        progressVolumes = response.data?.SaveMediaListEntry?.progressVolumes,
                                        repeat = response.data?.SaveMediaListEntry?.repeat,
                                        private = response.data?.SaveMediaListEntry?.private,
                                        hiddenFromStatusLists = response.data?.SaveMediaListEntry?.hiddenFromStatusLists,
                                        customLists = parseMultiplePairs(response.data?.SaveMediaListEntry?.customLists),
                                        startedAt = DateNullable(
                                            day = response.data?.SaveMediaListEntry?.startedAt?.day,
                                            month = response.data?.SaveMediaListEntry?.startedAt?.month,
                                            year = response.data?.SaveMediaListEntry?.startedAt?.year
                                        ),
                                        completedAt = DateNullable(
                                            day = response.data?.SaveMediaListEntry?.completedAt?.day,
                                            month = response.data?.SaveMediaListEntry?.completedAt?.month,
                                            year = response.data?.SaveMediaListEntry?.completedAt?.year
                                        ),
                                        createdAt = response.data?.SaveMediaListEntry?.createdAt,
                                        updatedAt = response.data?.SaveMediaListEntry?.updatedAt,
                                        userId = response.data?.SaveMediaListEntry?.userId,
                                        mediaId = response.data?.SaveMediaListEntry?.mediaId
                                    )
                                )
                            )
                        }

                        progress = response.data?.SaveMediaListEntry?.progress
                        progressVolumes = response.data?.SaveMediaListEntry?.progressVolumes
                        status = response.data?.SaveMediaListEntry?.status
                        score = response.data?.SaveMediaListEntry?.score
                        repeat = response.data?.SaveMediaListEntry?.repeat
                        private = response.data?.SaveMediaListEntry?.private
                        hiddenFromStatusLists = response.data?.SaveMediaListEntry?.hiddenFromStatusLists
                        customLists = response.data?.SaveMediaListEntry?.customLists?.let { parseMultiplePairs(it) }
                        startedAt = response.data?.SaveMediaListEntry?.startedAt.let {
                            GetAnimeDetailsQuery.StartedAt(
                                day = it?.day,
                                month = it?.month,
                                year = it?.year
                            )
                        }
                        completedAt = response.data?.SaveMediaListEntry?.completedAt.let {
                            GetAnimeDetailsQuery.CompletedAt(
                                day = it?.day,
                                month = it?.month,
                                year = it?.year
                            )
                        }
                        createdAt = response.data?.SaveMediaListEntry?.createdAt
                        updatedAt = response.data?.SaveMediaListEntry?.updatedAt

                    }
                }
                else {
                    apolloClient.mutation(
                        SaveMediaListEntryMutation(
                            saveMediaListEntryId = Optional.presentIfNotNull(
                                _uiState.value.mediaDetails!!.mediaListEntry?.id
                            ),
                            status = Optional.presentIfNotNull(
                                statusQuery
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
                                _uiState.value.mediaDetails?.mediaListEntry?.customLists?.let {
                                    customListsMutate(
                                        it
                                    )
                                }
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
                    ).execute().let { response ->
                        _uiState.update {
                            it.copy(
                                mediaDetails = it.mediaDetails?.copy(
                                    mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                                        id = response.data?.SaveMediaListEntry?.id,
                                        status = response.data?.SaveMediaListEntry?.status,
                                        score = response.data?.SaveMediaListEntry?.score,
                                        progress = response.data?.SaveMediaListEntry?.progress,
                                        progressVolumes = response.data?.SaveMediaListEntry?.progressVolumes,
                                        repeat = response.data?.SaveMediaListEntry?.repeat,
                                        private = response.data?.SaveMediaListEntry?.private,
                                        hiddenFromStatusLists = response.data?.SaveMediaListEntry?.hiddenFromStatusLists,
                                        customLists = parseMultiplePairs(response.data?.SaveMediaListEntry?.customLists),
                                        startedAt = DateNullable(
                                            day = response.data?.SaveMediaListEntry?.startedAt?.day,
                                            month = response.data?.SaveMediaListEntry?.startedAt?.month,
                                            year = response.data?.SaveMediaListEntry?.startedAt?.year
                                        ),
                                        completedAt = DateNullable(
                                            day = response.data?.SaveMediaListEntry?.completedAt?.day,
                                            month = response.data?.SaveMediaListEntry?.completedAt?.month,
                                            year = response.data?.SaveMediaListEntry?.completedAt?.year
                                        ),
                                        createdAt = response.data?.SaveMediaListEntry?.createdAt,
                                        updatedAt = response.data?.SaveMediaListEntry?.updatedAt,
                                        userId = response.data?.SaveMediaListEntry?.userId,
                                        mediaId = response.data?.SaveMediaListEntry?.mediaId
                                    )
                                )
                            )
                        }

                        progress = response.data?.SaveMediaListEntry?.progress
                        progressVolumes = response.data?.SaveMediaListEntry?.progressVolumes
                        status = response.data?.SaveMediaListEntry?.status
                        score = response.data?.SaveMediaListEntry?.score
                        repeat = response.data?.SaveMediaListEntry?.repeat
                        private = response.data?.SaveMediaListEntry?.private
                        hiddenFromStatusLists = response.data?.SaveMediaListEntry?.hiddenFromStatusLists
                        customLists = response.data?.SaveMediaListEntry?.customLists?.let { parseMultiplePairs(it) }
                        startedAt = response.data?.SaveMediaListEntry?.startedAt.let {
                            GetAnimeDetailsQuery.StartedAt(
                                day = it?.day,
                                month = it?.month,
                                year = it?.year
                            )
                        }
                        completedAt = response.data?.SaveMediaListEntry?.completedAt.let {
                            GetAnimeDetailsQuery.CompletedAt(
                                day = it?.day,
                                month = it?.month,
                                year = it?.year
                            )
                        }
                        createdAt = response.data?.SaveMediaListEntry?.createdAt
                        updatedAt = response.data?.SaveMediaListEntry?.updatedAt

                    }
                }

            } catch (e: Exception) {
                println(e.localizedMessage)
            } finally {
                savingState.value = false
            }
        }
    }

    fun changeVolumeProgress(progress: Int?, limit : Int?) {
        if (canChangeProgressTo(progress, limit)) {
            _uiState.update {
                it.copy(
                    mediaDetails = it.mediaDetails?.copy(
                        mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                            progressVolumes = progress
                        )
                    )
                )
            }
        }
    }

    fun delete() {
        viewModelScope.launch {
            try {
                apolloClient.mutation(
                    DeleteMediaMutation(
                        deleteMediaListEntryId = Optional.presentIfNotNull(_uiState.value.mediaDetails?.mediaListEntry?.id)
                    )
                ).execute().let { response ->
                    if (response.data?.DeleteMediaListEntry?.deleted == true) {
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

    fun changeCustomListEntry(s: String, value: Boolean) {
        _uiState.update {
            it.copy(
                mediaDetails = it.mediaDetails?.copy(
                    mediaListEntry = it.mediaDetails.mediaListEntry?.copy(
                        customLists = _uiState.value.mediaDetails?.mediaListEntry?.customLists?.map { list ->
                            NameBooleanPair(list.name, if (list.name == s) value else list.value)
                        }
                    )
                )
            )
        }
    }
}


class AnimeDetailsViewModelFactory(private val apolloClient: ApolloClient, private val user: User) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AnimeDetailsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AnimeDetailsViewModel(apolloClient, user) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}