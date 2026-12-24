package com.sabrina.shipnext.feature.auth.forgotpassword.presentation.forgotpasswordotp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.sabrina.shipnext.feature.auth.R

@Composable
fun ForgotPasswordOtpScreen(
    phone: String,
    viewModel: ForgotPasswordOtpViewModel = hiltViewModel(),
    onNavigateToResetPassword:()-> Unit,
    onBackClick:()-> Unit
){
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when(effect) {
                ForgotPasswordOtpEffect.NavigateToResetPassword -> onNavigateToResetPassword()
                is ForgotPasswordOtpEffect.ShowMessage -> {
                    val message = when (effect.message) {
                        "6 xonali kodni kiriting" -> context.getString(R.string.auth_otp_length_error)
                        "Tasdiqlash kodi noto'g'ri" -> context.getString(R.string.forgot_password_otp_error)
                        else -> context.getString(R.string.error_unknown)
                    }
                    snackbarHostState.showSnackbar(message)
                }
            }
        }
    }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp))
    {
        Text(text = stringResource(R.string.auth_phone_verification_title))
        Text(text = stringResource(R.string.auth_otp_prompt))
        Text(text = phone)

        OutlinedTextField(
            value = state.otp,
            onValueChange = {
                viewModel.handleIntent(ForgotPasswordOtpIntent.OnOtpChanged(it),phone)
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.auth_otp_label)) }
        )

        Button(
            onClick = {
                viewModel.handleIntent(ForgotPasswordOtpIntent.OnVerifyClicked,phone)
            },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.isLoading) {
                CircularProgressIndicator()
            } else {
                Text(stringResource(R.string.auth_verify_button))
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
