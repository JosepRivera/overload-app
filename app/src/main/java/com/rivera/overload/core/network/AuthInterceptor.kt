package com.rivera.overload.core.network

import com.rivera.overload.core.session.TokenStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Agrega `Authorization: Bearer <accessToken>` a cada request saliente.
 *
 * `runBlocking` es seguro aca: OkHttp ejecuta los interceptors en su propio
 * pool de hilos de background, nunca en el hilo principal.
 */
class AuthInterceptor(private val tokenStore: TokenStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val accessToken = runBlocking { tokenStore.getAccessToken() }

        val request = chain.request().newBuilder()
            .apply { accessToken?.let { header("Authorization", "Bearer $it") } }
            .build()

        return chain.proceed(request)
    }
}
