package com.sabrina.shipnext.features.wallet.presentation.tab.history

import com.sabrina.shipnext.core.theme.TextPrimary

import android.icu.text.DecimalFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabrina.shipnext.features.wallet.R
import com.sabrina.shipnext.core.theme.ShipNextBackgroundDarker
import com.sabrina.shipnext.core.theme.TextSecondary
import com.sabrina.shipnext.features.wallet.domain.model.TransactionInfo
import com.sabrina.shipnext.features.wallet.presentation.tab.TransactionItemRow

@Composable
fun HistoryTabContent(
    transactions: List<TransactionInfo>,
    decimalFormatter: DecimalFormat,
    modifier: Modifier = Modifier
) {
    val visibleTransactions = transactions.filter { transaction ->
        transaction.statusText.equals("COMPLETED", ignoreCase = true) ||
                transaction.title.startsWith("Pul yechib olish", ignoreCase = true)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text =stringResource(R.string.wallet_history_heading),
            color = TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        if (visibleTransactions.isEmpty()){
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ShipNextBackgroundDarker)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ){
                    Text(
                        text =stringResource(R.string.wallet_history_empty),
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }
            }
        } else{
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(visibleTransactions, key = { it.id }){transaction ->
                    TransactionItemRow(
                        transaction = transaction,
                        decimalFormatter = decimalFormatter
                    )
                }
            }
        }
    }
}