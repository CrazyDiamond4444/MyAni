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
import jakarta.inject.Named
import jakarta.inject.Singleton

const val bearerToken = "BEARER_TOKEN"

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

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
    @Named("notification_prefs")
    fun provideNotificationSharedPreferences(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences("notification_prefs", Context.MODE_PRIVATE)
    }

    @Provides
    @Singleton
    @Named("user_prefs")
    fun provideUserSharedPreferences(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
    }
}