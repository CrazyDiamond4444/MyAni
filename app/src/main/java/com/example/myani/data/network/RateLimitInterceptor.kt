package com.example.myani.data.network

import android.util.Log
import com.apollographql.apollo.api.ApolloRequest
import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.api.Operation
import com.apollographql.apollo.interceptor.ApolloInterceptor
import com.apollographql.apollo.interceptor.ApolloInterceptorChain
import kotlinx.coroutines.flow.Flow
import com.apollographql.apollo.api.http.HttpRequest
import com.apollographql.apollo.api.http.HttpResponse
import com.apollographql.apollo.network.http.HttpInterceptor
import com.apollographql.apollo.network.http.HttpInterceptorChain
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Logs every AniList request with its operation name and the remaining rate-limit budget, and
 * waits out `Retry-After` when AniList answers 429 instead of letting the UI hammer it again.
 *
 * Filter logcat by the `AniListRateLimit` tag to see which operations use up the budget.
 *
 * The block is shared: while one request is waiting out a 429, every other request waits too,
 * because AniList counts them all against the same limit.
 */
@Singleton
class RateLimitInterceptor @Inject constructor() : HttpInterceptor {

    @Volatile
    private var blockedUntilMillis = 0L

    override suspend fun intercept(request: HttpRequest, chain: HttpInterceptorChain): HttpResponse {
        // The tag comes from OperationNameInterceptor; strip it so it never leaves the device.
        val operation = request.headers
            .firstOrNull { it.name.equals(OPERATION_NAME_HEADER, ignoreCase = true) }
            ?.value ?: "unknown"
        val outgoing = HttpRequest.Builder(request.method, request.url)
            .apply {
                request.headers
                    .filterNot { it.name.equals(OPERATION_NAME_HEADER, ignoreCase = true) }
                    .forEach { addHeader(it.name, it.value) }
                request.body?.let { body(it) }
            }
            .build()

        var attempt = 0
        while (true) {
            val waitMillis = blockedUntilMillis - System.currentTimeMillis()
            if (waitMillis > 0) {
                Log.w(TAG, "$operation waiting ${waitMillis / 1000}s for the rate limit to reset")
                delay(waitMillis)
            }

            val response = chain.proceed(outgoing)
            val remaining = response.header("X-RateLimit-Remaining")
            val limit = response.header("X-RateLimit-Limit")
            Log.d(TAG, "$operation -> ${response.statusCode} (remaining $remaining/$limit)")

            if (response.statusCode != 429 || attempt >= MAX_RETRIES) return response

            val retryAfterSeconds = response.header("Retry-After")?.toLongOrNull()
                ?.coerceIn(1, MAX_RETRY_AFTER_SECONDS)
                ?: DEFAULT_RETRY_AFTER_SECONDS
            blockedUntilMillis = maxOf(
                blockedUntilMillis,
                System.currentTimeMillis() + retryAfterSeconds * 1000
            )
            Log.w(TAG, "$operation rate limited, retrying after ${retryAfterSeconds}s")
            response.body?.close()
            attempt++
        }
    }

    private fun HttpResponse.header(name: String): String? =
        headers.firstOrNull { it.name.equals(name, ignoreCase = true) }?.value

    internal companion object {
        const val TAG = "AniListRateLimit"
        const val OPERATION_NAME_HEADER = "X-MyAni-Operation"
        const val MAX_RETRIES = 2
        const val DEFAULT_RETRY_AFTER_SECONDS = 60L
        const val MAX_RETRY_AFTER_SECONDS = 120L
    }
}

/** Tags each HTTP request with its GraphQL operation name so [RateLimitInterceptor] can log it. */
class OperationNameInterceptor : ApolloInterceptor {
    override fun <D : Operation.Data> intercept(
        request: ApolloRequest<D>,
        chain: ApolloInterceptorChain
    ): Flow<ApolloResponse<D>> = chain.proceed(
        request.newBuilder()
            .addHttpHeader(RateLimitInterceptor.OPERATION_NAME_HEADER, request.operation.name())
            .build()
    )
}
