package com.example.myani.ui.character

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.apollographql.apollo.ApolloClient
import com.example.myani.helper.navigateToAnimeDetails
import com.example.myani.ui.items.*

@Composable
fun CharacterDetailScreenRewrite(
    characterId: Int,
    onBackPress: () -> Unit,
    viewModel: CharacterDetailViewModel,
    navController: NavHostController,
    apolloClient: ApolloClient,
    showAdult: Boolean = false
) {
    LaunchedEffect(characterId) { viewModel.fetchCharacterDetails(characterId) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val character = state.characterDetails
    DetailScaffold(
        label = "Character",
        actions = character?.let {
            DetailActions(characterId, "CHARACTER", it.siteUrl, it.favourites,
                it.isFavourite == true, it.isFavouriteBlocked == true)
        },
        client = apolloClient,
        onBack = onBackPress,
        failed = state.error != null,
        onRetry = { viewModel.fetchCharacterDetails(characterId) }
    ) {
        if (character != null) {
            val credits = remember(character.media, showAdult) {
                character.media.filter { showAdult || !it.isAdult }.map {
                    Credit(it.id, it.title.displayTitle(), it.coverImage.large,
                        it.format.formatLabel(), it.averageScore)
                }
            }
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    ProfileIdentity(
                        name = character.name?.full.usable() ?: character.name?.userPreferred.usable()
                            ?: character.name?.native.usable() ?: "Unknown character",
                        nativeName = character.name?.native,
                        image = character.image?.large.usable() ?: character.image?.medium,
                        facts = listOf(
                            "Birthday" to character.birthday.profileDate(),
                            "Age" to character.age,
                            "Gender" to character.gender,
                            "Blood type" to character.bloodType
                        )
                    )
                }
                character.description.usable()?.let { item { Biography(it) } }
                item {
                    CreditShelf(
                        title = "Appearances",
                        credits = credits,
                        loading = state.isLoading,
                        failed = state.error != null,
                        hasMore = state.hasMore,
                        onMore = { viewModel.loadPage(characterId) },
                        onOpen = { navigateToAnimeDetails(it, navController) }
                    )
                }
            }
        }
    }
}
