package com.sabrina.gooline.features.wallet.presentation.components.cards.addcard

import android.os.Build
import android.widget.Button
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sabrina.gooline.core.theme.GooLineBackgroundDarker
import com.sabrina.gooline.core.theme.GooLineSecondary
import com.sabrina.gooline.core.theme.GooLineWarningAmber
import com.sabrina.gooline.core.theme.TextSecondary
import com.sabrina.gooline.features.wallet.domain.CardType

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCardBottomSheet(
    onDismiss: () -> Unit,
    viewModel: AddCardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    var cardNumber by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var cardholderName by remember { mutableStateOf("") }

    LaunchedEffect(state){
        if (state is AddCardUiState.Success){
            viewModel.resetState()
            onDismiss()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
    ) {
        Text(
            text = "Yangi karta qo'shish",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Card Number Input
        OutlinedTextField(
            value = cardNumber,
            onValueChange = { input ->
                val digits = input.filter { it.isDigit() }
                if (digits.length <= 16) cardNumber = digits
            },
            label = { Text("Karta raqami (16 xona)", color = TextSecondary) },
            placeholder = { Text("8600 0000 0000 0000", color = TextSecondary.copy(alpha = 0.5f)) },
            singleLine = true,
            visualTransformation = CardNumberVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next
            ),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.CreditCard,
                    contentDescription = null,
                    tint = GooLineWarningAmber
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GooLineSecondary,
                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Expiry Date Input
            OutlinedTextField(
                value = expiryDate,
                onValueChange = { input ->
                    val digits = input.filter { it.isDigit() }
                    if (digits.length <= 4) expiryDate = digits
                },
                label = { Text("Amal qilish muddati", color = TextSecondary) },
                placeholder = { Text("MM/YY", color = TextSecondary.copy(alpha = 0.5f)) },
                singleLine = true,
                visualTransformation = ExpiryDateVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GooLineSecondary,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            )

            // Cardholder Name Input
            OutlinedTextField(
                value = cardholderName,
                onValueChange = { cardholderName = it.uppercase() },
                label = { Text("Karta egasi", color = TextSecondary) },
                placeholder = { Text("ISM FAMILIYA", color = TextSecondary.copy(alpha = 0.5f)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GooLineSecondary,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.weight(1.4f)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))

        androidx.compose.material3.Button(
            onClick = {
                viewModel.submitCard(cardNumber,expiryDate,cardholderName)
            },
            enabled = state !is AddCardUiState.SubmittingCard,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GooLineSecondary,
                disabledContainerColor = GooLineSecondary.copy(alpha = 0.3f)
            )
        ) {
            if (state is AddCardUiState.SubmittingCard) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text("Karta qo'shish")
            }
        }
    }

    // Shows SMS Verification Dialog when state becomes AwaitingOtp
    if (state is AddCardUiState.AwaitingOtp) {
        val awaitingState = state as AddCardUiState.AwaitingOtp

        OtpVerificationBottomSheet(
            maskedPhone = awaitingState.maskedPhone,
            onOtpEntered = { otpCode ->
                viewModel.verifyOtpAndSave(
                    transactionId = awaitingState.transactionId,
                    otpCode = otpCode,
                    cardNumber = cardNumber,
                    expiryDate = expiryDate,
                    cardholderName = cardholderName
                )
            },
            onDismiss = { viewModel.resetState() }
        )
    }
}






















