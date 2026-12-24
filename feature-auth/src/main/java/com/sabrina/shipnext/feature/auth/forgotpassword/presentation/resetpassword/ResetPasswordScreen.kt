package com.sabrina.shipnext.feature.auth.forgotpassword.presentation.resetpassword

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.sabrina.shipnext.feature.auth.R

@Composable
fun ResetPasswordScreen(
    viewModel: ResetPasswordViewModel,
    onNavigateToLogin: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->

            when (effect) {

                ResetPasswordEffect.NavigateToLogin -> {
                    onNavigateToLogin()
                }

                is ResetPasswordEffect.ShowMessage -> {
                    val message = when (effect.message) {
                        "Parol kamida 6 ta belgidan iborat bo'lishi kerak" -> context.getString(R.string.reset_password_min_length)
                        "Parollar mos kelmadi" -> context.getString(R.string.reset_password_mismatch)
                        "Parolni yangilashda xatolik yuz berdi" -> context.getString(R.string.reset_password_error)
                        else -> context.getString(R.string.reset_password_error)
                    }
                    snackbarHostState.showSnackbar(message)
                }
            }
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { paddingValues ->
      Column(
        modifier = Modifier.fillMaxSize().padding(paddingValues).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {

        Text(
            text = stringResource(R.string.reset_password_title)
        )

        OutlinedTextField(
            value = state.password,
            onValueChange = {
                viewModel.handleIntent(
                    ResetPasswordIntent.OnPasswordChanged(it)
                )
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text(stringResource(R.string.reset_password_title))
            }
        )

        OutlinedTextField(
            value = state.confirmPassword,
            onValueChange = {
                viewModel.handleIntent(
                    ResetPasswordIntent.OnConfirmPasswordChanged(it)
                )
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text(stringResource(R.string.reset_password_confirm_label))
            }
        )

        Button(
            onClick = {
                viewModel.handleIntent(
                    ResetPasswordIntent.OnResetPasswordClicked
                )
            },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {

            if (state.isLoading) {
                CircularProgressIndicator()
            } else {
                Text(stringResource(R.string.reset_password_submit))
            }
        }
      }
    }
}
