package com.rivera.overload.core.di

import javax.inject.Qualifier

/**
 * There are two Retrofit/OkHttp instances in the graph, so Hilt needs a way to
 * tell them apart. Without qualifiers it would fail with "duplicate bindings".
 */

/** No auth header, no 401 retry. Used by AuthApi. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class PublicClient

/** Adds the Bearer token and refreshes it on 401. Used by feature APIs. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AuthenticatedClient
