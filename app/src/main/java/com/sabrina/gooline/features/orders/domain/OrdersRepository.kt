package com.sabrina.gooline.features.orders.domain

import com.sabrina.gooline.core.components.CargoInfo
import kotlinx.coroutines.delay

interface OrdersRepository {
    suspend fun getAvailableCargos(): List<CargoInfo>
}

class MockOrdersRepositoryImpl : OrdersRepository{
    override suspend fun getAvailableCargos(): List<CargoInfo> {
        delay(5000)
        return listOf(
            CargoInfo(
                id = "4921",
                fromCity = "Toshkent",
                fromDate = "Bugun, 14:00",
                toCity = "Buxoro",
                toDate = "Ertaga, 09:00",
                distance = "540km",
                weight = "22 Ton",
                volume = "86 m³",
                transportType = "Tent",
                price = "4,200,000 UZS"
            ),
            CargoInfo(
                id = "4922",
                fromCity = "Samarqand",
                fromDate = "Ertaga, 08:00",
                toCity = "Andijon",
                toDate = "17 Iyun, 18:00",
                distance = "450km",
                weight = "18 Ton",
                volume = "65 m³",
                transportType = "Ref",
                price = "3,800,000 UZS"
            )
        )
    }

}