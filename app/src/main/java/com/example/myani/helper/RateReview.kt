package com.example.myani.helper

import com.apollographql.apollo.ApolloClient
import com.example.RateReviewMutation
import com.example.type.ReviewRating

suspend fun RateReview(reviewId : Int, review: ReviewRating?, apolloClient: ApolloClient) : Boolean {
    val response =
        apolloClient.mutation(RateReviewMutation(reviewId = reviewId, rating = review!!)).execute()

    return !response.hasErrors() && response.data != null
}