package com.sabrina.gooline.features.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sabrina.gooline.core.SupabaseModule
import com.sabrina.gooline.core.theme.GooLineSecondary
import com.sabrina.gooline.core.theme.TextPrimary
import com.sabrina.gooline.core.theme.TextSecondary
import com.sabrina.gooline.features.active_orders.presentation.ActiveOrdersScreen
import com.sabrina.gooline.features.orders.data.SupabaseOrdersRepositoryImpl
import com.sabrina.gooline.features.orders.presenation.OrdersViewModel
import com.sabrina.gooline.features.orders.presentation.OrdersScreen
import com.sabrina.gooline.navigation.CargoDetailsRoute

@Composable
fun MainScreen(
    rootNavController: NavHostController
) {
    val bottomNavController = rememberNavController()
    val items = listOf(
        BottomNavItem.Orders,
        BottomNavItem.Process,
        BottomNavItem.Wallet,
        BottomNavItem.Profile
    )

    val ordersViewModel: OrdersViewModel = hiltViewModel()

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF0E1726),
                tonalElevation = 8.dp
            ) {
                val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                items.forEach { item ->
                    val isSelected = currentRoute == item.route

                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = if (isSelected) GooLineSecondary else TextSecondary
                            )
                        },
                        label = {
                            Text(
                                text = item.title,
                                color = if (isSelected) TextPrimary else TextSecondary,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        selected = isSelected,
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color(0xFF1E293B)
                        ),
                        onClick = {
                            if (currentRoute != item.route){
                                bottomNavController.navigate(item.route) {
                                    popUpTo(bottomNavController.graph.findStartDestination().id){
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding->
        NavHost(
            navController = bottomNavController,
            startDestination = BottomNavItem.Orders.route,
            modifier = Modifier.padding(innerPadding)
        ){
            composable(BottomNavItem.Orders.route) {
                val state by ordersViewModel.state.collectAsState()
                OrdersScreen(
                    state = state,
                    onIntent = { intent -> ordersViewModel.handleIntent(intent)},
                    onCargoClick = { selectedCargo ->
                        selectedCargo.id.let {cargoId->
                            rootNavController.navigate(CargoDetailsRoute(cargoId = cargoId))
                        }
                    }
                )
            }
            composable(BottomNavItem.Process.route) {
                ActiveOrdersScreen(
                    onCargoClick = {cargoId->
                        rootNavController.navigate("cargo_details/$cargoId")
                    }
                )
            }
            composable(BottomNavItem.Wallet.route) {
                PlaceholderScreen(title = "Wallet Ekrani (Yaqinda)")
            }
            composable(BottomNavItem.Profile.route) {
                PlaceholderScreen(title = "Profil Ekrani (Yaqinda)")
            }
        }
    }
}


@Composable
fun PlaceholderScreen(title: String){
    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFF0B121F)),
        contentAlignment = Alignment.Center
    ){
        Text(
            text = title,
            color = TextPrimary,
            style = MaterialTheme.typography.titleLarge
        )
    }
}