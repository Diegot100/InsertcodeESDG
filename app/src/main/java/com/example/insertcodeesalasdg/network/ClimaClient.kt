package com.example.insertcodeesalasdg.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ClimaClient {

    private val retrofit: Retrofit by lazy {
        val http = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val api: ClimaApi by lazy { retrofit.create(ClimaApi::class.java) }
}