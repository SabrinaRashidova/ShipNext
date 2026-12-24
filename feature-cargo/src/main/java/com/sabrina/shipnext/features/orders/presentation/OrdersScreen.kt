package com.sabrina.shipnext.features.orders.presentation

import com.sabrina.shipnext.core.theme.TextPrimary

import com.sabrina.shipnext.features.cargo.R
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabrina.shipnext.core.theme.ShipNextBackground
import com.sabrina.shipnext.core.theme.ShipNextBackgroundDarker
import com.sabrina.shipnext.core.theme.ShipNextSecondary
import com.sabrina.shipnext.core.theme.TextSecondary
import com.sabrina.shipnext.features.orders.domain.model.CargoInfo
import com.sabrina.shipnext.features.orders.presentation.components.CargoCard
import com.sabrina.shipnext.features.orders.presentation.components.CargoFilterState
import com.sabrina.shipnext.features.orders.presentation.components.FilterBottomSheet


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
    state: OrdersState,
    onIntent: (OrdersIntent) -> Unit,
    onCargoClick: (CargoInfo) -> Unit
) {
    val defaultCategory = stringResource(R.string.orders_category_all)
    val categories = listOf(
        CategoryItem(null, R.string.orders_category_all, null),
        CategoryItem("Tent", R.string.transport_tent, Icons.Outlined.Inventory2),
        CategoryItem("Refrigerator", R.string.transport_refrigerator, Icons.Default.AcUnit),
        CategoryItem("Bort", R.string.transport_truck, Icons.Default.LocalShipping)
    )
    var activeFilter by remember { mutableStateOf(CargoFilterState()) }
    var showFilterSheet by remember { mutableStateOf(false) }

    var selectedCategory by remember { mutableStateOf<String?>(null) }
    val filteredCargos = remember(state.cargos, selectedCategory, activeFilter) {
        state.cargos.filter { cargo ->
            val categoryFilter = selectedCategory
            val matchesCategory = when (categoryFilter) {
                null -> true
                "Refrigerator" ->
                    cargo.transportType.contains("Ref", ignoreCase = true)
                else ->
                    cargo.transportType.contains(categoryFilter, ignoreCase = true)
            }

            val cargoWeight = cargo.weight

            val matchesWeight =
                cargoWeight >= activeFilter.minWeight &&
                        cargoWeight <= activeFilter.maxWeight

            matchesCategory && matchesWeight
        }
    }

    val displayedError = when (state.error) {
        "Ulanishda xatolik yuz berdi" ->
            stringResource(R.string.orders_connection_error)
        else -> state.error?.let { stringResource(R.string.error_unknown) }
    }

    LaunchedEffect(Unit) {
        onIntent(OrdersIntent.RefreshCargos)
    }

    val pullToRefreshState = rememberPullToRefreshState()

    PullToRefreshBox(
        isRefreshing = state.isLoading,
        onRefresh = { onIntent(OrdersIntent.RefreshCargos)},
        state = pullToRefreshState,
        modifier = Modifier
            .fillMaxSize()
            .background(ShipNextBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ShipNextBackground)
                .padding(top = 24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.orders_heading_tag),
                        color = Color(0xFFF59E0B),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.orders_heading_title),
                        color = TextPrimary,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(ShipNextBackgroundDarker)
                        .clickable { showFilterSheet = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = stringResource(R.string.orders_filter_desc),
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { category ->
                    val isSelected = category.filterValue == selectedCategory

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) ShipNextSecondary else ShipNextBackgroundDarker)
                            .clickable { selectedCategory = category.filterValue }
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (category.icon != null) {
                            Icon(
                                imageVector = category.icon,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else TextPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }

                        Text(
                            text = stringResource(category.labelRes),
                            color = if (isSelected) Color.White else TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                when {
                    state.isLoading -> {
                        CircularProgressIndicator(
                            color = ShipNextSecondary,
                            modifier = Modifier.testTag("loading_indicator")
                        )
                    }
                    displayedError != null -> {
                        Text(
                            text = displayedError,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 14.sp,
                            modifier = Modifier.testTag("error_text")
                        )
                    }
                    filteredCargos.isEmpty() -> {
                        Text(
                            text = stringResource(R.string.orders_empty_list),
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(filteredCargos) { cargo ->
                                CargoCard(
                                    cargo = cargo,
                                    onDetailClick = { onCargoClick(cargo) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        FilterBottomSheet(
            initialFilter = activeFilter,
            onApplyFilter = { newFilter ->
                activeFilter = newFilter
            },
            onResetFilter = {
                activeFilter = CargoFilterState()
            },
            onDismiss = {
                showFilterSheet = false
            }
        )
    }
}
















