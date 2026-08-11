package com.rivera.overload.core.network

import kotlinx.serialization.json.Json

/**
 * Unica instancia de Json de la app: la comparten el converter de Retrofit
 * y el parseo de errores, asi no se puede configurar distinto en cada lado.
 *
 * ignoreUnknownKeys = el backend puede agregar campos nuevos sin romper la app.
 */
val networkJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
}
