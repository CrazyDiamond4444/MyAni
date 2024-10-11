package com.example.myani.helper

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.api.Optional
import com.example.ToggleFavouriteMutation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

suspend fun toggleAnimeFavorite(apolloClient: ApolloClient, id: Int, mediaType: String): Boolean {
    val response = when(mediaType) {
        "ANIME" -> {
            apolloClient.mutation(ToggleFavouriteMutation(animeId = Optional.presentIfNotNull(id)))
                .execute()
        }
        "MANGA" -> {
            apolloClient.mutation(ToggleFavouriteMutation(mangaId = Optional.presentIfNotNull(id)))
                .execute()
        }
        "CHARACTER" -> {
            apolloClient.mutation(ToggleFavouriteMutation(characterId = Optional.presentIfNotNull(id)))
                .execute()
        }
        "STAFF" -> {
            apolloClient.mutation(ToggleFavouriteMutation(staffId = Optional.presentIfNotNull(id)))
                .execute()
        }
        "STUDIO" -> {
            apolloClient.mutation(ToggleFavouriteMutation(studioId = Optional.presentIfNotNull(id)))
                .execute()
        }
        else -> {
            // Handle unsupported media type
            return false
        }
    }

    // Check for errors in the response
    return !response.hasErrors() && response.data != null
}