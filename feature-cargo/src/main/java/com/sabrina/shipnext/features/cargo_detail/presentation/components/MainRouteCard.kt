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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.sabrina.shipnext.features.cargo.R
import com.sabrina.shipnext.features.orders.domain.model.CargoInfo
import com.sabrina.shipnext.features.orders.presentation.components.cargoDistanceText
import com.sabrina.shipnext.features.orders.presentation.components.cargoPriceText
import com.sabrina.shipnext.features.orders.presentation.components.localizedCargoDate

@Composable
fun MainRouteCard(cargo: CargoInfo) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF)),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(stringResource(R.string.cargo_detail_loading_label), fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Text(cargo.fromCity, fontSize = 20.sp, color = TextPrimary, fontWeight = FontWeight.ExtraBold)
                    Text(localizedCargoDate(cargo.fromDate), fontSize = 12.sp, color = Color(0xFFF59E0B))
                }

                Box(
                    modifier = Modifier
                        .background(Color(0xFFE3EBE5), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(cargoDistanceText(cargo.distance), fontSize = 10.sp, color = Color.LightGray)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(stringResource(R.string.cargo_detail_unloading_label), fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Text(cargo.toCity, fontSize = 20.sp, color = TextPrimary, fontWeight = FontWeight.ExtraBold)
                    Text(localizedCargoDate(cargo.toDate), fontSize = 12.sp, color = Color.LightGray)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = TextPrimary.copy(alpha = 0.05f))
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.cargo_detail_price_label), color = Color.LightGray, fontSize = 14.sp)
                Text(
                    cargoPriceText(cargo.price),
                    color = Color(0xFFF59E0B),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}
