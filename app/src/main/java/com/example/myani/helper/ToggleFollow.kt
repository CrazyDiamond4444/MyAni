package com.example.myani.helper

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.ToggleFavouriteMutation
import com.example.ToggleFollowMutation

suspend fun toggleFollow(apolloClient: ApolloClient, id: Int): Boolean {
    val response =
        apolloClient.mutation(ToggleFollowMutation(userId = Optional.presentIfNotNull(id)))
            .execute()

    return !response.hasErrors() && response.data != null
}