package com.sabrina.gooline.features.active_orders.presentation

import java.util.Locale

fun formatShortPrice(price: String): String {
    val cleanedPrice = price.replace(Regex("[^0-9.]"), "")
    val priceDouble = cleanedPrice.toDoubleOrNull() ?: return price
    return when {
        priceDouble >= 1_000_000_000 ->{
            val formatted = priceDouble / 1_000_000_000
            if (formatted % 1.0 == 0.0) "${formatted.toInt()}B UZS" else String.format(Locale.US, "%.1fB UZS", formatted)
        }
        priceDouble >= 1_000_000 ->{
            val formatted = priceDouble / 1_000_000
            if (formatted % 1.0 == 0.0) "${formatted.toInt()}M UZS" else String.format(Locale.US, "%.1fM UZS", formatted)
        }
        priceDouble >= 1_000 -> {
            val formatted = priceDouble / 1_000
            if (formatted % 1.0 == 0.0) "${formatted.toInt()}K UZS" else String.format(Locale.US, "%.1fK UZS", formatted)
        }
        else -> "${price.toInt()} UZS"
    }
}
