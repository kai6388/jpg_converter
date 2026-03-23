package com.example.tiffconverter.di

import com.example.tiffconverter.data.api.ApiKeyInterceptor
import com.example.tiffconverter.data.storage.SecurePreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideApiKeyInterceptor(prefs: SecurePreferences): ApiKeyInterceptor =
        ApiKeyInterceptor(prefs)
}
