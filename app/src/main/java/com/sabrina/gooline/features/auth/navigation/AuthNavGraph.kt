package com.sabrina.gooline.features.auth.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.sabrina.gooline.features.auth.login.presentation.LoginScreen
import com.sabrina.gooline.features.auth.login.presentation.LoginViewModel
import com.sabrina.gooline.features.auth.register.presentation.RegisterEffect
import com.sabrina.gooline.features.auth.register.presentation.RegisterScreen
import com.sabrina.gooline.features.auth.register.presentation.RegisterViewModel
import com.sabrina.gooline.features.auth.verify.presentation.VerifyOtpScreen
import com.sabrina.gooline.navigation.AuthGraph
import com.sabrina.gooline.navigation.LoginRoute
import com.sabrina.gooline.navigation.RegisterRoute
import com.sabrina.gooline.navigation.VerifyOtpRoute

fun NavGraphBuilder.authNavGraph(
    navController: NavHostController,
    onAuthSuccess: () -> Unit
){
    navigation<AuthGraph>(startDestination = LoginRoute){

        composable<LoginRoute> {
            val loginViewModel: LoginViewModel = hiltViewModel()
            LoginScreen(
                viewModel = loginViewModel,
                onLoginSuccess = onAuthSuccess,
                onRegisterClick = {
                    navController.navigate(RegisterRoute)
                }
            )
        }

        composable<RegisterRoute> {
            val registerViewModel: RegisterViewModel = hiltViewModel()
            val state by registerViewModel.state.collectAsStateWithLifecycle()

            LaunchedEffect(Unit) {
                registerViewModel.effect.collect { effect ->
                    when (effect) {
                        is RegisterEffect.NavigateToVerifyOtp -> {
                            navController.navigate(
                                VerifyOtpRoute(
                                    phone = effect.phone
                                )
                            )
                        }
                    }
                }
            }

            RegisterScreen(
                state = state,
                onIntent = { intent -> registerViewModel.handleIntent(intent) },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable<VerifyOtpRoute> {backStackEntry ->
            val route: VerifyOtpRoute = backStackEntry.toRoute()

            VerifyOtpScreen(
                phone = route.phone,
                onVerificationSuccess = onAuthSuccess
            )
        }
    }
}