package com.example.myani.ui.search

/*
import android.annotation.SuppressLint
import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.ImageLoader
import com.apollographql.apollo.ApolloClient
import com.example.myani.R
import com.example.myani.data.response.CharacterNode
import com.example.myani.data.response.Media
import com.example.myani.data.response.Staff
import com.example.myani.data.response.UserSearchCard
import com.example.myani.ui.items.CharacterCard
import com.example.myani.ui.items.StaffCard
import com.example.myani.ui.items.StudioCard
import com.example.myani.data.response.StudioSearchResult
import com.example.myani.ui.items.UserCard

@Composable
fun SearchScreen(
    navController: NavController,
    apolloClient: ApolloClient,
    imageLoader: ImageLoader,
    viewModel: SearchViewModel
) {
    var showFilterDialog by rememberSaveable { mutableStateOf(false) }
    var showSortDialog by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val selectedType by viewModel.selectedType.collectAsState()

    val isLoadingMore by viewModel.isLoadingMore.collectAsStateWithLifecycle()
    val hasNextPage by viewModel.hasNextPage.collectAsStateWithLifecycle()

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if(selectedType == "ANIME" || selectedType == "MANGA") {
                selectedType?.let { it ->
                    TypeChips(
                        selectedType = it,
                        onTypeSelected = { viewModel.setType(it) },
                        viewModel
                    )
                }

                SearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onSearch = {
                        viewModel.performSearchResetPage(searchQuery)
                    },
                    onFilterClick = { showFilterDialog = true },
                    onSortClick = { showSortDialog = true }
                )

                SelectedGenreChips(viewModel)

                val searchResults = viewModel.mediaSearchResults.collectAsStateWithLifecycle()
                val isLoading = viewModel.isLoading.collectAsStateWithLifecycle()

                if (isLoading.value && searchResults.value.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    SearchResults(
                        results = searchResults.value,
                        navController,
                        imageLoader,
                        viewModel,
                        isLoadingMore,
                        hasNextPage
                    )
                }

                if (showFilterDialog) {
                    FilterDialog(
                        onDismiss = { showFilterDialog = false },
                        viewModel = viewModel,
                        onApply = { showFilterDialog = false },
                        navController = navController,
                        isLandscape = isLandscape
                    )
                }

                if (showSortDialog) {
                    SortDialog(
                        onDismiss = { showSortDialog = false },
                        viewModel = viewModel
                    )
                }
            }
            else if(selectedType == "CHARACTER"){
                val searchResults = viewModel.characterSearchResults.collectAsStateWithLifecycle()
                val isLoading = viewModel.isLoading.collectAsStateWithLifecycle()


                selectedType?.let { it ->
                    TypeChips(
                        selectedType = it,
                        onTypeSelected = { viewModel.setType(it) },
                        viewModel = viewModel
                    )
                }

                SearchBarNoFilter(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onSearch = {
                        viewModel.performSearchResetPage(searchQuery)
                    },
                )

                if (isLoading.value && searchResults.value.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    if (isLandscape) {
                        SearchResultsCharacter(
                            results = searchResults.value,
                            navController,
                            imageLoader,
                            apolloClient,
                            isLoadingMore,
                            hasNextPage,
                            viewModel
                        )
                    } else {
                        SearchResultsCharacter(
                            results = searchResults.value,
                            navController,
                            imageLoader,
                            apolloClient,
                            isLoadingMore,
                            hasNextPage,
                            viewModel
                        )
                    }
                }
            }
            else if(selectedType == "STAFF") {
                val searchResults = viewModel.staffSearchResults.collectAsStateWithLifecycle()
                val isLoading = viewModel.isLoading.collectAsStateWithLifecycle()

                selectedType?.let { it ->
                    TypeChips(
                        selectedType = it,
                        onTypeSelected = { viewModel.setType(it) },
                        viewModel = viewModel
                    )
                }

                SearchBarNoFilter(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onSearch = {
                        viewModel.performSearchResetPage(searchQuery)
                    },
                )

                if (isLoading.value && searchResults.value.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    if (isLandscape) {
                        SearchResultsStaff(
                            results = searchResults.value,
                            navController,
                            imageLoader,
                            apolloClient,
                            isLoadingMore,
                            hasNextPage,
                            viewModel
                        )
                    } else {
                        SearchResultsStaff(
                            results = searchResults.value,
                            navController,
                            imageLoader,
                            apolloClient,
                            isLoadingMore,
                            hasNextPage,
                            viewModel
                        )
                    }
                }
            }
            else if(selectedType == "STUDIO") {
                val searchResults = viewModel.studioSearchResults.collectAsStateWithLifecycle()
                val isLoading = viewModel.isLoading.collectAsStateWithLifecycle()

                selectedType?.let { it ->
                    TypeChips(
                        selectedType = it,
                        onTypeSelected = { viewModel.setType(it) },
                        viewModel = viewModel
                    )
                }

                SearchBarNoFilter(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onSearch = {
                        viewModel.performSearchResetPage(searchQuery)
                    },
                )

                if (isLoading.value && searchResults.value.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    SearchResultsStudio(
                        results = searchResults.value,
                        navController,
                        imageLoader,
                        apolloClient,
                        isLoadingMore,
                        hasNextPage,
                        viewModel
                    )
                }
            }
            else if (selectedType == "USER") {
                val searchResults = viewModel.userSearchResults.collectAsStateWithLifecycle()
                val isLoading = viewModel.isLoading.collectAsStateWithLifecycle()

                selectedType?.let { it ->
                    TypeChips(
                        selectedType = it,
                        onTypeSelected = { viewModel.setType(it) },
                        viewModel = viewModel
                    )
                }

                SearchBarNoFilter(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onSearch = {
                        viewModel.performSearchResetPage(searchQuery)
                    },
                )

                if (isLoading.value && searchResults.value.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    if (isLandscape) {
                        SearchResultsUsers(
                            results = searchResults.value,
                            navController,
                            imageLoader,
                            apolloClient,
                            isLoadingMore,
                            hasNextPage,
                            viewModel,
                        )
                    } else {
                        SearchResultsUsers(
                            results = searchResults.value,
                            navController,
                            imageLoader,
                            apolloClient,
                            isLoadingMore,
                            hasNextPage,
                            viewModel,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onFilterClick: () -> Unit,
    onSortClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.weight(10f),
            placeholder = { Text("Search anime...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            shape = RoundedCornerShape(8.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch() }),

            )
        Spacer(modifier = Modifier.width(8.dp))


        Image(
            painter = painterResource(id = R.drawable.ic_filter),
            contentDescription = "Filter",
            modifier = Modifier
                .size(24.dp) // Adjust the size here
                .clickable(onClick = onFilterClick)
                .weight(1f),
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onBackground)
        )
        Spacer(modifier = Modifier.width(24.dp))

        Image(
            painter = painterResource(id = R.drawable.ic_down_arrow),
            contentDescription = "Sort",
            modifier = Modifier
                .size(24.dp) // Adjust the size here
                .clickable(onClick = onSortClick)
                .weight(1f),
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onBackground)
        )

    }
}

@Composable
fun SearchBarNoFilter(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text("Search anime...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        colors = TextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        shape = RoundedCornerShape(8.dp),
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
    )
}

@Composable
fun SelectedGenreChips(viewModel: SearchViewModel) {
    val selectedGenres = viewModel.selectedGenre.collectAsState().value
    val selectedTags = viewModel.selectedTag.collectAsState().value
    if (!selectedGenres.isNullOrEmpty() || !selectedTags.isNullOrEmpty()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            selectedGenres.orEmpty().forEach { genre ->
                AssistChip(
                    onClick = {
                        viewModel.deleteGenre(genre)
                        viewModel.applyFilters()
                    },
                    label = {
                        Text(
                            text = genre,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove $genre",
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        trailingIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            selectedTags.orEmpty().forEach { tag ->
                AssistChip(
                    onClick = {
                        viewModel.deleteTag(tag)
                        viewModel.applyFilters()
                    },
                    label = {
                        Text(
                            text = "#$tag",
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove $tag",
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        trailingIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
        }
    }
}

@Composable
fun TypeChips(
    selectedType: String,
    onTypeSelected: (String) -> Unit,
    viewModel: SearchViewModel
) {
    val types = listOf("ANIME", "MANGA", "CHARACTER", "STAFF", "STUDIO", "USER")

    LazyRow(
        modifier = Modifier
            .fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(types.size) { type ->
            FilterChip(
                selected = types[type] == selectedType,
                onClick = { if (types[type] != selectedType) {onTypeSelected(types[type]); viewModel.resetFormat()} },
                label = { Text(types[type]) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    }
}

@Composable
fun SearchResults(
    results: List<Media>,
    navController: NavController,
    imageLoader: ImageLoader,
    viewModel: SearchViewModel,
    isLoadingMore: Boolean,
    hasNextPage: Boolean
) {
    val context = LocalContext.current

    LazyVerticalGrid(
        columns = GridCells.Adaptive(100.dp),
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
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
    viewModel: SearchViewModel
) {
    val context = LocalContext.current

    LazyVerticalGrid(
        columns = GridCells.Adaptive(100.dp),
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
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
    viewModel: SearchViewModel
) {
    val context = LocalContext.current

    LazyVerticalGrid(
        columns = GridCells.Adaptive(100.dp),
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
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
fun SearchResultsStudio(
    results: List<StudioSearchResult>,
    navController: NavController,
    imageLoader: ImageLoader,
    apolloClient: ApolloClient,
    isLoadingMore: Boolean,
    hasNextPage: Boolean,
    viewModel: SearchViewModel
) {
    val context = LocalContext.current

    LazyVerticalGrid(
        columns = GridCells.Adaptive(100.dp),
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(results.size) { index ->
            StudioCard(studio = results[index], navController, imageLoader, context, apolloClient)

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

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(results.size) { index ->
            UserCard(user = results[index], navController, apolloClient)

            if (index == results.size - 4 && !isLoadingMore && hasNextPage) {
                LaunchedEffect(Unit) {
                    viewModel.loadNextPage()
                }
            }
        }
    }
}

@Composable
fun FilterDialog(
    onDismiss: () -> Unit,
    viewModel: SearchViewModel,
    onApply: () -> Unit,
    navController: NavController,
    isLandscape: Boolean
) {

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Filters", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))

                if (isLandscape) {
                    Row(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.weight(1f)) {
                            ScrollableFilterSections(viewModel)
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            ScrollableAdditionalFilterSections(viewModel, navController)
                        }
                    }
                } else {
                    FilterSections(viewModel)
                    AdditionalFilterSections(viewModel, navController)
                }

                Spacer(modifier = Modifier.height(8.dp))
                ActionButtons(viewModel, onApply)
            }
        }
    }
}

@Composable
fun ScrollableFilterSections(viewModel: SearchViewModel) {
    ScrollableColumn {
        FilterSections(viewModel)
    }
}

@Composable
fun ScrollableAdditionalFilterSections(
    viewModel: SearchViewModel,
    navController: NavController
) {
    ScrollableColumn {
        AdditionalFilterSections(viewModel, navController)
    }
}

@Composable
fun ScrollableColumn(content: @Composable ColumnScope.() -> Unit) {
    LazyColumn {
        item {
            Column(content = content)
        }
    }
}

@SuppressLint("StateFlowValueCalledInComposition")
@Composable
fun FilterSections(viewModel: SearchViewModel) {

    if(viewModel.selectedType.value == "ANIME") {
        CompactFilterSection(
            "Season Year",
            viewModel.seasonYears,
            viewModel.selectedSeasonYear.collectAsState().value
        ) { viewModel.setSeasonYear(it) }
        CompactFilterSection(
            "Season",
            viewModel.seasons,
            viewModel.selectedSeason.collectAsState().value
        ) { viewModel.setSeason(it) }
    }
    if (viewModel.selectedType.value == "ANIME") {
        CompactFilterSection(
            "Format",
            viewModel.formats,
            viewModel.selectedFormat.collectAsState().value
        ) { viewModel.setFormat(it) }
    }
    else if (viewModel.selectedType.value == "MANGA") {
        CompactFilterSection(
            "Format",
            viewModel.formatsManga,
            viewModel.selectedFormat.collectAsState().value
        ) { viewModel.setFormat(it) }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(
            checked = viewModel.isAdult.collectAsState().value,
            onCheckedChange = { viewModel.setAdult(it) }
        )
        Text("Adult", fontSize = 14.sp)
    }
}

@SuppressLint("StateFlowValueCalledInComposition")
@Composable
fun AdditionalFilterSections(
    viewModel: SearchViewModel,
    navController: NavController
) {

    Column {
        Text("Genres", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.horizontalScroll(rememberScrollState())) {
            TextButton(onClick = { navController.navigate("genre") }) {
                Text("Select Genre")
            }
            Spacer(modifier = Modifier.width(4.dp))
            if (viewModel.selectedGenre.collectAsState().value?.isNotEmpty() == true) {
                TextButton(onClick = { viewModel.resetGenres() }) {
                    Text("Reset")
                }
            }
        }


        Row(verticalAlignment = Alignment.CenterVertically){
            viewModel.selectedGenre.collectAsState().value?.forEach {
                AssistChip(
                    label = { Text(text = it, color = Color.White) },
                    colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.background),
                    onClick = {viewModel.deleteGenre(it)})
                Spacer(modifier = Modifier.width(4.dp))
            }
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(
            checked = viewModel.isOnMyList.collectAsState().value,
            onCheckedChange = { viewModel.setOnMyList(it) }
        )
        Text("On My List", fontSize = 14.sp)
    }
    CompactFilterSection(
        "Country of Origin",
        viewModel.countries,
        viewModel.selectedCountry.collectAsState().value
    ) { viewModel.setCountry(it) }
    CompactFilterSection(
        "Status",
        viewModel.statuses,
        viewModel.selectedStatus.collectAsState().value
    ) { viewModel.setStatus(it) }

}

@Composable
fun ActionButtons(viewModel: SearchViewModel, onApply: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
        TextButton(onClick = {
            viewModel.resetFilters(search)
        }, modifier = Modifier.weight(1f)) {
            Text("Reset", fontSize = 14.sp)
        }
        Spacer(modifier = Modifier.width(4.dp))
        Button(
            onClick = {
                viewModel.applyFilters()
                onApply()
            },
            modifier = Modifier.weight(1f)
        ) {
            Text("Apply", fontSize = 14.sp)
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

@Composable
fun SortDialog(onDismiss: () -> Unit, viewModel: SearchViewModel) {
    val sortOptions = listOf("Matching", "Score", "Popularity", "Trending", "Just Updated", "Favorites")
    val selected = viewModel.currentSortOption.collectAsState().value

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            ScrollableColumn {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Sort By", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    sortOptions.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setSortOption(option)
                                    onDismiss()
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected == option,
                                onClick = {
                                    viewModel.setSortOption(option)
                                    onDismiss()
                                }
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(option, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

 */