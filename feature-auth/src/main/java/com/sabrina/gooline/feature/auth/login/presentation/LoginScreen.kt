package com.sabrina.gooline.feature.auth.login.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sabrina.gooline.core.theme.GooLineSecondary
import com.sabrina.gooline.core.theme.TextPrimary
import com.sabrina.gooline.core.theme.TextSecondary
import com.sabrina.gooline.feature.auth.R
import com.sabrina.gooline.feature.auth.components.GooLineButton
import com.sabrina.gooline.feature.auth.components.GooLineTextField

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoginSuccess: () -> Unit,
    onRegisterClick: () -> Unit,
    onForgotPasswordClick: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                LoginEffect.NavigateToHome -> onLoginSuccess()
                is LoginEffect.ShowMessage -> {
                    val message = when (effect.message) {
                        "Telefon raqami va maxfiy kalitni kiriting" -> context.getString(R.string.login_phone_password_required)
                        "Telefon raqamini to'g'ri kiriting" -> context.getString(R.string.login_phone_invalid_error)
                        "Maxfiy kalitni kiriting" -> context.getString(R.string.login_password_required)
                        else -> context.getString(R.string.auth_unknown_error)
                    }
                    snackbarHostState.showSnackbar(message = message)
                }
            }
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        containerColor = Color.Transparent
    ) {paddingValues ->
        LoginContent(
            state = state,
            onIntent = { intent -> viewModel.handleIntent(intent) },
            onRegisterClick = onRegisterClick,
            onForgotPasswordClick = onForgotPasswordClick,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
fun LoginContent(
    state: LoginState,
    onIntent: (LoginIntent) -> Unit,
    onRegisterClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayedError = when (state.errorMessage) {
        "Iltimos, ma'lumotlarni to'g'ri kiriting" -> stringResource(R.string.login_credentials_invalid)
        "Noma'lum xatolik yuz berdi" -> stringResource(R.string.auth_unknown_error)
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = stringResource(R.string.login_language_default),
                    color = TextPrimary,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.1f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .clickable {}
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = stringResource(R.string.login_welcome_tag),
                color = GooLineSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )

            Text(
                text = stringResource(R.string.login_title),
                color = TextPrimary,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Text(
                text = stringResource(R.string.login_subtitle),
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
                    value = state.phone,
                    onValueChange = { onIntent(LoginIntent.OnPhoneChanged(it)) },
                    label = stringResource(R.string.login_phone_label),
                    placeholder = stringResource(R.string.login_phone_placeholder),
                    leadingIcon = {
                        Text(
                            text = stringResource(R.string.login_phone_country_code),
                            color = TextPrimary,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(start = 16.dp, end = 8.dp)
                        )
                    },
                    errorText = displayedError
                )

                Spacer(modifier = Modifier.height(20.dp))

                GooLineTextField(
                    value = state.password,
                    onValueChange = { onIntent(LoginIntent.OnPasswordChanged(it)) },
                    label = stringResource(R.string.login_password_label),
                    placeholder = stringResource(R.string.login_password_placeholder),
                    isPassword = true,
                    isPasswordVisible = state.isPasswordVisible,
                    onPasswordToggle = { onIntent(LoginIntent.OnTogglePasswordVisibility) },
                    leadingIcon = {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = TextSecondary)
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = state.rememberMe,
                            onCheckedChange = { onIntent(LoginIntent.OnToggleRememberMe(it)) },
                            colors = CheckboxDefaults.colors(checkedColor = GooLineSecondary)
                        )
                        Text(text = stringResource(R.string.login_remember_me), color = TextSecondary, fontSize = 14.sp)
                    }

                    Text(
                        text = stringResource(R.string.login_forgot_password),
                        color = GooLineSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable { onForgotPasswordClick()}
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                GooLineButton(
                    text = stringResource(R.string.login_button_text),
                    isLoading = state.isLoading,
                    onClick = { onIntent(LoginIntent.OnLoginClicked) },
                    trailingIcon = Icons.Default.ArrowForward
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = stringResource(R.string.login_or_divider),
                    color = TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onRegisterClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.08f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.login_register_button),
                        color = TextPrimary,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.login_terms_disclaimer),
                color = TextSecondary.copy(alpha = 0.7f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
