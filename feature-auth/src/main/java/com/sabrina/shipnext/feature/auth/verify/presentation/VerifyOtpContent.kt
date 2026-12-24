package com.sabrina.shipnext.feature.auth.verify.presentation

import com.sabrina.shipnext.core.theme.TextPrimary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.sabrina.shipnext.feature.auth.R
import com.sabrina.shipnext.feature.auth.components.ShipNextButton
import com.sabrina.shipnext.feature.auth.components.ShipNextTextField
import com.sabrina.shipnext.core.theme.ShipNextSecondary
import com.sabrina.shipnext.core.theme.TextSecondary

@Composable
fun VerifyOtpContent(
    state: VerifyOtpState,
    onIntent: (VerifyOtpIntent) -> Unit
){

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.auth_phone_verification_title),
            color = TextPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(32.dp))

        ShipNextTextField(
            value = state.otp,
            onValueChange = {
                onIntent(
                    VerifyOtpIntent.OnOtpChanged(it)
                )
            },
            label = stringResource(R.string.auth_otp_label),
            placeholder = "123456"
        )

        Spacer(modifier = Modifier.height(24.dp))

        ShipNextButton(
            text = stringResource(R.string.auth_verify_button),
            isLoading = state.isLoading,
            onClick = {
                onIntent(VerifyOtpIntent.OnVerifyClicked)
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (state.resendSeconds > 0){
            Text(
                text = stringResource(R.string.auth_otp_resend_format, state.resendSeconds),
                color = TextSecondary,
                fontSize = 14.sp
            )
        }else{
            TextButton(
                onClick = {
                    onIntent(VerifyOtpIntent.OnResendClicked)
                },
                enabled = !state.isResending
            ) {
                Text(
                    text = if (state.isResending) {
                        stringResource(R.string.auth_otp_resending)
                    }else{
                        stringResource(R.string.auth_otp_resend)
                    },
                    color = ShipNextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.auth_otp_demo_note),
            color = TextSecondary,
            fontSize = 12.sp
        )
    }
}
