package com.sabrina.gooline.features.auth.verify.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun VerifyOtpScreen(
    phone: String,
    viewModel: VerifyOtpViewModel = hiltViewModel(),
    onVerificationSuccess: () -> Unit
){
    val state by viewModel.state.collectAsStateWithLifecycle()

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
                    //snackbar
                }
            }
        }
    }

    VerifyOtpContent(
        state = state,
        onIntent = viewModel::handleIntent
    )
}