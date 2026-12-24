package com.sabrina.shipnext.features.cargo_detail.presentation.components

import com.sabrina.shipnext.core.theme.TextPrimary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.res.stringResource
import com.sabrina.shipnext.features.cargo.R
import com.sabrina.shipnext.features.orders.domain.model.CargoInfo
import com.sabrina.shipnext.features.orders.presentation.components.cargoWeightText
import com.sabrina.shipnext.features.orders.presentation.components.localizedTransportType

@Composable
fun SpecsGrid(cargo: CargoInfo) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            SpecBox(modifier = Modifier.weight(1f), title = stringResource(R.string.cargo_detail_type_label), value = cargo.cargoType, icon = Icons.Outlined.Inventory2, iconColor = Color(0xFFF59E0B))
            SpecBox(modifier = Modifier.weight(1f), title = stringResource(R.string.cargo_detail_payment_type_label), value = cargo.paymentType, icon = Icons.Outlined.AccountBalanceWallet,iconColor = Color(0xFF10B981))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            SpecBox(modifier = Modifier.weight(1f), title = stringResource(R.string.cargo_detail_weight_label), value = cargoWeightText(cargo.weight), icon = Icons.Outlined.FitnessCenter, iconColor = Color(0xFF3B82F6))
            SpecBox(modifier = Modifier.weight(1f), title = stringResource(R.string.cargo_detail_transport_label), value = localizedTransportType(cargo.transportType), icon = Icons.Outlined.LocalShipping,iconColor = Color(0xFF8B5CF6))
        }
    }
}

@Composable
fun SpecBox(modifier: Modifier, title: String, value: String,icon: ImageVector, iconColor: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF)),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(iconColor.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, fontSize = 11.sp, color = Color.Gray)
            Text(value, fontSize = 15.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
        }
    }
}
