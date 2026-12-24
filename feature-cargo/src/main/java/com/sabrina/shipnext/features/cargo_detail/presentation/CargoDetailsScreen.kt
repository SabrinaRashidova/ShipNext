package com.sabrina.shipnext.features.cargo_detail.presentation

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sabrina.shipnext.features.cargo_detail.presentation.components.AcceptCargoButton
import com.sabrina.shipnext.features.cargo_detail.presentation.components.AdditionalNotesCard
import com.sabrina.shipnext.features.cargo_detail.presentation.components.CompanyCard
import com.sabrina.shipnext.features.cargo_detail.presentation.components.DetailsHeader
import com.sabrina.shipnext.features.cargo_detail.presentation.components.MainRouteCard
import com.sabrina.shipnext.features.cargo_detail.presentation.components.RouteTimelineVisual
import com.sabrina.shipnext.features.cargo_detail.presentation.components.SpecsGrid
import java.util.Locale
import androidx.core.net.toUri
import com.sabrina.shipnext.features.cargo.R

@Composable
fun CargoDetailsScreen(
    cargoId: String,
    viewModel: CargoDetailsViewModel,
    onBackClick: () -> Unit,
){

    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val displayedError = when (state.error) {
        "Yuk ma'lumotlarini yuklashda xatolik yuz berdi" -> stringResource(R.string.cargo_detail_load_error)
        "Yukni qabul qilishda xatolik yuz berdi. Tarmoqni tekshiring." -> stringResource(R.string.cargo_detail_accept_error)
        else -> state.error?.let { stringResource(R.string.error_unknown) }
    }

    LaunchedEffect(state.isAcceptedSuccess) {
        if (state.isAcceptedSuccess) {
            onBackClick()
        }
    }

    LaunchedEffect(cargoId) {
        viewModel.handleIntent(CargoDetailsIntent.LoadCargoDetails(cargoId))
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFFF4F3ED)
    ){paddingValues ->

        when{
            state.isLoading ->{
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFFF59E0B))
                }
            }
            displayedError != null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = displayedError, color = Color.Red)
                }
            }
            state.cargo != null -> {
                val cargo = state.cargo!!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    DetailsHeader(cargoId = cargoId.take(6), onBackClick = onBackClick)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        RouteTimelineVisual(fromCity = cargo.fromCity, toCity = cargo.toCity)

                        MainRouteCard(cargo = cargo)

                        SpecsGrid(cargo = cargo)

                        CompanyCard(
                            companyName = cargo.clientName ?: stringResource(R.string.cargo_detail_unknown_customer),
                            rating = String.format(Locale.US, "%.1f", cargo.clientRating ?: 5.0),
                            trips = stringResource(R.string.cargo_detail_trips_format, cargo.clientTrips ?: 0),
                            onCallClick = {
                                cargo.clientPhone?.let { phone->
                                    val intent = Intent(Intent.ACTION_DIAL, "tel:$phone".toUri())
                                    context.startActivity(intent)
                                }
                            }
                        )

                        AdditionalNotesCard(notes = cargo.notes)

                        Spacer(modifier = Modifier.height(12.dp))

                        AcceptCargoButton(
                            onClick = {
                            if (!state.isAccepting) {
                                viewModel.handleIntent(CargoDetailsIntent.AcceptCargo)
                            } },
                            isLoading = state.isAccepting
                        )

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}
