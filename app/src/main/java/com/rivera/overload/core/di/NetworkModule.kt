package com.rivera.overload.core.di

import android.content.Context
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.rivera.overload.BuildConfig
import com.rivera.overload.auth.data.AuthRepository
import com.rivera.overload.auth.data.remote.AuthApi
import com.rivera.overload.core.network.AuthInterceptor
import com.rivera.overload.core.network.TokenAuthenticator
import com.rivera.overload.core.network.networkJson
import com.rivera.overload.core.session.TokenStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Converter
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideConverterFactory(): Converter.Factory =
        networkJson.asConverterFactory("application/json".toMediaType())

    /**
     * DataStore forbids two instances over the same file at once (it can corrupt
     * it), so this must be a singleton. Hilt guarantees that.
     */
    @Provides
    @Singleton
    fun provideTokenStore(@ApplicationContext context: Context): TokenStore =
        TokenStore(context)

    /**
     * Request/response bodies contain passwords and tokens, so logging is only
     * ever enabled in debug builds.
     */
    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

    @Provides
    @Singleton
    @PublicClient
    fun providePublicClient(logging: HttpLoggingInterceptor): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

    @Provides
    @Singleton
    @PublicClient
    fun providePublicRetrofit(
        @PublicClient client: OkHttpClient,
        converterFactory: Converter.Factory,
    ): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(client)
        .addConverterFactory(converterFactory)
        .build()

    @Provides
    @Singleton
    fun provideAuthApi(@PublicClient retrofit: Retrofit): AuthApi =
        retrofit.create(AuthApi::class.java)

    /**
     * Built on the public client on purpose: auth endpoints must not carry a
     * Bearer token, and a 401 from /auth/login means "wrong password", not
     * "expired token" — retrying it would be wrong.
     */
    @Provides
    @Singleton
    @AuthenticatedClient
    fun provideAuthenticatedClient(
        logging: HttpLoggingInterceptor,
        tokenStore: TokenStore,
        authRepository: AuthRepository,
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(tokenStore))
        .addInterceptor(logging)
        .authenticator(TokenAuthenticator(tokenStore, authRepository))
        .build()

    /** For upcoming feature APIs (routines, exercises, workouts, sets, analytics). */
    @Provides
    @Singleton
    @AuthenticatedClient
    fun provideAuthenticatedRetrofit(
        @AuthenticatedClient client: OkHttpClient,
        converterFactory: Converter.Factory,
    ): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(client)
        .addConverterFactory(converterFactory)
        .build()
}
