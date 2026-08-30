package com.example.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Retrofit network client configured for Wishjinny.com API endpoints.
 * Includes header interceptors for real-time delta synchronization, dynamic auth, and device telemetry.
 */
object NetworkClient {
    // Official Wishjinny.com Base URL configured for real-time synchronization
    const val WISH_JINNY_BASE_URL = "https://Wishjinny.com/api/v1/"
    private const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/"

    val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    val headerInterceptor: WishJinnyHeaderInterceptor = WishJinnyHeaderInterceptor.instance

    val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(headerInterceptor)
        .addInterceptor(loggingInterceptor)
        .retryOnConnectionFailure(true)
        .build()

    val wishJinnyService: WishJinnyApiService by lazy {
        createWishJinnyService(WISH_JINNY_BASE_URL)
    }

    val geminiService: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(GEMINI_BASE_URL)
            .client(
                OkHttpClient.Builder()
                    .connectTimeout(60, TimeUnit.SECONDS)
                    .readTimeout(60, TimeUnit.SECONDS)
                    .writeTimeout(60, TimeUnit.SECONDS)
                    .addInterceptor(loggingInterceptor)
                    .build()
            )
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    /**
     * Factory function to create custom Retrofit service instance if a custom base URL or client is required.
     */
    fun createWishJinnyService(
        baseUrl: String = WISH_JINNY_BASE_URL,
        customOkHttpClient: OkHttpClient = okHttpClient
    ): WishJinnyApiService {
        val normalizedUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        return Retrofit.Builder()
            .baseUrl(normalizedUrl)
            .client(customOkHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(WishJinnyApiService::class.java)
    }
}
