package com.rivera.overload.core.network

import com.rivera.overload.auth.data.AuthRepository
import com.rivera.overload.core.session.TokenStore
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

private const val MAX_ATTEMPTS = 2
private const val BEARER_PREFIX = "Bearer "

/**
 * Se dispara SOLO cuando el servidor responde 401: renueva el token y
 * reintenta el request original. Transparente para el resto de la app.
 */
class TokenAuthenticator(
    private val tokenStore: TokenStore,
    private val authRepository: AuthRepository,
) : Authenticator {

    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        // Freno de seguridad: si ya reintentamos y sigue en 401, el problema no
        // es un token vencido (fue revocado). Cortamos para no entrar en loop.
        if (response.attemptCount() >= MAX_ATTEMPTS) return null

        val failedToken = response.request.header("Authorization")?.removePrefix(BEARER_PREFIX)

        // OkHttp llama a authenticate() desde varios hilos: si 3 requests fallan
        // a la vez, sin este lock se dispararian 3 refresh en paralelo y el
        // backend revocaria los tokens de los ultimos dos.
        synchronized(lock) {
            val currentToken = runBlocking { tokenStore.getAccessToken() }

            // Otro hilo ya refresco mientras esperabamos el lock: reusamos su token.
            if (currentToken != null && currentToken != failedToken) {
                return response.request.withToken(currentToken)
            }

            val newToken = runBlocking { authRepository.refresh().getOrNull() }
                ?: return null // refresh fallo: la sesion murio, no hay nada que reintentar

            return response.request.withToken(newToken)
        }
    }

    private fun Request.withToken(token: String): Request =
        newBuilder().header("Authorization", BEARER_PREFIX + token).build()

    /** Cuantas veces se intento ya este request (siguiendo la cadena priorResponse). */
    private fun Response.attemptCount(): Int {
        var count = 1
        var prior = priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
