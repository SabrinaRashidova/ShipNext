package com.sabrina.gooline

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.sabrina.gooline.core.SupabaseModule
import com.sabrina.gooline.core.theme.GooLineTheme
import com.sabrina.gooline.features.auth.authNavGraph
import com.sabrina.gooline.features.auth.data.AuthRepositoryImpl
import com.sabrina.gooline.features.auth.login.presentation.LoginViewModel
import com.sabrina.gooline.features.auth.register.presentation.RegisterViewModel
import com.sabrina.gooline.features.cargo_detail.presentation.CargoDetailsScreen
import com.sabrina.gooline.features.cargo_detail.presentation.CargoDetailsViewModel
import com.sabrina.gooline.features.main.MainScreen
import com.sabrina.gooline.navigation.CargoDetailsRoute
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val authRepository = AuthRepositoryImpl(SupabaseModule.client)

        val viewModelFactory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return LoginViewModel(authRepository) as T
                }
                if (modelClass.isAssignableFrom(RegisterViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return RegisterViewModel(authRepository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }

        val loginViewModel = ViewModelProvider(this, viewModelFactory)[LoginViewModel::class.java]
        val registerViewModel = ViewModelProvider(this, viewModelFactory)[RegisterViewModel::class.java]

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
                            loginViewModel = loginViewModel,
                            registerViewModel = registerViewModel,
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