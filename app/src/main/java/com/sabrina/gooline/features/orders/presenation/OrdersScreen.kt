package com.sabrina.gooline.features.orders.presenation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sabrina.gooline.core.components.CargoCard
import com.sabrina.gooline.core.components.CargoInfo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
    onCargoClick: (CargoInfo) -> Unit
){
    val mockCargos = listOf(
        CargoInfo(
            id = "4921",
            fromCity = "Tashkent",
            fromDate = "Bugun, 14:00",
            toCity = "Buxoro",
            toDate = "Ertaga, 09:00",
            distance = "540km",
            weight = "22 Ton",
            volume = "86 m³",
            transportType = "Tent",
            price = "4,200,000 UZS"
        ),
        CargoInfo(
            id = "4922",
            fromCity = "Samarqand",
            fromDate = "Ertaga, 08:00",
            toCity = "Andijon",
            toDate = "17 Iyun, 18:00",
            distance = "450km",
            weight = "18 Ton",
            volume = "65 m³",
            transportType = "Ref",
            price = "3,800,000 UZS"
        ),
        CargoInfo(
            id = "4923",
            fromCity = "Farg'ona",
            fromDate = "18 Iyun, 10:00",
            toCity = "Nukus",
            toDate = "20 Iyun, 12:00",
            distance = "1200km",
            weight = "12 Ton",
            volume = "90 m³",
            transportType = "Yopiq bort",
            price = "6,500,000 UZS"
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B121F))
    ) {
        TopAppBar(
            title = {
                Text("Mavjud Yuklar", color = Color.White, fontWeight = FontWeight.Bold)
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF0E1726)
            )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(mockCargos){cargo->
                CargoCard(
                    cargo = cargo,
                    onDetailClick = { onCargoClick(cargo) }
                )
            }
        }
    }
}