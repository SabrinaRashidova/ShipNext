package com.sabrina.gooline.features.auth.verify.presentation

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
import com.sabrina.gooline.core.components.GooLineButton
import com.sabrina.gooline.core.components.GooLineTextField
import com.sabrina.gooline.core.theme.GooLineSecondary
import com.sabrina.gooline.core.theme.TextPrimary
import com.sabrina.gooline.core.theme.TextSecondary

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
            text = "Telefonni tasdiqlash",
            color = TextPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(32.dp))

        GooLineTextField(
            value = state.otp,
            onValueChange = {
                onIntent(
                    VerifyOtpIntent.OnOtpChanged(it)
                )
            },
            label = "Tasdiqlash kodi",
            placeholder = "123456",
            errorText = state.errorMessage
        )

        Spacer(modifier = Modifier.height(24.dp))

        GooLineButton(
            text = "Tasdiqlash",
            isLoading = state.isLoading,
            onClick = {
                onIntent(VerifyOtpIntent.OnVerifyClicked)
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (state.resendSeconds > 0){
            Text(
                text = "Kodni qayta yuborish: ${state.resendSeconds}s",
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
                        "Yuborilmoqda..."
                    }else{
                        "Kodni qayta yuborish"
                    },
                    color = GooLineSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Demo mode: kod 123456",
            color = TextSecondary,
            fontSize = 12.sp
        )
    }
}