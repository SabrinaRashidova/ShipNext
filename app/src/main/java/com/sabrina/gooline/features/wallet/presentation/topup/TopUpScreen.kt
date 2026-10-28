package com.sabrina.gooline.features.wallet.presentation.topup

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import com.sabrina.gooline.R
import com.sabrina.gooline.core.theme.GooLineBackground
import com.sabrina.gooline.core.theme.GooLineBackgroundDarker
import com.sabrina.gooline.core.theme.GooLineButtonTextDark
import com.sabrina.gooline.core.theme.GooLineCardBorder
import com.sabrina.gooline.core.theme.GooLineSecondary
import com.sabrina.gooline.core.theme.GooLineWarningAmber
import com.sabrina.gooline.core.theme.TextSecondary
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopUpScreen(
    state: TopUpState,
    onIntent: (TopUpIntent) -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val presetAmounts = remember { listOf(50000L, 100000L, 200000L, 500000L) }
    val decimalFormatter = remember {
        DecimalFormat("#,###", DecimalFormatSymbols().apply { groupingSeparator = ' ' })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title ={
                    Text(
                        text = stringResource(id = R.string.top_up_title),
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.top_up_back_desc),
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GooLineBackground
                )
            )
        },
        containerColor = GooLineBackground
    ) {innerPadding->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                // Payment Method Selector Section
                Text(
                    text = stringResource(id = R.string.select_payment_method),
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PaymentProvider.entries.forEach { provider ->
                        val isSelected = provider == state.selectedProvider
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable{ onIntent(TopUpIntent.SelectProvider(provider))}
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) GooLineSecondary else GooLineCardBorder,
                                    shape = RoundedCornerShape(16.dp)
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = GooLineBackgroundDarker
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(provider.badgeColor.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ){
                                        Icon(
                                            imageVector = Icons.Default.Payment,
                                            contentDescription = null,
                                            tint = provider.badgeColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Text(
                                        text = provider.displayName,
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = stringResource(R.string.top_up_provider_selected_desc),
                                        tint = GooLineSecondary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // amount input section
                Text(
                    text = stringResource(id = R.string.enter_amount),
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = state.amountText,
                    onValueChange = { input ->
                        onIntent(TopUpIntent.OnAmountChanged(input))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    trailingIcon = {
                        Text(
                            text = "UZS",
                            color = GooLineWarningAmber,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 16.dp)
                        )
                    },
                    placeholder = {
                        Text(
                            text = "0",
                            color = TextSecondary
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = GooLineBackgroundDarker,
                        unfocusedContainerColor = GooLineBackgroundDarker,
                        focusedBorderColor = GooLineSecondary,
                        unfocusedBorderColor = GooLineCardBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                // quick amount selection chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presetAmounts.forEach { amount ->
                        val isPresetSelected = state.parsedAmount == amount
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isPresetSelected) GooLineSecondary else GooLineBackgroundDarker
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isPresetSelected) GooLineSecondary else GooLineCardBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable{ onIntent(TopUpIntent.SelectPresetAmount(amount))}
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ){
                            Text(
                                text = stringResource(R.string.preset_thousand_format, amount / 1000),
                                color = if (isPresetSelected) GooLineButtonTextDark else Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // continue button at the bottom
            Button(
                onClick = {
                    onIntent(TopUpIntent.InitiatePayment)
                },
                enabled = state.isValidAmount && !state.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GooLineSecondary,
                    disabledContainerColor = GooLineCardBorder
                )
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        color = GooLineButtonTextDark,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                } else{
                    Text(
                        text = if (state.parsedAmount > 0) {
                            "${stringResource(id = R.string.pay_button)} ${decimalFormatter.format(state.parsedAmount)} UZS"
                        } else {
                            stringResource(id = R.string.pay_button)
                        },
                        color = if (state.isValidAmount) GooLineButtonTextDark else TextSecondary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
























