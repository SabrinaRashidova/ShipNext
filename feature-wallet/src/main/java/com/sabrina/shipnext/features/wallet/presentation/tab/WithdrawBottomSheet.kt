package com.sabrina.shipnext.features.wallet.presentation.tab

import com.sabrina.shipnext.core.theme.TextPrimary

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabrina.shipnext.features.wallet.R
import com.sabrina.shipnext.core.theme.ShipNextBackgroundDarker
import com.sabrina.shipnext.core.theme.ShipNextBottomSheetContainer
import com.sabrina.shipnext.core.theme.ShipNextButtonTextDark
import com.sabrina.shipnext.core.theme.ShipNextCardBorder
import com.sabrina.shipnext.core.theme.ShipNextCardIconBackground
import com.sabrina.shipnext.core.theme.ShipNextError
import com.sabrina.shipnext.core.theme.ShipNextSecondary
import com.sabrina.shipnext.core.theme.TextSecondary
import com.sabrina.shipnext.features.wallet.domain.model.BankCard
import com.sabrina.shipnext.features.wallet.domain.model.CardType
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WithdrawBottomSheet(
    sheetState: SheetState,
    currentBalance: Long,
    cards: List<BankCard>,
    currency: String,
    onDismiss: () -> Unit,
    onConfirmWithdraw: (amount: Long, cardId: String) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var selectedCardId by remember(cards) {
        mutableStateOf(cards.firstOrNull {it.isPrimary}?.id ?: cards.firstOrNull()?.id)
    }
    val selectedCard = cards.firstOrNull {it.id == selectedCardId}
        ?: cards.firstOrNull { it.isPrimary }
        ?: cards.firstOrNull()

    val decimalFormatter = remember {
        DecimalFormat("#,###", DecimalFormatSymbols().apply { groupingSeparator = ' ' })
    }

    val parsedAmount = amountText.toLongOrNull() ?: 0L
    val isExceedingBalance = parsedAmount > currentBalance
    val isValidAmount = parsedAmount > 0L && !isExceedingBalance && selectedCard != null

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ShipNextBottomSheetContainer,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = stringResource(id = R.string.withdraw_title),
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(id = R.string.withdraw_available_balance, decimalFormatter.format(currentBalance), currency),
                color = TextSecondary,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Card Selector Box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(ShipNextBackgroundDarker)
                    .border(1.dp, ShipNextCardBorder, RoundedCornerShape(16.dp)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ShipNextCardIconBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CreditCard,
                        contentDescription = null,
                        tint = ShipNextSecondary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.withdraw_select_card),
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (cards.isEmpty()) {
                        Text(
                            stringResource(R.string.withdraw_no_cards),
                            color = ShipNextError,
                            fontSize = 13.sp
                        )
                    } else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        cards.forEach { card ->
                            val isSelected = card.id == selectedCard?.id

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(ShipNextBackgroundDarker)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) ShipNextSecondary else ShipNextCardBorder,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable { selectedCardId = card.id }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CreditCard,
                                    contentDescription = null,
                                    tint = ShipNextSecondary,
                                    modifier = Modifier.size(40.dp)
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (card.isPrimary) {
                                            stringResource(R.string.withdraw_primary_card)
                                        } else if (card.cardType == CardType.UNKNOWN) {
                                            stringResource(R.string.wallet_unknown_card)
                                        } else {
                                            card.cardType.displayName
                                        },
                                    )
                                    Text(
                                        text = card.panMasked,
                                        color = TextSecondary,
                                        fontSize = 12.sp
                                    )
                                }

                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription =  stringResource(R.string.withdraw_selected_card_desc),
                                        tint = ShipNextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = amountText,
                onValueChange = { input ->
                    if (input.all { it.isDigit() } && input.length <= 10) {
                        amountText = input
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(id = R.string.enter_amount_label), color = TextSecondary) },
                suffix = { Text(currency, color = TextPrimary, fontWeight = FontWeight.Bold) },
                isError = isExceedingBalance,
                supportingText = {
                    if (isExceedingBalance) {
                        Text(stringResource(id = R.string.insufficient_funds), color = ShipNextError)
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ShipNextSecondary,
                    unfocusedBorderColor = ShipNextCardBorder,
                    focusedTextColor = TextPrimary
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Quick Amount Selection Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(500000, 1000000, currentBalance.toInt()).forEach { preset ->
                    val label = if (preset == currentBalance.toInt()) {
                        stringResource(id = R.string.preset_max)
                    } else {
                        stringResource(id = R.string.preset_thousand_format, preset / 1000)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ShipNextCardIconBackground)
                            .clickable { amountText = preset.toString() }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = ShipNextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { selectedCard?.let { onConfirmWithdraw(parsedAmount, it.id) } },
                enabled = isValidAmount,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ShipNextSecondary,
                    disabledContainerColor = ShipNextCardBorder
                )
            ) {
                Text(
                    text = stringResource(id = R.string.confirm_and_transfer),
                    color = if (isValidAmount) ShipNextButtonTextDark else TextSecondary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}
