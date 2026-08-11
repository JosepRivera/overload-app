package com.rivera.overload.auth.data

import com.rivera.overload.auth.data.remote.AuthApi
import com.rivera.overload.auth.data.remote.LoginRequestDto
import com.rivera.overload.auth.data.remote.RefreshTokenRequestDto
import com.rivera.overload.auth.data.remote.RegisterRequestDto
import com.rivera.overload.auth.data.remote.toDomain
import com.rivera.overload.auth.domain.AuthError
import com.rivera.overload.auth.domain.User
import com.rivera.overload.core.di.IoDispatcher
import com.rivera.overload.core.session.TokenStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The single entry point for everything auth related.
 *
 * Responsibilities:
 *  - orchestrate network ([AuthApi]) and persistence ([TokenStore]),
 *  - translate DTOs into domain models,
 *  - translate exceptions into [AuthError].
 *
 * Nothing above this class knows that Retrofit, JSON or HTTP status codes exist.
 */
@Singleton
class AuthRepository @Inject constructor(
    private val authApi: AuthApi,
    private val tokenStore: TokenStore,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {

    /** Emits true/false whenever the stored session changes. */
    val isLoggedIn: Flow<Boolean> = tokenStore.isLoggedIn

    suspend fun register(email: String, name: String, password: String): Result<User> = execute {
        val auth = authApi.register(
            RegisterRequestDto(email = email.trim(), name = name.trim(), password = password),
        ).data
        tokenStore.save(auth.accessToken, auth.refreshToken)
        auth.user.toDomain()
    }

    suspend fun login(email: String, password: String): Result<User> = execute {
        val auth = authApi.login(
            LoginRequestDto(email = email.trim(), password = password),
        ).data
        tokenStore.save(auth.accessToken, auth.refreshToken)
        auth.user.toDomain()
    }

    /** Returns the fresh access token: TokenAuthenticator needs it to retry. */
    suspend fun refresh(): Result<String> = execute(isSessionFlow = true) {
        val refreshToken = tokenStore.getRefreshToken() ?: throw AuthError.SessionExpired()
        val tokens = authApi.refresh(RefreshTokenRequestDto(refreshToken)).data
        tokenStore.save(tokens.accessToken, tokens.refreshToken)
        tokens.accessToken
    }

    /**
     * Signs out. Telling the backend is best effort: with no connectivity we
     * still clear the local session, because the user asked to leave THIS
     * device and that cannot depend on the server answering.
     */
    suspend fun logout(): Result<Unit> = execute(isSessionFlow = true) {
        tokenStore.getRefreshToken()?.let { refreshToken ->
            runCatching { authApi.logout(RefreshTokenRequestDto(refreshToken)) }
        }
        tokenStore.clear()
    }

    /**
     * Shared wrapper: pins the I/O dispatcher and funnels error translation
     * through a single place.
     *
     * It deliberately avoids `runCatching`, which also swallows
     * CancellationException and would break coroutine cancellation: if the user
     * leaves the screen mid-login the coroutine must die, not report an error.
     */
    private suspend fun <T> execute(
        isSessionFlow: Boolean = false,
        block: suspend () -> T,
    ): Result<T> = withContext(ioDispatcher) {
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Result.failure(e.toAuthError(isSessionFlow))
        }
    }
}
