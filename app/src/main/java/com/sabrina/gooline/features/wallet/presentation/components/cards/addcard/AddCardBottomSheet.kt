package com.sabrina.gooline.features.wallet.presentation.components.cards.addcard

import android.widget.Button
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.sabrina.gooline.core.theme.GooLineBackgroundDarker
import com.sabrina.gooline.core.theme.GooLineSecondary
import com.sabrina.gooline.core.theme.GooLineWarningAmber
import com.sabrina.gooline.core.theme.TextSecondary
import com.sabrina.gooline.features.wallet.domain.CardType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCardBottomSheet(
    sheetState: SheetState,
    onDismiss: () -> Unit,
    onAddCardConfirm: (cardNumber: String, expiry: String, cardholder: String) -> Unit
) {
    var cardNumber by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var cardholderName by remember { mutableStateOf("") }

    val detectedCardType by remember(cardNumber){
        derivedStateOf {
            when {
                cardNumber.startsWith("8600") -> CardType.UZCARD
                cardNumber.startsWith("9860") -> CardType.HUMO
                cardNumber.startsWith("4") -> CardType.VISA
                cardNumber.startsWith("51") || cardNumber.startsWith("52") || cardNumber.startsWith("53") || cardNumber.startsWith("54") || cardNumber.startsWith("55") -> CardType.MASTERCARD
                else -> CardType.UNKNOWN
            }
        }
    }

    val isValid by remember(cardNumber,expiryDate) {
        derivedStateOf {
            cardNumber.length == 16 && expiryDate.length == 4
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GooLineBackgroundDarker
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Yangi karta qo'shish",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                if (detectedCardType != CardType.UNKNOWN) {
                    Text(
                        text = detectedCardType.displayName,
                        color = GooLineWarningAmber,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Card Number Input
            OutlinedTextField(
                value = cardNumber,
                onValueChange = { input->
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
            Spacer(modifier = Modifier.height(12.dp))

            androidx.compose.material3.Button(
                onClick = {
                    val formattedExpiry = if (expiryDate.length == 4) {
                        "${expiryDate.substring(0, 2)}/${expiryDate.substring(2)}"
                    } else expiryDate
                    onAddCardConfirm(cardNumber, formattedExpiry, cardholderName.ifBlank { "Karta egasi" })
                },
                enabled = isValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GooLineSecondary,
                    disabledContainerColor = GooLineSecondary.copy(alpha = 0.3f)
                )
            ) {
                Text(
                    text = "Kartani saqlash",
                    color = if (isValid) Color.Black else Color.Black.copy(alpha = 0.5f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}






















