package com.example.myani.data.user.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.cache.normalized.ApolloStore
import com.apollographql.apollo.cache.normalized.FetchPolicy
import com.apollographql.apollo.cache.normalized.api.MemoryCacheFactory
import com.apollographql.apollo.cache.normalized.fetchPolicy
import com.apollographql.apollo.cache.normalized.store
import com.example.myani.data.network.ClearCacheOnMutationInterceptor
import com.example.myani.data.network.OperationNameInterceptor
import com.example.myani.data.network.RateLimitInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    /**
     * The app's only ApolloClient. Queries go to the network unless a call opts into
     * [FetchPolicy.CacheFirst] (the detail screens do); responses are kept in a small in-memory
     * cache that expires after [CACHE_EXPIRY_MILLIS] and is cleared after any mutation.
     */
    @Provides
    @Singleton
    fun provideApolloClient(
        authInterceptor: AuthInterceptor,
        rateLimitInterceptor: RateLimitInterceptor
    ): ApolloClient {
        val store = ApolloStore(
            MemoryCacheFactory(maxSizeBytes = CACHE_SIZE_BYTES, expireAfterMillis = CACHE_EXPIRY_MILLIS)
        )
        return ApolloClient.Builder()
            .serverUrl("https://graphql.anilist.co")
            .addHttpInterceptor(authInterceptor)
            .addHttpInterceptor(rateLimitInterceptor)
            .store(store)
            .addInterceptor(ClearCacheOnMutationInterceptor(store))
            .addInterceptor(OperationNameInterceptor())
            .fetchPolicy(FetchPolicy.NetworkOnly)
            .build()
    }

    private const val CACHE_SIZE_BYTES = 10 * 1024 * 1024
    private const val CACHE_EXPIRY_MILLIS = 10 * 60 * 1000L

    @Provides
    @Singleton
    fun providesUserPreferencesRepository(dataStore: DataStore<Preferences>): UserPreferencesRepository {
        return UserPreferencesRepository(dataStore)
    }

    @Provides
    @Singleton
    fun providesUserSettingsRepository(dataStore: DataStore<Preferences>): UserSettingsRepository {
        return UserSettingsRepositoryImpl(dataStore)
    }

    @Provides
    @Singleton
    fun providesUserViewModel(userPreferencesRepository: UserPreferencesRepository): UserViewModel {
        return UserViewModel(userPreferencesRepository)
    }


    @Provides
    @Singleton
    fun provideUserFlow(repository: UserPreferencesRepository): Flow<User> {
        return repository.getUser2().filterNotNull()
    }
}

