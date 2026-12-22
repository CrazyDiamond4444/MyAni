package com.example.myani.data.network

import android.util.Log
import com.apollographql.apollo.api.ApolloRequest
import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.api.Mutation
import com.apollographql.apollo.api.Operation
import com.apollographql.apollo.api.http.HttpHeader
import com.apollographql.apollo.api.http.HttpRequest
import com.apollographql.apollo.api.http.HttpResponse
import com.apollographql.apollo.exception.ApolloNetworkException
import com.apollographql.apollo.interceptor.ApolloInterceptor
import com.apollographql.apollo.interceptor.ApolloInterceptorChain
import com.apollographql.apollo.network.http.HttpInterceptor
import com.apollographql.apollo.network.http.HttpInterceptorChain
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Logs every AniList request with its operation name and the remaining rate-limit budget, and
 * stops talking to AniList for `Retry-After` seconds once it answers 429.
 *
 * Filter logcat by the `AniListRateLimit` tag to see which operations use up the budget.
 *
 * The block is shared, because AniList counts every request against the same limit. While it lasts:
 * - reads fail right away with [RATE_LIMIT_MESSAGE], so screens show an error instead of a spinner;
 * - requests tagged with [WAIT_HEADER] (mutations and sign-in) wait it out, so edits aren't lost.
 */
@Singleton
class RateLimitInterceptor @Inject constructor() : HttpInterceptor {

    private val _blockedUntilMillis = MutableStateFlow(0L)

    /** Wall-clock time at which AniList accepts requests again; in the past when not blocked. */
    val blockedUntilMillis: StateFlow<Long> = _blockedUntilMillis.asStateFlow()

    override suspend fun intercept(request: HttpRequest, chain: HttpInterceptorChain): HttpResponse {
        val operation = request.headers.valueOf(OPERATION_NAME_HEADER) ?: "unknown"
        val canWait = request.headers.valueOf(WAIT_HEADER) != null
        // Both tags are only for this interceptor; strip them so they never leave the device.
        val outgoing = HttpRequest.Builder(request.method, request.url)
            .apply {
                request.headers
                    .filterNot { header -> INTERNAL_HEADERS.any { it.equals(header.name, ignoreCase = true) } }
                    .forEach { addHeader(it.name, it.value) }
                request.body?.let { body(it) }
            }
            .build()

        var attempt = 0
        while (true) {
            awaitUnblocked(operation, canWait)

            val response = chain.proceed(outgoing)
            val remaining = response.headers.valueOf("X-RateLimit-Remaining")
            val limit = response.headers.valueOf("X-RateLimit-Limit")
            Log.d(TAG, "$operation -> ${response.statusCode} (remaining $remaining/$limit)")
            if (response.statusCode != 429) return response

            val retryAfterSeconds = response.headers.valueOf("Retry-After")?.toLongOrNull()
                ?.coerceIn(1, MAX_RETRY_AFTER_SECONDS)
                ?: DEFAULT_RETRY_AFTER_SECONDS
            val blockedUntil = System.currentTimeMillis() + retryAfterSeconds * 1000
            _blockedUntilMillis.update { maxOf(it, blockedUntil) }
            Log.w(TAG, "$operation rate limited for ${retryAfterSeconds}s")
            response.body?.close()

            if (!canWait || attempt >= MAX_RETRIES) throw rateLimitException()
            attempt++
        }
    }

    private suspend fun awaitUnblocked(operation: String, canWait: Boolean) {
        while (true) {
            val waitMillis = _blockedUntilMillis.value - System.currentTimeMillis()
            if (waitMillis <= 0) return
            if (!canWait) {
                Log.w(TAG, "$operation skipped, rate limited for ${waitMillis / 1000}s more")
                throw rateLimitException()
            }
            Log.w(TAG, "$operation waiting ${waitMillis / 1000}s for the rate limit to reset")
            delay(waitMillis)
        }
    }

    private fun rateLimitException() = ApolloNetworkException(RATE_LIMIT_MESSAGE)

    companion object {
        const val RATE_LIMIT_MESSAGE = "AniList’s request limit was reached. Try again in a moment."

        /** Put on a request (any value) to wait for the limit to reset instead of failing. */
        const val WAIT_HEADER = "X-MyAni-Wait"

        internal const val TAG = "AniListRateLimit"
        internal const val OPERATION_NAME_HEADER = "X-MyAni-Operation"
        private val INTERNAL_HEADERS = listOf(OPERATION_NAME_HEADER, WAIT_HEADER)
        private const val MAX_RETRIES = 2
        private const val DEFAULT_RETRY_AFTER_SECONDS = 60L
        private const val MAX_RETRY_AFTER_SECONDS = 120L
    }
}

private fun List<HttpHeader>.valueOf(name: String): String? =
    firstOrNull { it.name.equals(name, ignoreCase = true) }?.value

/** Tags each HTTP request with what [RateLimitInterceptor] needs to know about its operation. */
class OperationNameInterceptor : ApolloInterceptor {
    override fun <D : Operation.Data> intercept(
        request: ApolloRequest<D>,
        chain: ApolloInterceptorChain
    ): Flow<ApolloResponse<D>> = chain.proceed(
        request.newBuilder()
            .addHttpHeader(RateLimitInterceptor.OPERATION_NAME_HEADER, request.operation.name())
            .apply {
                if (request.operation is Mutation<*>) addHttpHeader(RateLimitInterceptor.WAIT_HEADER, "1")
            }
            .build()
    )
}

/**
 * What to tell the user when a response came back without usable data. Cache-first reads report the
 * cache miss first and carry the network failure as a suppressed exception, so prefer that one.
 */
fun ApolloResponse<*>.failureMessage(): String {
    val failure = exception?.let { it.suppressedExceptions.lastOrNull() ?: it }
    // With a cause it's a real connection problem; Apollo's own text for that isn't for users.
    if (failure is ApolloNetworkException && failure.cause != null) {
        return "Couldn’t reach AniList. Check your connection and try again."
    }
    return failure?.message
        ?: errors?.firstOrNull()?.message
        ?: "Couldn’t load this from AniList."
}
