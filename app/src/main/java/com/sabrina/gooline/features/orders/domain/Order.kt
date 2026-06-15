package com.sabrina.gooline.features.orders.domain

data class Order(
    val id: String,
    val fromCity: String,
    val toCity: String,
    val cargoType: String,
    val weight: Double,
    val volume: Double,
    val price: Double,
    val date: String,
    val distance: Int
){

}
