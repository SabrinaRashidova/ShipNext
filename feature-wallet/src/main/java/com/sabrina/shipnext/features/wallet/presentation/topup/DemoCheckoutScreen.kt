package com.sabrina.shipnext.features.wallet.presentation.topup

import com.sabrina.shipnext.core.theme.TextPrimary

import android.icu.text.DecimalFormat
import android.icu.text.DecimalFormatSymbols
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabrina.shipnext.core.theme.ShipNextBackground
import com.sabrina.shipnext.core.theme.ShipNextButtonTextDark
import com.sabrina.shipnext.core.theme.ShipNextSecondary
import com.sabrina.shipnext.core.theme.TextSecondary
import com.sabrina.shipnext.features.wallet.R
import com.sabrina.shipnext.features.wallet.domain.model.DemoTopUpOutcome
import com.sabrina.shipnext.features.wallet.domain.model.DemoTopUpPayment

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DemoCheckoutScreen(
    payment: DemoTopUpPayment,
    isResolving: Boolean,
    onOutcome: (DemoTopUpOutcome) -> Unit
) {
    val formatter = remember {
        DecimalFormat("#,###", DecimalFormatSymbols().apply {
            groupingSeparator = ' '
        })
    }

    Scaffold(
        containerColor = ShipNextBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.demo_checkout_title), color = TextPrimary, fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(
                        enabled = !isResolving,
                        onClick = { onOutcome(DemoTopUpOutcome.CANCEL) }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.demo_checkout_cancel_desc),
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ShipNextBackground
                )
            )
        }
    ) {padding->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.demo_payment_notice),
                color = ShipNextSecondary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(stringResource(R.string.demo_provider_format, payment.provider), color = TextPrimary)
                Text(
                    stringResource(R.string.demo_amount_format, formatter.format(payment.amount)),
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(stringResource(R.string.demo_reference_format, payment.reference), color = TextSecondary)
                Text(
                    stringResource(R.string.demo_no_charge),
                    color = TextSecondary
                )
            }

            Spacer(Modifier.height(8.dp))

            Button(
                enabled = !isResolving,
                onClick = { onOutcome(DemoTopUpOutcome.APPROVE)},
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ShipNextSecondary,
                    contentColor = ShipNextButtonTextDark
                )
            ) {
                if (isResolving) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(20.dp),
                        color = ShipNextButtonTextDark,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(stringResource(R.string.demo_approve))
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    enabled = !isResolving,
                    onClick = { onOutcome(DemoTopUpOutcome.DECLINE) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.demo_decline), color = TextPrimary)
                }

                OutlinedButton(
                    enabled = !isResolving,
                    onClick = { onOutcome(DemoTopUpOutcome.CANCEL) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.demo_cancel), color = TextPrimary)
                }
            }
        }
    }
}
