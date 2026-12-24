package com.sabrina.shipnext.features.wallet.presentation.topup

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sabrina.shipnext.features.wallet.R

@Composable
fun TopUpScreenRoot(
    viewmodel: TopUpViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onPaymentCompleted: () -> Unit = {}
) {
    val state by viewmodel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val approvedMessage = stringResource(R.string.demo_topup_approved)
    val declinedMessage = stringResource(R.string.demo_payment_declined)
    val cancelledMessage = stringResource(R.string.demo_payment_cancelled)

    val startPaymentError = stringResource(R.string.top_up_start_error)
    val resolvePaymentError = stringResource(R.string.top_up_resolve_error)

    LaunchedEffect(Unit) {
        viewmodel.events.collect { event ->
            when(event) {
                is TopUpEvent.PaymentResolved -> {
                    when(event.status){
                        "COMPLETED" -> {
                            Toast.makeText(
                                context,
                                approvedMessage,
                                Toast.LENGTH_SHORT
                            ).show()
                            onPaymentCompleted()
                        }

                        "DECLINED" -> Toast.makeText(
                            context,
                            declinedMessage,
                            Toast.LENGTH_SHORT
                        ).show()

                        "CANCELLED" -> Toast.makeText(
                            context,
                            cancelledMessage,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                is TopUpEvent.ShowError -> {
                    val message = when (event.message) {
                        "Could not start the demo payment." -> startPaymentError
                        "Could not resolve the demo payment." -> resolvePaymentError
                        else -> context.getString(R.string.error_unknown)
                    }
                    Toast.makeText(context,message, Toast.LENGTH_LONG).show()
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























