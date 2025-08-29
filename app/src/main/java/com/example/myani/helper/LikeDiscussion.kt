package com.example.myani.helper

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.example.LikeThreadMutation
import com.example.RateReviewMutation
import com.example.type.LikeableType
import com.example.type.ReviewRating

suspend fun LikeDiscussion(id: Int, apolloClient: ApolloClient) : Boolean {
    val response = apolloClient.mutation(LikeThreadMutation(toggleLikeV2Id = Optional.present(id), type = Optional.present(LikeableType.THREAD))).execute()

    return !response.hasErrors() && response.data != null
}