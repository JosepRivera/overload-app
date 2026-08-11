package com.rivera.overload.auth.domain

/**
 * Auth failures expressed in business terms instead of HTTP terms.
 *
 * The UI does an exhaustive `when` over this and picks a string resource, so no
 * layer above `data` ever imports Retrofit or reasons about status codes.
 *
 * Messages here are technical and English-only: they feed logs and stack traces
 * and are never shown to the user.
 *
 * Extends Exception so it fits the stdlib `Result<T>` without a custom result
 * type. Regular classes rather than `data object` on purpose: an Exception
 * singleton would share one stack trace across every throw site, and being
 * Serializable it could be deserialized into a second "singleton".
 */
sealed class AuthError(message: String) : Exception(message) {

    /** 401 on login: wrong email or password. */
    class InvalidCredentials : AuthError("Invalid credentials")

    /** 409 on register: the email is already taken. */
    class EmailAlreadyInUse : AuthError("Email already in use")

    /** 400: the backend rejected one or more fields. Key = field name. */
    class Validation(val fieldErrors: Map<String, String>) :
        AuthError("Validation failed: ${fieldErrors.keys}")

    /** 401 while refreshing, or no refresh token stored: the session is gone. */
    class SessionExpired : AuthError("Session expired")

    /** No connectivity, timeout, unreachable host. */
    class Network : AuthError("Network unavailable")

    /** 5xx or anything we could not classify. */
    class Unexpected(val detail: String?) : AuthError("Unexpected error: $detail")
}
