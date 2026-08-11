package com.rivera.overload.auth.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rivera.overload.R
import com.rivera.overload.auth.ui.components.AuthFormColumn
import com.rivera.overload.auth.ui.components.AuthTextField
import com.rivera.overload.auth.ui.components.FormErrorText
import com.rivera.overload.auth.ui.components.SubmitButton

@Composable
fun RegisterScreen(
    onGoToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
    ) {
        AuthFormColumn(
            title = stringResource(R.string.register_title),
            subtitle = stringResource(R.string.register_subtitle),
        ) {
            AuthTextField(
                value = uiState.name,
                onValueChange = viewModel::onNameChange,
                label = stringResource(R.string.auth_field_name),
                error = uiState.nameError,
                enabled = !uiState.isSubmitting,
            )

            AuthTextField(
                value = uiState.email,
                onValueChange = viewModel::onEmailChange,
                label = stringResource(R.string.auth_field_email),
                error = uiState.emailError,
                enabled = !uiState.isSubmitting,
                keyboardType = KeyboardType.Email,
            )

            AuthTextField(
                value = uiState.password,
                onValueChange = viewModel::onPasswordChange,
                label = stringResource(R.string.auth_field_password),
                error = uiState.passwordError,
                enabled = !uiState.isSubmitting,
                isPassword = true,
                imeAction = ImeAction.Done,
            )

            FormErrorText(uiState.formError?.asText())

            SubmitButton(
                text = stringResource(R.string.register_submit),
                onClick = viewModel::submit,
                enabled = uiState.canSubmit,
                loading = uiState.isSubmitting,
            )

            TextButton(
                onClick = onGoToLogin,
                enabled = !uiState.isSubmitting,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text(
                    text = stringResource(R.string.register_go_to_login),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}
