package com.sabrina.shipnext.features.active_orders.presentation.components

import com.sabrina.shipnext.core.theme.TextPrimary

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabrina.shipnext.core.theme.*
import com.sabrina.shipnext.features.cargo.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportProblemBottomSheet(
    onDismiss: () -> Unit,
    onSubmitIssue: (String) -> Unit
) {
    var selectedReason by remember { mutableStateOf<String?>(null) }

    val issueReasons = listOf(
        stringResource(R.string.issue_reason_breakdown),
        stringResource(R.string.issue_reason_traffic),
        stringResource(R.string.issue_reason_loading_problem),
        stringResource(R.string.issue_reason_wrong_address),
        stringResource(R.string.issue_reason_client_unreachable)
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ShipNextBackground,
        scrimColor = Color.Black.copy(alpha = 0.6f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.report_problem_title),
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.close), tint = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            issueReasons.forEach { reason ->
                val isSelected = selectedReason == reason
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) ShipNextBackgroundDarker else Color.Transparent)
                        .clickable { selectedReason = reason }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { selectedReason = reason },
                        colors = RadioButtonDefaults.colors(selectedColor = Color(0xFFEF4444))
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(text = reason, color = TextPrimary, fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    selectedReason?.let { onSubmitIssue(it) }
                },
                enabled = selectedReason != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFEF4444),
                    disabledContainerColor = ShipNextBackgroundDarker
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.btn_send),
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
