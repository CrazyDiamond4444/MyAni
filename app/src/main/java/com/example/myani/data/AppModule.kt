package com.example.myani.data

import android.content.Context
import android.content.SharedPreferences
import com.apollographql.apollo.ApolloClient
import com.example.myani.data.user.datastore.AuthInterceptor
import com.example.myani.data.user.datastore.UserPreferencesRepository
import com.example.myani.data.user.datastore.dataStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

const val bearerToken = "BEARER_TOKEN"

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // The UserPreferencesRepository is already annotated with @Singleton and @Inject,
    // so Hilt knows how to provide it automatically. No @Provides function is needed for it.

    @Provides
    @Singleton
    fun provideApolloClient(authInterceptor: AuthInterceptor): ApolloClient {
        // Hilt will automatically create and pass the AuthInterceptor instance here.
        return ApolloClient.Builder()
            .serverUrl("https://graphql.anilist.co")
            .addHttpInterceptor(authInterceptor) // Add the interceptor to the client
            .build()
    }

    @Provides
    @Singleton
    fun provideSharedPreferences(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences("notification_prefs", Context.MODE_PRIVATE)
    }
}