package com.example.myani.data.user.query

import android.content.Context
import com.apollographql.apollo.ApolloClient
import com.example.ViewerInformationQuery
import com.example.myani.data.user.datastore.UserViewModel
import com.example.myani.data.user.tokenmanage.TokenViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Singleton

fun updateViewer(
    accessToken: String,
    userViewModel: UserViewModel,
    context: Context,
    tokenViewModel: TokenViewModel,
    apolloClient: ApolloClient
) {
    CoroutineScope(Dispatchers.IO).launch {
        val response = apolloClient.query(ViewerInformationQuery()).addHttpHeader("Authorization", "Bearer $accessToken").execute()
        handleResponse(response.data, userViewModel, context, tokenViewModel, accessToken)
    }
}

fun updateViewer(
    userViewModel: UserViewModel,
    apolloClient: ApolloClient
) {
    CoroutineScope(Dispatchers.IO).launch {
        val response = apolloClient.query(ViewerInformationQuery()).execute()
        handleResponse(response.data, userViewModel)
    }
}

fun handleResponse(
    response: ViewerInformationQuery.Data?,
    userViewModel: UserViewModel,
    context: Context,
    tokenViewModel: TokenViewModel,
    accessToken: String
) {
    userViewModel.saveViewerData(response, context, tokenViewModel, accessToken)
}

fun handleResponse(
    response: ViewerInformationQuery.Data?,
    userViewModel: UserViewModel,
) {

    userViewModel.saveViewerData(response)
}


fun handleError(error: String) {
    println("Error: $error")
}

