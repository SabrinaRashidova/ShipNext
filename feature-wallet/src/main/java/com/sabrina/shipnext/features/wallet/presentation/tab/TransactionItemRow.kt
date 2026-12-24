package com.sabrina.shipnext.features.wallet.presentation.tab

import com.sabrina.shipnext.core.theme.TextPrimary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabrina.shipnext.features.wallet.R
import com.sabrina.shipnext.core.theme.ShipNextBackgroundDarker
import com.sabrina.shipnext.core.theme.ShipNextCardBorder
import com.sabrina.shipnext.core.theme.ShipNextError
import com.sabrina.shipnext.core.theme.ShipNextWarningAmber
import com.sabrina.shipnext.core.theme.TextSecondary
import com.sabrina.shipnext.features.wallet.domain.model.TransactionInfo
import com.sabrina.shipnext.features.wallet.domain.model.TransactionType

@Composable
fun TransactionItemRow(
    transaction: TransactionInfo,
    decimalFormatter: android.icu.text.DecimalFormat
) {

    val localizedTitle = when {
        transaction.title.startsWith("Demo top-up: ", ignoreCase = true) ->
            stringResource(
                R.string.wallet_demo_topup_transaction_title,
                transaction.title.substringAfter(": ").trim()
            )

        transaction.title.startsWith("Pul yechib olish (", ignoreCase = true) ->
            stringResource(
                R.string.wallet_withdraw_transaction_title,
                transaction.title.substringAfter("(").removeSuffix(")")
            )

        else -> transaction.title
    }

    val localizedStatus = when (transaction.statusText.uppercase()) {
        "COMPLETED" -> stringResource(R.string.transaction_status_completed)
        "PENDING" -> stringResource(R.string.transaction_status_pending)
        "DECLINED" -> stringResource(R.string.transaction_status_declined)
        "CANCELLED" -> stringResource(R.string.transaction_status_cancelled)
        "FAILED" -> stringResource(R.string.transaction_status_failed)
        else -> transaction.statusText
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ShipNextBackgroundDarker)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(ShipNextCardBorder),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (transaction.type == TransactionType.INCOME) Icons.Default.LocalShipping else Icons.Default.Percent,
                    contentDescription = null,
                    tint = if (transaction.type == TransactionType.INCOME) ShipNextWarningAmber else ShipNextError,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = localizedTitle,
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = transaction.timestamp,
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {
                val isPositive = transaction.amount > 0
                val formattedAmount = (if (isPositive) "+" else "") + decimalFormatter.format(transaction.amount)

                Text(
                    text = formattedAmount,
                    color = if (isPositive) ShipNextWarningAmber else ShipNextError,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = localizedStatus,
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }
        }
    }
}