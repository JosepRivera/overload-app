package com.rivera.overload.auth.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

private enum class AuthMode { Login, Register }

/**
 * Switches between login and register.
 *
 * ponytail: no navigation library. Two screens and one flag; Navigation Compose
 * earns its place once there are real routes with a back stack.
 */
@Composable
fun AuthRoute(modifier: Modifier = Modifier) {
    // rememberSaveable so a rotation does not bounce the user back to login.
    var mode by rememberSaveable { mutableStateOf(AuthMode.Login) }

    when (mode) {
        AuthMode.Login -> LoginScreen(
            onGoToRegister = { mode = AuthMode.Register },
            modifier = modifier,
        )

        AuthMode.Register -> RegisterScreen(
            onGoToLogin = { mode = AuthMode.Login },
            modifier = modifier,
        )
    }
}
