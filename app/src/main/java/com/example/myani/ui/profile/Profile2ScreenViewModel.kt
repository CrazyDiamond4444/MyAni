package com.example.myani.ui.profile

import com.apollographql.apollo.cache.normalized.FetchPolicy
import com.apollographql.apollo.cache.normalized.fetchPolicy
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.FollowerQuery
import com.example.FollowingQuery
import com.example.ToggleFollowMutation
import com.example.UserInformationQuery
import com.example.myani.data.converter.convert
import com.example.myani.data.network.failureMessage
import com.example.myani.data.response.AnimeFavorites
import com.example.myani.data.response.CharacterFavorites
import com.example.myani.data.response.CharacterImage
import com.example.myani.data.response.CharacterName
import com.example.myani.data.response.CharacterNode
import com.example.myani.data.response.Favorites
import com.example.myani.data.response.Followers
import com.example.myani.data.response.MangaFavorites
import com.example.myani.data.response.Options
import com.example.myani.data.response.PreviousName
import com.example.myani.data.response.StaffFavorites
import com.example.myani.data.response.StaffFavoritesNode
import com.example.myani.data.response.ViewerDetails
import com.example.myani.helper.parseMultiplePairs
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class Profile2UIState(
    val viewer: ViewerDetails? = null,
    val isLoading: Boolean = false,
    val isTogglingFollow: Boolean = false,
    val error: String? = null,
    val loadingFavorites: Set<FavoriteCategory> = emptySet()
)

data class Followers2UIState(
    var followers: Followers? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class Profile2ScreenViewModel(
    private val apolloClient: ApolloClient
): ViewModel() {
    private val _uiState = MutableStateFlow(Profile2UIState())
    val uiState: StateFlow<Profile2UIState> = _uiState.asStateFlow()

    private val _followers = MutableStateFlow(Followers2UIState())
    val followers: StateFlow<Followers2UIState> = _followers.asStateFlow()

    private val _following = MutableStateFlow(Followers2UIState())
    val following: StateFlow<Followers2UIState> = _following.asStateFlow()

    fun fetchUserInformation(userId: Int) {
        if (_uiState.value.viewer == null && !_uiState.value.isLoading) {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                viewModelScope.launch {
                    apolloClient.query(UserInformationQuery(userId = Optional.presentIfNotNull(userId))).fetchPolicy(FetchPolicy.CacheFirst).execute().let { response ->
                        if (response.data?.User == null) {
                            _uiState.update { it.copy(error = response.failureMessage(), isLoading = false) }
                            return@launch
                        }
                        _uiState.update {
                            it.copy(
                                viewer = ViewerDetails(
                                    avatar = CharacterImage(
                                        large = response.data?.User?.avatar?.large ?: "",
                                        medium = response.data?.User?.avatar?.medium ?: ""
                                    ),
                                    about = response.data?.User?.about,
                                    bannerImage = response.data?.User?.bannerImage,
                                    createdAt = response.data?.User?.createdAt,
                                    favourites = Favorites(
                                        animeFavorites = AnimeFavorites(
                                            nodes = response.data?.User?.favourites?.anime?.nodes?.map {
                                                com.example.myani.data.response.Media(
                                                    id = it?.id ?: 0,
                                                    title = com.example.myani.data.response.Title(
                                                        romaji = it?.title?.romaji ?: "",
                                                        english = it?.title?.english ?: "",
                                                        native = it?.title?.native ?: "",
                                                        userPreferred = it?.title?.userPreferred ?: ""
                                                    ),
                                                    coverImage = com.example.myani.data.response.CoverImage(
                                                        extraLarge = it?.coverImage?.extraLarge ?: "",
                                                        large = it?.coverImage?.large ?: "",
                                                        medium = it?.coverImage?.medium ?: "",
                                                        color = it?.coverImage?.color ?: ""
                                                    ),
                                                    averageScore = it?.averageScore ?: 0,
                                                    isAdult = it?.isAdult == true,
                                                    bannerImage = it?.bannerImage ?: "",
                                                    status = it?.status?.rawValue.toString(),
                                                    genres = it?.genres?.filterNotNull() ?: listOf(),
                                                    episodes = it?.episodes ?: 0,
                                                    isFavourite = it?.isFavourite == true,
                                                    isFavouriteBlocked = it?.isFavouriteBlocked == true,
                                                    mediaListEntry = com.example.myani.data.response.MediaListEntry(
                                                        id = it?.mediaListEntry?.id,
                                                        mediaId = it?.mediaListEntry?.mediaId,
                                                        userId = it?.mediaListEntry?.userId,
                                                        status = it?.mediaListEntry?.status,
                                                        score = it?.mediaListEntry?.score,
                                                        progress = it?.mediaListEntry?.progress,
                                                        progressVolumes = it?.mediaListEntry?.progressVolumes,
                                                        repeat = it?.mediaListEntry?.repeat,
                                                        private = it?.mediaListEntry?.private,
                                                        hiddenFromStatusLists = it?.mediaListEntry?.hiddenFromStatusLists,
                                                        customLists = parseMultiplePairs(it?.mediaListEntry?.customLists),
                                                        startedAt = com.example.myani.data.response.DateNullable(
                                                            day = it?.mediaListEntry?.startedAt?.day,
                                                            month = it?.mediaListEntry?.startedAt?.month,
                                                            year = it?.mediaListEntry?.startedAt?.year
                                                        ),
                                                        completedAt = com.example.myani.data.response.DateNullable(
                                                            day = it?.mediaListEntry?.completedAt?.day,
                                                            month = it?.mediaListEntry?.completedAt?.month,
                                                            year = it?.mediaListEntry?.completedAt?.year
                                                        ),
                                                        updatedAt = it?.mediaListEntry?.updatedAt,
                                                        createdAt = it?.mediaListEntry?.createdAt,
                                                    ),
                                                    meanScore = it?.meanScore ?: 0,
                                                    nextAiringEpisode = com.example.myani.data.response.NextAiringEpisode(
                                                        airingAt = it?.nextAiringEpisode?.airingAt ?: 0,
                                                        episode = it?.nextAiringEpisode?.episode,
                                                        timeUntilAiring = it?.nextAiringEpisode?.timeUntilAiring ?: 0
                                                    )
                                                )
                                            } ?: emptyList(),
                                            pageInfo = com.example.myani.data.response.PageInfo(
                                                total = response.data?.User?.favourites?.anime?.pageInfo?.total ?: 0,
                                                perPage = response.data?.User?.favourites?.anime?.pageInfo?.perPage ?: 0,
                                                currentPage = response.data?.User?.favourites?.anime?.pageInfo?.currentPage ?: 0,
                                                lastPage = response.data?.User?.favourites?.anime?.pageInfo?.lastPage ?: 0,
                                                hasNextPage = response.data?.User?.favourites?.anime?.pageInfo?.hasNextPage == true
                                            )
                                        ),
                                        charactersFavorites = CharacterFavorites(
                                            nodes = response.data?.User?.favourites?.characters?.nodes?.map {
                                                CharacterNode(
                                                    id = it?.id ?: 0,
                                                    name = CharacterName(
                                                        full = it?.name?.full ?: "",
                                                        native = it?.name?.native ?: "",
                                                        userPreferred = it?.name?.userPreferred ?: ""
                                                    ),
                                                    image = CharacterImage(
                                                        large = it?.image?.large ?: "",
                                                        medium = it?.image?.medium ?: "",
                                                    ),
                                                    favourites = it?.favourites ?: 0,
                                                    age = it?.age ?: "",
                                                    description = it?.description ?: "",
                                                    gender = it?.gender ?: "",
                                                    isFavourite = it?.isFavourite == true
                                                )
                                            } ?: emptyList(),
                                            pageInfo = com.example.myani.data.response.PageInfo(
                                                total = response.data?.User?.favourites?.characters?.pageInfo?.total ?: 0,
                                                perPage = response.data?.User?.favourites?.characters?.pageInfo?.perPage ?: 0,
                                                lastPage = response.data?.User?.favourites?.characters?.pageInfo?.lastPage ?: 0,
                                                currentPage = response.data?.User?.favourites?.characters?.pageInfo?.currentPage ?: 0,
                                                hasNextPage = response.data?.User?.favourites?.characters?.pageInfo?.hasNextPage == true
                                            )
                                        ),
                                        mangaFavorites = MangaFavorites(
                                            nodes = response.data?.User?.favourites?.manga?.nodes?.map {
                                                com.example.myani.data.response.Media(
                                                    id = it?.id ?: 0,
                                                    title = com.example.myani.data.response.Title(
                                                        romaji = it?.title?.romaji ?: "",
                                                        english = it?.title?.english ?: "",
                                                        native = it?.title?.native ?: "",
                                                        userPreferred = it?.title?.userPreferred ?: ""
                                                    ),
                                                    coverImage = com.example.myani.data.response.CoverImage(
                                                        extraLarge = it?.coverImage?.extraLarge ?: "",
                                                        large = it?.coverImage?.large ?: "",
                                                        medium = it?.coverImage?.medium ?: "",
                                                        color = it?.coverImage?.color ?: ""
                                                    ),
                                                    averageScore = it?.averageScore ?: 0,
                                                    isAdult = it?.isAdult == true,
                                                    bannerImage = it?.bannerImage ?: "",
                                                    status = it?.status?.rawValue.toString(),
                                                    genres = it?.genres?.filterNotNull() ?: listOf(),
                                                    episodes = it?.episodes ?: 0,
                                                    isFavourite = it?.isFavourite == true,
                                                    isFavouriteBlocked = it?.isFavouriteBlocked == true,
                                                    mediaListEntry = com.example.myani.data.response.MediaListEntry(
                                                        id = it?.mediaListEntry?.id,
                                                        mediaId = it?.mediaListEntry?.mediaId,
                                                        userId = it?.mediaListEntry?.userId,
                                                        status = it?.mediaListEntry?.status,
                                                        score = it?.mediaListEntry?.score,
                                                        progress = it?.mediaListEntry?.progress,
                                                        progressVolumes = it?.mediaListEntry?.progressVolumes,
                                                        repeat = it?.mediaListEntry?.repeat,
                                                        private = it?.mediaListEntry?.private,
                                                        hiddenFromStatusLists = it?.mediaListEntry?.hiddenFromStatusLists,
                                                        customLists = parseMultiplePairs(it?.mediaListEntry?.customLists),
                                                        startedAt = com.example.myani.data.response.DateNullable(
                                                            day = it?.mediaListEntry?.startedAt?.day,
                                                            month = it?.mediaListEntry?.startedAt?.month,
                                                            year = it?.mediaListEntry?.startedAt?.year
                                                        ),
                                                        completedAt = com.example.myani.data.response.DateNullable(
                                                            day = it?.mediaListEntry?.completedAt?.day,
                                                            month = it?.mediaListEntry?.completedAt?.month,
                                                            year = it?.mediaListEntry?.completedAt?.year
                                                        ),
                                                        updatedAt = it?.mediaListEntry?.updatedAt,
                                                        createdAt = it?.mediaListEntry?.createdAt,
                                                    ),
                                                    meanScore = it?.meanScore ?: 0,
                                                    nextAiringEpisode = com.example.myani.data.response.NextAiringEpisode(
                                                        airingAt = it?.nextAiringEpisode?.airingAt ?: 0,
                                                        episode = it?.nextAiringEpisode?.episode,
                                                        timeUntilAiring = it?.nextAiringEpisode?.timeUntilAiring ?: 0
                                                    )
                                                )
                                            } ?: emptyList(),
                                            pageInfo = com.example.myani.data.response.PageInfo(
                                                total = response.data?.User?.favourites?.manga?.pageInfo?.total ?: 0,
                                                perPage = response.data?.User?.favourites?.manga?.pageInfo?.perPage ?: 0,
                                                currentPage = response.data?.User?.favourites?.manga?.pageInfo?.currentPage ?: 0,
                                                lastPage = response.data?.User?.favourites?.manga?.pageInfo?.lastPage ?: 0,
                                                hasNextPage = response.data?.User?.favourites?.manga?.pageInfo?.hasNextPage == true
                                            )
                                        ),
                                        staffFavorites = StaffFavorites(
                                            nodes = response.data?.User?.favourites?.staff?.nodes?.map {
                                                StaffFavoritesNode(
                                                    name = it?.name?.userPreferred,
                                                    image = CharacterImage(
                                                        large = it?.image?.large ?: "",
                                                        medium = it?.image?.medium ?: "",
                                                    ),
                                                    id = it?.id ?: 0
                                                )
                                            } ?: emptyList(),
                                            pageInfo = com.example.myani.data.response.PageInfo(
                                                total = response.data?.User?.favourites?.staff?.pageInfo?.total ?: 0,
                                                perPage = response.data?.User?.favourites?.staff?.pageInfo?.perPage ?: 0,
                                                currentPage = response.data?.User?.favourites?.staff?.pageInfo?.currentPage ?: 0,
                                                lastPage = response.data?.User?.favourites?.staff?.pageInfo?.lastPage ?: 0,
                                                hasNextPage = response.data?.User?.favourites?.staff?.pageInfo?.hasNextPage == true
                                            )
                                        )
                                    ),
                                    id = response.data?.User?.id,
                                    name = response.data?.User?.name,
                                    options = Options(
                                        displayAdultContent = response.data?.User?.options?.displayAdultContent,
                                        profileColor = response.data?.User?.options?.profileColor,
                                        titleLanguage = response.data?.User?.options?.titleLanguage
                                    ),
                                    previousNames = response.data?.User?.previousNames?.map {
                                        PreviousName(
                                            name = it?.name
                                        )
                                    },
                                    siteUrl = response.data?.User?.siteUrl,
                                    unreadNotificationCount = response.data?.User?.unreadNotificationCount ?: 0,
                                    updatedAt = response.data?.User?.updatedAt,
                                    isFollowing = response.data?.User?.isFollowing
                                ),
                                isLoading = false
                            )
                        }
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

    /** Appends the next page of [category] favorites while the user scrolls through them. */
    fun loadMoreFavorites(category: FavoriteCategory) {
        val state = _uiState.value
        val viewer = state.viewer ?: return
        val userId = viewer.id ?: return
        val favorites = viewer.favourites ?: return
        if (category in state.loadingFavorites || !favorites.hasMore(category)) return

        viewModelScope.launch {
            _uiState.update { it.copy(loadingFavorites = it.loadingFavorites + category) }
            try {
                val updated = loadNextFavoritesPage(apolloClient, userId, favorites, category)
                _uiState.update { it.copy(viewer = it.viewer?.copy(favourites = updated)) }
            } catch (e: Exception) {
                Log.e("Favorites", "Could not load more $category favorites", e)
                // The row asks again as soon as this category stops loading; don't let it spin.
                delay(FAVORITES_RETRY_DELAY_MILLIS)
            } finally {
                _uiState.update { it.copy(loadingFavorites = it.loadingFavorites - category) }
            }
        }
    }

    fun toggleFollow(userId: Int) {
        if (_uiState.value.isTogglingFollow) return
        viewModelScope.launch {
            _uiState.update { it.copy(isTogglingFollow = true) }
            try {
                val response = apolloClient.mutation(
                    ToggleFollowMutation(userId = Optional.presentIfNotNull(userId))
                ).execute()

                val newIsFollowing = response.data?.ToggleFollow?.isFollowing
                if (!response.hasErrors() && newIsFollowing != null) {
                    _uiState.update { state ->
                        state.copy(
                            viewer = state.viewer?.copy(isFollowing = newIsFollowing),
                            isTogglingFollow = false
                        )
                    }
                } else {
                    _uiState.update { it.copy(isTogglingFollow = false) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isTogglingFollow = false, error = e.localizedMessage) }
            }
        }
    }

    fun fetchFollowers(page: Int = 1, userId : Int) {
        // Called from a LaunchedEffect; skip if already loaded or a request is already in flight.
        if (_followers.value.followers != null || _followers.value.isLoading) return
        _followers.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                val response = apolloClient.query(
                    FollowerQuery(
                        page = Optional.presentIfNotNull(page),
                        perPage = Optional.presentIfNotNull(50),
                        userId = userId
                    )
                ).execute()
                _followers.update {
                    it.copy(
                        followers = response.data?.convert(),
                        error = response.exception?.localizedMessage
                    )
                }
            } catch (e: Exception) {
                _followers.update { it.copy(error = e.localizedMessage) }
            } finally {
                _followers.update { it.copy(isLoading = false) }
            }
        }
    }
    fun fetchFollowing(page: Int = 1, userId : Int) {
        // Called from a LaunchedEffect; skip if already loaded or a request is already in flight.
        if (_following.value.followers != null || _following.value.isLoading) return
        _following.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                val response = apolloClient.query(
                    FollowingQuery(
                        page = Optional.presentIfNotNull(page),
                        perPage = Optional.presentIfNotNull(50),
                        userId = userId
                    )
                ).execute()
                _following.update {
                    it.copy(
                        followers = response.data?.convert(),
                        error = response.exception?.localizedMessage
                    )
                }
            } catch (e: Exception) {
                _following.update { it.copy(error = e.localizedMessage) }
            } finally {
                _following.update { it.copy(isLoading = false) }
            }
        }
    }
}

class Profile2ScreenViewModelFactory(private val apolloClient: ApolloClient) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(Profile2ScreenViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return Profile2ScreenViewModel(apolloClient) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}