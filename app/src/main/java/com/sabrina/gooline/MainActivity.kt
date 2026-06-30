package com.sabrina.gooline

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.sabrina.gooline.core.theme.GooLineTheme
import com.sabrina.gooline.features.auth.authNavGraph
import com.sabrina.gooline.features.cargo_detail.presentation.CargoDetailsScreen
import com.sabrina.gooline.features.cargo_detail.presentation.CargoDetailsViewModel
import com.sabrina.gooline.features.main.MainScreen
import com.sabrina.gooline.navigation.CargoDetailsRoute
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            GooLineTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val rootNavController = rememberNavController()

                    NavHost(
                        navController = rootNavController,
                        startDestination = "main_screen"
                    ) {

                        authNavGraph(
                            navController = rootNavController,
                            onAuthSuccess = {
                                rootNavController.navigate("main_screen") {
                                    popUpTo("auth_graph") { inclusive = true }
                                }
                            }
                        )

                        composable("main_screen") {
                            MainScreen(rootNavController = rootNavController)
                        }
                        composable<CargoDetailsRoute> { backStackEntry->
                            val route: CargoDetailsRoute = backStackEntry.toRoute()
                            val detailsViewModel: CargoDetailsViewModel = hiltViewModel()

                            CargoDetailsScreen(
                                cargoId = route.cargoId,
                                viewModel = detailsViewModel,
                                onBackClick = {
                                    rootNavController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}