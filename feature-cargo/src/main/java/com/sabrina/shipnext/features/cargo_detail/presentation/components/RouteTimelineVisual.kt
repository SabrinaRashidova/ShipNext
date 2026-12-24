package com.sabrina.shipnext.features.cargo_detail.presentation.components

import com.sabrina.shipnext.core.theme.TextPrimary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun RouteTimelineVisual(fromCity: String, toCity: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CityBadge(cityName = fromCity, dotColor = Color(0xFFF59E0B))
            Text("• • • • • • • • •", color = Color(0xFFF59E0B), fontWeight = FontWeight.Bold)
            CityBadge(cityName = toCity, dotColor = TextPrimary)
        }
    }
}