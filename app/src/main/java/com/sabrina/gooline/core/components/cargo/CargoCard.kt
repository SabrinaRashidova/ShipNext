package com.sabrina.gooline.core.components.cargo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.sabrina.gooline.R
import com.sabrina.gooline.core.theme.TextPrimary
import com.sabrina.gooline.core.theme.TextSecondary
import com.sabrina.gooline.domain.model.CargoInfo


@Composable
fun CargoCard(
    cargo: CargoInfo,
    onDetailClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF1E283A))
            .clickable { onDetailClick() }
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = stringResource(R.string.loading_label), color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = cargo.fromCity, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = localizedCargoDate(cargo.fromDate), color = TextSecondary, fontSize = 13.sp)
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(text = cargo.distance, color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "→",
                    color = Color(0xFF475569),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                Text(text = stringResource(R.string.unloading_label), color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = cargo.toCity, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = localizedCargoDate(cargo.toDate), color = TextSecondary, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CargoParamBadge(
                icon = Icons.Outlined.ShoppingBag,
                text = cargo.weight,
                modifier = Modifier.weight(1f)
            )

            if (cargo.temperature != null && cargo.temperature.isNotBlank()) {
                CargoParamBadge(
                    icon = Icons.Default.Thermostat,
                    text = cargo.temperature,
                    modifier = Modifier.weight(1f)
                )
            } else {
                CargoParamBadge(
                    icon = Icons.Outlined.ViewInAr,
                    text = cargo.volume,
                    modifier = Modifier.weight(1f)
                )
            }

            CargoParamBadge(
                icon = if (cargo.transportType.contains("Ref", true)) Icons.Default.AcUnit else Icons.Outlined.LocalShipping,
                text = cargo.transportType,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(TextSecondary.copy(alpha = 0.15f))
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(text = stringResource(R.string.cargo_detail_price_label), color = TextSecondary, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = cargo.price,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable { onDetailClick() }
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.cargo_card_details),
                    color = Color(0xFF0B121F),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color(0xFF0B121F),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}


@Preview(showBackground = true, backgroundColor = 0xFF0B121F)
@Composable
fun PreviewCargoCard() {
    Box(modifier = Modifier.padding(16.dp)) {
        CargoCard(
            cargo = CargoInfo(
                id = "4921",
                fromCity = "Toshkent",
                fromDate = "Bugun, 14:00",
                toCity = "Buxoro",
                toDate = "Ertaga, 09:00",
                distance = "540km",
                weight = "22 Ton",
                volume = "86 m³",
                transportType = "Tent",
                price = "4,200,000 UZS",
                cargoType = "",
                paymentType = ""
            ),
            onDetailClick = {}
        )
    }
}
