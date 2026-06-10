package com.sabrina.gooline.features.auth.register.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.sabrina.gooline.R
import com.sabrina.gooline.core.components.GooLineButton
import com.sabrina.gooline.core.components.GooLineTextField

@Composable
fun RegisterScreen(
    state: RegisterState,
    onIntent: (RegisterIntent) -> Unit,
    onNavigateToLogin: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg_login),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background.copy(alpha = 0.85f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "RO'YXATDAN O'TISH",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(24.dp))

                GooLineTextField(
                    value = state.name,
                    onValueChange = { onIntent(RegisterIntent.OnNameChanged(it))},
                    label = "ISM VA FAMILIYA",
                    placeholder = "John Doe"
                )

                Spacer(modifier = Modifier.height(16.dp))

                GooLineTextField(
                    value = state.phone,
                    onValueChange = { onIntent(RegisterIntent.OnPhoneChanged(it))},
                    label = "TELEFON RAQAMI",
                    placeholder = "90 123 45 67"
                )

                Spacer(modifier = Modifier.height(16.dp))

                GooLineTextField(
                    value = state.password,
                    onValueChange = { onIntent(RegisterIntent.OnPasswordChanged(it)) },
                    label = "MAXFIY KALIT",
                    isPassword = true,
                    isPasswordVisible = state.isPasswordVisible,
                    onPasswordToggle = { onIntent(RegisterIntent.OnTogglePasswordVisibility) },
                    placeholder = ""
                )

                GooLineTextField(
                    value = state.confirmPassword,
                    onValueChange = { onIntent(RegisterIntent.OnConfirmPasswordChanged(it)) },
                    label = "MAXFIY KALITNI TASDIQLASH",
                    isPassword = true,
                    isPasswordVisible = state.isConfirmPasswordVisible,
                    onPasswordToggle = { onIntent(RegisterIntent.OnToggleConfirmPasswordVisibility) },
                    placeholder = ""
                )

                if (state.errorMessage != null) {
                    Text(
                        text = state.errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                GooLineButton(
                    text = "Ro'yxatdan o'tish",
                    isLoading = state.isLoading,
                    onClick = { onIntent(RegisterIntent.OnRegisterClicked) }
                )

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = onNavigateToLogin) {
                    Text(
                        text = "Akkountingiz bormi? Tizimga kirish",
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}