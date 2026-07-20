package com.sabrina.gooline.features.orders.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CargoDto(
    @SerialName("id") val id: String,
    @SerialName("from_city") val fromCity: String,
    @SerialName("from_date") val fromDate: String,
    @SerialName("to_city") val toCity: String,
    @SerialName("to_date") val toDate: String,

    @SerialName("distance") val distance: Int,
    @SerialName("transport_type") val transportType: String,
    @SerialName("weight") val weight: Double,
    @SerialName("volume") val volume: Double,
    @SerialName("price") val price: Double,
    @SerialName("cargo_type") val cargoType: String,
    @SerialName("payment_type") val paymentType: String,
    @SerialName("client_id") val clientId: String? = null,
    val status: String = "",

    val profiles: ClientProfileDto? = null
)


@Serializable
data class ClientProfileDto(
    val name: String? = null,
    val rating: Double? = null,
    val trips: Int? = null,
    val phone: String? = null
)
