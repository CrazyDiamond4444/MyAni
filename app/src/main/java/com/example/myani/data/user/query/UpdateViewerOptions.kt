package com.example.myani.data.user.query

import com.apollographql.apollo.ApolloClient
import com.example.ViewerInformationQuery
import com.example.myani.data.network.RateLimitInterceptor
import com.example.myani.data.user.datastore.UserViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

fun updateViewer(
    accessToken: String,
    userViewModel: UserViewModel,
    apolloClient: ApolloClient
) {
    CoroutineScope(Dispatchers.IO).launch {
        val response = apolloClient.query(ViewerInformationQuery())
            .addHttpHeader("Authorization", "Bearer $accessToken")
            // Sign-in needs this answer, so wait out a rate limit instead of failing.
            .addHttpHeader(RateLimitInterceptor.WAIT_HEADER, "1")
            .execute()
        userViewModel.saveViewerData(response.data, accessToken)
    }
}

fun updateViewer(
    userViewModel: UserViewModel,
    apolloClient: ApolloClient
) {
    CoroutineScope(Dispatchers.IO).launch {
        val response = apolloClient.query(ViewerInformationQuery()).execute()
        userViewModel.saveViewerData(response.data)
    }
}

