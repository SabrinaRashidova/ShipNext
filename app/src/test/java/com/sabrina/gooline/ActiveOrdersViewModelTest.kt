package com.sabrina.gooline

import com.sabrina.gooline.domain.model.CargoInfo
import com.sabrina.gooline.features.active_orders.presentation.ActiveOrdersIntent
import com.sabrina.gooline.features.active_orders.presentation.ActiveOrdersViewModel
import com.sabrina.gooline.features.orders.domain.OrdersRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class ActiveOrdersViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository: OrdersRepository = mockk()

    @Test
    fun `LoadActiveCargos success updates state with active cargos`() = runTest {
        val fakeCargos = listOf(
            CargoInfo(
                id = "cargo_123",
                fromCity = "Tashkent",
                toCity = "Samarkand",
                status = "in_transit",
                fromDate = "12 Aug",
                toDate = "13 Aug",
                weight = "10 t",
                price = "500000 UZS",
                distance = "300 km",
                transportType = "Tent",
                clientPhone = "+998901234567",
                volume = "",
                cargoType = "",
                paymentType = "",
                clientName = "",
                clientRating = 0.1,
                clientTrips = 0
            )
        )

        every { repository.observeActiveCargosStream() } returns flowOf(fakeCargos)

        val viewModel = ActiveOrdersViewModel(repository)
        viewModel.handleIntent(ActiveOrdersIntent.LoadActiveCargos)

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertEquals(1,state.activeCargos.size)
        assertEquals("Tashkent", state.activeCargos.first().fromCity)
    }
}