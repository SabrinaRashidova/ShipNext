package com.sabrina.shipnext.features.orders.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.sabrina.shipnext.features.cargo.R
import java.text.NumberFormat
import java.util.Locale

@Composable
private fun formatCargoNumber(value: Number, maxFractionDigits: Int): String{
    val configuration = LocalConfiguration.current
    val locale = configuration.locales[0] ?: Locale.getDefault()

    return remember(value, maxFractionDigits, locale) {
        NumberFormat.getNumberInstance(locale).apply {
            maximumFractionDigits = maxFractionDigits
            minimumFractionDigits = 0
        }.format(value)
    }
}

@Composable
fun cargoDistanceText(distanceKm: Int?): String =
    if (distanceKm == null) {
        stringResource(R.string.cargo_distance_unknown)
    } else {
        stringResource(
            R.string.cargo_distance_format,
            formatCargoNumber(distanceKm, maxFractionDigits = 0)
        )
    }

@Composable
fun cargoWeightText(weightTons: Double): String =
    stringResource(
        R.string.cargo_weight_format,
        formatCargoNumber(weightTons, maxFractionDigits = 1)
    )

@Composable
fun cargoVolumeText(volumeCubicMeters: Double): String =
    stringResource(
        R.string.cargo_volume_format,
        formatCargoNumber(volumeCubicMeters, maxFractionDigits = 1)
    )

@Composable
fun cargoPriceText(priceUzs: Double): String =
    stringResource(
        R.string.cargo_price_format,
        formatCargoNumber(priceUzs, maxFractionDigits = 0)
    )

@Composable
fun cargoShortPriceText(priceUzs: Double): String {
    val divisor: Double
    val suffixRes: Int

    when {
        priceUzs >= 1_000_000_000 -> {
            divisor = 1_000_000_000.0
            suffixRes = R.string.cargo_price_billion_suffix
        }
        priceUzs >= 1_000_000 -> {
            divisor = 1_000_000.0
            suffixRes = R.string.cargo_price_million_suffix
        }
        priceUzs >= 1_000 -> {
            divisor = 1_000.0
            suffixRes = R.string.cargo_price_thousand_suffix
        }
        else -> return cargoPriceText(priceUzs)
    }

    return stringResource(
        R.string.cargo_short_price_format,
        formatCargoNumber(priceUzs / divisor, maxFractionDigits = 1),
        stringResource(suffixRes)
    )
}