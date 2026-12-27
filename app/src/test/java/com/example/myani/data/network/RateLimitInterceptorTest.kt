package com.example.myani.data.network

import com.apollographql.apollo.api.http.HttpHeader
import com.apollographql.apollo.api.http.HttpMethod
import com.apollographql.apollo.api.http.HttpRequest
import com.apollographql.apollo.api.http.HttpResponse
import com.apollographql.apollo.exception.ApolloNetworkException
import com.apollographql.apollo.network.http.HttpInterceptorChain
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class RateLimitInterceptorTest {

    /** Answers with the given status codes in order; every 429 asks to wait [retryAfter] seconds. */
    private class FakeAniList(private val retryAfter: Int, vararg codes: Int) : HttpInterceptorChain {
        private val codes = ArrayDeque(codes.toList())
        val received = mutableListOf<HttpRequest>()

        override suspend fun proceed(request: HttpRequest): HttpResponse {
            received += request
            return HttpResponse.Builder(codes.removeFirst())
                .addHeader("Retry-After", retryAfter.toString())
                .build()
        }
    }

    private val interceptor = RateLimitInterceptor()

    private fun request(vararg tags: String) = HttpRequest.Builder(HttpMethod.Post, "https://example.test")
        .addHeader("Accept", "application/json")
        .apply { tags.forEach { addHeader(it, "1") } }
        .build()

    @Test
    fun rateLimitedReadFailsRightAwayAndBlocksTheNextOne() {
        val aniList = FakeAniList(retryAfter = 60, 429)
        repeat(2) {
            val failure = assertThrows(ApolloNetworkException::class.java) {
                runBlocking { interceptor.intercept(request(), aniList) }
            }
            assertEquals(RateLimitInterceptor.RATE_LIMIT_MESSAGE, failure.message)
        }
        assertEquals("the second read must not reach AniList", 1, aniList.received.size)
        val secondsLeft = (interceptor.blockedUntilMillis.value - System.currentTimeMillis()) / 1000
        assertTrue("blocked for $secondsLeft s", secondsLeft in 55..60)
    }

    @Test
    fun taggedRequestWaitsAndRetries() = runBlocking {
        val aniList = FakeAniList(retryAfter = 1, 429, 200)
        val response = interceptor.intercept(request(RateLimitInterceptor.WAIT_HEADER), aniList)
        assertEquals(200, response.statusCode)
        assertEquals(2, aniList.received.size)
    }

    @Test
    fun internalTagsAreNotSent() = runBlocking {
        val aniList = FakeAniList(retryAfter = 1, 200)
        interceptor.intercept(
            request(RateLimitInterceptor.WAIT_HEADER, RateLimitInterceptor.OPERATION_NAME_HEADER), aniList
        )
        assertEquals(listOf(HttpHeader("Accept", "application/json")), aniList.received.single().headers)
    }
}
