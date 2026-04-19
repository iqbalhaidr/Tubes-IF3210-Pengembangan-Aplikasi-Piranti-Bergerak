package com.github.labpro22.a17.nimons360.data.remote

import android.util.Log
import com.github.labpro22.a17.nimons360.BuildConfig
import com.github.labpro22.a17.nimons360.data.auth.TokenManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

object HttpProvider {
    val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        encodeDefaults = true
    }

    val client by lazy {
        val logging = HttpLoggingInterceptor().apply {
            // Only log the BODY in debug. In production, log NOTHING.
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        val authInterceptor = Interceptor { chain ->
            val token = runBlocking { TokenManager.tokenFlow.first() }
            Log.d("HttpProvider", "Token $token end")

            val request = chain.request().newBuilder()
                .apply { if (token != "") addHeader("Authorization", "Bearer $token") }
                .build()
            chain.proceed(request)
        }

        OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor(authInterceptor)
            .build()
    }
}