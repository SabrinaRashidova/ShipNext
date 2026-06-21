package com.sabrina.gooline.features.cargo_detail.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFF0B121F)
    ){paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            SpecsGrid()
            CompanyCard()
            AdditionalNotesCard()
            Spacer(modifier = Modifier.height(12.dp))

            AcceptCargoButton(onClick = { })

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
