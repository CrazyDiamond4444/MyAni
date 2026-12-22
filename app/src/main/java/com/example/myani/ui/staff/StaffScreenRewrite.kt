package com.example.myani.ui.staff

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
import androidx.navigation.NavController
import com.apollographql.apollo.ApolloClient
import com.example.myani.helper.navigateToAnimeDetails
import com.example.myani.ui.items.*

@Composable
fun StaffScreenRewrite(
    staffId: Int,
    viewModel: StaffDetailViewModel,
    apolloClient: ApolloClient,
    onBack: () -> Unit = {},
    navController: NavController,
    showAdult: Boolean = false
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val person = state.staffDetails
    LaunchedEffect(staffId) {
        viewModel.fetchStaffDetails(staffId)
    }
    DetailScaffold(
        label = "Staff",
        actions = person?.let {
            DetailActions(it.id, "STAFF", it.siteUrl, it.favourites, it.isFavourite, it.isFavouriteBlocked)
        },
        client = apolloClient,
        onBack = onBack,
        failed = state.error != null,
        onRetry = { viewModel.fetchStaffDetails(staffId) }
    ) {
        if (person != null) {
            val roles = remember(state.staffCharacters, showAdult) {
                state.staffCharacters?.edges.orEmpty()
                    .filter { showAdult || !it.node.isAdult }
                    .flatMap { edge ->
                        edge.characters.map { character ->
                            Credit(character.id, character.name.usable() ?: "Unknown character",
                                character.image.large, edge.node.title.displayTitle())
                        }
                    }.distinctBy { it.id to it.caption }
            }
            val works = remember(state.staffMedia, showAdult) {
                state.staffMedia?.edges.orEmpty()
                    .filter { it.node.id > 0 && (showAdult || !it.node.isAdult) }
                    .map { edge ->
                        Credit(edge.node.id, edge.node.title.displayTitle(), edge.node.coverImage.large,
                            edge.staffRole.usable() ?: edge.node.format.formatLabel(), edge.node.averageScore)
                    }
            }
            val rolePages = state.staffCharacters?.pageInfo
            val workPages = state.staffMedia?.pageInfo
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    ProfileIdentity(
                        name = person.name.full.usable() ?: person.name.userPreferred.usable()
                            ?: person.name.native.usable() ?: "Unknown staff member",
                        nativeName = person.name.native,
                        image = person.image.large.usable() ?: person.image.medium,
                        occupation = person.occupations.take(3).joinToString("  ·  "),
                        facts = listOf(
                            "Born" to person.dateOfBirth.profileDate(),
                            "Age" to person.age.takeIf { it > 0 }?.toString(),
                            "Hometown" to person.homeTown,
                            "Language" to person.language,
                            "Gender" to person.gender,
                            "Blood type" to person.bloodType,
                            "Died" to person.dateOfDeath.profileDate()
                        )
                    )
                }
                person.description.usable()?.let { item { Biography(it) } }
                item {
                    LaunchedEffect(staffId) { viewModel.fetchStaffCharacters(staffId) }
                    CreditShelf(
                        title = "Voice roles",
                        credits = roles,
                        loading = state.loadingRoles,
                        failed = state.rolesFailed,
                        hasMore = rolePages?.hasNextPage == true,
                        onMore = { viewModel.fetchStaffCharacters(staffId, (rolePages?.currentPage ?: 0) + 1) },
                        onOpen = { navController.navigate("character/$it") }
                    )
                }
                item {
                    LaunchedEffect(staffId) { viewModel.fetchStaffMedia(staffId) }
                    CreditShelf(
                        title = "Other works",
                        credits = works,
                        loading = state.loadingWorks,
                        failed = state.worksFailed,
                        hasMore = workPages?.hasNextPage == true,
                        onMore = { viewModel.fetchStaffMedia(staffId, (workPages?.currentPage ?: 0) + 1) },
                        onOpen = { navigateToAnimeDetails(it, navController) }
                    )
                }
            }
        }
    }
}
