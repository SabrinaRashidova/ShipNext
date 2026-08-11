package com.sabrina.gooline.features.active_orders.presentation

fun formatShortPrice(price: Any?): String {
    if (price == null) return "0 UZS"

    val stringPrice = price.toString().trim()
    if (stringPrice.isEmpty()) return "0 UZS"

    return "$stringPrice UZS"
}
