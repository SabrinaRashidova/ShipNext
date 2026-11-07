package com.sabrina.gooline

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.sabrina.gooline.features.cargo.domain.model.CargoInfo
import com.sabrina.gooline.features.orders.presentation.OrdersScreen
import com.sabrina.gooline.features.orders.presentation.OrdersState
import org.junit.Rule
import org.junit.Test

class OrdersScreenTest {

    @get: Rule
    val composeTestRule = createComposeRule()

    private val sampleCargo = CargoInfo(
        id = "cargo_123",
        fromCity = "Tashkent",
        toCity = "Samarkand",
        status = "pending",
        fromDate = "12 Aug",
        toDate = "13 Aug",
        weight = "10 t",
        price = "500000 UZS",
        distance = "300 km",
        transportType = "Tent",
        clientPhone = "+998901234567",
        volume = "12 m³",
        cargoType = "General",
        paymentType = "Cash"
    )

    @Test
    fun loadingState_showsCircularProgressIndicator(){
        composeTestRule.setContent {
            OrdersScreen(
                state = OrdersState(isLoading = true),
                onIntent = {},
                onCargoClick = {}
            )
        }

        composeTestRule
            .onNodeWithTag("loading_indicator")
            .assertIsDisplayed()
    }

    @Test
    fun errorState_displaysErrorMessageText(){
        val errorMessage = "Ulanishda xatolik yuz berdi"

        composeTestRule.setContent {
            OrdersScreen(
                state = OrdersState(
                    isLoading = false,
                    error = errorMessage
                ),
                onIntent = {},
                onCargoClick = {}
            )
        }

        composeTestRule
            .onNodeWithTag("error_text")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText(errorMessage)
            .assertIsDisplayed()
    }

    @Test
    fun successState_displaysCargoItems(){
        composeTestRule.setContent {
            OrdersScreen(
                state = OrdersState(
                    isLoading = false,
                    cargos = listOf(sampleCargo)
                ),
                onIntent = {},
                onCargoClick = {}
            )
        }

        composeTestRule
            .onNodeWithText("Tashkent", substring = true)
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Samarkand", substring = true)
            .assertIsDisplayed()
    }
}




























