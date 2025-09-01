package com.example.myani.data.user.datastore

import com.apollographql.apollo.api.http.HttpRequest
import com.apollographql.apollo.api.http.HttpResponse
import com.apollographql.apollo.network.http.HttpInterceptor
import com.apollographql.apollo.network.http.HttpInterceptorChain
import jakarta.inject.Inject
import jakarta.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val prefsRepository: UserPreferencesRepository
) : HttpInterceptor {

    override suspend fun intercept(
        request: HttpRequest,
        chain: HttpInterceptorChain
    ): HttpResponse {
        // Fetch the latest token from the repository. .first() gets the current value.
        val token = prefsRepository.getToken()

        if (token?.isEmpty() == true)
            println("empty token !!!")

        println("toke: $token")

        val newRequest = if (token?.isEmpty() == true || token == null) {
            request // No token, proceed with the original request
        } else {
            // Add the "Authorization" header
            request.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        }

        return chain.proceed(newRequest)
    }
}