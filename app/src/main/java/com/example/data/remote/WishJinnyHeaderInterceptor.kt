package com.example.data.remote

import android.os.Build
import okhttp3.Interceptor
import okhttp3.Response
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

/**
 * Interceptor for Wishjinny.com Retrofit API client.
 * Injects required standard HTTP headers, dynamic authentication credentials,
 * device telemetry, and synchronization timestamps to prepare for real-time synchronization.
 */
class WishJinnyHeaderInterceptor private constructor() : Interceptor {

    companion object {
        val instance: WishJinnyHeaderInterceptor by lazy { WishJinnyHeaderInterceptor() }

        private val authToken = AtomicReference<String?>(null)
        private val apiKey = AtomicReference<String?>("wj_live_pk_app_sync")
        private val lastSyncTimestamp = AtomicLong(0L)
        private val deviceSessionId = AtomicReference<String>("wj-dev-" + System.currentTimeMillis())

        fun setAuthToken(token: String?) {
            authToken.set(token)
        }

        fun getAuthToken(): String? = authToken.get()

        fun setApiKey(key: String?) {
            apiKey.set(key)
        }

        fun setLastSyncTimestamp(timestamp: Long) {
            lastSyncTimestamp.set(timestamp)
        }

        fun getLastSyncTimestamp(): Long = lastSyncTimestamp.get()

        fun setDeviceSessionId(sessionId: String) {
            deviceSessionId.set(sessionId)
        }
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val requestBuilder = originalRequest.newBuilder()

        // Core Content & Protocol Headers
        requestBuilder.header("Accept", "application/json")
        requestBuilder.header("Content-Type", "application/json")
        requestBuilder.header("User-Agent", "WishJinny-Android/1.0.0 (Linux; Android ${Build.VERSION.RELEASE}; ${Build.MODEL})")
        requestBuilder.header("X-App-Platform", "Android")
        requestBuilder.header("X-App-Version", "1.0.0")
        requestBuilder.header("X-App-Package", "com.aistudio.wishjinny")
        requestBuilder.header("X-Client-Id", "wishjinny-mobile-client")
        requestBuilder.header("X-Requested-With", "XMLHttpRequest")

        // Localization Header
        requestBuilder.header("X-Device-Locale", Locale.getDefault().toLanguageTag())

        // API Key Header
        apiKey.get()?.let { key ->
            if (key.isNotEmpty()) {
                requestBuilder.header("X-Api-Key", key)
            }
        }

        // Real-Time Sync & Telemetry Headers
        val syncTs = lastSyncTimestamp.get()
        if (syncTs > 0L) {
            requestBuilder.header("X-Sync-Timestamp", syncTs.toString())
        }

        deviceSessionId.get()?.let { sessionId ->
            requestBuilder.header("X-Session-Id", sessionId)
        }

        // Bearer Authentication Token
        authToken.get()?.let { token ->
            if (token.isNotEmpty() && !originalRequest.headers.names().contains("Authorization")) {
                requestBuilder.header("Authorization", if (token.startsWith("Bearer ")) token else "Bearer $token")
            }
        }

        return chain.proceed(requestBuilder.build())
    }
}
