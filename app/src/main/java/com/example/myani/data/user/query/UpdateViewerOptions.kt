package com.example.myani.data.user.query

import com.apollographql.apollo.ApolloClient
import com.example.ViewerInformationQuery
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
        val response = apolloClient.query(ViewerInformationQuery()).addHttpHeader("Authorization", "Bearer $accessToken").execute()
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

