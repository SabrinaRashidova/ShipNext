package com.sabrina.gooline

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.testing.TestNavHostController
import com.sabrina.gooline.features.cargo.domain.model.CargoInfo
import com.sabrina.gooline.features.orders.presentation.OrdersScreen
import com.sabrina.gooline.features.orders.presentation.OrdersState
import junit.framework.TestCase.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class OrdersNavigationTest {

    @get: Rule
    val composeTestRule = createComposeRule()

    private lateinit var navController: TestNavHostController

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
        cargoType = "Tent",
        paymentType = "Cash"
    )

    @Before
    fun setupNavHost(){
        composeTestRule.setContent {
            navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())

            NavHost(
                navController = navController,
                startDestination = "orders_screen"
            ){
                composable("orders_screen"){
                    OrdersScreen(
                        state = OrdersState(
                            isLoading = false,
                            cargos = listOf(sampleCargo)
                        ),
                        onIntent = {},
                        onCargoClick = { cargo->
                            navController.navigate("cargo_detail/${cargo.id}")
                        }
                    )
                }
                composable("cargo_detail/{cargoId}"){ backStackEntry->
                    val cargoId = backStackEntry.arguments?.getString("cargoId")
                    androidx.compose.material3.Text(text = "Cargo Detail Screen for ID: $cargoId")
                }
            }
        }
    }

    @Test
    fun verifyStartDestinationIsOrdersScreen(){
        composeTestRule
            .onNodeWithText("Tashkent", substring = true)
            .assertIsDisplayed()

        assertEquals(
            "orders_screen",
            navController.currentBackStackEntry?.destination?.route
        )
    }

    @Test
    fun clickingCargoCard_navigatesToCargoDetailScreen(){
        composeTestRule
            .onNodeWithText("Tashkent", substring = true)
            .performClick()

        assertEquals(
            "cargo_detail/{cargoId}",
            navController.currentBackStackEntry?.destination?.route
        )

        composeTestRule
            .onNodeWithText("Cargo Detail Screen for ID: cargo_123")
            .assertIsDisplayed()
    }
}























