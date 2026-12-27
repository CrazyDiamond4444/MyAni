package com.example.myani.ui.lists

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** Top bar of the Anime and Manga tabs: pick a list, search your lists, sort. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MyListTopBar(
    title: String,
    searchHint: String,
    query: String,
    onQueryChange: (String) -> Unit,
    sort: ListSort,
    onSortChange: (ListSort) -> Unit,
    onPickList: () -> Unit,
    onBackClick: () -> Unit
) {
    var searching by rememberSaveable { mutableStateOf(false) }
    val stopSearching = {
        searching = false
        onQueryChange("")
    }
    BackHandler(enabled = searching, onBack = stopSearching)

    TopAppBar(
        navigationIcon = {
            IconButton(onClick = if (searching) stopSearching else onBackClick) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    if (searching) "Close search" else "Back",
                    Modifier.size(20.dp)
                )
            }
        },
        title = {
            if (searching) {
                SearchField(query, searchHint, onQueryChange)
            } else {
                Row(
                    Modifier.clickable(onClickLabel = "Choose list", onClick = onPickList).padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        title, Modifier.weight(1f, fill = false), maxLines = 1, overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Icon(Icons.Default.ArrowDropDown, null, Modifier.size(20.dp))
                }
            }
        },
        actions = {
            when {
                !searching -> IconButton(onClick = { searching = true }) { Icon(Icons.Default.Search, "Search") }
                query.isNotEmpty() -> IconButton(onClick = { onQueryChange("") }) { Icon(Icons.Default.Close, "Clear") }
            }
            SortMenu(sort, onSortChange)
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground,
            navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
            actionIconContentColor = MaterialTheme.colorScheme.onBackground
        )
    )
}

@Composable
private fun SearchField(query: String, hint: String, onQueryChange: (String) -> Unit) {
    val focus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    // Only when search is opened, not when coming back to results.
    LaunchedEffect(Unit) { if (query.isEmpty()) focus.requestFocus() }

    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth().focusRequester(focus),
        placeholder = { Text(hint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        textStyle = MaterialTheme.typography.bodyLarge,
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        )
    )
}

@Composable
private fun SortMenu(sort: ListSort, onSortChange: (ListSort) -> Unit) {
    var open by remember { mutableStateOf(false) }
    IconButton(onClick = { open = true }) { Icon(Icons.AutoMirrored.Filled.Sort, "Sort") }
    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
        ListSort.entries.forEach { option ->
            DropdownMenuItem(
                text = { Text(option.label) },
                onClick = {
                    open = false
                    onSortChange(option)
                },
                trailingIcon = { if (option == sort) Icon(Icons.Default.Check, "Selected") }
            )
        }
    }
}
