package com.sabrina.gooline.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabrina.gooline.core.theme.TextPrimary
import com.sabrina.gooline.core.theme.TextSecondary
import com.sabrina.gooline.features.orders.data.CargoDto

data class CargoInfo(
    val id: String,
    val fromCity: String,
    val fromDate: String,
    val toCity: String,
    val toDate: String,
    val distance: String,
    val transportType: String,
    val weight: String,
    val volume: String,
    val price: String,
    val cargoType: String,
    val paymentType: String,
    val clientName: String? = null,
    val clientRating: Double? = null,
    val clientTrips: Int? = null,
    val clientPhone: String? = null,
    val status: String = "in_transit"
)

fun CargoDto.toCargoInfo(): CargoInfo {
    return CargoInfo(
        id = this.id ?: "",
        fromCity = this.fromCity ?: "Noma'lum",
        fromDate = this.fromDate ?: "-",
        toCity = this.toCity ?: "Noma'lum",
        toDate = this.toDate ?: "-",
        distance = if (this.distance != null) "${this.distance} km" else "-",
        weight = if (this.weight != null) "${this.weight} Ton" else "-",
        volume = if (this.volume != null) "${this.volume} m³" else "-",
        transportType = this.transportType ?: "Oddiy",
        price = String.format("%,.0f UZS", this.price),
        cargoType = this.cargoType,
        paymentType = this.paymentType,
        clientName = this.profiles?.name ?: "Noma'lum Buyurtmachi",
        clientRating = this.profiles?.rating ?: 5.0,
        clientTrips = this.profiles?.trips ?: 0,
        clientPhone = this.profiles?.phone,
        status = this.status
    )
}



@Composable
fun CargoCard(
    cargo: CargoInfo,
    onDetailClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onDetailClick() }
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "YUKLASH", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = cargo.fromCity, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = cargo.fromDate, color = TextSecondary, fontSize = 13.sp)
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
                Spacer(modifier = Modifier.height(4.dp))
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = TextSecondary.copy(alpha = 0.6f),
                    modifier = Modifier.size(16.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                Text(text = "TUSHIRISH", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = cargo.toCity, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = cargo.toDate, color = TextSecondary, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CargoParamBadge(
                icon = Icons.Outlined.Scale,
                text = cargo.weight,
                modifier = Modifier.weight(1f)
            )

            CargoParamBadge(
                icon = Icons.Outlined.Inventory2,
                text = cargo.volume,
                modifier = Modifier.weight(1f)
            )

            CargoParamBadge(
                icon = Icons.Outlined.LocalShipping,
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
                Text(text = "Taklif narxi", color = TextSecondary, fontSize = 13.sp)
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
                    text = "Batafsil",
                    color = Color(0xFF0B121F),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = Color(0xFF0B121F),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun CargoParamBadge(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = text,
            color = TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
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