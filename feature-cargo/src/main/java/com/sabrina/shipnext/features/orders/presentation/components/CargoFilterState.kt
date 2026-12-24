package com.sabrina.shipnext.features.orders.presentation.components

data class CargoFilterState(
    val fromCity: String? = null,
    val toCity: String? = null,
    val minWeight: Float = 0f,
    val maxWeight: Float = 50f,
    val minPrice: Float = 0f,
    val maxPrice: Float = 20_000_000f,
    val paymentType: String? = null,
    val sortBy: SortOption = SortOption.NEWEST
)
