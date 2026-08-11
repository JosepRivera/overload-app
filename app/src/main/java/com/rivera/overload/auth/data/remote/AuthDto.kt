package com.rivera.overload.auth.data.remote

import kotlinx.serialization.Serializable

// ---- lo que la app MANDA ----

@Serializable
data class RegisterRequestDto(val email: String, val name: String, val password: String)

@Serializable
data class LoginRequestDto(val email: String, val password: String)

@Serializable
data class RefreshTokenRequestDto(val refreshToken: String)

// ---- lo que la app RECIBE ----

/** register y login devuelven exactamente lo mismo. */
@Serializable
data class AuthResponseDto(
    val user: UserDto,
    val accessToken: String,
    val refreshToken: String,
)

/** refresh solo rota los tokens: no trae user. */
@Serializable
data class RefreshTokenResponseDto(val accessToken: String, val refreshToken: String)
