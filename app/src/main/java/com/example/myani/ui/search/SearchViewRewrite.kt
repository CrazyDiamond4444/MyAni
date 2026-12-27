package com.example.myani.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.ImageLoader
import com.apollographql.apollo.ApolloClient
import com.example.myani.data.response.CharacterNode
import com.example.myani.data.response.Media
import com.example.myani.data.response.Staff
import com.example.myani.data.response.UserSearchCard
import com.example.myani.ui.adult.LocalAdultContent
import com.example.myani.ui.adult.rememberAgeCheck
import com.example.myani.ui.items.CharacterCard
import com.example.myani.ui.items.StaffCard
import com.example.myani.ui.items.UserCard
import com.example.myani.ui.items.CatalogHeading
import com.example.myani.ui.items.PageAction
import com.example.myani.ui.moderation.LocalModeration
import com.example.myani.ui.studio.StudioResults
import com.example.type.MediaSort

private enum class SearchSheet { NONE, FILTER, SORT, GENRE, TAG }

private val sortOptions =
    listOf("Matching", "Score", "Popularity", "Trending", "Just Updated", "Favorites")

/**
 * Reworked search screen. Lives alongside the original [SearchScreen] (which is untouched)
 * and is the one wired into navigation. Reuses the result grids, cards and
 * [CompactFilterSection] from the original file; only the chrome and the filter/sort/genre/tag
 * surfaces are new. Genres and tags are now picked from searchable bottom sheets.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreenRewrite(
    navController: NavController,
    apolloClient: ApolloClient,
    imageLoader: ImageLoader,
    viewModel: SearchViewModel
) {
    val focus = LocalFocusManager.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var activeSheet by remember { mutableStateOf(SearchSheet.NONE) }

    val selectedType by viewModel.selectedType.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val isLoadingMore by viewModel.isLoadingMore.collectAsStateWithLifecycle()
    val hasNextPage by viewModel.hasNextPage.collectAsStateWithLifecycle()
    val failed by viewModel.searchFailed.collectAsStateWithLifecycle()
    val activeQuery by viewModel.activeQuery.collectAsStateWithLifecycle()

    val selectedGenres by viewModel.selectedGenre.collectAsStateWithLifecycle()
    val selectedTags by viewModel.selectedTag.collectAsStateWithLifecycle()
    val selectedSeasonYear by viewModel.selectedSeasonYear.collectAsStateWithLifecycle()
    val selectedSeason by viewModel.selectedSeason.collectAsStateWithLifecycle()
    val selectedFormat by viewModel.selectedFormat.collectAsStateWithLifecycle()
    val selectedCountry by viewModel.selectedCountry.collectAsStateWithLifecycle()
    val selectedStatus by viewModel.selectedStatus.collectAsStateWithLifecycle()
    val isAdult by viewModel.isAdult.collectAsStateWithLifecycle()
    val isOnMyList by viewModel.isOnMyList.collectAsStateWithLifecycle()

    val isMedia = selectedType == "ANIME" || selectedType == "MANGA"

    val activeFilterCount = remember(
        selectedGenres, selectedTags, selectedSeasonYear, selectedSeason,
        selectedFormat, selectedCountry, selectedStatus, isAdult, isOnMyList
    ) {
        (selectedGenres?.size ?: 0) + (selectedTags?.size ?: 0) +
            listOf(selectedSeasonYear, selectedSeason, selectedFormat, selectedCountry, selectedStatus)
                .count { it != null } +
            (if (isAdult) 1 else 0) + (if (isOnMyList) 1 else 0)
    }

    LaunchedEffect(Unit) { viewModel.loadInitialResults(searchQuery) }

    val adultAllowed = LocalAdultContent.current.allowed
    LaunchedEffect(adultAllowed, isAdult) {
        if (isAdult && !adultAllowed) {
            viewModel.setAdult(false)
            viewModel.performSearchResetPage(activeQuery)
        }
    }

    // The tag list is only needed by its picker, so don't spend a request on every visit.
    LaunchedEffect(activeSheet) {
        if (activeSheet == SearchSheet.TAG) viewModel.loadFilterOptions()
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ) {
            selectedType?.let { type ->
                TypeSelector(
                    types = viewModel.types,
                    selectedType = type,
                    onSelect = {
                        viewModel.resetFormat()
                        viewModel.setType(it, searchQuery)
                    }
                )
            }

            SearchHeader(
                query = searchQuery,
                placeholder = if (selectedType == "STUDIO") "Search studios" else "Search",
                onQueryChange = {
                    searchQuery = it
                    if (selectedType == "STUDIO") {
                        viewModel.performSearchResetPage(it, debounce = it.isNotBlank())
                    } else if (it.isBlank() && activeQuery.isNotEmpty()) {
                        // Clearing the field goes back to the popular list.
                        viewModel.performSearchResetPage("")
                    }
                },
                onSearch = {
                    focus.clearFocus()
                    viewModel.performSearchResetPage(searchQuery)
                },
                showFilters = isMedia,
                filterCount = activeFilterCount,
                onFilterClick = { activeSheet = SearchSheet.FILTER },
                onSortClick = { activeSheet = SearchSheet.SORT }
            )

            if (isMedia) {
                ActiveFilterChips(viewModel)
            }

            // Studios have their own retry button at the end of the list.
            if (failed && !isLoading && !isLoadingMore && selectedType != "STUDIO") {
                PageAction(
                    loading = false, failed = true, onLoad = viewModel::retry,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                )
            }

            Box(modifier = Modifier.fillMaxSize()) {
                SearchBody(
                    selectedType = selectedType,
                    query = activeQuery,
                    isLoading = isLoading,
                    isLoadingMore = isLoadingMore,
                    // After a failure only the retry button loads more, not scrolling.
                    hasNextPage = hasNextPage && (!failed || selectedType == "STUDIO"),
                    failed = failed,
                    navController = navController,
                    apolloClient = apolloClient,
                    imageLoader = imageLoader,
                    viewModel = viewModel
                )
            }
        }
    }

    when (activeSheet) {
        SearchSheet.FILTER -> FilterSheet(
            viewModel = viewModel,
            onPickGenres = { activeSheet = SearchSheet.GENRE },
            onPickTags = { activeSheet = SearchSheet.TAG },
            onApply = {
                viewModel.applyFilters()
                activeSheet = SearchSheet.NONE
            },
            onDismiss = { activeSheet = SearchSheet.NONE }
        )

        SearchSheet.SORT -> SortSheet(
            viewModel = viewModel,
            onDismiss = { activeSheet = SearchSheet.NONE }
        )

        SearchSheet.GENRE -> GenrePickerSheet(
            viewModel = viewModel,
            onDone = { activeSheet = SearchSheet.FILTER }
        )

        SearchSheet.TAG -> TagPickerSheet(
            viewModel = viewModel,
            onDone = { activeSheet = SearchSheet.FILTER }
        )

        SearchSheet.NONE -> Unit
    }
}

@Composable
private fun SearchBody(
    selectedType: String?,
    query: String,
    isLoading: Boolean,
    isLoadingMore: Boolean,
    hasNextPage: Boolean,
    failed: Boolean,
    navController: NavController,
    apolloClient: ApolloClient,
    imageLoader: ImageLoader,
    viewModel: SearchViewModel
) {
    when (selectedType) {
        "ANIME", "MANGA" -> {
            val sortOption by viewModel.currentSortOption.collectAsStateWithLifecycle()
            val results by viewModel.mediaSearchResults.collectAsStateWithLifecycle()
            when {
                isLoading && results.isEmpty() -> LoadingState()
                results.isEmpty() && failed -> Unit
                results.isEmpty() -> EmptyState(
                    if (query.isBlank()) "No titles found"
                    else "No results for \"$query\""
                )
                else -> SearchResults(
                    results, navController, imageLoader, viewModel, isLoadingMore, hasNextPage,
                    heading = "Popular ${selectedType.lowercase()}".takeIf {
                        query.isBlank() && mediaSearchSort(sortOption, query) == MediaSort.POPULARITY_DESC
                    }
                )
            }
        }

        "CHARACTER" -> {
            val results by viewModel.characterSearchResults.collectAsStateWithLifecycle()
            when {
                isLoading && results.isEmpty() -> LoadingState()
                results.isEmpty() && failed -> Unit
                results.isEmpty() -> EmptyState(
                    if (query.isBlank()) "No characters available" else "No results for \"$query\""
                )
                else -> SearchResultsCharacter(
                    results, navController, imageLoader, apolloClient, isLoadingMore, hasNextPage, viewModel,
                    heading = "Popular characters".takeIf { query.isBlank() }
                )
            }
        }

        "STAFF" -> {
            val results by viewModel.staffSearchResults.collectAsStateWithLifecycle()
            when {
                isLoading && results.isEmpty() -> LoadingState()
                results.isEmpty() && failed -> Unit
                results.isEmpty() -> EmptyState(
                    if (query.isBlank()) "No staff available" else "No results for \"$query\""
                )
                else -> SearchResultsStaff(
                    results, navController, imageLoader, apolloClient, isLoadingMore, hasNextPage, viewModel,
                    heading = "Popular staff".takeIf { query.isBlank() }
                )
            }
        }

        "STUDIO" -> {
            val studios by viewModel.studioResults.collectAsStateWithLifecycle()
            when {
                isLoading -> LoadingState()
                studios.isEmpty() && !failed -> EmptyState(
                    if (query.isBlank()) "No studios available" else "No studios found for “$query”"
                )
                else -> StudioResults(
                    studios = studios,
                    popular = query.isBlank(),
                    loadingMore = isLoadingMore,
                    hasMore = hasNextPage,
                    failed = failed,
                    onLoad = {
                        if (studios.isEmpty()) viewModel.performSearchResetPage(query)
                        else viewModel.loadNextPage()
                    },
                    onOpen = { navController.navigate("studio/$it") }
                )
            }
        }

        "USER" -> {
            val results by viewModel.userSearchResults.collectAsStateWithLifecycle()
            when {
                isLoading && results.isEmpty() -> LoadingState()
                results.isEmpty() && failed -> Unit
                results.isEmpty() -> EmptyState(
                    if (query.isBlank()) "Search for users" else "No results for \"$query\""
                )
                else -> SearchResultsUsers(
                    results, navController, imageLoader, apolloClient, isLoadingMore, hasNextPage, viewModel
                )
            }
        }

        else -> EmptyState("Pick a category to search")
    }
}

@Composable
private fun LoadingState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun EmptyState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SearchHeader(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    showFilters: Boolean,
    filterCount: Int,
    onFilterClick: () -> Unit,
    onSortClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text(placeholder) },
            leadingIcon = {
                IconButton(onClick = onSearch) { Icon(Icons.Default.Search, contentDescription = "Search") }
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear")
                    }
                }
            },
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            ),
            shape = RoundedCornerShape(28.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch() })
        )

        if (showFilters) {
            Spacer(modifier = Modifier.width(4.dp))
            BadgedBox(
                badge = {
                    if (filterCount > 0) Badge { Text(filterCount.toString()) }
                }
            ) {
                IconButton(onClick = onFilterClick) {
                    Icon(
                        Icons.Default.Tune,
                        contentDescription = "Filters",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
            IconButton(onClick = onSortClick) {
                Icon(
                    Icons.Default.SwapVert,
                    contentDescription = "Sort",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}

@Composable
private fun TypeSelector(types: List<String>, selectedType: String, onSelect: (String) -> Unit) {
    // All categories, including Studio, stay visible without a horizontal swipe.
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
        FlowRow(
            maxItemsInEachRow = if (maxWidth >= 560.dp) 6 else 3,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            types.forEach { type ->
                val selected = type == selectedType
                val shape = RoundedCornerShape(50)
                Box(
                    modifier = Modifier.weight(1f).clip(shape)
                        .then(
                            if (selected) Modifier.background(MaterialTheme.colorScheme.primaryContainer)
                            else Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
                        )
                        .selectable(selected, role = Role.Tab) { if (!selected) onSelect(type) }
                        .heightIn(min = 42.dp).padding(horizontal = 4.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = type.lowercase().replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.Center,
                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveFilterChips(viewModel: SearchViewModel) {
    val genres by viewModel.selectedGenre.collectAsStateWithLifecycle()
    val tags by viewModel.selectedTag.collectAsStateWithLifecycle()

    if (genres.isNullOrEmpty() && tags.isNullOrEmpty()) return

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 4.dp)
    ) {
        genres.orEmpty().forEach { genre ->
            RemovableChip(genre) {
                viewModel.deleteGenre(genre)
                viewModel.applyFilters()
            }
        }
        tags.orEmpty().forEach { tag ->
            RemovableChip("#$tag") {
                viewModel.deleteTag(tag)
                viewModel.applyFilters()
            }
        }
    }
}

@Composable
private fun RemovableChip(label: String, onRemove: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .clickable(onClick = onRemove)
            .padding(start = 12.dp, end = 8.dp, top = 5.dp, bottom = 5.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Remove $label",
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(14.dp)
        )
    }
    Spacer(modifier = Modifier.width(8.dp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterSheet(
    viewModel: SearchViewModel,
    onPickGenres: () -> Unit,
    onPickTags: () -> Unit,
    onApply: () -> Unit,
    onDismiss: () -> Unit
) {
    val adultOffered = LocalAdultContent.current.offered
    val checkAge = rememberAgeCheck()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val type by viewModel.selectedType.collectAsStateWithLifecycle()
    val genres by viewModel.selectedGenre.collectAsStateWithLifecycle()
    val tags by viewModel.selectedTag.collectAsStateWithLifecycle()
    val isAdult by viewModel.isAdult.collectAsStateWithLifecycle()
    val isOnMyList by viewModel.isOnMyList.collectAsStateWithLifecycle()

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 12.dp)
        ) {
            item {
                Text(
                    "Filters",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            item { PickerRow("Genres", genres.orEmpty(), onPickGenres) }
            item { PickerRow("Tags", tags.orEmpty().map { "#$it" }, onPickTags) }

            if (type == "ANIME") {
                item {
                    CompactFilterSection(
                        "Season Year",
                        viewModel.seasonYears,
                        viewModel.selectedSeasonYear.collectAsStateWithLifecycle().value
                    ) { viewModel.setSeasonYear(it) }
                }
                item {
                    CompactFilterSection(
                        "Season",
                        viewModel.seasons,
                        viewModel.selectedSeason.collectAsStateWithLifecycle().value
                    ) { viewModel.setSeason(it) }
                }
                item {
                    CompactFilterSection(
                        "Format",
                        viewModel.formats,
                        viewModel.selectedFormat.collectAsStateWithLifecycle().value
                    ) { viewModel.setFormat(it) }
                }
            } else if (type == "MANGA") {
                item {
                    CompactFilterSection(
                        "Format",
                        viewModel.formatsManga,
                        viewModel.selectedFormat.collectAsStateWithLifecycle().value
                    ) { viewModel.setFormat(it) }
                }
            }

            item {
                CompactFilterSection(
                    "Country of Origin",
                    viewModel.countries,
                    viewModel.selectedCountry.collectAsStateWithLifecycle().value
                ) { viewModel.setCountry(it) }
            }
            item {
                CompactFilterSection(
                    "Status",
                    viewModel.statuses,
                    viewModel.selectedStatus.collectAsStateWithLifecycle().value
                ) { viewModel.setStatus(it) }
            }

            if (adultOffered) item {
                ToggleRow("Adult (18+)", isAdult) { on ->
                    if (on) checkAge { viewModel.setAdult(true) } else viewModel.setAdult(false)
                }
            }
            item {
                ToggleRow("On my list", isOnMyList) { viewModel.setOnMyList(it) }
            }

            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    TextButton(
                        onClick = { viewModel.resetFilters(viewModel.activeQuery.value) },
                        modifier = Modifier.weight(1f)
                    ) { Text("Reset") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onApply,
                        modifier = Modifier.weight(1f)
                    ) { Text("Apply") }
                }
            }
        }
    }
}

@Composable
private fun PickerRow(title: String, selected: List<String>, onClick: () -> Unit) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text(
                if (selected.isEmpty()) "Any" else "${selected.size} selected",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (selected.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                selected.forEach {
                    AssistChip(
                        onClick = onClick,
                        label = { Text(it) }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SortSheet(viewModel: SearchViewModel, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val selected by viewModel.currentSortOption.collectAsStateWithLifecycle()

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp)
        ) {
            Text(
                "Sort by",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            sortOptions.forEach { option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            viewModel.setSortOption(option)
                            onDismiss()
                        }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selected == option,
                        onClick = {
                            viewModel.setSortOption(option)
                            onDismiss()
                        }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(option)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun GenrePickerSheet(viewModel: SearchViewModel, onDone: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val selected by viewModel.selectedGenre.collectAsStateWithLifecycle()
    val selectedSet = selected.orEmpty().toSet()
    var query by remember { mutableStateOf("") }

    val isAdult by viewModel.isAdult.collectAsStateWithLifecycle()

    val shown = remember(query, isAdult) {
        viewModel.genres.filter { it.contains(query, ignoreCase = true) && (isAdult || it != ADULT_GENRE) }
    }

    ModalBottomSheet(onDismissRequest = onDone, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp)
        ) {
            PickerSheetHeader(
                title = "Genres",
                selectedCount = selectedSet.size,
                onClear = { viewModel.resetGenres() },
                onDone = onDone
            )
            SheetSearchField(query) { query = it }
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                shown.forEach { genre ->
                    FilterChip(
                        selected = genre in selectedSet,
                        onClick = { viewModel.toggleGenre(genre) },
                        label = { Text(genre) },
                        leadingIcon = if (genre in selectedSet) {
                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TagPickerSheet(viewModel: SearchViewModel, onDone: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val allTags by viewModel.availableTags.collectAsStateWithLifecycle()
    val selected by viewModel.selectedTag.collectAsStateWithLifecycle()
    val adultAllowed by viewModel.isAdult.collectAsStateWithLifecycle()
    val selectedSet = selected.orEmpty().toSet()

    var query by remember { mutableStateOf("") }
    var showSpoilers by remember { mutableStateOf(false) }

    val grouped = remember(allTags, query, showSpoilers, adultAllowed) {
        allTags
            .filter { (adultAllowed || !it.isAdult) && (showSpoilers || !it.isSpoiler) }
            .filter { it.name.contains(query, ignoreCase = true) }
            .groupBy { it.category }
            .toSortedMap()
    }

    ModalBottomSheet(onDismissRequest = onDone, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 8.dp)
        ) {
            PickerSheetHeader(
                title = "Tags",
                selectedCount = selectedSet.size,
                onClear = { viewModel.resetTags() },
                onDone = onDone
            )
            SheetSearchField(query) { query = it }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showSpoilers = !showSpoilers }
                    .padding(vertical = 6.dp)
            ) {
                Text("Show spoiler tags", modifier = Modifier.weight(1f))
                Switch(checked = showSpoilers, onCheckedChange = { showSpoilers = it })
            }

            if (allTags.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 160.dp),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp)
                ) {
                    grouped.forEach { (category, tags) ->
                        item(key = "cat-$category") {
                            Text(
                                text = category,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            )
                        }
                        items(tags, key = { it.name }) { tag ->
                            TagRow(
                                name = tag.name,
                                spoiler = tag.isSpoiler,
                                checked = tag.name in selectedSet
                            ) { viewModel.toggleTag(tag.name) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TagRow(name: String, spoiler: Boolean, checked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = { onToggle() })
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = if (spoiler) "$name  (spoiler)" else name,
            color = if (spoiler) MaterialTheme.colorScheme.onSurfaceVariant
            else MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun PickerSheetHeader(
    title: String,
    selectedCount: Int,
    onClear: () -> Unit,
    onDone: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        if (selectedCount > 0) {
            TextButton(onClick = onClear) { Text("Clear ($selectedCount)") }
        }
        TextButton(onClick = onDone) { Text("Done") }
    }
}

@Composable
private fun SheetSearchField(query: String, onQueryChange: (String) -> Unit) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Filter list") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Clear")
                }
            }
        },
        colors = TextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent
        ),
        shape = RoundedCornerShape(24.dp),
        singleLine = true
    )
}

@Composable
fun SearchResults(
    results: List<Media>,
    navController: NavController,
    imageLoader: ImageLoader,
    viewModel: SearchViewModel,
    isLoadingMore: Boolean,
    hasNextPage: Boolean,
    heading: String? = null
) {
    val context = LocalContext.current

    LazyVerticalGrid(
        columns = GridCells.Adaptive(100.dp),
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (heading != null) item(span = { GridItemSpan(maxLineSpan) }) { CatalogHeading(heading) }
        items(results.size) { index ->
            AnimeSearchCard(anime = results[index], navController, imageLoader, context)

            if (index == results.size - 4 && !isLoadingMore && hasNextPage) {
                LaunchedEffect(Unit) {
                    viewModel.loadNextPage()
                }
            }
        }
    }
}

@Composable
fun SearchResultsCharacter(
    results: List<CharacterNode>,
    navController: NavController,
    imageLoader: ImageLoader,
    apolloClient: ApolloClient,
    isLoadingMore: Boolean,
    hasNextPage: Boolean,
    viewModel: SearchViewModel,
    heading: String? = null
) {
    val context = LocalContext.current

    LazyVerticalGrid(
        columns = GridCells.Adaptive(100.dp),
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (heading != null) item(span = { GridItemSpan(maxLineSpan) }) { CatalogHeading(heading) }
        items(results.size) { index ->
            CharacterCard(character = results[index], navController, imageLoader, context,apolloClient)

            if (index == results.size - 4 && !isLoadingMore && hasNextPage) {
                LaunchedEffect(Unit) {
                    viewModel.loadNextPage()
                }
            }
        }
    }
}

@Composable
fun SearchResultsStaff(
    results: List<Staff>,
    navController: NavController,
    imageLoader: ImageLoader,
    apolloClient: ApolloClient,
    isLoadingMore: Boolean,
    hasNextPage: Boolean,
    viewModel: SearchViewModel,
    heading: String? = null
) {
    val context = LocalContext.current

    LazyVerticalGrid(
        columns = GridCells.Adaptive(100.dp),
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (heading != null) item(span = { GridItemSpan(maxLineSpan) }) { CatalogHeading(heading) }
        items(results.size) { index ->
            StaffCard(staff = results[index], navController, imageLoader, context,apolloClient)

            if (index == results.size - 4 && !isLoadingMore && hasNextPage) {
                LaunchedEffect(Unit) {
                    viewModel.loadNextPage()
                }
            }
        }
    }
}

@Composable
fun SearchResultsUsers(
    results: List<UserSearchCard>,
    navController: NavController,
    imageLoader: ImageLoader,
    apolloClient: ApolloClient,
    isLoadingMore: Boolean,
    hasNextPage: Boolean,
    viewModel: SearchViewModel
) {
    val moderation = LocalModeration.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(results.size) { index ->
            if (!moderation.hides(results[index].id)) UserCard(user = results[index], navController, apolloClient)

            if (index == results.size - 4 && !isLoadingMore && hasNextPage) {
                LaunchedEffect(Unit) {
                    viewModel.loadNextPage()
                }
            }
        }
    }
}

@Composable
fun CompactFilterSection(title: String, options: List<String>, selectedOption: String?, onOptionSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 4.dp)
    ) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
            ) {
                Text(
                    selectedOption ?: "Select $title",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Start,
                    fontSize = 14.sp
                )
                Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(20.dp))
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .heightIn(max = 200.dp)
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option, fontSize = 14.sp) },
                        onClick = {
                            onOptionSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
