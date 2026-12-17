package com.example.insertcodeesalasdg.network

import okhttp3.Interceptor
import okhttp3.Response

class CabecerasUsuarioInterceptor(
    private val rol: () -> String?,
    private val email: () -> String?
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val builder = chain.request().newBuilder()
        rol()?.let { builder.header("X-Usuario-Rol", it) }
        email()?.let { builder.header("X-Usuario-Email", it) }
        return chain.proceed(builder.build())
    }
}