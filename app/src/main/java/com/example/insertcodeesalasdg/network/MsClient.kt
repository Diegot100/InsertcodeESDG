package com.example.insertcodeesalasdg.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object MsClient {
    private const val BASE_EVENTOS = "http://10.0.2.2:8081/"
    private const val BASE_CAMARAS = "http://10.0.2.2:8082/"

    private val http: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(
                CabecerasUsuarioInterceptor(
                    rol = { SesionSupabase.rol },
                    email = { SesionSupabase.email }
                )
            )
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    private fun retrofit(base: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(base)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val eventosApi: EventosMsApi by lazy { retrofit(BASE_EVENTOS).create(EventosMsApi::class.java) }
    val camarasApi: CamarasMsApi by lazy { retrofit(BASE_CAMARAS).create(CamarasMsApi::class.java) }
}