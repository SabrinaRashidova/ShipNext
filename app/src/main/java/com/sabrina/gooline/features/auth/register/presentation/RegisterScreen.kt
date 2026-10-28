package com.sabrina.gooline.features.auth.register.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabrina.gooline.R
import com.sabrina.gooline.core.components.GooLineButton
import com.sabrina.gooline.core.components.GooLineTextField
import com.sabrina.gooline.core.theme.GooLineSecondary
import com.sabrina.gooline.core.theme.TextPrimary
import com.sabrina.gooline.core.theme.TextSecondary
import kotlinx.coroutines.flow.Flow

@Composable
fun RegisterScreen(
    state: RegisterState,
    onIntent: (RegisterIntent) -> Unit,
    onNavigateToLogin: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val displayedError = when (state.errorMessage) {
        "Ismingizni kiriting" -> stringResource(R.string.auth_enter_name_error)
        "Telefon raqamingizni to'g'ri kiriting" -> stringResource(R.string.auth_phone_invalid_error)
        "Maxfiy kalit kamida 6 ta belgidan iborat bo'lishi kerak" -> stringResource(R.string.auth_password_min_error)
        "Kiritilgan maxfiy kalitlar bir-biriga mos kelmadi!" -> stringResource(R.string.auth_password_mismatch_error)
        "Ro'yxatdan o'tishda xatolik yuz berdi" -> stringResource(R.string.auth_register_error)
        else -> state.errorMessage?.let { stringResource(R.string.auth_unknown_error) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg_login),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0B121F).copy(alpha = 0.6f),
                            Color(0xFF0B121F).copy(alpha = 0.95f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(modifier = Modifier.height(56.dp))

            Text(
                text = stringResource(R.string.register_welcome_tag),
                color = GooLineSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )

            Text(
                text = stringResource(R.string.register_title),
                color = TextPrimary,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Text(
                text = stringResource(R.string.register_subtitle),
                color = TextSecondary,
                fontSize = 15.sp,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(36.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF0E1726).copy(alpha = 0.9f))
                    .padding(20.dp)
            ) {
                GooLineTextField(
                    value = state.name,
                    onValueChange = { onIntent(RegisterIntent.OnNameChanged(it)) },
                    label = stringResource(R.string.register_name_label),
                    placeholder = stringResource(R.string.register_name_placeholder),
                    leadingIcon = {
                        Icon(Icons.Default.Person, contentDescription = null, tint = TextSecondary)
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))

                GooLineTextField(
                    value = state.phone,
                    onValueChange = { onIntent(RegisterIntent.OnPhoneChanged(it)) },
                    label = stringResource(R.string.login_phone_label),
                    placeholder = stringResource(R.string.login_phone_placeholder),
                    leadingIcon = {
                        Text(
                            text = stringResource(R.string.login_phone_country_code),
                            color = TextPrimary,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(start = 16.dp, end = 8.dp)
                        )
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))

                GooLineTextField(
                    value = state.password,
                    onValueChange = { onIntent(RegisterIntent.OnPasswordChanged(it)) },
                    label = stringResource(R.string.login_password_label),
                    placeholder = stringResource(R.string.login_password_placeholder),
                    isPassword = true,
                    isPasswordVisible = state.isPasswordVisible,
                    onPasswordToggle = { onIntent(RegisterIntent.OnTogglePasswordVisibility) },
                    leadingIcon = {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = TextSecondary)
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))

                GooLineTextField(
                    value = state.confirmPassword,
                    onValueChange = { onIntent(RegisterIntent.OnConfirmPasswordChanged(it)) },
                    label = stringResource(R.string.register_confirm_password_label),
                    placeholder = stringResource(R.string.login_password_placeholder),
                    isPassword = true,
                    isPasswordVisible = state.isConfirmPasswordVisible,
                    onPasswordToggle = { onIntent(RegisterIntent.OnToggleConfirmPasswordVisibility) },
                    leadingIcon = {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = TextSecondary)
                    }
                )

                if (displayedError != null) {
                    Text(
                        text = displayedError,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 12.dp, start = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                GooLineButton(
                    text = stringResource(R.string.register_button_text),
                    isLoading = state.isLoading,
                    onClick = { onIntent(RegisterIntent.OnRegisterClicked) },
                    trailingIcon = Icons.Default.ArrowForward
                )

                Spacer(modifier = Modifier.height(20.dp))

                TextButton(
                    onClick = onNavigateToLogin,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.register_already_have_account),
                        color = GooLineSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
