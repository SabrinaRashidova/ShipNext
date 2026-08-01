package com.sabrina.gooline.features.active_orders.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabrina.gooline.core.theme.TextPrimary
import com.sabrina.gooline.core.theme.TextSecondary
import com.sabrina.gooline.domain.model.StepState

@Composable
fun TimelineItem(
    title: String,
    description: String,
    timeText: String,
    stepState: StepState,
    icon: ImageVector,
    isLast: Boolean = false
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .let { baseModifier ->
                        when (stepState) {
                            StepState.COMPLETED -> {
                                baseModifier
                                    .background(Color(0xFF10B981).copy(alpha = 0.04f), CircleShape)
                                    .border(1.dp, Color(0xFF10B981).copy(alpha = 0.15f), CircleShape)
                            }
                            StepState.ACTIVE -> {
                                baseModifier
                                    .background(Color(0xFFFF7A00).copy(alpha = 0.1f), CircleShape)
                                    .border(4.dp, Color(0xFFFF7A00).copy(alpha = 0.2f), CircleShape)
                            }
                            StepState.PENDING -> {
                                baseModifier
                                    .background(Color(0xFF1E293B), CircleShape)
                                    .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape)
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                val iconTint = when (stepState) {
                    StepState.COMPLETED -> Color(0xFF10B981)
                    StepState.ACTIVE -> Color(0xFFFF7A00)
                    StepState.PENDING -> Color(0xFF64748B)
                }
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (!isLast) {
                Spacer(
                    modifier = Modifier
                        .width(2.dp)
                        .height(36.dp)
                        .background(
                            if (stepState == StepState.COMPLETED) Color(0xFF10B981).copy(alpha = 0.4f)
                            else Color.White.copy(alpha = 0.1f)
                        )
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = if (stepState == StepState.PENDING) TextSecondary else TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = timeText,
                    color = if (stepState == StepState.ACTIVE) Color(0xFFFF7A00) else TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = if (stepState == StepState.ACTIVE) FontWeight.Bold else FontWeight.Normal
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                color = TextSecondary,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}