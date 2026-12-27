package com.example.myani.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.apollo.cache.normalized.FetchPolicy
import com.apollographql.apollo.cache.normalized.fetchPolicy
import com.example.GetGenreAndTagsQuery
import com.example.SearchAnimeQuery
import com.example.SearchCharacterQuery
import com.example.SearchStudioQuery
import com.example.SearchStuffQuery
import com.example.SearchUserQuery
import com.example.myani.data.response.CharacterImage
import com.example.myani.data.response.CharacterName
import com.example.myani.data.response.CharacterNode
import com.example.myani.data.response.Media
import com.example.myani.data.response.Staff
import com.example.myani.data.response.StaffName
import com.example.myani.data.response.UserSearchCard
import com.example.myani.helper.parseMultiplePairs
import com.example.type.CharacterSort
import com.example.type.MediaFormat
import com.example.type.MediaSeason
import com.example.type.MediaSort
import com.example.type.MediaStatus
import com.example.type.MediaType
import com.example.type.StaffSort
import com.example.type.StudioSort
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class SearchViewModel @Inject constructor(private val apolloClient: ApolloClient) : ViewModel() {

    private val _searchString = MutableStateFlow<String>("")
    val searchString = _searchString.asStateFlow()

    private val _mediaSearchResults = MutableStateFlow<List<Media>>(emptyList())
    val mediaSearchResults: StateFlow<List<Media>> = _mediaSearchResults.asStateFlow()
    private val _characterSearchResults = MutableStateFlow<List<CharacterNode>>(emptyList())
    val characterSearchResults: StateFlow<List<CharacterNode>> =
        _characterSearchResults.asStateFlow()
    private val _staffSearchResults = MutableStateFlow<List<Staff>>(emptyList())
    val staffSearchResults: StateFlow<List<Staff>> = _staffSearchResults.asStateFlow()

    private val _studioResults = MutableStateFlow<List<SearchStudioQuery.Studio>>(emptyList())
    val studioResults = _studioResults.asStateFlow()
    private val _searchFailed = MutableStateFlow(false)
    val searchFailed = _searchFailed.asStateFlow()
    private var searchJob: Job? = null

    private val _userSearchResults = MutableStateFlow<List<UserSearchCard>>(emptyList())

    val userSearchResults: StateFlow<List<UserSearchCard>> = _userSearchResults.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val year = Instant.now().atZone(ZoneId.systemDefault()).year

    // Filter options
    val seasonYears = (year + 2 downTo 1917).map { it.toString() }
    val seasons = listOf("WINTER", "SPRING", "SUMMER", "FALL")
    val types = listOf("ANIME", "MANGA", "CHARACTER", "STAFF", "STUDIO", "USER")
    val formats = listOf("TV", "TV_SHORT", "MOVIE", "OVA", "SPECIAL", "ONA", "MUSIC")
    val formatsManga = listOf("MANGA", "NOVEL", "ONE_SHOT")
    val genres = listOf(
        "Action",
        "Adventure",
        "Comedy",
        "Drama",
        "Ecchi",
        "Fantasy",
        ADULT_GENRE,
        "Horror",
        "Mahou Shoujo",
        "Mecha",
        "Music",
        "Mystery",
        "Psychological",
        "Romance",
        "Sci-Fi",
        "Slice of Life",
        "Sports",
        "Supernatural",
        "Thriller"
    )
    val countries = listOf("Japan", "South Korea", "China", "Taiwan") // Add more as needed
    val statuses = listOf("FINISHED", "RELEASING", "NOT_YET_RELEASED", "CANCELLED", "HIATUS")

    // Filter state
    private val _selectedSeasonYear = MutableStateFlow<String?>(null)
    private val _selectedSeason = MutableStateFlow<String?>(null)
    private val _selectedType = MutableStateFlow<String?>("ANIME")
    private val _selectedFormat = MutableStateFlow<String?>(null)
    private val _isAdult = MutableStateFlow(false)
    private val _selectedGenre = MutableStateFlow<List<String>?>(null)
    private val _selectedTag = MutableStateFlow<List<String>?>(null)
    private val _isOnMyList = MutableStateFlow(false)
    private val _selectedCountry = MutableStateFlow<String?>(null)
    private val _selectedStatus = MutableStateFlow<String?>(null)

    // Sort state
    private val _currentSortOption = MutableStateFlow("Matching")
    val currentSortOption: StateFlow<String> = _currentSortOption.asStateFlow()

    val selectedSeasonYear: StateFlow<String?> = _selectedSeasonYear.asStateFlow()
    val selectedSeason: StateFlow<String?> = _selectedSeason.asStateFlow()
    val selectedType: StateFlow<String?> = _selectedType.asStateFlow()
    val selectedFormat: StateFlow<String?> = _selectedFormat.asStateFlow()
    val selectedGenre: StateFlow<List<String>?> = _selectedGenre.asStateFlow()
    val selectedTag: StateFlow<List<String>?> = _selectedTag.asStateFlow()
    val selectedCountry: StateFlow<String?> = _selectedCountry.asStateFlow()
    val selectedStatus: StateFlow<String?> = _selectedStatus.asStateFlow()

    val isAdult: StateFlow<Boolean> = _isAdult.asStateFlow()
    val isOnMyList: StateFlow<Boolean> = _isOnMyList.asStateFlow()

    /** The term behind the results on screen, which can lag behind the text field. Blank means browsing. */
    private val _activeQuery = MutableStateFlow("")
    val activeQuery: StateFlow<String> = _activeQuery.asStateFlow()

    private val _currentPage = MutableStateFlow(1)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    private val _hasNextPage = MutableStateFlow(false)
    val hasNextPage: StateFlow<Boolean> = _hasNextPage.asStateFlow()

    private val _isLoadingMore = MutableStateFlow(false)
    val isLoadingMore: StateFlow<Boolean> = _isLoadingMore.asStateFlow()

    // Full AniList tag catalogue, loaded once and used by the tag picker.
    private val _availableTags = MutableStateFlow<List<FilterTag>>(emptyList())
    val availableTags: StateFlow<List<FilterTag>> = _availableTags.asStateFlow()

    fun loadFilterOptions() {
        if (_availableTags.value.isNotEmpty()) return
        viewModelScope.launch {
            try {
                val response = apolloClient.query(GetGenreAndTagsQuery())
                    .fetchPolicy(FetchPolicy.CacheFirst)
                    .execute()
                val tags = response.data?.MediaTagCollection
                    ?.filterNotNull()
                    ?.map {
                        FilterTag(
                            name = it.name,
                            category = it.category ?: "Other",
                            isAdult = it.isAdult ?: false,
                            isSpoiler = it.isGeneralSpoiler ?: false
                        )
                    }
                    ?.sortedWith(compareBy({ it.category }, { it.name }))
                    ?: emptyList()
                _availableTags.value = tags
            } catch (_: Exception) {
                // Leave the list empty; the picker shows a retry-friendly empty state.
            }
        }
    }

    fun performSearchResetPage(search: String, debounce: Boolean = false) {
        searchJob?.cancel()
        _hasNextPage.value = false
        _searchFailed.value = false
        _studioResults.value = emptyList()
        _currentPage.value = 1
        _mediaSearchResults.value = emptyList()
        _characterSearchResults.value = emptyList()
        _staffSearchResults.value = emptyList()
        _userSearchResults.value = emptyList()
        _activeQuery.value = search.trim()
        if (_selectedType.value == "USER" && _activeQuery.value.isEmpty()) {
            // AniList has no popularity order for users, so there is nothing to browse.
            _isLoading.value = false
            _isLoadingMore.value = false
            return
        }
        performSearch(_activeQuery.value, debounce)
    }

    /** Fills the screen on first open, unless a genre or tag link has already started a search. */
    fun loadInitialResults(search: String) {
        if (searchJob == null) performSearchResetPage(search)
    }

    private fun performSearch(query: String, debounce: Boolean = false) {
        val page = _currentPage.value
        _searchFailed.value = false
        _isLoadingMore.value = page > 1
        _isLoading.value = page == 1
        searchJob = viewModelScope.launch {
            if (debounce) delay(300)
            when (_selectedType.value) {
                "STUDIO" -> {
                    try {
                        val response = apolloClient.query(studioSearchQuery(query, page)).execute()
                        ensureActive()
                        val result = checkNotNull(response.data?.Page)
                        val studios = checkNotNull(result.studios).filterNotNull()
                        _studioResults.value = (_studioResults.value + studios).distinctBy { it.id }
                        _hasNextPage.value = result.pageInfo?.hasNextPage == true
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        ensureActive()
                        onPageFailed(page)
                    }
                }

                "ANIME", "MANGA" -> {
                    try {
                        lateinit var response: com.apollographql.apollo.api.ApolloResponse<SearchAnimeQuery.Data>

                        //I know this looks dumb. Planning to change in the future
                        when (query) {
                            "" -> {
                                when (_isOnMyList.value) {
                                    true -> {
                                        response = apolloClient.query(
                                            SearchAnimeQuery(
                                                search = Optional.absent(),
                                                type = Optional.presentIfNotNull(_selectedType.value?.let {
                                                    MediaType.safeValue(
                                                        it
                                                    )
                                                }),
                                                season = Optional.presentIfNotNull(_selectedSeason.value?.let {
                                                    MediaSeason.safeValue(
                                                        it
                                                    )
                                                }),
                                                seasonYear = Optional.presentIfNotNull(
                                                    _selectedSeasonYear.value?.toIntOrNull()
                                                ),
                                                format = Optional.presentIfNotNull(_selectedFormat.value?.let {
                                                    MediaFormat.safeValue(
                                                        it
                                                    )
                                                }),
                                                isAdult = Optional.presentIfNotNull(_isAdult.value),
                                                genreIn = Optional.presentIfNotNull(_selectedGenre.value),
                                                tagIn = Optional.presentIfNotNull(_selectedTag.value),
                                                status = Optional.presentIfNotNull(_selectedStatus.value?.let {
                                                    MediaStatus.safeValue(
                                                        it
                                                    )
                                                }),
                                                countryOfOrigin = Optional.presentIfNotNull(
                                                    _selectedCountry.value
                                                ),
                                                sort = Optional.presentIfNotNull(
                                                    listOf(
                                                        mediaSearchSort(_currentSortOption.value, query)
                                                    )
                                                ),
                                                perPage = Optional.present(50),
                                                page = Optional.present(_currentPage.value),
                                                onList = Optional.presentIfNotNull(_isOnMyList.value)
                                            )
                                        ).execute()
                                    }

                                    false -> {
                                        response = apolloClient.query(
                                            SearchAnimeQuery(
                                                search = Optional.absent(),
                                                type = Optional.presentIfNotNull(_selectedType.value?.let {
                                                    MediaType.safeValue(
                                                        it
                                                    )
                                                }),
                                                season = Optional.presentIfNotNull(_selectedSeason.value?.let {
                                                    MediaSeason.safeValue(
                                                        it
                                                    )
                                                }),
                                                seasonYear = Optional.presentIfNotNull(
                                                    _selectedSeasonYear.value?.toIntOrNull()
                                                ),
                                                format = Optional.presentIfNotNull(_selectedFormat.value?.let {
                                                    MediaFormat.safeValue(
                                                        it
                                                    )
                                                }),
                                                isAdult = Optional.presentIfNotNull(_isAdult.value),
                                                genreIn = Optional.presentIfNotNull(_selectedGenre.value),
                                                tagIn = Optional.presentIfNotNull(_selectedTag.value),
                                                status = Optional.presentIfNotNull(_selectedStatus.value?.let {
                                                    MediaStatus.safeValue(
                                                        it
                                                    )
                                                }),
                                                countryOfOrigin = Optional.presentIfNotNull(
                                                    _selectedCountry.value
                                                ),
                                                sort = Optional.presentIfNotNull(
                                                    listOf(
                                                        mediaSearchSort(_currentSortOption.value, query)
                                                    )
                                                ),
                                                perPage = Optional.present(50),
                                                page = Optional.present(_currentPage.value),
                                            )
                                        ).execute()
                                    }

                                }
                            }

                            else -> {
                                when (_isOnMyList.value) {
                                    true -> {
                                        response = apolloClient.query(
                                            SearchAnimeQuery(
                                                search = Optional.presentIfNotNull(query),
                                                type = Optional.presentIfNotNull(_selectedType.value?.let {
                                                    MediaType.safeValue(
                                                        it
                                                    )
                                                }),
                                                season = Optional.presentIfNotNull(_selectedSeason.value?.let {
                                                    MediaSeason.safeValue(
                                                        it
                                                    )
                                                }),
                                                seasonYear = Optional.presentIfNotNull(
                                                    _selectedSeasonYear.value?.toIntOrNull()
                                                ),
                                                format = Optional.presentIfNotNull(_selectedFormat.value?.let {
                                                    MediaFormat.safeValue(
                                                        it
                                                    )
                                                }),
                                                isAdult = Optional.presentIfNotNull(_isAdult.value),
                                                genreIn = Optional.presentIfNotNull(_selectedGenre.value),
                                                tagIn = Optional.presentIfNotNull(_selectedTag.value),
                                                status = Optional.presentIfNotNull(_selectedStatus.value?.let {
                                                    MediaStatus.safeValue(
                                                        it
                                                    )
                                                }),
                                                countryOfOrigin = Optional.presentIfNotNull(
                                                    _selectedCountry.value
                                                ),
                                                sort = Optional.presentIfNotNull(
                                                    listOf(
                                                        mediaSearchSort(_currentSortOption.value, query)
                                                    )
                                                ),
                                                perPage = Optional.present(50),
                                                page = Optional.present(_currentPage.value),
                                                onList = Optional.presentIfNotNull(_isOnMyList.value)
                                            )
                                        ).execute()
                                    }

                                    false -> {
                                        response = apolloClient.query(
                                            SearchAnimeQuery(
                                                search = Optional.presentIfNotNull(query),
                                                type = Optional.presentIfNotNull(_selectedType.value?.let {
                                                    MediaType.safeValue(
                                                        it
                                                    )
                                                }),
                                                season = Optional.presentIfNotNull(_selectedSeason.value?.let {
                                                    MediaSeason.safeValue(
                                                        it
                                                    )
                                                }),
                                                seasonYear = Optional.presentIfNotNull(
                                                    _selectedSeasonYear.value?.toIntOrNull()
                                                ),
                                                format = Optional.presentIfNotNull(_selectedFormat.value?.let {
                                                    MediaFormat.safeValue(
                                                        it
                                                    )
                                                }),
                                                isAdult = Optional.presentIfNotNull(_isAdult.value),
                                                genreIn = Optional.presentIfNotNull(_selectedGenre.value),
                                                tagIn = Optional.presentIfNotNull(_selectedTag.value),
                                                status = Optional.presentIfNotNull(_selectedStatus.value?.let {
                                                    MediaStatus.safeValue(
                                                        it
                                                    )
                                                }),
                                                countryOfOrigin = Optional.presentIfNotNull(
                                                    _selectedCountry.value
                                                ),
                                                sort = Optional.presentIfNotNull(
                                                    listOf(
                                                        mediaSearchSort(_currentSortOption.value, query)
                                                    )
                                                ),
                                                perPage = Optional.present(50),
                                                page = Optional.present(_currentPage.value),
                                            )
                                        ).execute()
                                    }
                                }
                            }
                        }

                        ensureActive()
                        _hasNextPage.value = checkNotNull(response.data?.Page).pageInfo?.hasNextPage == true

                        val animeList = response.data?.Page?.media?.filterNotNull()?.map { media ->
                            Media(
                                id = media.id,
                                format = media.format.toString(),
                                title = com.example.myani.data.response.Title(
                                    romaji = media.title?.romaji ?: "",
                                    english = media.title?.english ?: "",
                                    native = media.title?.native ?: "",
                                    userPreferred = media.title?.userPreferred ?: ""
                                ),
                                genres = media.genres?.filterNotNull() ?: emptyList(),
                                averageScore = media.averageScore ?: 0,
                                coverImage = com.example.myani.data.response.CoverImage(
                                    large = media.coverImage?.large ?: "",
                                    medium = media.coverImage?.medium ?: "",
                                    color = media.coverImage?.color ?: "",
                                    extraLarge = media.coverImage?.extraLarge ?: ""
                                ),
                                isAdult = media.isAdult ?: false,
                                episodes = media.episodes ?: 0,
                                bannerImage = media.bannerImage ?: "",
                                nextAiringEpisode = com.example.myani.data.response.NextAiringEpisode(
                                    airingAt = media.nextAiringEpisode?.airingAt ?: 0,
                                    episode = media.nextAiringEpisode?.episode ?: 0,
                                    timeUntilAiring = media.nextAiringEpisode?.timeUntilAiring ?: 0
                                ),
                                isFavourite = media.isFavourite,
                                isFavouriteBlocked = media.isFavouriteBlocked,
                                status = media.status.toString(),
                                mediaListEntry = com.example.myani.data.response.MediaListEntry(
                                    id = media.id,
                                    status = media.mediaListEntry?.status,
                                    score = media.mediaListEntry?.score ?: 0.0,
                                    progress = media.mediaListEntry?.progress ?: 0,
                                    progressVolumes = media.mediaListEntry?.progressVolumes ?: 0,
                                    repeat = media.mediaListEntry?.repeat ?: 0,
                                    private = media.mediaListEntry?.private ?: false,
                                    hiddenFromStatusLists = media.mediaListEntry?.hiddenFromStatusLists
                                        ?: false,
                                    customLists = parseMultiplePairs(media.mediaListEntry?.customLists),
                                    startedAt = com.example.myani.data.response.DateNullable(
                                        day = media.mediaListEntry?.startedAt?.day,
                                        month = media.mediaListEntry?.startedAt?.month,
                                        year = media.mediaListEntry?.startedAt?.year
                                    ),
                                    completedAt = com.example.myani.data.response.DateNullable(
                                        day = media.mediaListEntry?.completedAt?.day,
                                        month = media.mediaListEntry?.completedAt?.month,
                                        year = media.mediaListEntry?.completedAt?.year
                                    ),
                                    updatedAt = media.mediaListEntry?.updatedAt ?: 0,
                                    createdAt = media.mediaListEntry?.createdAt ?: 0,
                                    mediaId = media.id,
                                    userId = media.mediaListEntry?.userId ?: 0
                                ),
                                meanScore = media.meanScore ?: 0
                            )
                        } ?: emptyList()

                        _mediaSearchResults.value += animeList
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        ensureActive()
                        onPageFailed(page)
                    }
                }

                "CHARACTER" -> {
                    try {
                        val response: com.apollographql.apollo.api.ApolloResponse<SearchCharacterQuery.Data> =
                            apolloClient.query(
                                characterSearchQuery(query, page)
                            ).execute()

                        ensureActive()
                        _hasNextPage.value = checkNotNull(response.data?.Page).pageInfo?.hasNextPage == true

                        val list = response.data?.Page?.characters?.filterNotNull()?.map {
                            CharacterNode(
                                name = CharacterName(
                                    full = it.name?.full ?: "",
                                    native = it.name?.native ?: "",
                                    userPreferred = it.name?.userPreferred ?: ""
                                ),
                                id = it.id,
                                age = it.age.toString(),
                                description = it.description.toString(),
                                gender = it.gender.toString(),
                                favourites = it.favourites ?: 0,
                                image = CharacterImage(
                                    large = it.image?.large ?: "",
                                    medium = it.image?.medium ?: ""
                                ),
                                isFavourite = it.isFavourite,
                            )
                        } ?: emptyList()

                        _characterSearchResults.value += list
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        ensureActive()
                        onPageFailed(page)
                    }
                }

                "STAFF" -> {
                    try {
                        val response: com.apollographql.apollo.api.ApolloResponse<SearchStuffQuery.Data> =
                            apolloClient.query(
                                staffSearchQuery(query, page)
                            ).execute()

                        ensureActive()
                        _hasNextPage.value = checkNotNull(response.data?.Page).pageInfo?.hasNextPage == true

                        val list = response.data?.Page?.staff?.filterNotNull()?.map {
                            Staff(
                                id = it.id,
                                image = CharacterImage(
                                    large = it.image?.large ?: "",
                                    medium = it.image?.medium ?: ""
                                ),
                                isFavourite = it.isFavourite,
                                name = StaffName(
                                    full = it.name?.full ?: "",
                                    native = it.name?.native ?: "",
                                    userPreferred = it.name?.userPreferred ?: "",
                                    first = it.name?.first ?: "",
                                    middle = it.name?.middle ?: "",
                                    last = it.name?.last ?: "",
                                    alternative = (it.name?.alternative ?: "").toString()
                                ),
                                favourites = it.favourites ?: 0,
                            )
                        }

                        _staffSearchResults.value += list ?: emptyList()

                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        ensureActive()
                        onPageFailed(page)
                    }
                }

                "USER" -> {
                    try {
                        val response: com.apollographql.apollo.api.ApolloResponse<SearchUserQuery.Data> =
                            apolloClient.query(
                                SearchUserQuery(
                                    search = Optional.presentIfNotNull(query),
                                    page = Optional.present(_currentPage.value),
                                    perPage = Optional.present(50)
                                )
                            ).execute()

                        ensureActive()
                        _hasNextPage.value = checkNotNull(response.data?.Page).pageInfo?.hasNextPage == true

                        val list = response.data?.Page?.users?.filterNotNull()?.map {
                            UserSearchCard(
                                id = it.id,
                                avatar = CharacterImage(
                                    large = it.avatar?.large ?: "",
                                    medium = it.avatar?.medium ?: ""
                                ),
                                name = it.name,
                                isFollowing = it.isFollowing
                            )
                        }

                        _userSearchResults.value += list ?: emptyList()

                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        ensureActive()
                        onPageFailed(page)
                    }
                }
            }
            ensureActive()
            _isLoading.value = false
            _isLoadingMore.value = false
        }
    }

    /** Keeps the loaded rows and steps back a page, so [loadNextPage] requests the same one again. */
    private fun onPageFailed(page: Int) {
        _searchFailed.value = true
        if (page > 1) _currentPage.value = page - 1
    }

    fun retry() {
        if (_isLoading.value || _isLoadingMore.value) return
        // Loaded rows with a next page mean that page is what failed.
        if (_hasNextPage.value) loadNextPage() else performSearchResetPage(_activeQuery.value)
    }

    fun resetFilters(search: String = "") {
        _selectedSeasonYear.value = null
        _selectedSeason.value = null
        _selectedFormat.value = null
        _isAdult.value = false
        _selectedGenre.value = null
        _selectedTag.value = null
        _isOnMyList.value = false
        _selectedCountry.value = null
        _selectedStatus.value = null
        performSearchResetPage(search)
    }

    fun setSeasonYear(year: String) {
        _selectedSeasonYear.value = year
    }

    fun setSeason(season: String) {
        _selectedSeason.value = season
    }

    fun setType(type: String, searchQuery: String = "") {
        _selectedType.value = type
        performSearchResetPage(searchQuery)
    }

    fun setFormat(format: String) {
        _selectedFormat.value = format
    }

    fun resetFormat() {
        _selectedFormat.value = null
    }

    fun setAdult(isAdult: Boolean) {
        _isAdult.value = isAdult
        if (!isAdult && _selectedGenre.value?.contains(ADULT_GENRE) == true) {
            _selectedGenre.value = _selectedGenre.value.orEmpty().minus(ADULT_GENRE).ifEmpty { null }
        }
    }

    fun setGenre(genre: List<String>?) {
        _selectedGenre.value = genre
    }

    fun setTag(tag: List<String>?) {
        _selectedTag.value = tag
    }

    fun toggleGenre(genre: String) {
        val current = _selectedGenre.value.orEmpty()
        val next = if (genre in current) current - genre else current + genre
        _selectedGenre.value = next.ifEmpty { null }
    }

    fun toggleTag(tag: String) {
        val current = _selectedTag.value.orEmpty()
        val next = if (tag in current) current - tag else current + tag
        _selectedTag.value = next.ifEmpty { null }
    }

    fun setOnMyList(isOnMyList: Boolean) {
        _isOnMyList.value = isOnMyList
    }

    fun setCountry(country: String) {
        _selectedCountry.value = country
    }

    fun setStatus(status: String) {
        _selectedStatus.value = status
    }

    fun setSortOption(option: String) {
        _currentSortOption.value = option
        performSearchResetPage(_activeQuery.value)
    }

    fun setSortOption2(option: String) {
        _currentSortOption.value = option
    }

    fun applyFilters() {
        performSearchResetPage(_activeQuery.value)
    }

    private fun MediaType.Companion.safeValue(value: String): MediaType? =
        MediaType.entries.find { it.name == value }

    private fun MediaSeason.Companion.safeValue(value: String): MediaSeason? =
        MediaSeason.entries.find { it.name == value }

    private fun MediaFormat.Companion.safeValue(value: String): MediaFormat? =
        MediaFormat.entries.find { it.name == value }

    private fun MediaStatus.Companion.safeValue(value: String): MediaStatus? =
        MediaStatus.entries.find { it.name == value }

    fun deleteGenre(genre: String) {
        _selectedGenre.value = _selectedGenre.value?.filter { it != genre }
        if (_selectedGenre.value?.isEmpty() == true) {
            _selectedGenre.value = null
        }
    }

    fun resetGenres() {
        val emptyList = emptyList<String>()
        _selectedGenre.value = emptyList
    }

    fun deleteTag(tag: String) {
        _selectedTag.value = _selectedTag.value?.filter { it != tag }
        if (_selectedTag.value?.isEmpty() == true) {
            _selectedTag.value = null
        }
    }

    fun resetTags() {
        _selectedTag.value = null
    }

    fun loadNextPage() {
        if (_hasNextPage.value && !_isLoadingMore.value && !_isLoading.value) {
            _currentPage.value++
            performSearch(_activeQuery.value)
        }
    }
}

/** Without a term there is nothing to match, so the default order becomes the most popular titles. */
internal fun mediaSearchSort(option: String, query: String): MediaSort = when (option) {
    "Score" -> MediaSort.SCORE_DESC
    "Popularity" -> MediaSort.POPULARITY_DESC
    "Trending" -> MediaSort.TRENDING_DESC
    "Just Updated" -> MediaSort.UPDATED_AT_DESC
    "Favorites" -> MediaSort.FAVOURITES_DESC
    else -> if (query.isBlank()) MediaSort.POPULARITY_DESC else MediaSort.SEARCH_MATCH
}

internal fun characterSearchQuery(input: String, page: Int): SearchCharacterQuery {
    val term = input.trim().ifBlank { null }
    return SearchCharacterQuery(
        search = Optional.presentIfNotNull(term),
        sort = Optional.present(
            listOf(if (term == null) CharacterSort.FAVOURITES_DESC else CharacterSort.SEARCH_MATCH)
        ),
        page = Optional.present(page),
        perPage = Optional.present(50)
    )
}

internal fun staffSearchQuery(input: String, page: Int): SearchStuffQuery {
    val term = input.trim().ifBlank { null }
    return SearchStuffQuery(
        search = Optional.presentIfNotNull(term),
        sort = Optional.present(
            listOf(if (term == null) StaffSort.FAVOURITES_DESC else StaffSort.SEARCH_MATCH)
        ),
        page = Optional.present(page),
        perPage = Optional.present(50)
    )
}

internal fun studioSearchQuery(input: String, page: Int): SearchStudioQuery {
    val term = input.trim().ifBlank { null }
    return SearchStudioQuery(
        search = Optional.presentIfNotNull(term),
        sort = listOf(if (term == null) StudioSort.FAVOURITES_DESC else StudioSort.SEARCH_MATCH),
        page = page
    )
}

data class FilterTag(
    val name: String,
    val category: String,
    val isAdult: Boolean,
    val isSpoiler: Boolean,
)

class SearchViewModelFactory(private val apolloClient: ApolloClient) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SearchViewModel::class.java)) {
            return SearchViewModel(apolloClient) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

/** The one genre that only 18+ titles have. */
internal const val ADULT_GENRE = "Hentai"
