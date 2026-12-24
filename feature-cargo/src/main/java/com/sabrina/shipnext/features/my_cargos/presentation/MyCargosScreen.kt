package com.sabrina.shipnext.features.my_cargos.presentation

import com.sabrina.shipnext.core.theme.TextPrimary

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sabrina.shipnext.core.theme.ShipNextBackground
import com.sabrina.shipnext.core.theme.ShipNextSecondary
import com.sabrina.shipnext.core.theme.TextSecondary
import com.sabrina.shipnext.features.cargo.R
import com.sabrina.shipnext.features.orders.presentation.components.CargoCard

@Composable
fun MyCargosScreen(
    onBackClick: () -> Unit,
    onCargoClick: (String) -> Unit,
    viewModel: MyCargosViewModel = hiltViewModel(),
    onChatClick: (String) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShipNextBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription =stringResource(R.string.navigate_back),
                    tint = TextPrimary
                )
            }
            Text(
                text =  stringResource(R.string.my_cargos_title),
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
        when{
            state.isLoading && state.cargos.isEmpty() -> {
                CircularProgressIndicator(
                    color = ShipNextSecondary,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 32.dp)
                )
            }
            state.cargos.isEmpty() -> {
                Text(
                    text = stringResource(R.string.my_cargos_empty),
                    color = TextSecondary,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(24.dp)
                )
            }
            else ->{
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.cargos, key = { it.id }) { cargo ->
                        Column {
                            Text(
                                text = cargo.status.toMyCargoStatusRes()?.let { stringResource(it) } ?: cargo.status,
                                color = ShipNextSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
                            )
                            CargoCard(
                                cargo = cargo,
                                onDetailClick = { onCargoClick(cargo.id) }
                            )
                            if (cargo.status.canOpenChat()){
                                Button(
                                    onClick = { onChatClick(cargo.id)},
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ChatBubbleOutline,
                                        contentDescription = null
                                    )
                                    Text(
                                        text = stringResource(R.string.my_cargos_chat_with_driver),
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun String.canOpenChat(): Boolean = when(uppercase()){
    "ACCEPTED",
    "LOADING",
    "IN_TRANSIT",
    "IN-TRANSIT",
    "IN TRANSIT",
    "COMPLETED",
    "DELIVERED" -> true

    else -> false
}

@StringRes
private fun String.toMyCargoStatusRes(): Int? = when (uppercase()) {
    "AVAILABLE", "ACTIVE" -> R.string.cargo_status_waiting_driver
    "ACCEPTED" -> R.string.cargo_status_driver_found
    "LOADING" -> R.string.cargo_status_loading
    "IN_TRANSIT", "IN-TRANSIT", "IN TRANSIT" -> R.string.cargo_status_in_transit
    "COMPLETED", "DELIVERED" -> R.string.cargo_status_delivered
    else -> null
}