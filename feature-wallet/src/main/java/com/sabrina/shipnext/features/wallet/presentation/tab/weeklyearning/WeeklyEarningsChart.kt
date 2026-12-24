package com.sabrina.shipnext.features.wallet.presentation.tab.weeklyearning

import com.sabrina.shipnext.core.theme.TextPrimary

import android.icu.text.DecimalFormat
import android.icu.text.DecimalFormatSymbols
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabrina.shipnext.core.theme.ShipNextCardBorder
import com.sabrina.shipnext.core.theme.ShipNextSecondary
import com.sabrina.shipnext.core.theme.TextSecondary
import androidx.compose.ui.res.stringResource
import com.sabrina.shipnext.features.wallet.R

@Composable
fun WeeklyEarningsChart(
    weeklyData: List<DayEarning>,
    modifier: Modifier = Modifier
) {

    var selectedIndex by remember {
        mutableIntStateOf(weeklyData.indexOfFirst { it.isToday }.coerceAtLeast(0))
    }
    val decimalFormatter = remember {
        DecimalFormat("#,###", DecimalFormatSymbols().apply { groupingSeparator = ',' })
    }
    val maxAmount = remember(weeklyData) {
        weeklyData.maxOfOrNull { it.amount } ?.takeIf { it > 0L } ?: 1L
    }
    val selectedDay = weeklyData.getOrNull(selectedIndex)

    Column(modifier = modifier.fillMaxWidth()) {
        // Selected Day Value Display
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp),
            contentAlignment = Alignment.Center
        ){
            if (selectedDay != null){
                Text(
                    text = "${decimalFormatter.format(selectedDay.amount)} UZS",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        // Bar Chart Columns
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            weeklyData.forEachIndexed { index, dayEarning ->
                val dayLabelRes = when (dayEarning.weekdayNumber) {
                    1 -> R.string.weekday_mon_short
                    2 -> R.string.weekday_tue_short
                    3 -> R.string.weekday_wed_short
                    4 -> R.string.weekday_thu_short
                    5 -> R.string.weekday_fri_short
                    6 -> R.string.weekday_sat_short
                    7 -> R.string.weekday_sun_short
                    else -> null
                }
                val isSelected = index == selectedIndex
                val fillRatio = (dayEarning.amount.toDouble() / maxAmount.toDouble()).toFloat().coerceIn(0.08f, 1f)

                val animatedHeightFraction by animateFloatAsState(
                    targetValue = fillRatio,
                    animationSpec = tween(durationMillis = 300),
                    label = "barHeight"
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { selectedIndex = index }
                ) {
                    // Animated Bar Container
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .width(16.dp)
                                .fillMaxHeight(animatedHeightFraction)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) ShipNextSecondary else ShipNextCardBorder
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Day Label
                    Text(
                        text = dayLabelRes?.let { stringResource(it) } ?: "",
                        color = if (isSelected) ShipNextSecondary else TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }

}