package com.sabrina.gooline.features.my_orders.presentation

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sabrina.gooline.core.components.cargo.CargoCard
import com.sabrina.gooline.core.theme.GooLineBackground
import com.sabrina.gooline.core.theme.GooLineSecondary
import com.sabrina.gooline.core.theme.TextSecondary

@Composable
fun MyCargosScreen(
    onBackClick: () -> Unit,
    onCargoClick: (String) -> Unit,
    viewModel: MyCargosViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GooLineBackground)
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
                    contentDescription = "Orqaga",
                    tint = Color.White
                )
            }
            Text(
                text = "Mening yuklarim",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
        when{
            state.isLoading && state.cargos.isEmpty() -> {
                CircularProgressIndicator(
                    color = GooLineSecondary,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 32.dp)
                )
            }
            state.cargos.isEmpty() -> {
                Text(
                    text = "Siz hali yuk e'lon qilmagansiz",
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
                                text = cargo.status.toMyCargoStatusLabel(),
                                color = GooLineSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
                            )
                            CargoCard(
                                cargo = cargo,
                                onDetailClick = { onCargoClick(cargo.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun String.toMyCargoStatusLabel(): String = when (uppercase()){
    "AVAILABLE", "ACTIVE" -> "Haydovchi kutilmoqda"
    "ACCEPTED" -> "Haydovchi topildi"
    "LOADING" -> "Yuklanmoqda"
    "IN_TRANSIT", "IN-TRANSIT", "IN TRANSIT" -> "Yo'lda"
    "COMPLETED", "DELIVERED" -> "Yetkazildi"
    else -> this
}