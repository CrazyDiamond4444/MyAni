package com.example.myani.data.network

import com.apollographql.apollo.api.ApolloRequest
import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.api.Mutation
import com.apollographql.apollo.api.Operation
import com.apollographql.apollo.cache.normalized.ApolloStore
import com.apollographql.apollo.interceptor.ApolloInterceptor
import com.apollographql.apollo.interceptor.ApolloInterceptorChain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach

/**
 * Detail screens read from the normalized cache first. Any mutation (favourite, list edit,
 * follow, like, vote…) can change what those screens show, so the whole cache is dropped after
 * one completes and the next visit fetches fresh data.
 */
class ClearCacheOnMutationInterceptor(private val store: ApolloStore) : ApolloInterceptor {
    override fun <D : Operation.Data> intercept(
        request: ApolloRequest<D>,
        chain: ApolloInterceptorChain
    ): Flow<ApolloResponse<D>> {
        val responses = chain.proceed(request)
        return if (request.operation is Mutation<*>) {
            responses.onEach { store.clearAll() }
        } else {
            responses
        }
    }
}
