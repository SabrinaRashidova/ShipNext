package com.sabrina.gooline

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.sabrina.gooline.core.SupabaseModule
import com.sabrina.gooline.features.auth.login.data.AuthRepositoryImpl
import com.sabrina.gooline.features.auth.login.presentation.LoginScreen
import com.sabrina.gooline.features.auth.login.presentation.LoginViewModel
import com.sabrina.gooline.core.theme.GooLineTheme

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
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }

        val loginViewModel = ViewModelProvider(this, viewModelFactory)[LoginViewModel::class.java]

        setContent {
            GooLineTheme {
                LoginScreen(
                    viewModel = loginViewModel,
                    onLoginSuccess = { },
                    onRegisterClick = {  }
                )
            }
        }
    }
}