package com.sabrina.shipnext.features.active_orders.presentation

import com.sabrina.shipnext.core.theme.TextPrimary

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.CheckCircle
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
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sabrina.shipnext.core.theme.ShipNextSecondary
import com.sabrina.shipnext.core.theme.TextSecondary
import com.sabrina.shipnext.features.active_orders.presentation.components.ReportProblemBottomSheet
import com.sabrina.shipnext.features.active_orders.presentation.components.TimelineItem
import androidx.core.net.toUri
import com.sabrina.shipnext.features.active_orders.domain.StepState
import com.sabrina.shipnext.features.cargo.R
import com.sabrina.shipnext.features.orders.presentation.components.cargoDistanceText
import com.sabrina.shipnext.features.orders.presentation.components.cargoShortPriceText
import com.sabrina.shipnext.features.orders.presentation.components.cargoWeightText
import com.sabrina.shipnext.features.orders.presentation.components.localizedCargoDate
import com.sabrina.shipnext.features.orders.presentation.components.localizedTransportType
import kotlin.collections.getOrNull

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveOrdersScreen(
    viewModel: ActiveOrdersViewModel = hiltViewModel(),
    onCargoClick: (String) -> Unit,
    onChatClick: (String) -> Unit
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val displayedError = when (state.error) {
        "Ulanishda xatolik yuz berdi" -> stringResource(R.string.active_orders_connection_error)
        "Hozircha faol yuklar yo'q" -> stringResource(R.string.active_orders_empty)
        else -> state.error?.let { stringResource(R.string.error_unknown) }
    }

    var showProblemSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.handleIntent(ActiveOrdersIntent.LoadActiveCargos)
    }

    LaunchedEffect(state.isIssueReportedSuccess) {
        if (state.isIssueReportedSuccess) {
            Toast.makeText(context, context.getString(R.string.active_orders_problem_reported), Toast.LENGTH_LONG).show()
            viewModel.handleIntent(ActiveOrdersIntent.ResetReportState)
        }
    }

    LaunchedEffect(state.issueReportError) {
        state.issueReportError?.let { err ->
            val displayedIssueError = when (err) {
                "Statusni o'zgartirishda xatolik" -> context.getString(R.string.active_orders_status_error)
                "Xatolik yuz berdi" -> context.getString(R.string.active_orders_generic_error)
                else -> context.getString(R.string.error_unknown)
            }
            Toast.makeText(context, displayedIssueError, Toast.LENGTH_LONG).show()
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
                .background(Color(0xFFF4F3ED)),
            contentAlignment = Alignment.Center
        ) {
            when {
                state.isLoading && state.activeCargos.isEmpty() -> {
                    CircularProgressIndicator(color = ShipNextSecondary)
                }

                state.error != null && state.activeCargos.isEmpty() -> {
                    Text(
                        text = displayedError ?: "",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )
                }

                state.activeCargos.isEmpty() -> {
                    Text(
                        text = stringResource(R.string.no_active_orders),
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
                                    .background(Color(0xFFE3EBE5))
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.active_orders_pager_format, pagerState.currentPage + 1, state.activeCargos.size),
                                    color = TextPrimary,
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
                                                    if (pagerState.currentPage == index) Color(0xFF006B5E)
                                                    else TextPrimary.copy(alpha = 0.3f)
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
                            val timelineSteps = mapStatusToTimelineSteps(activeCargo.status)

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 16.dp, vertical = 20.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(R.string.order_id_format, activeCargo.id.takeLast(5).uppercase()),
                                            color = ShipNextSecondary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = stringResource(R.string.active_process_title),
                                            color = TextPrimary,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    IconButton(
                                        onClick = {onChatClick(activeCargo.id)},
                                        modifier = Modifier
                                            .background(Color(0xFFE3EBE5),CircleShape)
                                            .size(44.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Chat,
                                            contentDescription = stringResource(R.string.active_orders_chat),
                                            tint = ShipNextSecondary
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            activeCargo.clientPhone?.let { phone ->
                                                launchPhoneDialer(context, phone)
                                            }
                                        },
                                        modifier = Modifier
                                            .background(Color(0xFFE3EBE5), CircleShape)
                                            .size(44.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Call,
                                            contentDescription = stringResource(R.string.active_orders_call_client),
                                            tint = TextPrimary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAF6)),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text(
                                                    stringResource(R.string.loading_label),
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
                                                Text(stringResource(R.string.completed_status), color = Color(0xFF10B981), fontSize = 13.sp)
                                            }
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(cargoDistanceText(activeCargo.distance), color = TextSecondary, fontSize = 11.sp)
                                                Text("---- 🚚", color = ShipNextSecondary, fontSize = 14.sp)
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    stringResource(R.string.unloading_label),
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
                                                Text(localizedCargoDate(activeCargo.toDate), color = TextSecondary, fontSize = 13.sp)
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))
                                        Divider(color = TextPrimary.copy(alpha = 0.08f))
                                        Spacer(modifier = Modifier.height(16.dp))

                                        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max)) {
                                            // Left Box: YUK TURI
                                            Row(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .background(Color(0xFFE3EBE5), RoundedCornerShape(12.dp))
                                                    .padding(horizontal = 10.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .background(Color(0xFFD9E6DD), CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text("📦", fontSize = 14.sp)
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(stringResource(R.string.cargo_type_label), color = TextSecondary, fontSize = 12.sp)
                                                    Text(
                                                        "${localizedTransportType(activeCargo.transportType)}, ${cargoWeightText(activeCargo.weight)}",
                                                        color = TextPrimary,
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.width(10.dp))

                                            // Right Box: NARX
                                            Row(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                                    .background(Color(0xFFE3EBE5), RoundedCornerShape(12.dp))
                                                    .padding(10.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .background(Color(0xFFD9E6DD), CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text("💵", fontSize = 14.sp)
                                                }
                                                Column(modifier = Modifier.weight(1f),
                                                    horizontalAlignment = Alignment.End) {
                                                    Text(stringResource(R.string.price_label), color = TextSecondary, fontSize = 12.sp)
                                                    Text(
                                                        cargoShortPriceText(activeCargo.price),
                                                        color = TextPrimary,
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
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
                                        contentDescription = stringResource(R.string.active_orders_map_tracking),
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
                                            text = stringResource(R.string.active_orders_route_format, activeCargo.toCity),
                                            color = TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAF6)),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = stringResource(R.string.status_history_label),
                                            color = TextSecondary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))

                                        TimelineItem(
                                            title = stringResource(R.string.timeline_loading_completed),
                                            description = activeCargo.fromCity,
                                            timeText = if (activeCargo.fromDate.isBlank()) {
                                                stringResource(R.string.completed_status)
                                            } else {
                                                localizedCargoDate(activeCargo.fromDate)
                                            },
                                            stepState = timelineSteps.step1State,
                                            icon = Icons.Outlined.CheckCircle
                                        )

                                        TimelineItem(
                                            title = stringResource(R.string.timeline_in_transit),
                                            description = stringResource(R.string.timeline_en_route_to_format, activeCargo.toCity),
                                            timeText = stringResource(R.string.timeline_in_transit),
                                            stepState = timelineSteps.step2State,
                                            icon = Icons.Outlined.LocalShipping,
                                            progressPercentage = if (timelineSteps.step2State == StepState.ACTIVE) activeCargo.progressPercentage else null
                                        )

                                        TimelineItem(
                                            title = stringResource(R.string.timeline_unloading_destination),
                                            description = activeCargo.toCity,
                                            timeText = stringResource(R.string.pending_status),
                                            stepState = timelineSteps.step3State,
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
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006B5E)),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Default.Navigation, contentDescription = null, tint = Color.White)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(stringResource(R.string.btn_navigator), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                            Text(stringResource(R.string.btn_open_map), color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp)
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    OutlinedButton(
                                        onClick = { showProblemSheet = true },
                                        modifier = Modifier
                                            .weight(0.9f)
                                            .height(54.dp)
                                            .border(1.dp, Color(0xFFB9CDC1), RoundedCornerShape(14.dp)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Default.WarningAmber, contentDescription = null, tint = Color(0xFFEF4444))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(stringResource(R.string.btn_problem), color = Color(0xFFEF4444), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                            Text(stringResource(R.string.btn_report), color = TextSecondary, fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (showProblemSheet && currentActiveCargo != null) {
                        ReportProblemBottomSheet(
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

private fun launchPhoneDialer(context: Context, phoneNumber: String) {
    val intent = Intent(Intent.ACTION_DIAL, "tel:$phoneNumber".toUri())
    context.startActivity(intent)
}

private fun launchNavigation(context: Context, destinationCity: String) {
    val uri = "geo:0,0?q=${Uri.encode(destinationCity)}".toUri()
    val mapIntent = Intent(Intent.ACTION_VIEW, uri)
    try {
        context.startActivity(mapIntent)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
