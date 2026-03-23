package com.example.tiffconverter.data.api

import com.example.tiffconverter.data.storage.SecurePreferences
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class ApiKeyInterceptor @Inject constructor(
    private val prefs: SecurePreferences,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .addHeader("X-API-Key", prefs.apiKey)
            .build()
        return chain.proceed(request)
    }
}
