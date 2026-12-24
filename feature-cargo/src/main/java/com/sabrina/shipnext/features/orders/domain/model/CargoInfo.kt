package com.sabrina.shipnext.features.orders.domain.model

data class CargoInfo(
    val id: String,
    val fromCity: String,
    val fromDate: String,
    val toCity: String,
    val toDate: String,
    val distance: Int?,
    val transportType: String,
    val weight: Double,
    val volume: Double,
    val price: Double,
    val cargoType: String,
    val paymentType: String,
    val clientName: String? = null,
    val clientRating: Double? = null,
    val clientTrips: Int? = null,
    val clientPhone: String? = null,
    val temperature: String? = null,
    val status: String = "in_transit",
    val notes: String? = null,
    val progressPercentage: Float? = null
)
