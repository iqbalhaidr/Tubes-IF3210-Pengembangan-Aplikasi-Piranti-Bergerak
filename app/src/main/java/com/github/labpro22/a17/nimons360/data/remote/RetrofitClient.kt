package com.github.labpro22.a17.nimons360.data.remote

import retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit

object RetrofitClient {
    private const val BASE_URL = "https://mad.labpro.hmif.dev/"

    private val client = HttpProvider.client
    private val json = HttpProvider.json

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