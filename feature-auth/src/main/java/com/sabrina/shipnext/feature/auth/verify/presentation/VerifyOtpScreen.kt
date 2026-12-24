package com.sabrina.shipnext.feature.auth.verify.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.sabrina.shipnext.feature.auth.R
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun VerifyOtpScreen(
    phone: String,
    viewModel: VerifyOtpViewModel = hiltViewModel(),
    onVerificationSuccess: () -> Unit
){
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(phone) {
        viewModel.initialize(phone)
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                VerifyOtpEffect.NavigateToHome -> {
                    onVerificationSuccess()
                }

                is VerifyOtpEffect.ShowMessage -> {
                    val message = when (effect.message) {
                        "6 xonali kodni kiriting" -> context.getString(R.string.auth_otp_length_error)
                        "Tasdiqlash kodi noto'g'ri" -> context.getString(R.string.auth_otp_invalid_error)
                        "Yangi kod yuborildi" -> context.getString(R.string.auth_otp_resent_message)
                        else -> context.getString(R.string.auth_verification_error)
                    }
                    snackbarHostState.showSnackbar(message = message)
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()){
        VerifyOtpContent(
            state = state,
            onIntent = viewModel::handleIntent
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp)
        )
    }
}
