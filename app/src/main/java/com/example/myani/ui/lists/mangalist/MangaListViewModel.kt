package com.example.myani.ui.lists.mangalist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.MangaListCollectionQuery
import com.example.DeleteMediaMutation
import com.example.SaveMediaListEntryMutation
import com.example.myani.data.converter.convert
import com.example.myani.data.network.failureMessage
import com.example.myani.data.response.DateNullable
import com.example.myani.data.response.MediaList
import com.example.myani.data.user.datastore.User
import com.example.myani.helper.NameBooleanPair
import com.example.myani.helper.canChangeProgressTo
import com.example.myani.helper.customListsMutate
import com.example.myani.helper.parseMultiplePairs
import com.example.myani.ui.lists.ListEdits
import com.example.myani.ui.lists.ListFreshness
import com.example.type.FuzzyDateInput
import com.example.type.MediaListSort
import com.example.type.MediaListStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


data class MangaList(
    val mangaList: MediaList? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class MangaListViewModel @Inject constructor(
    private val apolloClient: ApolloClient,
    private val userFlow: Flow<User>,
) : ViewModel() {

    val user: StateFlow<User?> = userFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000), // Keep subscribed for 5s after last collector
            initialValue = null // Or a default User object
        )

    private val _uiState = MutableStateFlow(MangaList())
    val uiState: StateFlow<MangaList> = _uiState.asStateFlow()

    fun findTheIndex(animeId: Int): List<Pair<Int, Int>> {
        val indexes = mutableListOf<Pair<Int, Int>>()
        _uiState.value.mangaList?.lists?.forEachIndexed { listIndex, list ->
            list.entries.forEachIndexed { entryIndex, entry ->
                if (entry.media.id == animeId) {
                    indexes.add(Pair(listIndex, entryIndex))
                }
            }
        }
        return indexes
    }

    private var _currentIndex: Pair<Int, Int>? = null

    private val freshness = ListFreshness(ListEdits.manga)
    private var lastSort: List<MediaListSort?>? = null

    fun currentIndex(list: Int, entry: Int) {
        freshness.touched()
        _currentIndex = Pair(list, entry)
        status = _uiState.value.mangaList?.lists?.getOrNull(list)?.entries?.getOrNull(entry)?.media?.mediaListEntry?.status
        progress = _uiState.value.mangaList?.lists?.getOrNull(list)?.entries?.getOrNull(entry)?.media?.mediaListEntry?.progress
        progressVolumes = _uiState.value.mangaList?.lists?.getOrNull(list)?.entries?.getOrNull(entry)?.media?.mediaListEntry?.progressVolumes
        score = _uiState.value.mangaList?.lists?.getOrNull(list)?.entries?.getOrNull(entry)?.media?.mediaListEntry?.score
        repeat = _uiState.value.mangaList?.lists?.getOrNull(list)?.entries?.getOrNull(entry)?.media?.mediaListEntry?.repeat
        private = _uiState.value.mangaList?.lists?.getOrNull(list)?.entries?.getOrNull(entry)?.media?.mediaListEntry?.private
        hiddenFromStatusLists = _uiState.value.mangaList?.lists?.getOrNull(list)?.entries?.getOrNull(entry)?.media?.mediaListEntry?.hiddenFromStatusLists
        customLists = _uiState.value.mangaList?.lists?.getOrNull(list)?.entries?.getOrNull(entry)?.media?.mediaListEntry?.customLists
        startedAt = MangaListCollectionQuery.StartedAt(
            day = _uiState.value.mangaList?.lists?.getOrNull(list)?.entries?.getOrNull(entry)?.media?.mediaListEntry?.startedAt?.day,
            month = _uiState.value.mangaList?.lists?.getOrNull(list)?.entries?.getOrNull(entry)?.media?.mediaListEntry?.startedAt?.month,
            year = _uiState.value.mangaList?.lists?.getOrNull(list)?.entries?.getOrNull(entry)?.media?.mediaListEntry?.startedAt?.year
        )
        completedAt = MangaListCollectionQuery.CompletedAt(
            day = _uiState.value.mangaList?.lists?.getOrNull(list)?.entries?.getOrNull(entry)?.media?.mediaListEntry?.completedAt?.day,
            month = _uiState.value.mangaList?.lists?.getOrNull(list)?.entries?.getOrNull(entry)?.media?.mediaListEntry?.completedAt?.month,
            year = _uiState.value.mangaList?.lists?.getOrNull(list)?.entries?.getOrNull(entry)?.media?.mediaListEntry?.completedAt?.year
        )
        createdAt = _uiState.value.mangaList?.lists?.getOrNull(list)?.entries?.getOrNull(entry)?.media?.mediaListEntry?.createdAt
        updatedAt = _uiState.value.mangaList?.lists?.getOrNull(list)?.entries?.getOrNull(entry)?.media?.mediaListEntry?.updatedAt
    }

    private val _mutatedEntriesMap = mutableMapOf<Int, Int>()
    private val _mutatedEntriesMapStatus = mutableMapOf<Int, String>()
    private val _mutatedEntriesRepeat = mutableMapOf<Int, Int>()

    fun nextEpisodeButton(listIndex: Int, entryIndex: Int, mediaEntryId: Int) {
        freshness.touched()
        val currentProgress =
            _uiState.value.mangaList?.lists?.getOrNull(listIndex)?.entries?.getOrNull(entryIndex)?.progress
                ?: 0

        val currentRepeat =
            _uiState.value.mangaList?.lists?.getOrNull(listIndex)?.entries?.getOrNull(entryIndex)?.repeat
                ?: 0

        _uiState.update {
            it.copy(
                mangaList = it.mangaList?.copy(lists = it.mangaList.lists.mapIndexed { listIdx, list ->
                    if (listIdx == listIndex) list.copy(
                        entries = list.entries.mapIndexed { entryIdx, entry ->
                            if (entryIdx == entryIndex) entry.copy(progress = currentProgress.plus(1)) else entry
                        }) else list
                })
            )
        }

        _mutatedEntriesMap[mediaEntryId] = currentProgress.plus(1)

        if (_uiState.value.mangaList?.lists[listIndex]?.entries[entryIndex]?.media?.episodes == currentProgress.plus(
                1
            ) && _uiState.value.mangaList?.lists[listIndex]?.entries[entryIndex]?.media?.episodes != null
        ) {
            when (_uiState.value.mangaList?.lists[listIndex]?.entries[entryIndex]?.status) {
                "CURRENT" -> {
                    _uiState.update {
                        it.copy(
                            mangaList = it.mangaList?.copy(lists = it.mangaList.lists.mapIndexed { listIdx, list ->
                                if (listIdx == listIndex) list.copy(
                                    entries = list.entries.mapIndexed { entryIdx, entry ->
                                        if (entryIdx == entryIndex) entry.copy(status = "COMPLETED") else entry
                                    }) else list
                            })
                        )
                    }
                }

                "REPEATING" -> {
                    _uiState.update {
                        it.copy(
                            mangaList = it.mangaList?.copy(lists = it.mangaList.lists.mapIndexed { listIdx, list ->
                                if (listIdx == listIndex) list.copy(
                                    entries = list.entries.mapIndexed { entryIdx, entry ->
                                        if (entryIdx == entryIndex) entry.copy(
                                            status = "COMPLETED",
                                            repeat = currentRepeat.plus(1)
                                        ) else entry
                                    }) else list
                            })
                        )
                    }
                    _mutatedEntriesRepeat[mediaEntryId] = currentRepeat.plus(1)
                }
            }
            _mutatedEntriesMapStatus[mediaEntryId] = "COMPLETED"
        }
    }

    private val _isSaveButtonEnabled = MutableStateFlow(false)
    val isSaveButtonEnabled: StateFlow<Boolean> = _isSaveButtonEnabled.asStateFlow()

    fun getStatus(s: String?): MediaListStatus? {
        val status = when (s) {
            "COMPLETED" -> MediaListStatus.COMPLETED
            "CURRENT" -> MediaListStatus.CURRENT
            "DROPPED" -> MediaListStatus.DROPPED
            "PAUSED" -> MediaListStatus.PAUSED
            "PLANNING" -> MediaListStatus.PLANNING
            "REPEATING" -> MediaListStatus.REPEATING
            else -> null
        }
        return status
    }

    fun enableSaveButton() {
        _isSaveButtonEnabled.value = true
    }

    fun saveButtonClicked() {
        viewModelScope.launch {
            try {
                for ((id, progress) in _mutatedEntriesMap.toMap()) {
                    apolloClient.mutation(
                        SaveMediaListEntryMutation(
                            saveMediaListEntryId = Optional.presentIfNotNull(
                                id
                            ),
                            progress = Optional.presentIfNotNull(
                                progress
                            ),
                            status = Optional.presentIfNotNull(
                                getStatus(_mutatedEntriesMapStatus[id])
                            ),
                            repeat = Optional.presentIfNotNull(
                                _mutatedEntriesRepeat[id]
                            )
                        )
                    ).execute()
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        error = e.localizedMessage,
                        isLoading = false
                    )
                }
            } finally {
                // Otherwise the next save would send these again, over any newer edit.
                _mutatedEntriesMap.clear()
                _mutatedEntriesMapStatus.clear()
                _mutatedEntriesRepeat.clear()
                _isSaveButtonEnabled.value = false
                fetchMangaList()
            }
        }
    }

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    fun fetchMangaListRefresh(sort: List<MediaListSort?>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val snapshot = freshness.snapshot()
            lastSort = sort
            try {
                _isRefreshing.value = true
                apolloClient.query(
                    MangaListCollectionQuery(
                        userId = Optional.presentIfNotNull(user.value?.id?.toInt()),
                        sort = Optional.presentIfNotNull(sort)
                    )
                ).execute().let { response ->
                    if (response.data != null) freshness.loaded(snapshot)
                    _uiState.update {
                        it.copy(
                            mangaList = response.data?.convert() ?: it.mangaList,
                            isLoading = false,
                            error = if (response.data == null) response.failureMessage() else null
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
            } finally {
                _mutatedEntriesMap.clear()
                _isSaveButtonEnabled.value = false
                _isRefreshing.value = false
            }
        }
    }

    fun loadMangaListIfNeeded() {
        if (_uiState.value.isLoading) return
        if (_uiState.value.mangaList == null) fetchMangaList()
        else if (freshness.isStale) reloadAfterEditElsewhere()
    }

    /**
     * Quietly brings the list up to date. Gives way to anything the user is doing here: unsaved +1
     * taps would be lost, and an open editor could end up pointing at another entry. The list then
     * stays outdated and this is tried again the next time the tab is opened.
     */
    private fun reloadAfterEditElsewhere() {
        if (_isSaveButtonEnabled.value) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val snapshot = freshness.snapshot()
            try {
                val currentUser = user.filterNotNull().first()
                val list = apolloClient.query(
                    MangaListCollectionQuery(
                        userId = Optional.presentIfNotNull(currentUser.id?.toInt()),
                        sort = Optional.presentIfNotNull(lastSort)
                    )
                ).execute().data?.convert()
                if (list != null && freshness.untouchedSince(snapshot)) {
                    _uiState.update { it.copy(mangaList = list) }
                    freshness.loaded(snapshot)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Keep showing the list we have.
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun fetchMangaList() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val snapshot = freshness.snapshot()
            lastSort = null
            try {
                val currentUser = user.filterNotNull().first()

                apolloClient.query(MangaListCollectionQuery(userId = Optional.presentIfNotNull(currentUser.id?.toInt())))
                    .execute().let { response ->
                    if (response.data != null) freshness.loaded(snapshot)
                    _uiState.update {
                        it.copy(
                            mangaList = response.data?.convert() ?: it.mangaList,
                            isLoading = false,
                            error = if (response.data == null) response.failureMessage() else null
                        )
                    }
                }
                _isSaveButtonEnabled.value = false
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

    var status: MediaListStatus? = null
    var progress: Int? = null
    var progressVolumes: Int? = null
    var score: Double? = null
    var repeat: Int? = null
    var private: Boolean? = null
    var hiddenFromStatusLists: Boolean? = null
    var customLists: List<NameBooleanPair>? = listOf(NameBooleanPair(null, null))
    var startedAt: MangaListCollectionQuery.StartedAt? = null
    var completedAt: MangaListCollectionQuery.CompletedAt? = null
    var createdAt: Int? = null
    var updatedAt: Int? = null

    fun setStatus(status: String) {

        val mediaStatus = when (status) {
            "CURRENT" -> MediaListStatus.CURRENT
            "PLANNING" -> MediaListStatus.PLANNING
            "COMPLETED" -> MediaListStatus.COMPLETED
            "DROPPED" -> MediaListStatus.DROPPED
            "PAUSED" -> MediaListStatus.PAUSED
            "REPEATING" -> MediaListStatus.REPEATING
            else -> null
        }
        when (mediaStatus) {
            null -> {
                _uiState.update { currentState ->
                    currentState.copy(
                        mangaList = currentState.mangaList?.copy(
                            lists = currentState.mangaList.lists.toMutableList().apply {
                                if (_currentIndex?.first in indices) {
                                    // Get the current list at listIndex
                                    val currentList = this[_currentIndex?.first!!]
                                    // Create new entries list with updated entry
                                    val newEntries = currentList.entries.toMutableList().apply {
                                        if (_currentIndex?.second in indices) {
                                            this[_currentIndex?.second!!] =
                                                this[_currentIndex?.second!!].copy(
                                                    media = this[_currentIndex?.second!!].media.copy(
                                                        mediaListEntry = this[_currentIndex?.second!!].media.mediaListEntry?.copy(
                                                            status = MediaListStatus.PLANNING
                                                        )
                                                    )
                                                )
                                        }
                                    }
                                    // Update the list with new entries
                                    this[_currentIndex?.first!!] =
                                        currentList.copy(entries = newEntries)
                                }
                            }
                        )
                    )
                }
            }

            else -> {
                _uiState.update { currentState ->
                    currentState.copy(
                        mangaList = currentState.mangaList?.copy(
                            lists = currentState.mangaList.lists.toMutableList().apply {
                                if (_currentIndex?.first in indices) {
                                    // Get the current list at listIndex
                                    val currentList = this[_currentIndex?.first!!]
                                    // Create new entries list with updated entry
                                    val newEntries = currentList.entries.toMutableList().apply {
                                        if (_currentIndex?.second in indices) {
                                            this[_currentIndex?.second!!] =
                                                this[_currentIndex?.second!!].copy(
                                                    media = this[_currentIndex?.second!!].media.copy(
                                                        mediaListEntry = this[_currentIndex?.second!!].media.mediaListEntry?.copy(
                                                            status = mediaStatus
                                                        )
                                                    )
                                                )
                                        }
                                    }
                                    // Update the list with new entries
                                    this[_currentIndex?.first!!] =
                                        currentList.copy(entries = newEntries)
                                }
                            }
                        )
                    )
                }
            }
        }
    }

    fun setProgress(progress: Int?, limit: Int?) {

        if (canChangeProgressTo(progress, limit)) {
            _uiState.update { currentState ->
                currentState.copy(
                    mangaList = currentState.mangaList?.copy(
                        lists = currentState.mangaList.lists.toMutableList().apply {
                            if (_currentIndex?.first in indices) {
                                // Get the current list at listIndex
                                val currentList = this[_currentIndex?.first!!]
                                // Create new entries list with updated entry
                                val newEntries = currentList.entries.toMutableList().apply {
                                    if (_currentIndex?.second in indices) {
                                        this[_currentIndex?.second!!] =
                                            this[_currentIndex?.second!!].copy(
                                                media = this[_currentIndex?.second!!].media.copy(
                                                    mediaListEntry = this[_currentIndex?.second!!].media.mediaListEntry?.copy(
                                                        progress = progress
                                                    )
                                                )
                                            )
                                    }
                                }
                                // Update the list with new entries
                                this[_currentIndex?.first!!] =
                                    currentList.copy(entries = newEntries)
                            }
                        }
                    )
                )
            }
        }
    }

    fun setProgressMinus(limit: Int?) {
        if (_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.progress == null) {
            _uiState.update { currentState ->
                currentState.copy(
                    mangaList = currentState.mangaList?.copy(
                        lists = currentState.mangaList.lists.toMutableList().apply {
                            if (_currentIndex?.first in indices) {
                                // Get the current list at listIndex
                                val currentList = this[_currentIndex?.first!!]
                                // Create new entries list with updated entry
                                val newEntries = currentList.entries.toMutableList().apply {
                                    if (_currentIndex?.second in indices) {
                                        this[_currentIndex?.second!!] =
                                            this[_currentIndex?.second!!].copy(
                                                media = this[_currentIndex?.second!!].media.copy(
                                                    mediaListEntry = this[_currentIndex?.second!!].media.mediaListEntry?.copy(
                                                        progress = 0
                                                    )
                                                )
                                            )
                                    }
                                }
                                // Update the list with new entries
                                this[_currentIndex?.first!!] =
                                    currentList.copy(entries = newEntries)
                            }
                        }
                    )
                )
            }
        } else if (canChangeProgressTo(
                _uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.progress?.minus(
                    1
                ), limit
            )
        ) {
            _uiState.update { currentState ->
                currentState.copy(
                    mangaList = currentState.mangaList?.copy(
                        lists = currentState.mangaList.lists.toMutableList().apply {
                            if (_currentIndex?.first in indices) {
                                // Get the current list at listIndex
                                val currentList = this[_currentIndex?.first!!]
                                // Create new entries list with updated entry
                                val newEntries = currentList.entries.toMutableList().apply {
                                    if (_currentIndex?.second in indices) {
                                        this[_currentIndex?.second!!] =
                                            this[_currentIndex?.second!!].copy(
                                                media = this[_currentIndex?.second!!].media.copy(
                                                    mediaListEntry = this[_currentIndex?.second!!].media.mediaListEntry?.copy(
                                                        progress = _uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.progress?.minus(
                                                            1
                                                        )
                                                    )
                                                )
                                            )
                                    }
                                }
                                // Update the list with new entries
                                this[_currentIndex?.first!!] =
                                    currentList.copy(entries = newEntries)
                            }
                        }
                    )
                )
            }
        } else {
            _uiState.update { currentState ->
                currentState.copy(
                    mangaList = currentState.mangaList?.copy(
                        lists = currentState.mangaList.lists.toMutableList().apply {
                            if (_currentIndex?.first in indices) {
                                // Get the current list at listIndex
                                val currentList = this[_currentIndex?.first!!]
                                // Create new entries list with updated entry
                                val newEntries = currentList.entries.toMutableList().apply {
                                    if (_currentIndex?.second in indices) {
                                        this[_currentIndex?.second!!] =
                                            this[_currentIndex?.second!!].copy(
                                                media = this[_currentIndex?.second!!].media.copy(
                                                    mediaListEntry = this[_currentIndex?.second!!].media.mediaListEntry?.copy(
                                                        progress = 0
                                                    )
                                                )
                                            )
                                    }
                                }
                                // Update the list with new entries
                                this[_currentIndex?.first!!] =
                                    currentList.copy(entries = newEntries)
                            }
                        }
                    )
                )
            }
        }
    }

    fun setProgressPlus(limit: Int?) {

        if (_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.progress == null) {
            _uiState.update { currentState ->
                currentState.copy(
                    mangaList = currentState.mangaList?.copy(
                        lists = currentState.mangaList.lists.toMutableList().apply {
                            if (_currentIndex?.first in indices) {
                                // Get the current list at listIndex
                                val currentList = this[_currentIndex?.first!!]
                                // Create new entries list with updated entry
                                val newEntries = currentList.entries.toMutableList().apply {
                                    if (_currentIndex?.second in indices) {
                                        this[_currentIndex?.second!!] =
                                            this[_currentIndex?.second!!].copy(
                                                media = this[_currentIndex?.second!!].media.copy(
                                                    mediaListEntry = this[_currentIndex?.second!!].media.mediaListEntry?.copy(
                                                        progress = 1
                                                    )
                                                )
                                            )
                                    }
                                }
                                // Update the list with new entries
                                this[_currentIndex?.first!!] =
                                    currentList.copy(entries = newEntries)
                            }
                        }
                    )
                )
            }
        } else if (canChangeProgressTo(
                _uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.progress?.plus(1),
                limit
            )
        ) {
            _uiState.update { currentState ->
                currentState.copy(
                    mangaList = currentState.mangaList?.copy(
                        lists = currentState.mangaList.lists.toMutableList().apply {
                            if (_currentIndex?.first in indices) {
                                // Get the current list at listIndex
                                val currentList = this[_currentIndex?.first!!]
                                // Create new entries list with updated entry
                                val newEntries = currentList.entries.toMutableList().apply {
                                    if (_currentIndex?.second in indices) {
                                        this[_currentIndex?.second!!] =
                                            this[_currentIndex?.second!!].copy(
                                                media = this[_currentIndex?.second!!].media.copy(
                                                    mediaListEntry = this[_currentIndex?.second!!].media.mediaListEntry?.copy(
                                                        progress = _uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.progress?.plus(1)
                                                    )
                                                )
                                            )
                                    }
                                }
                                // Update the list with new entries
                                this[_currentIndex?.first!!] =
                                    currentList.copy(entries = newEntries)
                            }
                        }
                    )
                )
            }
        }
    }

    fun setScore100(score: Int) {
        _uiState.update { currentState ->
            currentState.copy(
                mangaList = currentState.mangaList?.copy(
                    lists = currentState.mangaList.lists.toMutableList().apply {
                        if (_currentIndex?.first in indices) {
                            // Get the current list at listIndex
                            val currentList = this[_currentIndex?.first!!]
                            // Create new entries list with updated entry
                            val newEntries = currentList.entries.toMutableList().apply {
                                if (_currentIndex?.second in indices) {
                                    this[_currentIndex?.second!!] =
                                        this[_currentIndex?.second!!].copy(
                                            media = this[_currentIndex?.second!!].media.copy(
                                                mediaListEntry = this[_currentIndex?.second!!].media.mediaListEntry?.copy(
                                                    score = score.toDouble()
                                                )
                                            )
                                        )
                                }
                            }
                            // Update the list with new entries
                            this[_currentIndex?.first!!] = currentList.copy(entries = newEntries)
                        }
                    }
                )
            )
        }
    }

    fun setScore10Decimal(score: Double) {
        _uiState.update { currentState ->
            currentState.copy(
                mangaList = currentState.mangaList?.copy(
                    lists = currentState.mangaList.lists.toMutableList().apply {
                        if (_currentIndex?.first in indices) {
                            // Get the current list at listIndex
                            val currentList = this[_currentIndex?.first!!]
                            // Create new entries list with updated entry
                            val newEntries = currentList.entries.toMutableList().apply {
                                if (_currentIndex?.second in indices) {
                                    this[_currentIndex?.second!!] =
                                        this[_currentIndex?.second!!].copy(
                                            media = this[_currentIndex?.second!!].media.copy(
                                                mediaListEntry = this[_currentIndex?.second!!].media.mediaListEntry?.copy(
                                                    score = score
                                                )
                                            )
                                        )
                                }
                            }
                            // Update the list with new entries
                            this[_currentIndex?.first!!] = currentList.copy(entries = newEntries)
                        }
                    }
                )
            )
        }
    }

    fun setScore10(score: Int) {
        _uiState.update { currentState ->
            currentState.copy(
                mangaList = currentState.mangaList?.copy(
                    lists = currentState.mangaList.lists.toMutableList().apply {
                        if (_currentIndex?.first in indices) {
                            // Get the current list at listIndex
                            val currentList = this[_currentIndex?.first!!]
                            // Create new entries list with updated entry
                            val newEntries = currentList.entries.toMutableList().apply {
                                if (_currentIndex?.second in indices) {
                                    this[_currentIndex?.second!!] =
                                        this[_currentIndex?.second!!].copy(
                                            media = this[_currentIndex?.second!!].media.copy(
                                                mediaListEntry = this[_currentIndex?.second!!].media.mediaListEntry?.copy(
                                                    score = score.toDouble()
                                                )
                                            )
                                        )
                                }
                            }
                            // Update the list with new entries
                            this[_currentIndex?.first!!] = currentList.copy(entries = newEntries)
                        }
                    }
                )
            )
        }
    }

    fun setScore5(score: Int) {
        _uiState.update { currentState ->
            currentState.copy(
                mangaList = currentState.mangaList?.copy(
                    lists = currentState.mangaList.lists.toMutableList().apply {
                        if (_currentIndex?.first in indices) {
                            // Get the current list at listIndex
                            val currentList = this[_currentIndex?.first!!]
                            // Create new entries list with updated entry
                            val newEntries = currentList.entries.toMutableList().apply {
                                if (_currentIndex?.second in indices) {
                                    this[_currentIndex?.second!!] =
                                        this[_currentIndex?.second!!].copy(
                                            media = this[_currentIndex?.second!!].media.copy(
                                                mediaListEntry = this[_currentIndex?.second!!].media.mediaListEntry?.copy(
                                                    score = score.toDouble()
                                                )
                                            )
                                        )
                                }
                            }
                            // Update the list with new entries
                            this[_currentIndex?.first!!] = currentList.copy(entries = newEntries)
                        }
                    }
                )
            )
        }
    }

    fun setScore3(score: Int) {
        _uiState.update { currentState ->
            currentState.copy(
                mangaList = currentState.mangaList?.copy(
                    lists = currentState.mangaList.lists.toMutableList().apply {
                        if (_currentIndex?.first in indices) {
                            // Get the current list at listIndex
                            val currentList = this[_currentIndex?.first!!]
                            // Create new entries list with updated entry
                            val newEntries = currentList.entries.toMutableList().apply {
                                if (_currentIndex?.second in indices) {
                                    this[_currentIndex?.second!!] =
                                        this[_currentIndex?.second!!].copy(
                                            media = this[_currentIndex?.second!!].media.copy(
                                                mediaListEntry = this[_currentIndex?.second!!].media.mediaListEntry?.copy(
                                                    score = score.toDouble()
                                                )
                                            )
                                        )
                                }
                            }
                            // Update the list with new entries
                            this[_currentIndex?.first!!] = currentList.copy(entries = newEntries)
                        }
                    }
                )
            )
        }
    }

    fun setHiddenFromStatusList(value: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                mangaList = currentState.mangaList?.copy(
                    lists = currentState.mangaList.lists.toMutableList().apply {
                        if (_currentIndex?.first in indices) {
                            // Get the current list at listIndex
                            val currentList = this[_currentIndex?.first!!]
                            // Create new entries list with updated entry
                            val newEntries = currentList.entries.toMutableList().apply {
                                if (_currentIndex?.second in indices) {
                                    this[_currentIndex?.second!!] =
                                        this[_currentIndex?.second!!].copy(
                                            media = this[_currentIndex?.second!!].media.copy(
                                                mediaListEntry = this[_currentIndex?.second!!].media.mediaListEntry?.copy(
                                                    hiddenFromStatusLists = value
                                                )
                                            )
                                        )
                                }
                            }
                            // Update the list with new entries
                            this[_currentIndex?.first!!] = currentList.copy(entries = newEntries)
                        }
                    }
                )
            )
        }
    }

    fun setPrivate(value: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                mangaList = currentState.mangaList?.copy(
                    lists = currentState.mangaList.lists.toMutableList().apply {
                        if (_currentIndex?.first in indices) {
                            // Get the current list at listIndex
                            val currentList = this[_currentIndex?.first!!]
                            // Create new entries list with updated entry
                            val newEntries = currentList.entries.toMutableList().apply {
                                if (_currentIndex?.second in indices) {
                                    this[_currentIndex?.second!!] =
                                        this[_currentIndex?.second!!].copy(
                                            media = this[_currentIndex?.second!!].media.copy(
                                                mediaListEntry = this[_currentIndex?.second!!].media.mediaListEntry?.copy(
                                                    private = value
                                                )
                                            )
                                        )
                                }
                            }
                            // Update the list with new entries
                            this[_currentIndex?.first!!] = currentList.copy(entries = newEntries)
                        }
                    }
                )
            )
        }
    }

    fun cancel() {
        _uiState.update { currentState ->
            currentState.copy(
                mangaList = currentState.mangaList?.copy(
                    lists = currentState.mangaList.lists.toMutableList().apply {
                        if (_currentIndex?.first in indices) {
                            // Get the current list at listIndex
                            val currentList = this[_currentIndex?.first!!]
                            // Create new entries list with updated entry
                            val newEntries = currentList.entries.toMutableList().apply {
                                if (_currentIndex?.second in indices) {
                                    this[_currentIndex?.second!!] =
                                        this[_currentIndex?.second!!].copy(
                                            media = this[_currentIndex?.second!!].media.copy(
                                                mediaListEntry = this[_currentIndex?.second!!].media.mediaListEntry?.copy(
                                                    status = status,
                                                    progress = progress,
                                                    progressVolumes = progressVolumes,
                                                    score = score,
                                                    repeat = repeat,
                                                    private = private,
                                                    hiddenFromStatusLists = hiddenFromStatusLists,
                                                    customLists = customLists,
                                                    startedAt = DateNullable(
                                                        day = completedAt?.day,
                                                        month = completedAt?.month,
                                                        year = completedAt?.year
                                                    ),
                                                    completedAt = DateNullable(
                                                        day = startedAt?.day,
                                                        month = startedAt?.month,
                                                        year = startedAt?.year
                                                    ),
                                                    createdAt = createdAt,
                                                    updatedAt = updatedAt
                                                )
                                            )
                                        )
                                }
                            }
                            // Update the list with new entries
                            this[_currentIndex?.first!!] = currentList.copy(entries = newEntries)
                        }
                    }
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
                val statusQuery =
                    if (_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.status != null) {
                        _uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.status!!
                    } else
                        MediaListStatus.PLANNING

                if (_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry == null || _uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.id == null) {
                    apolloClient.mutation(
                        SaveMediaListEntryMutation(
                            mediaId = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.id),
                            status = Optional.presentIfNotNull(statusQuery),
                            score = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.score),
                            progress = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.progress),
                            progressVolumes = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.progressVolumes),
                            repeat = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.repeat),
                            private = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.private),
                            hiddenFromStatusLists = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.hiddenFromStatusLists),
                            customLists = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.customLists?.let {
                                customListsMutate(
                                    it
                                )
                            }),
                            startedAt = Optional.presentIfNotNull(
                                FuzzyDateInput(
                                    day = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.startedAt?.day),
                                    month = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.startedAt?.month),
                                    year = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.startedAt?.year)
                                )
                            ),
                            completedAt = Optional.presentIfNotNull(
                                FuzzyDateInput(
                                    day = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.completedAt?.day),
                                    month = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.completedAt?.month),
                                    year = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.completedAt?.year),
                                )
                            )
                        )
                    ).execute().let { response ->
                        _uiState.update { currentState ->
                            currentState.copy(
                                mangaList = currentState.mangaList?.copy(
                                    lists = currentState.mangaList.lists.toMutableList().apply {
                                        if (_currentIndex?.first in indices) {
                                            // Get the current list at listIndex
                                            val currentList = this[_currentIndex?.first!!]
                                            // Create new entries list with updated entry
                                            val newEntries =
                                                currentList.entries.toMutableList().apply {
                                                    if (_currentIndex?.second in indices) {
                                                        this[_currentIndex?.second!!] =
                                                            this[_currentIndex?.second!!].copy(
                                                                media = this[_currentIndex?.second!!].media.copy(
                                                                    mediaListEntry = this[_currentIndex?.second!!].media.mediaListEntry?.copy(
                                                                        status = response.data?.SaveMediaListEntry?.status,
                                                                        progress = response.data?.SaveMediaListEntry?.progress,
                                                                        progressVolumes = response.data?.SaveMediaListEntry?.progressVolumes,
                                                                        score = response.data?.SaveMediaListEntry?.score,
                                                                        repeat = response.data?.SaveMediaListEntry?.repeat,
                                                                        private = response.data?.SaveMediaListEntry?.private,
                                                                        hiddenFromStatusLists = response.data?.SaveMediaListEntry?.hiddenFromStatusLists,
                                                                        customLists = parseMultiplePairs(
                                                                            response.data?.SaveMediaListEntry?.customLists
                                                                        ),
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
                                                                        updatedAt = response.data?.SaveMediaListEntry?.updatedAt
                                                                    )
                                                                )
                                                            )
                                                    }
                                                }
                                            // Update the list with new entries
                                            this[_currentIndex?.first!!] =
                                                currentList.copy(entries = newEntries)
                                        }
                                    }
                                )
                            )
                        }

                        progress = response.data?.SaveMediaListEntry?.progress
                        progressVolumes = response.data?.SaveMediaListEntry?.progressVolumes
                        status = response.data?.SaveMediaListEntry?.status
                        score = response.data?.SaveMediaListEntry?.score
                        repeat = response.data?.SaveMediaListEntry?.repeat
                        private = response.data?.SaveMediaListEntry?.private
                        hiddenFromStatusLists =
                            response.data?.SaveMediaListEntry?.hiddenFromStatusLists
                        customLists = response.data?.SaveMediaListEntry?.customLists?.let {
                            parseMultiplePairs(it)
                        }
                        startedAt = response.data?.SaveMediaListEntry?.startedAt.let {
                            MangaListCollectionQuery.StartedAt(
                                day = it?.day,
                                month = it?.month,
                                year = it?.year
                            )
                        }
                        completedAt = response.data?.SaveMediaListEntry?.completedAt.let {
                            MangaListCollectionQuery.CompletedAt(
                                day = it?.day,
                                month = it?.month,
                                year = it?.year
                            )
                        }
                        createdAt = response.data?.SaveMediaListEntry?.createdAt
                        updatedAt = response.data?.SaveMediaListEntry?.updatedAt

                    }
                } else {
                    apolloClient.mutation(
                        SaveMediaListEntryMutation(
                            saveMediaListEntryId = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.id),
                            status = Optional.presentIfNotNull(statusQuery),
                            score = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.score),
                            progress = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.progress),
                            progressVolumes = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.progressVolumes),
                            repeat = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.repeat),
                            private = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.private),
                            hiddenFromStatusLists = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.hiddenFromStatusLists),
                            customLists = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.customLists?.let {
                                customListsMutate(
                                    it
                                )
                            }),
                            startedAt = Optional.presentIfNotNull(
                                FuzzyDateInput(
                                    day = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.startedAt?.day),
                                    month = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.startedAt?.month),
                                    year = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.startedAt?.year)
                                )
                            ),
                            completedAt = Optional.presentIfNotNull(
                                FuzzyDateInput(
                                    day = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.completedAt?.day),
                                    month = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.completedAt?.month),
                                    year = Optional.presentIfNotNull(_uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.completedAt?.year),
                                )
                            )
                        )
                    ).execute().let { response ->
                        _uiState.update { currentState ->
                            currentState.copy(
                                mangaList = currentState.mangaList?.copy(
                                    lists = currentState.mangaList.lists.toMutableList().apply {
                                        if (_currentIndex?.first in indices) {
                                            // Get the current list at listIndex
                                            val currentList = this[_currentIndex?.first!!]
                                            // Create new entries list with updated entry
                                            val newEntries =
                                                currentList.entries.toMutableList().apply {
                                                    if (_currentIndex?.second in indices) {
                                                        this[_currentIndex?.second!!] =
                                                            this[_currentIndex?.second!!].copy(
                                                                media = this[_currentIndex?.second!!].media.copy(
                                                                    mediaListEntry = this[_currentIndex?.second!!].media.mediaListEntry?.copy(
                                                                        status = response.data?.SaveMediaListEntry?.status,
                                                                        progress = response.data?.SaveMediaListEntry?.progress,
                                                                        progressVolumes = response.data?.SaveMediaListEntry?.progressVolumes,
                                                                        score = response.data?.SaveMediaListEntry?.score,
                                                                        repeat = response.data?.SaveMediaListEntry?.repeat,
                                                                        private = response.data?.SaveMediaListEntry?.private,
                                                                        hiddenFromStatusLists = response.data?.SaveMediaListEntry?.hiddenFromStatusLists,
                                                                        customLists = parseMultiplePairs(
                                                                            response.data?.SaveMediaListEntry?.customLists
                                                                        ),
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
                                                                        updatedAt = response.data?.SaveMediaListEntry?.updatedAt
                                                                    )
                                                                )
                                                            )
                                                    }
                                                }
                                            // Update the list with new entries
                                            this[_currentIndex?.first!!] =
                                                currentList.copy(entries = newEntries)
                                        }
                                    }
                                )
                            )
                        }

                        progress = response.data?.SaveMediaListEntry?.progress
                        progressVolumes = response.data?.SaveMediaListEntry?.progressVolumes
                        status = response.data?.SaveMediaListEntry?.status
                        score = response.data?.SaveMediaListEntry?.score
                        repeat = response.data?.SaveMediaListEntry?.repeat
                        private = response.data?.SaveMediaListEntry?.private
                        hiddenFromStatusLists =
                            response.data?.SaveMediaListEntry?.hiddenFromStatusLists
                        customLists = response.data?.SaveMediaListEntry?.customLists?.let {
                            parseMultiplePairs(it)
                        }
                        startedAt = response.data?.SaveMediaListEntry?.startedAt.let {
                            MangaListCollectionQuery.StartedAt(
                                day = it?.day,
                                month = it?.month,
                                year = it?.year
                            )
                        }
                        completedAt = response.data?.SaveMediaListEntry?.completedAt.let {
                            MangaListCollectionQuery.CompletedAt(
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
                fetchMangaList()
            }
        }
    }


    fun changeVolumeProgress(progress: Int?, limit: Int?) {
        if (canChangeProgressTo(progress, limit)) {
            _uiState.update { currentState ->
                currentState.copy(
                    mangaList = currentState.mangaList?.copy(
                        lists = currentState.mangaList.lists.toMutableList().apply {
                            if (_currentIndex?.first in indices) {
                                // Get the current list at listIndex
                                val currentList = this[_currentIndex?.first!!]
                                // Create new entries list with updated entry
                                val newEntries = currentList.entries.toMutableList().apply {
                                    if (_currentIndex?.second in indices) {
                                        this[_currentIndex?.second!!] =
                                            this[_currentIndex?.second!!].copy(
                                                media = this[_currentIndex?.second!!].media.copy(
                                                    mediaListEntry = this[_currentIndex?.second!!].media.mediaListEntry?.copy(
                                                        progressVolumes = progress,
                                                    )
                                                )
                                            )
                                    }
                                }
                                // Update the list with new entries
                                this[_currentIndex?.first!!] =
                                    currentList.copy(entries = newEntries)
                            }
                        }
                    )
                )
            }
        }
    }

    fun delete() {
        val index = _currentIndex ?: return
        val entryId = _uiState.value.mangaList?.lists?.getOrNull(index.first)
            ?.entries?.getOrNull(index.second)?.media?.mediaListEntry?.id ?: return

        viewModelScope.launch {
            try {
                val response = apolloClient.mutation(
                    DeleteMediaMutation(deleteMediaListEntryId = Optional.present(entryId))
                ).execute()

                if (response.data?.DeleteMediaListEntry?.deleted == true) {
                    // The same entry can appear in its status list and in custom lists, so drop it everywhere.
                    _uiState.update { currentState ->
                        currentState.copy(
                            mangaList = currentState.mangaList?.copy(
                                lists = currentState.mangaList.lists.map { list ->
                                    list.copy(entries = list.entries.filterNot { it.media.mediaListEntry?.id == entryId })
                                }
                            )
                        )
                    }
                    _currentIndex = null
                }
            } catch (e: Exception) {
                println(e.localizedMessage)
            } finally {
                savingState.value = false
            }
        }
    }

    fun changeCustomListEntry(s: String, value: Boolean) {

        _uiState.update { currentState ->
            currentState.copy(
                mangaList = currentState.mangaList?.copy(
                    lists = currentState.mangaList.lists.toMutableList().apply {
                        if (_currentIndex?.first in indices) {
                            // Get the current list at listIndex
                            val currentList = this[_currentIndex?.first!!]
                            // Create new entries list with updated entry
                            val newEntries =
                                currentList.entries.toMutableList().apply {
                                    if (_currentIndex?.second in indices) {
                                        this[_currentIndex?.second!!] =
                                            this[_currentIndex?.second!!].copy(
                                                media = this[_currentIndex?.second!!].media.copy(
                                                    mediaListEntry = this[_currentIndex?.second!!].media.mediaListEntry?.copy(
                                                        customLists = _uiState.value.mangaList?.lists[_currentIndex?.first!!]?.entries[_currentIndex?.second!!]?.media?.mediaListEntry?.customLists?.map { list ->
                                                            NameBooleanPair(
                                                                list.name,
                                                                if (list.name == s) value else list.value
                                                            )
                                                        }
                                                    )
                                                )
                                            )
                                    }
                                }
                            // Update the list with new entries
                            this[_currentIndex?.first!!] =
                                currentList.copy(entries = newEntries)
                        }
                    }
                )
            )
        }
    }
}


class MangaListViewModelFactory(private val apolloClient: ApolloClient, private val user: Flow<User>) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MangaListViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MangaListViewModel(apolloClient, user) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
