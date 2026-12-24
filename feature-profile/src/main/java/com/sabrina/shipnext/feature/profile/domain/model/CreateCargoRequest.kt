package com.sabrina.shipnext.feature.profile.domain.model

data class CreateCargoRequest(
    val fromCity: String,
    val toCity: String,
    val weight: Double,
    val volume: Double,
    val transportType: String,
    val price: Double
)
