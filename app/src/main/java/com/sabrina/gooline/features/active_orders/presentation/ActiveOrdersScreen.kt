package com.sabrina.gooline.features.active_orders.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sabrina.gooline.R
import com.sabrina.gooline.core.theme.GooLineSecondary
import com.sabrina.gooline.core.theme.TextPrimary
import com.sabrina.gooline.core.theme.TextSecondary
import java.util.Locale

@Composable
fun ActiveOrdersScreen(
    viewModel: ActiveOrdersViewModel = hiltViewModel(),
    onCargoClick: (String) -> Unit
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.handleIntent(ActiveOrdersIntent.LoadActiveCargos)
    }

    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFF0B121F)),
        contentAlignment = Alignment.Center
    ) {
        when {
            state.isLoading -> {
                CircularProgressIndicator(color = GooLineSecondary)
            }

            state.error != null && state.activeCargos.isEmpty() -> {
                Text(
                    text = state.error ?: "",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
            }

            state.activeCargos.isEmpty() -> {
                Text(
                    text = "Faol jarayonlar mavjud emas",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
            }

            else -> {
                val activeCargo = state.activeCargos.first()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "BUYURTMA #${activeCargo.id.takeLast(5).uppercase()}",
                                color = GooLineSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Faol Jarayon",
                                color = TextPrimary,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        IconButton(
                            onClick = {
                                activeCargo.clientPhone?.let {  }
                            },
                            modifier = Modifier
                                .background(Color(0xFF1E293B), CircleShape)
                                .size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Call",
                                tint = TextPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1726)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        "YUKLASH",
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        activeCargo.fromCity,
                                        color = TextPrimary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text("Yakunlandi", color = Color(0xFF10B981), fontSize = 13.sp)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(activeCargo.distance, color = TextSecondary, fontSize = 11.sp)
                                    Text("---- 🚚", color = GooLineSecondary, fontSize = 14.sp)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        "TUSHIRISH",
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        activeCargo.toCity,
                                        color = TextPrimary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(activeCargo.toDate, color = TextSecondary, fontSize = 13.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Divider(color = Color.White.copy(alpha = 0.08f))
                            Spacer(modifier = Modifier.height(16.dp))

                            Row(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(Color(0xFF1E293B), RoundedCornerShape(8.dp))
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(Color(0xFF2D3748), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("📦", fontSize = 14.sp)
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("YUK TURI", color = TextSecondary, fontSize = 10.sp)
                                        Text(
                                            "${activeCargo.transportType}, ${activeCargo.weight}",
                                            color = TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(Color(0xFF1E293B), RoundedCornerShape(8.dp))
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(Color(0xFF2D3748), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("💵", fontSize = 14.sp)
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("NARX", color = TextSecondary, fontSize = 10.sp)
                                        Text(
                                            "${formatShortPrice(activeCargo.price)}",
                                            color = TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(16.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.bg_login),
                            contentDescription = "Map tracking view",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.6f)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color(0xFFF59E0B), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${activeCargo.toCity} yo'nalishida",
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1726)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "STATUS TARIXI",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            TimelineItem(
                                title = "Yuklash yakunlandi",
                                description = activeCargo.fromCity,
                                timeText = activeCargo.fromDate,
                                isCompleted = true,
                                isActive = false,
                                showProgress = false
                            )

                            TimelineItem(
                                title = "Yo'lda (Harakatda)",
                                description = "${activeCargo.toCity} tomonga yo'l olingan",
                                timeText = "45% bosib o'tildi",
                                isCompleted = false,
                                isActive = true,
                                showProgress = true
                            )

                            TimelineItem(
                                title = "Tushirish manzili",
                                description = activeCargo.toCity,
                                timeText = activeCargo.toDate,
                                isCompleted = false,
                                isActive = false,
                                showProgress = false,
                                isLast = true
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {},
                            modifier = Modifier
                                .weight(1.1f)
                                .height(54.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF7A00)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Navigation, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Navigator", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Xaritani ochish", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp)
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        OutlinedButton(
                            onClick = { },
                            modifier = Modifier
                                .weight(0.9f)
                                .height(54.dp)
                                .border(1.dp, Color(0.2f, 0.28f, 0.4f), RoundedCornerShape(14.dp)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = Color(0xFFEF4444))
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Muammo", color = Color(0xFFEF4444), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Xabar berish", color = TextSecondary, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun TimelineItem(
    title: String,
    description: String,
    timeText: String,
    isCompleted: Boolean,
    isActive: Boolean,
    showProgress: Boolean,
    isLast: Boolean = false
){
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        when {
                            isCompleted -> Color(0xFF10B981).copy(alpha = 0.15f)
                            isActive -> Color(0xFFFF7A00).copy(alpha = 0.15f)
                            else -> Color(0xFF1E293B)
                        },
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ){
                when{
                    isCompleted -> Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(20.dp))
                    isActive -> Text("🚚", fontSize = 14.sp)
                    else -> Box(modifier = Modifier.size(8.dp).background(TextSecondary, CircleShape))
                }
            }
            if (!isLast){
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(if (showProgress) 75.dp else 45.dp)
                        .background(if (isCompleted) Color(0xFF10B981) else Color(0xFF1E293B))
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f).padding(top = 2.dp)) {
            Text(
                text = title,
                color = if (isActive) Color(0xFFFF7A00) else TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Text(text = description, color = TextSecondary, fontSize = 12.sp)

            Spacer(modifier = Modifier.height(4.dp))

            if (showProgress) {
                LinearProgressIndicator(
                    progress = 0.45f,
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(6.dp)
                        .clip(CircleShape),
                    color = Color(0xFFFF7A00),
                    trackColor = Color(0xFF1E293B)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = timeText, color = TextSecondary, fontSize = 11.sp)
            } else {
                Text(
                    text = timeText,
                    color = if (isCompleted) Color(0xFF10B981) else TextSecondary,
                    fontSize = 11.sp,
                    modifier = if (isCompleted) Modifier
                        .background(Color(0xFF10B981).copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp) else Modifier
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}


fun formatShortPrice(priceValue: Any?): String {
    val price = when (priceValue) {
        is Number -> priceValue.toDouble()
        is String -> priceValue.toDoubleOrNull() ?: 0.0
        else -> 0.0
    }

    return when {
        price >= 1_000_000 -> {
            val millions = price / 1_000_000.0
            if (millions % 1.0 == 0.0) {
                "${millions.toInt()}M"
            } else {
                String.format(Locale.US, "%.1fM", millions)
            }
        }
        else -> String.format(Locale.US, "%,.0f", price)
    }
}




























