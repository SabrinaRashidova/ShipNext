package com.sabrina.shipnext.features.orders.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sabrina.shipnext.features.cargo.R
import java.util.Locale

/** Maps known transport codes stored in Supabase to the current app language. */
@Composable
fun localizedTransportType(value: String): String = when (value.trim().lowercase(Locale.ROOT)) {
    "tent" -> stringResource(R.string.transport_tent)
    "refrigerator", "refrijerator", "ref" -> stringResource(R.string.transport_refrigerator)
    "bort" -> stringResource(R.string.transport_truck)
    "izoterm", "isotherm" -> stringResource(R.string.transport_isotherm)
    else -> value
}

