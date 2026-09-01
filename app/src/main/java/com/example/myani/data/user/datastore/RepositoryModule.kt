package com.example.myani.data.user.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.apollographql.apollo.ApolloClient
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

    @Provides
    @Singleton
    fun provideApolloClient(authInterceptor: AuthInterceptor): ApolloClient {
        return ApolloClient.Builder()
            .serverUrl("https://graphql.anilist.co")
            .addHttpInterceptor(authInterceptor)
            .build()
    }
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

