package com.github.labpro22.a17.nimons360.data.remote

import retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit

object RetrofitClient {
    @Volatile
    private var _instance: ApiService? = null
    private const val BASE_URL = "https://mad.labpro.hmif.dev/"

    private val client = HttpProvider.client
    private val json = HttpProvider.json

    fun getInstance(): ApiService {
        return _instance ?: synchronized(this) {
            _instance ?: buildApiService().also { _instance = it }
        }
    }

    private fun buildApiService(): ApiService {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(ApiService::class.java)
    }
}