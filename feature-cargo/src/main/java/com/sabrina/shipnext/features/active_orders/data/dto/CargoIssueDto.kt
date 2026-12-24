package com.sabrina.shipnext.features.active_orders.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CargoIssueDto(
    @SerialName("id")
    val id: String? = null,

    @SerialName("cargo_id")
    val cargoId: String,

    @SerialName("driver_id")
    val driverId: String?,

    @SerialName("reason")
    val reason: String,

    @SerialName("description")
    val description: String? = null,

    @SerialName("status")
    val status: String = "open"
)
