package com.rivera.overload.core.network

import kotlinx.serialization.Serializable

/**
 * Envoltorio que el backend (TransformInterceptor de NestJS) le pone a TODA
 * respuesta exitosa: `{ "data": ... }`.
 *
 * Es generico porque lo comparten todos los endpoints de la app,
 * no solo los de auth.
 */
@Serializable
data class ApiEnvelope<T>(
    val data: T,
)

/**
 * Forma de los errores del backend. Estos NO pasan por el envelope:
 * el filtro de excepciones de Nest los serializa directo.
 *
 * `{ "statusCode": 400, "message": "Validation failed",
 *    "errors": [{ "path": ["email"], "message": "..." }] }`
 */
@Serializable
data class ApiErrorDto(
    val statusCode: Int,
    val message: String? = null,
    val errors: List<ApiFieldErrorDto> = emptyList(),
)

@Serializable
data class ApiFieldErrorDto(
    val path: List<String> = emptyList(),
    val message: String,
)
