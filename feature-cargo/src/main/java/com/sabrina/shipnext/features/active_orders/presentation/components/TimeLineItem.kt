package com.sabrina.shipnext.features.active_orders.presentation.components

import com.sabrina.shipnext.core.theme.TextPrimary

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.sabrina.shipnext.core.theme.TextSecondary
import com.sabrina.shipnext.features.active_orders.domain.StepState
import com.sabrina.shipnext.features.cargo.R

@Composable
fun TimelineItem(
    title: String,
    description: String,
    timeText: String,
    stepState: StepState,
    icon: ImageVector,
    progressPercentage: Float? = null,
    isLast: Boolean = false
) {
    val nodeBgColor = when (stepState) {
        StepState.COMPLETED -> Color(0xFF064E3B).copy(alpha = 0.4f)
        StepState.ACTIVE -> Color(0xFF006B5E)
        StepState.PENDING -> Color(0xFFE3EBE5)
    }

    val iconColor = when (stepState) {
        StepState.COMPLETED -> Color(0xFF10B981)
        StepState.ACTIVE -> Color.Black
        StepState.PENDING -> Color(0xFF64748B)
    }

    val nodeBorderModifier = when (stepState) {
        StepState.COMPLETED -> Modifier.border(1.dp, Color(0xFF10B981).copy(alpha = 0.5f), CircleShape)
        StepState.ACTIVE -> Modifier.border(4.dp, Color(0xFF006B5E).copy(alpha = 0.3f), CircleShape)
        StepState.PENDING -> Modifier
    }

    val titleColor = when (stepState) {
        StepState.ACTIVE -> Color(0xFF006B5E)
        else -> TextPrimary
    }

    Row(modifier = Modifier.fillMaxWidth()) {
        // Node Icon + Vertical Connector Line
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .then(nodeBorderModifier)
                    .background(nodeBgColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(52.dp)
                        .background(
                            if (stepState == StepState.COMPLETED) Color(0xFF10B981).copy(alpha = 0.4f)
                            else Color(0xFFE3EBE5)
                        )
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 2.dp)
        ) {
            Text(
                text = title,
                color = titleColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = description,
                color = TextSecondary,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            if (stepState == StepState.ACTIVE && progressPercentage != null) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    LinearProgressIndicator(
                        progress = { progressPercentage },
                        modifier = Modifier
                            .fillMaxWidth(0.65f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = Color(0xFF006B5E),
                        trackColor = Color(0xFFE3EBE5),
                        drawStopIndicator = {},
//                        strokeCap = StrokeCap.Round
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.active_orders_timeline_progress_format, (progressPercentage * 100).toInt()),
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            } else {
                val badgeBgColor = when (stepState) {
                    StepState.COMPLETED -> Color(0xFF064E3B).copy(alpha = 0.4f)
                    else -> Color(0xFFE3EBE5)
                }
                val badgeTextColor = when (stepState) {
                    StepState.COMPLETED -> Color(0xFF10B981)
                    else -> TextSecondary
                }

                Box(
                    modifier = Modifier
                        .background(badgeBgColor, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = timeText,
                        color = badgeTextColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
