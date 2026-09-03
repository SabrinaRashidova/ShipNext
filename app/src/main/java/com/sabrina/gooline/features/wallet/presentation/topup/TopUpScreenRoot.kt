package com.sabrina.gooline.features.wallet.presentation.topup

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun TopUpScreenRoot(
    viewmodel: TopUpViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onNavigateToWebCheckout: (url: String) -> Unit = {}
) {
    val state by viewmodel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewmodel.events.collect { event ->
            when(event) {
                is TopUpEvent.NavigateToPaymentGateway ->{
                    onNavigateToWebCheckout(event.url)
                }
                is TopUpEvent.ShowError -> {
                    Toast.makeText(context,event.message, Toast.LENGTH_LONG).show()
                }
                TopUpEvent.PaymentSuccess -> {
                    Toast.makeText(context, "Balans muvaffaqiyatli to'ldirildi", Toast.LENGTH_SHORT).show()
                    onBackClick()
                }
            }
        }
    }

    TopUpScreen(
        state = state,
        onIntent = viewmodel::onIntent,
        onBackClick = onBackClick
    )
}























