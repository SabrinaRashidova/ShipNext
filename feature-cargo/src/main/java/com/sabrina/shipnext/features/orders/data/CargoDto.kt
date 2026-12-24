package com.sabrina.shipnext.features.orders.data

import com.sabrina.shipnext.features.orders.domain.model.CargoInfo
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CargoDto(
    @SerialName("id") val id: String? = null,
    @SerialName("from_city") val fromCity: String,
    @SerialName("from_date") val fromDate: String? = null,
    @SerialName("to_city") val toCity: String,
    @SerialName("to_date") val toDate: String? = null,
    @SerialName("distance") val distance: Int? = null,
    @SerialName("transport_type") val transportType: String,
    @SerialName("weight") val weight: Double,
    @SerialName("volume") val volume: Double,
    @SerialName("price") val price: Double,
    @SerialName("cargo_type") val cargoType: String? = null,
    @SerialName("payment_type") val paymentType: String? = null,
    @SerialName("client_id") val clientId: String? = null,
    @SerialName("temperature") val temperature: String? = null,
    val status: String = "ACTIVE",
    val profiles: ClientProfileDto? = null,
    @SerialName("notes") val notes: String? = null,
    @SerialName("progress") val progress: Float? = null
)

@Serializable
data class ClientProfileDto(
    val name: String? = null,
    val rating: Double? = null,
    val trips: Int? = null,
    val phone: String? = null
)

fun CargoDto.toCargoInfo(): CargoInfo {
    return CargoInfo(
        id = this.id ?: "",
        fromCity = this.fromCity,
        fromDate = this.fromDate ?: "-",
        toCity = this.toCity,
        toDate = this.toDate ?: "-",
        distance = this.distance,
        weight = this.weight,
        volume = this.volume,
        transportType = this.transportType,
        price = this.price,
        cargoType = this.cargoType ?: "",
        paymentType = this.paymentType ?: "",
        clientName = this.profiles?.name,
        clientRating = this.profiles?.rating ?: 5.0,
        clientTrips = this.profiles?.trips ?: 0,
        clientPhone = this.profiles?.phone,
        temperature = this.temperature,
        status = this.status,
        notes = this.notes,
        progressPercentage = this.progress
    )
}
