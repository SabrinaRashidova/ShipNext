package com.sabrina.gooline

import com.sabrina.gooline.features.cargo.domain.model.CargoInfo
import com.sabrina.gooline.features.active_orders.presentation.ActiveOrdersIntent
import com.sabrina.gooline.features.active_orders.presentation.ActiveOrdersViewModel
import com.sabrina.gooline.features.orders.domain.OrdersRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ActiveOrdersViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository: OrdersRepository = mockk()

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

    @Test
    fun `LoadActiveCargos success updates state with active cargos`() = runTest {
        every { repository.observeActiveCargosStream() } returns flowOf(fakeCargos)

        val viewModel = ActiveOrdersViewModel(repository)
        viewModel.handleIntent(ActiveOrdersIntent.LoadActiveCargos)

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertEquals(1,state.activeCargos.size)
        assertEquals("Tashkent", state.activeCargos.first().fromCity)
    }

    @Test
    fun `LoadActiveCargos when empty stream updates with empty message`() = runTest {
        every { repository.observeActiveCargosStream() } returns flowOf(emptyList())

        val viewModel = ActiveOrdersViewModel(repository)
        viewModel.handleIntent(ActiveOrdersIntent.LoadActiveCargos)

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertTrue(state.activeCargos.isEmpty())
        assertEquals("Hozircha faol yuklar yo'q", state.error)
    }

    @Test
    fun `LoadActiveCargos when stream throws exception sets error message`() = runTest {
        every { repository.observeActiveCargosStream() } returns flow {
            throw Exception("Database error")
        }

        val viewModel = ActiveOrdersViewModel(repository)
        viewModel.handleIntent(ActiveOrdersIntent.LoadActiveCargos)

        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertEquals("Database error", state.error)
    }

    @Test
    fun `ReportIssue success updates isIssueReportedSuccess to true`() = runTest {
        coEvery {
            repository.reportCargoIssue("cargo_123", "Damaged cargo", null)
        } returns Result.success(Unit)

        val viewModel = ActiveOrdersViewModel(repository)
        viewModel.handleIntent(
            ActiveOrdersIntent.ReportIssue(cargoId = "cargo_123", reason = "Damaged cargo")
        )

        val state = viewModel.state.value
        assertFalse(state.isReportingIssue)
        assertTrue(state.isIssueReportedSuccess)
        assertNull(state.issueReportError)
    }

    @Test
    fun `ReportIssue failure updates issueReportError`() = runTest {
        coEvery {
            repository.reportCargoIssue("cargo_123", "Damaged cargo", null)
        } returns Result.failure(Exception("Network failure"))

        val viewModel = ActiveOrdersViewModel(repository)
        viewModel.handleIntent(
            ActiveOrdersIntent.ReportIssue(cargoId = "cargo_123", reason = "Damaged cargo")
        )

        val state = viewModel.state.value
        assertFalse(state.isReportingIssue)
        assertFalse(state.isIssueReportedSuccess)
        assertEquals("Network failure", state.issueReportError)
    }

    @Test
    fun `ResetReportState clears report status and errors`() = runTest {
        coEvery {
            repository.reportCargoIssue(any(), any(), any())
        } returns Result.failure(Exception("Network failure"))

        val viewModel = ActiveOrdersViewModel(repository)
        viewModel.handleIntent(
            ActiveOrdersIntent.ReportIssue("cargo_123", "Damaged cargo")
        )

        viewModel.handleIntent(ActiveOrdersIntent.ResetReportState)

        val state = viewModel.state.value
        assertFalse(state.isIssueReportedSuccess)
        assertNull(state.issueReportError)
    }
}




























