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
    onPaymentCompleted: () -> Unit = {}
) {
    val state by viewmodel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewmodel.events.collect { event ->
            when(event) {
                is TopUpEvent.PaymentResolved -> {
                    when(event.status){
                        "COMPLETED" -> {
                            Toast.makeText(
                                context,
                                "Demo top-up approved",
                                Toast.LENGTH_SHORT
                            ).show()
                            onPaymentCompleted()
                        }

                        "DECLINED" -> Toast.makeText(
                            context,
                            "Demo payment declined",
                            Toast.LENGTH_SHORT
                        ).show()

                        "CANCELLED" -> Toast.makeText(
                            context,
                            "Demo payment cancelled",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                is TopUpEvent.ShowError -> {
                    Toast.makeText(context,event.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val payment = state.checkoutPayment
    if (payment == null){
        TopUpScreen(
            state = state,
            onIntent = viewmodel::onIntent,
            onBackClick = onBackClick
        )
    } else {
        DemoCheckoutScreen(
            payment = payment,
            isResolving = state.isResolvingPayment,
            onOutcome = { outcome ->
                viewmodel.onIntent(TopUpIntent.ResolveDemoPayment(outcome))
            }
        )
    }
}























