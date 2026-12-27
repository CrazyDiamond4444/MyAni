package com.example.myani.ui.home

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.apollographql.apollo.ApolloClient
import com.example.myani.data.user.datastore.User
import com.example.myani.ui.items.ListEditor
import com.example.myani.ui.media.AnimeDetailsViewModel
import com.example.myani.ui.media.AnimeDetailsViewModelFactory

/**
 * The list editor for a card held on the Home screen.
 *
 * [session] must be new each time the editor opens: it gives every edit its own view model, so a
 * late response from one title can never end up in the entry of the next.
 */
@Composable
internal fun HomeListEditor(
    mediaId: Int,
    session: Int,
    apolloClient: ApolloClient,
    user: User,
    onDismiss: () -> Unit
) {
    val viewModel: AnimeDetailsViewModel = viewModel(
        key = "homeListEditor-$session",
        factory = AnimeDetailsViewModelFactory(apolloClient, user)
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Saving sends the whole entry, so start from what AniList has now rather than a cached copy.
    LaunchedEffect(viewModel) { viewModel.fetchAnimeDetails(mediaId, fresh = true) }

    val media = state.mediaDetails
    val error = state.error
    when {
        media != null -> ListEditor(media = media, viewModel = viewModel, onDismiss = onDismiss)
        error != null && !state.isLoading -> AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Couldn’t open the editor") },
            text = { Text(error) },
            confirmButton = {
                TextButton(onClick = { viewModel.fetchAnimeDetails(mediaId, fresh = true) }) { Text("Retry") }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
        )
        else -> Dialog(onDismissRequest = onDismiss) { CircularProgressIndicator() }
    }
}
