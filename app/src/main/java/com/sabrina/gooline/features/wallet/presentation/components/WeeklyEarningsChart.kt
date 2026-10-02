package com.sabrina.gooline.features.wallet.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabrina.gooline.core.theme.GooLineWarningAmber
import com.sabrina.gooline.core.theme.TextSecondary

data class DayEarning(
    val dayLabel: String,
    val amount: Double,
    val isToday: Boolean = false
)

@Composable
fun WeeklyEarningsChart(
    weeklyData: List<DayEarning>,
    modifier: Modifier = Modifier
) {
    val maxAmount = (weeklyData.maxOfOrNull { it.amount } ?: 1.0).coerceAtLeast(1.0)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            weeklyData.forEach { data->
                val barFraction = (data.amount / maxAmount).toFloat().coerceIn(0.12f,1.0f)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Box(
                        modifier = Modifier
                            .height(70.dp * barFraction)
                            .width(14.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (data.isToday) GooLineWarningAmber
                                else Color(0xFF1E293B)
                            )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            weeklyData.forEach { data->
                Text(
                    text = data.dayLabel,
                    color = if (data.isToday) GooLineWarningAmber else TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = if (data.isToday) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}