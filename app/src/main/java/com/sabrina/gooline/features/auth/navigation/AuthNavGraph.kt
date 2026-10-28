package com.sabrina.gooline.features.auth.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.sabrina.gooline.features.auth.forgotpassword.presentation.forgotpassword.ForgotPasswordScreen
import com.sabrina.gooline.features.auth.forgotpassword.presentation.forgotpassword.ForgotPasswordViewModel
import com.sabrina.gooline.features.auth.forgotpassword.presentation.forgotpasswordotp.ForgotPasswordOtpScreen
import com.sabrina.gooline.features.auth.forgotpassword.presentation.forgotpasswordotp.ForgotPasswordOtpViewModel
import com.sabrina.gooline.features.auth.forgotpassword.presentation.resetpassword.ResetPasswordScreen
import com.sabrina.gooline.features.auth.forgotpassword.presentation.resetpassword.ResetPasswordViewModel
import com.sabrina.gooline.features.auth.login.presentation.LoginScreen
import com.sabrina.gooline.features.auth.login.presentation.LoginViewModel
import com.sabrina.gooline.features.auth.register.presentation.RegisterEffect
import com.sabrina.gooline.features.auth.register.presentation.RegisterScreen
import com.sabrina.gooline.features.auth.register.presentation.RegisterViewModel
import com.sabrina.gooline.features.auth.verify.presentation.VerifyOtpScreen
import com.sabrina.gooline.R
import com.sabrina.gooline.navigation.AuthGraph
import com.sabrina.gooline.navigation.ForgotPasswordOtpRoute
import com.sabrina.gooline.navigation.ForgotPasswordRoute
import com.sabrina.gooline.navigation.LoginRoute
import com.sabrina.gooline.navigation.RegisterRoute
import com.sabrina.gooline.navigation.ResetPasswordRoute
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
                },
                onForgotPasswordClick = {navController.navigate(ForgotPasswordRoute)}
            )
        }

        composable<RegisterRoute> {
            val registerViewModel: RegisterViewModel = hiltViewModel()
            val state by registerViewModel.state.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }
            val context = LocalContext.current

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

                        is RegisterEffect.ShowMessage -> {
                            val message = when (effect.message) {
                                "Ro'yxatdan o'tishda xatolik yuz berdi" -> context.getString(R.string.auth_register_error)
                                else -> context.getString(R.string.auth_unknown_error)
                            }
                            snackbarHostState.showSnackbar(message)
                        }
                    }
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {

                RegisterScreen(
                    state = state,
                    onIntent = { intent ->
                        registerViewModel.handleIntent(intent)
                    },
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(16.dp)
                )
            }
        }

        composable<VerifyOtpRoute> {backStackEntry ->
            val route: VerifyOtpRoute = backStackEntry.toRoute()

            VerifyOtpScreen(
                phone = route.phone,
                onVerificationSuccess = onAuthSuccess
            )
        }

        composable<ForgotPasswordRoute> {
            val viewModel: ForgotPasswordViewModel = hiltViewModel()

            ForgotPasswordScreen(
                viewModel = viewModel,
                onBackClick = {navController.popBackStack()},
                onNavigateToOtp = {phone->
                    navController.navigate(ForgotPasswordOtpRoute(phone))
                }
            )
        }

        composable<ForgotPasswordOtpRoute> { backStackEntry->
            val route = backStackEntry.toRoute<ForgotPasswordOtpRoute>()
            val viewModel: ForgotPasswordOtpViewModel = hiltViewModel()

            ForgotPasswordOtpScreen(
                phone = route.phone,
                viewModel = viewModel,
                onNavigateToResetPassword = { navController.navigate(ResetPasswordRoute) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable<ResetPasswordRoute> {
            val viewModel: ResetPasswordViewModel = hiltViewModel()

            ResetPasswordScreen(
                viewModel = viewModel,
                onNavigateToLogin = {
                    navController.navigate(LoginRoute){
                        popUpTo<AuthGraph> { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}
