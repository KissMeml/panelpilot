package com.panelpilot.android.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object MiuixColors {
    val Blue = Color(0xFF2F7BF6)
    val BlueDeep = Color(0xFF1D5FE0)
    val BlueLight = Color(0xFF6BA6FF)
    val BlueSoft = Color(0xFFEAF2FF)
    val Background = Color(0xFFF4F8FF)
    val Line = Color(0xFFDCE7FB)
    val Ink = Color(0xFF101C33)
    val InkSoft = Color(0xFF5E6E8C)
    val Mint = Color(0xFF23B6A3)
    val Amber = Color(0xFFF2A33A)
    val Danger = Color(0xFFEF5B6B)
}

private val LightColors = lightColorScheme(
    primary = MiuixColors.Blue,
    onPrimary = Color.White,
    primaryContainer = MiuixColors.BlueSoft,
    onPrimaryContainer = MiuixColors.BlueDeep,
    secondary = MiuixColors.BlueLight,
    onSecondary = Color.White,
    secondaryContainer = MiuixColors.BlueSoft,
    onSecondaryContainer = MiuixColors.BlueDeep,
    background = MiuixColors.Background,
    onBackground = MiuixColors.Ink,
    surface = Color.White,
    onSurface = MiuixColors.Ink,
    surfaceVariant = Color(0xFFF0F5FF),
    onSurfaceVariant = MiuixColors.InkSoft,
    outline = MiuixColors.Line,
    outlineVariant = MiuixColors.Line,
    error = MiuixColors.Danger,
    onError = Color.White,
    errorContainer = Color(0xFFFFE8EB),
    onErrorContainer = Color(0xFFB3263A),
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 30.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.4).sp,
        color = MiuixColors.Ink,
    ),
    titleLarge = TextStyle(
        fontSize = 24.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.2).sp,
        color = MiuixColors.Ink,
    ),
    titleMedium = TextStyle(
        fontSize = 17.sp,
        fontWeight = FontWeight.Bold,
        color = MiuixColors.Ink,
    ),
    titleSmall = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        color = MiuixColors.Ink,
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        color = MiuixColors.Ink,
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        color = MiuixColors.Ink,
    ),
    bodySmall = TextStyle(
        fontSize = 12.5.sp,
        color = MiuixColors.InkSoft,
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = MiuixColors.InkSoft,
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        color = MiuixColors.InkSoft,
    ),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun PanelPilotTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
