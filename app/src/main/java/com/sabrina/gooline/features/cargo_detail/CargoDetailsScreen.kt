package com.sabrina.gooline.features.cargo_detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun CargoDetailsScreen(
    cargoId: String,
    onBackClick: () -> Unit
){
    Scaffold(
        bottomBar = {
            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
            ) {
                Text("Yukni Qabul Qilish", color = Color.White)
            }
        }
    ) {paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            DetailHeader(onBackClick)

            RouteInfoCard()

            SpecsGrid()

            CompanyCard()
        }
    }
}

@Composable
fun CompanyCard() {
    TODO("Not yet implemented")
}

@Composable
fun SpecsGrid() {
    TODO("Not yet implemented")
}

@Composable
fun RouteInfoCard() {
    TODO("Not yet implemented")
}

@Composable
fun DetailHeader(x0: () -> Unit) {
    TODO("Not yet implemented")
}