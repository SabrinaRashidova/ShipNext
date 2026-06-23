package com.sabrina.gooline.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.sabrina.gooline.features.cargo_detail.presentation.CargoDetailsScreen
import com.sabrina.gooline.features.cargo_detail.presentation.CargoDetailsViewModel
import com.sabrina.gooline.features.main.MainScreen

@Composable
fun GooLineNavigation(){
    val rootNavController = rememberNavController()

    NavHost(
        navController = rootNavController,
        startDestination = MainRoute
    ){

        composable<MainRoute> {
            MainScreen(rootNavController = rootNavController)
        }

        composable<CargoDetailsRoute> {backStackEntry->
            val route: CargoDetailsRoute = backStackEntry.toRoute()
            val detailsViewModel: CargoDetailsViewModel = hiltViewModel()
            CargoDetailsScreen(
                cargoId = route.cargoId,
                viewModel = detailsViewModel,
                onBackClick = { rootNavController.popBackStack()}
            )
        }
    }
}