package com.rivera.overload.auth.data.remote

import com.rivera.overload.core.network.ApiEnvelope
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequestDto): ApiEnvelope<AuthResponseDto>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): ApiEnvelope<AuthResponseDto>

    @POST("auth/refresh")
    suspend fun refresh(@Body request: RefreshTokenRequestDto): ApiEnvelope<RefreshTokenResponseDto>

    /** 204 sin body: no hay nada que envolver ni parsear. */
    @POST("auth/logout")
    suspend fun logout(@Body request: RefreshTokenRequestDto)
}
