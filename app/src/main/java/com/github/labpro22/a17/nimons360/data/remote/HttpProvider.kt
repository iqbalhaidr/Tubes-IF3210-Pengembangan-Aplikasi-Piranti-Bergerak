package com.github.labpro22.a17.nimons360.data.remote

import com.github.labpro22.a17.nimons360.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

object HttpProvider {
    val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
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

        OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
    }
}