package com.sabrina.gooline.features.wallet.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabrina.gooline.core.theme.GooLineBackgroundDarker
import com.sabrina.gooline.core.theme.GooLineSecondary

@Composable
fun TabButton(
    title: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (isSelected) GooLineSecondary else GooLineBackgroundDarker)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ){
        Text(
            text = title,
            color = if (isSelected) Color(0xFF0B121F) else Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}