package com.sabrina.shipnext.features.wallet.presentation.tab.cards.addcard

import com.sabrina.shipnext.core.theme.TextPrimary

import android.os.Build
import android.widget.Toast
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sabrina.shipnext.features.wallet.R
import com.sabrina.shipnext.core.theme.ShipNextBackground
import com.sabrina.shipnext.core.theme.ShipNextSecondary
import com.sabrina.shipnext.core.theme.ShipNextWarningAmber
import com.sabrina.shipnext.core.theme.TextSecondary

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCardBottomSheet(
    onDismiss: () -> Unit,
    isDemoPayment: Boolean,
    modifier: Modifier = Modifier,
    viewModel: AddCardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var cardNumber by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var cardholderName by remember { mutableStateOf("") }

    val cardAddedMessage = stringResource(R.string.card_added_success)
    val cardNumberLengthError = stringResource(R.string.card_number_invalid_length)
    val expiryIncompleteError = stringResource(R.string.card_expiry_incomplete)

    val cardErrorMessage = when ((state as? AddCardUiState.Error)?.message) {
        "Karta raqami noto'g'ri" -> stringResource(R.string.card_number_invalid)
        "Amal qilish muddati noto'g'ri" -> stringResource(R.string.card_expiry_invalid)
        "SMS yuborishda xatolik" -> stringResource(R.string.card_sms_send_error)
        "Kartani saqlashda xatolik" -> stringResource(R.string.card_save_error)
        "SMS kod noto'g'ri (Demo: 123456)" -> stringResource(R.string.otp_invalid)
        else -> (state as? AddCardUiState.Error)?.message?.let {
            stringResource(R.string.error_unknown)
        }
    }

    // React to UI State changes
    LaunchedEffect(state) {
        when (state) {
            is AddCardUiState.Success -> {
                Toast.makeText(context, cardAddedMessage, Toast.LENGTH_SHORT).show()
                cardNumber = ""
                expiryDate = ""
                cardholderName = ""
                viewModel.resetState()
                onDismiss()
            }
            is AddCardUiState.Error -> {
                val errorMsg = (state as AddCardUiState.Error).message
                Toast.makeText(context, cardErrorMessage ?: errorMsg, Toast.LENGTH_LONG).show()
            }
            else -> {}
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            viewModel.resetState()
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = ShipNextBackground,
        contentColor = TextPrimary,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text(
                text = stringResource(R.string.wallet_add_card),
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Card Number
            OutlinedTextField(
                value = cardNumber,
                onValueChange = { input ->
                    val digits = input.filter { it.isDigit() }
                    if (digits.length <= 16) cardNumber = digits
                },
                label = { Text(stringResource(R.string.card_number_label), color = TextSecondary) },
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
                        tint = ShipNextWarningAmber
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ShipNextSecondary,
                    unfocusedBorderColor = TextPrimary.copy(alpha = 0.2f),
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Expiry Date
                OutlinedTextField(
                    value = expiryDate,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }
                        if (digits.length <= 4) expiryDate = digits
                    },
                    label = { Text(stringResource(R.string.card_expiry_label), color = TextSecondary) },
                    placeholder = { Text("MM/YY", color = TextSecondary.copy(alpha = 0.5f)) },
                    singleLine = true,
                    visualTransformation = ExpiryDateVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ShipNextSecondary,
                        unfocusedBorderColor = TextPrimary.copy(alpha = 0.2f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.weight(1f)
                )

                // Cardholder Name
                OutlinedTextField(
                    value = cardholderName,
                    onValueChange = { cardholderName = it.uppercase() },
                    label = { Text(stringResource(R.string.cardholder_label), color = TextSecondary) },
                    placeholder = {
                        Text(stringResource(R.string.cardholder_placeholder), color = TextSecondary.copy(alpha = 0.5f))
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Done
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ShipNextSecondary,
                        unfocusedBorderColor = TextPrimary.copy(alpha = 0.2f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.weight(1.4f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (cardNumber.length < 16) {
                        Toast.makeText(context, cardNumberLengthError, Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (expiryDate.length < 4) {
                        Toast.makeText(context, expiryIncompleteError, Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    viewModel.submitCard(cardNumber, expiryDate, cardholderName)
                },
                enabled = state !is AddCardUiState.SubmittingCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ShipNextSecondary,
                    disabledContainerColor = ShipNextSecondary.copy(alpha = 0.3f)
                )
            ) {
                if (state is AddCardUiState.SubmittingCard) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = TextPrimary
                    )
                } else {
                    Text(stringResource(R.string.wallet_add_card), fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Modal OTP Sheet
    if (state is AddCardUiState.AwaitingOtp) {
        val awaitingState = state as AddCardUiState.AwaitingOtp

        OtpVerificationBottomSheet(
            maskedPhone = awaitingState.maskedPhone,
            isDemoPayment =isDemoPayment,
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
