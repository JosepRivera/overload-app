package com.rivera.overload.auth.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.rivera.overload.R
import com.rivera.overload.auth.domain.AuthError

/**
 * Turns an [AuthError] (business layer, no Android imports) into what the auth
 * forms need to render it: a form-level message, and errors split per field.
 */

/** Field names the backend uses in its validation payload. */
internal const val FIELD_EMAIL = "email"
internal const val FIELD_NAME = "name"
internal const val FIELD_PASSWORD = "password"

/**
 * Resolves a form-level error to displayable text.
 *
 * Per-field errors are not resolved here: they arrive as ready-to-show messages
 * authored by the backend, which owns the validation rules.
 */
@Composable
fun AuthError.asText(): String = when (this) {
    is AuthError.InvalidCredentials -> stringResource(R.string.error_invalid_credentials)
    is AuthError.EmailAlreadyInUse -> stringResource(R.string.error_email_in_use)
    is AuthError.SessionExpired -> stringResource(R.string.error_session_expired)
    is AuthError.Network -> stringResource(R.string.error_network)
    is AuthError.Unexpected -> stringResource(R.string.error_unexpected)
    // Validation is already rendered field by field; repeating it is noise.
    is AuthError.Validation -> stringResource(R.string.error_unexpected)
}

/** Per-field messages, keyed by field name, straight from the backend. */
internal fun Throwable.toFieldErrors(): Map<String, String> =
    (this as? AuthError.Validation)?.fieldErrors.orEmpty()

/** Form-level error, or null when the failure is already shown per field. */
internal fun Throwable.toFormError(): AuthError? = when (this) {
    is AuthError.Validation -> null
    is AuthError -> this
    else -> AuthError.Unexpected(message)
}
