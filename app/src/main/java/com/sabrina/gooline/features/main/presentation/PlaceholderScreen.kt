package com.sabrina.gooline.features.main.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.sabrina.gooline.core.theme.TextPrimary

@Composable
fun PlaceholderScreen(title: String){
    Box(
        modifier = Modifier.Companion.fillMaxSize().background(Color(0xFF0B121F)),
        contentAlignment = Alignment.Companion.Center
    ) {
        Text(
            text = title,
            color = TextPrimary,
            style = MaterialTheme.typography.titleLarge
        )
    }
}