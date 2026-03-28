package com.github.labpro22.a17.nimons360.data.remote

import com.github.labpro22.a17.nimons360.BuildConfig
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

object RetrofitClient {
    private const val BASE_URL = "https://mad.labpro.hmif.dev/"
    private val logging = HttpLoggingInterceptor().apply {
        // Only log the BODY in debug. In production, log NOTHING.
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    private val client by lazy {
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
    }

    val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    val instance: ApiService by lazy {
        try {
            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
            retrofit.create(ApiService::class.java)
        } catch (e: Throwable) {
            throw e
        }
    }
}