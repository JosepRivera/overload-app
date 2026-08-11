package com.rivera.overload.auth.data

import com.rivera.overload.auth.domain.AuthError
import com.rivera.overload.core.network.ApiErrorDto
import com.rivera.overload.core.network.networkJson
import retrofit2.HttpException
import java.io.IOException

private const val HTTP_BAD_REQUEST = 400
private const val HTTP_UNAUTHORIZED = 401
private const val HTTP_CONFLICT = 409

/**
 * Translation boundary: technical exception to business error.
 *
 * This is the only place in the app that knows HTTP status codes and
 * `retrofit2.HttpException` exist. Above it, only [AuthError] travels.
 *
 * @param isSessionFlow true for refresh/logout, where a 401 means "the session
 *   died", not "wrong credentials".
 */
internal fun Throwable.toAuthError(isSessionFlow: Boolean = false): AuthError = when (this) {
    is AuthError -> this
    is IOException -> AuthError.Network()
    is HttpException -> toAuthError(isSessionFlow)
    else -> AuthError.Unexpected(message)
}

private fun HttpException.toAuthError(isSessionFlow: Boolean): AuthError = when (code()) {
    HTTP_BAD_REQUEST -> parseFieldErrors()
        ?.let { AuthError.Validation(it) }
        ?: AuthError.Unexpected(message())

    HTTP_UNAUTHORIZED ->
        if (isSessionFlow) AuthError.SessionExpired() else AuthError.InvalidCredentials()

    HTTP_CONFLICT -> AuthError.EmailAlreadyInUse()

    else -> AuthError.Unexpected(message())
}

/**
 * Turns `errors: [{ path: ["email"], message: "..." }]` into `{"email": "..."}`.
 *
 * The messages come straight from the backend Zod rules, so the client never
 * duplicates (and never drifts from) the validation rules.
 */
private fun HttpException.parseFieldErrors(): Map<String, String>? = runCatching {
    val body = response()?.errorBody()?.string().orEmpty()
    val dto = networkJson.decodeFromString<ApiErrorDto>(body)
    dto.errors
        .associate { (it.path.firstOrNull() ?: "form") to it.message }
        .takeIf { it.isNotEmpty() }
}.getOrNull()
