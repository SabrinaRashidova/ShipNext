package com.sabrina.gooline.features.auth.forgotpassword.presentation.resetpassword

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ResetPasswordScreen(
    viewModel: ResetPasswordViewModel,
    onNavigateToLogin: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->

            when (effect) {

                ResetPasswordEffect.NavigateToLogin -> {
                    onNavigateToLogin()
                }

                is ResetPasswordEffect.ShowMessage -> {
                    //  SnackbarHostState here,
                    // same pattern as VerifyOtpScreen.
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Yangi parol"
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
                Text("Yangi parol")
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
                Text("Yangi parolni takrorlang")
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
                Text("Parolni yangilash")
            }
        }
    }
}