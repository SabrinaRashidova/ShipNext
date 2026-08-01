package com.sabrina.gooline.features.active_orders.presentation

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sabrina.gooline.R
import com.sabrina.gooline.core.theme.GooLineSecondary
import com.sabrina.gooline.core.theme.TextPrimary
import com.sabrina.gooline.core.theme.TextSecondary
import com.sabrina.gooline.domain.model.StepState
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveOrdersScreen(
    viewModel: ActiveOrdersViewModel = hiltViewModel(),
    onCargoClick: (String) -> Unit
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    var showProblemSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.handleIntent(ActiveOrdersIntent.LoadActiveCargos)
    }

    LaunchedEffect(state.isIssueReportedSuccess) {
        if (state.isIssueReportedSuccess) {
            Toast.makeText(context, "Muammo muvaffaqiyatli yuborildi", Toast.LENGTH_LONG).show()
            viewModel.handleIntent(ActiveOrdersIntent.ResetReportState)
        }
    }

    LaunchedEffect(state.issueReportError) {
        state.issueReportError?.let { err ->
            Toast.makeText(context, err, Toast.LENGTH_LONG).show()
            viewModel.handleIntent(ActiveOrdersIntent.ResetReportState)
        }
    }

    PullToRefreshBox(
        isRefreshing = state.isLoading,
        onRefresh = { viewModel.handleIntent(ActiveOrdersIntent.LoadActiveCargos) },
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0B121F)),
            contentAlignment = Alignment.Center
        ) {
            when {
                state.isLoading && state.activeCargos.isEmpty() -> {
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
                    val pagerState = rememberPagerState(
                        pageCount = { state.activeCargos.size }
                    )

                    val currentActiveCargo = state.activeCargos.getOrNull(pagerState.currentPage)

                    Column(modifier = Modifier.fillMaxSize()) {

                        AnimatedVisibility(
                            visible = state.activeCargos.size > 1,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF1E293B))
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Faol yuklar: ${pagerState.currentPage + 1} / ${state.activeCargos.size}",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    repeat(state.activeCargos.size) { index ->
                                        Box(
                                            modifier = Modifier
                                                .size(if (pagerState.currentPage == index) 10.dp else 6.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (pagerState.currentPage == index) Color(0xFFFF7A00)
                                                    else Color.White.copy(alpha = 0.3f)
                                                )
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            val activeCargo = state.activeCargos[page]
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
                                            activeCargo.clientPhone?.let { phone ->
                                                launchPhoneDialer(context, phone)
                                            }
                                        },
                                        modifier = Modifier
                                            .background(Color(0xFF1E293B), CircleShape)
                                            .size(44.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Call,
                                            contentDescription = "Call Client",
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
                                                        formatShortPrice(activeCargo.price),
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

                                        val cargoStatus = activeCargo.status.lowercase(Locale.ROOT).trim()

                                        val step1State = when (cargoStatus) {
                                            "accepted", "loading", "in_transit", "delivered", "completed" -> StepState.COMPLETED
                                            else -> StepState.PENDING
                                        }

                                        val step2State = when (cargoStatus) {
                                            "accepted", "loading" -> StepState.PENDING
                                            "in_transit" -> StepState.ACTIVE
                                            "delivered", "completed" -> StepState.COMPLETED
                                            else -> StepState.PENDING
                                        }

                                        val step3State = when (cargoStatus) {
                                            "delivered", "completed" -> StepState.COMPLETED
                                            else -> StepState.PENDING
                                        }

                                        TimelineItem(
                                            title = "Yuklash yakunlandi",
                                            description = activeCargo.fromCity,
                                            timeText = activeCargo.fromDate,
                                            stepState = step1State,
                                            icon = Icons.Outlined.LocalShipping
                                        )

                                        TimelineItem(
                                            title = "Yo'lda (Harakatda)",
                                            description = if (step2State == StepState.ACTIVE) "${activeCargo.toCity} tomonga yo'l olingan" else "Jizzax viloyatidan o'tmoqda",
                                            timeText = "45% bosib o'tildi",
                                            stepState = step2State,
                                            icon = Icons.Outlined.LocalShipping
                                        )

                                        TimelineItem(
                                            title = "Tushirish manzili",
                                            description = activeCargo.toCity,
                                            timeText = "Kutilmoqda",
                                            stepState = step3State,
                                            icon = Icons.Outlined.LocationOn,
                                            isLast = true
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        onClick = { launchNavigation(context, activeCargo.toCity) },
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
                                        onClick = { showProblemSheet = true },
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

                    // 💡 Correctly placed outside HorizontalPager and safely bound to currentActiveCargo
                    if (showProblemSheet && currentActiveCargo != null) {
                        ModalBottomSheet(
                            onDismissRequest = { showProblemSheet = false },
                            containerColor = Color(0xFF0E1726),
                            scrimColor = Color.Black.copy(alpha = 0.6f)
                        ) {
                            ReportProblemContent(
                                onDismiss = { showProblemSheet = false },
                                onSubmitIssue = { reason ->
                                    showProblemSheet = false
                                    viewModel.handleIntent(
                                        ActiveOrdersIntent.ReportIssue(
                                            cargoId = currentActiveCargo.id,
                                            reason = reason
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatShortPrice(price: Any?): String {
    return price?.toString() ?: "0 UZS"
}

private fun launchPhoneDialer(context: Context, phoneNumber: String) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber"))
    context.startActivity(intent)
}

private fun launchNavigation(context: Context, destinationCity: String) {
    val uri = Uri.parse("geo:0,0?q=${Uri.encode(destinationCity)}")
    val mapIntent = Intent(Intent.ACTION_VIEW, uri)
    try {
        context.startActivity(mapIntent)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

@Composable
private fun ReportProblemContent(
    onDismiss: () -> Unit,
    onSubmitIssue: (String) -> Unit
) {
    var selectedReason by remember { mutableStateOf<String?>(null) }
    val issueReasons = listOf(
        "Mashina buzildi (Nosozlik)",
        "Tirbandlik / Yo'l yopiq",
        "Yuklashda muammo bo'ldi",
        "Manzil noto'g'ri ko'rsatilgan",
        "Mijoz bilan bog'lanib bo'lmadi"
    )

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
                text = "Muammo haqida xabar berish",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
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
                    .background(if (isSelected) Color(0xFF1E293B) else Color.Transparent)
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
                disabledContainerColor = Color(0xFF1E293B)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Yuborish", color = Color.White, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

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