package com.sabrina.gooline.features.orders.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabrina.gooline.R
import com.sabrina.gooline.domain.model.CargoFilterState
import com.sabrina.gooline.domain.model.SortOption

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheet(
    initialFilter: CargoFilterState,
    onApplyFilter: (CargoFilterState) -> Unit,
    onResetFilter: () -> Unit,
    onDismiss: () -> Unit
){
    var filterState by remember { mutableStateOf(initialFilter) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF161F30),
        contentColor = Color.White,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .background(Color(0xFF222E42), RoundedCornerShape(2.dp))
            )
        }
    ) {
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
                    text = stringResource(R.string.orders_filter_title),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = stringResource(R.string.orders_filter_reset),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFEF4444),
                    modifier = Modifier.clickable{
                        filterState = CargoFilterState()
                        onResetFilter()
                    }
                )
            }
            Spacer(modifier = Modifier.height(20.dp))

            // sort options
            Text(
                text = stringResource(R.string.orders_sort_title),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF8E9BAE)
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SortChip(
                    label = stringResource(R.string.orders_sort_newest),
                    isSelected = filterState.sortBy == SortOption.NEWEST,
                    onClick = { filterState = filterState.copy(sortBy = SortOption.NEWEST)},
                    modifier = Modifier.weight(1f)
                )
                SortChip(
                    label = stringResource(R.string.orders_sort_highest_price),
                    isSelected = filterState.sortBy == SortOption.HIGHEST_PRICE,
                    onClick = { filterState = filterState.copy(sortBy = SortOption.HIGHEST_PRICE) },
                    modifier = Modifier.weight(1f)
                )
                SortChip(
                    label = stringResource(R.string.orders_sort_lowest_price),
                    isSelected = filterState.sortBy == SortOption.LOWEST_PRICE,
                    onClick = { filterState = filterState.copy(sortBy = SortOption.LOWEST_PRICE) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Weight Range Slider
            Text(
                text = stringResource(
                    R.string.orders_weight_range_format,
                    filterState.minWeight.toInt(),
                    filterState.maxWeight.toInt()
                ),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF8E9BAE)
            )
            RangeSlider(
                value = filterState.minWeight..filterState.maxWeight,
                onValueChange = { range->
                    filterState = filterState.copy(
                        minWeight = range.start,
                        maxWeight = range.endInclusive
                    )
                },
                valueRange = 0f..50f,
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFFF59E0B),
                    activeTrackColor = Color(0xFFF59E0B),
                    inactiveTrackColor = Color(0xFF222E42)
                )
            )
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    onApplyFilter(filterState)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFF59E0B),
                    contentColor = Color(0xFF0B121F)
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = stringResource(R.string.orders_apply_filter),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SortChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
){
    Box(
        modifier = modifier
            .background(
                color = if (isSelected) Color(0xFFF59E0B) else Color(0xFF222E42),
                shape = RoundedCornerShape(10.dp)
            )
            .clickable{onClick()}
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ){
        Text(
            text = label,
            color = if (isSelected) Color(0xFF0B121F) else Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}