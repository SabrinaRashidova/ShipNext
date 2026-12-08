package com.sabrina.gooline.core.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.sabrina.gooline.core.theme.GooLineTypography
import com.sabrina.gooline.core.designsystem.R


private val InterFontFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

private val DefaultTypography = MaterialTypography()

private fun TextStyle.withInterFont(): TextStyle =
    copy(fontFamily = InterFontFamily)

val GooLineTypography = MaterialTypography(
    displayLarge = DefaultTypography.displayLarge.withInterFont(),
    displayMedium = DefaultTypography.displayMedium.withInterFont(),
    displaySmall = DefaultTypography.displaySmall.withInterFont(),

    headlineLarge = DefaultTypography.headlineLarge.withInterFont(),
    headlineMedium = DefaultTypography.headlineMedium.withInterFont(),
    headlineSmall = DefaultTypography.headlineSmall.withInterFont(),

    titleLarge = DefaultTypography.titleLarge.withInterFont(),
    titleMedium = DefaultTypography.titleMedium.withInterFont(),
    titleSmall = DefaultTypography.titleSmall.withInterFont(),

    bodyLarge = DefaultTypography.bodyLarge.copy(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = DefaultTypography.bodyMedium.withInterFont(),
    bodySmall = DefaultTypography.bodySmall.withInterFont(),

    labelLarge = DefaultTypography.labelLarge.withInterFont(),
    labelMedium = DefaultTypography.labelMedium.withInterFont(),
    labelSmall = DefaultTypography.labelSmall.withInterFont()
)

// Set of Material typography styles to start with
val Typography = GooLineTypography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
    /* Other default text styles to override
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
    */
)