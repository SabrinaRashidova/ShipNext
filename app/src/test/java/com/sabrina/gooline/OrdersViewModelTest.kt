package com.sabrina.gooline

import com.sabrina.gooline.features.cargo.domain.model.CargoInfo
import com.sabrina.gooline.features.orders.presentation.OrdersIntent
import com.sabrina.gooline.features.orders.presentation.OrdersViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class OrdersViewModelTest {

    @get: Rule
    val mainCoroutineRule = MainDispatcherRule()

    private lateinit var fakeRepository: FakeOrdersRepository
    private lateinit var viewModel: OrdersViewModel

    private val sampleCargo = CargoInfo(
        id = "123",
        fromCity = "Tashkent",
        fromDate = "2026-08-20",
        toCity = "Samarkand",
        toDate = "2026-08-21",
        distance = "300 km",
        transportType = "Truck",
        weight = "1500 kg",
        volume = "12 m³",
        price = "250 USD",
        cargoType = "General",
        paymentType = "Cash",
        clientName = "Sabrina",
        clientRating = 4.9,
        clientTrips = 15,
        clientPhone = "+998901234567",
        status = "pending"
    )

    @Before
    fun setUp() {
        fakeRepository = FakeOrdersRepository()
    }

    @Test
    fun `init automatically loads cargos and updates state on success`() = runTest {
        fakeRepository.setAvailableCargos(listOf(sampleCargo))

        viewModel = OrdersViewModel(fakeRepository)

        val currentState = viewModel.state.value
        assertFalse(currentState.isLoading)
        assertNull(currentState.error)
        assertEquals(1,currentState.cargos.size)
        assertEquals("123", currentState.cargos[0].id)
    }

    @Test
    fun `init when exception occurs updates state with error message`() = runTest {
        fakeRepository.setShouldReturnError(true)

        viewModel = OrdersViewModel(fakeRepository)

        val currentState = viewModel.state.value
        assertFalse(currentState.isLoading)
        assertEquals("Failed to fetch available cargos", currentState.error)
        assertEquals(emptyList(),currentState.cargos)
    }

    @Test
    fun `handleIntent RefreshCargos updates cargos List successfully`() =  runTest {
        fakeRepository.setAvailableCargos(emptyList())
        viewModel = OrdersViewModel(fakeRepository)

        assertEquals(0,viewModel.state.value.cargos.size)

        fakeRepository.setAvailableCargos(listOf(sampleCargo))
        viewModel.handleIntent(OrdersIntent.RefreshCargos)

        val updatedState = viewModel.state.value
        assertFalse(updatedState.isLoading)
        assertNull(updatedState.error)
        assertEquals(1, updatedState.cargos.size)
    }
}
























