package com.sabrina.shipnext.feature.auth.forgotpassword.presentation.forgotpassword

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import com.sabrina.shipnext.feature.auth.R

@Composable
fun ForgotPasswordScreen(
    viewModel: ForgotPasswordViewModel,
    onBackClick: () -> Unit,
    onNavigateToOtp: (String) -> Unit
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->

            when (effect) {

                is ForgotPasswordEffect.NavigateToOtp -> {
                    onNavigateToOtp(effect.phone)
                }

                is ForgotPasswordEffect.ShowMessage -> {
                    val message = when (effect.message) {
                        "Telefon raqamini to'g'ri kiriting" -> context.getString(R.string.forgot_password_phone_invalid)
                        "SMS kodini yuborishda xatolik yuz berdi" -> context.getString(R.string.forgot_password_sms_error)
                        else -> context.getString(R.string.error_unknown)
                    }
                    snackbarHostState.showSnackbar(
                        message
                    )
                }
            }
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) {paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = stringResource(R.string.forgot_password_title)
            )

            Text(
                text = stringResource(R.string.forgot_password_description)
            )

            OutlinedTextField(
                value = state.phone,
                onValueChange = {
                    viewModel.handleIntent(
                        ForgotPasswordIntent.OnPhoneChanged(it)
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text(stringResource(R.string.forgot_password_phone_label))
                }
            )

            Button(
                onClick = {
                    viewModel.handleIntent(
                        ForgotPasswordIntent.OnSendOtpClicked
                    )
                },
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {

                if (state.isLoading) {
                    CircularProgressIndicator()
                } else {
                    Text(stringResource(R.string.forgot_password_send_code))
                }
            }

            Button(
                onClick = onBackClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.forgot_password_back))
            }
        }
    }
}
