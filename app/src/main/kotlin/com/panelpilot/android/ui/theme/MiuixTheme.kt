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
import top.yukonga.miuix.kmp.theme.MiuixTheme as MiuixKmpTheme
import top.yukonga.miuix.kmp.theme.lightColorScheme as miuixLightColorScheme

object MiuixColors {
    // MIUIX official light palette tokens
    val Blue = Color(0xFF3482FF)            // primary
    val BlueDeep = Color(0xFF3482FF)        // primaryVariant
    val BlueLight = Color(0xFF5D9BFF)       // primaryContainer
    val BlueSoft = Color(0xFFEAF2FF)        // tertiaryContainer
    val Background = Color(0xFFF7F7F7)      // surface (page background)
    val Surface = Color(0xFFFFFFFF)         // surfaceContainer (cards)
    val SurfaceHigh = Color(0xFFF0F0F0)     // surfaceContainerHigh
    val SurfaceHighest = Color(0xFFE8E8E8)  // surfaceContainerHighest
    val Secondary = Color(0xFFE6E6E6)
    val SecondaryVariant = Color(0xFFF0F0F0)
    val OnSecondaryVariant = Color(0xFF303030)
    val Line = Color(0xFFE0E0E0)            // dividerLine
    val Outline = Color(0xFFD9D9D9)
    val Ink = Color(0xFF000000)             // onSurface / onBackground
    val InkSoft = Color(0xFF8C93B0)         // onBackgroundVariant
    val OnPrimaryVariant = Color(0xFFAECDFF)
    val ErrorContainer = Color(0xFFFDF6F4)
    val OnErrorContainer = Color(0xFF410002)
    // Status accents derived from MIUIX semantics
    val Mint = Color(0xFF00B578)
    val MintInk = Color(0xFF007A50)
    val MintSoft = Color(0xFFE6F7F1)
    val Amber = Color(0xFFFF8A00)
    val Danger = Color(0xFFE94634)          // error
}

private val LightColors = lightColorScheme(
    primary = MiuixColors.Blue,
    onPrimary = Color.White,
    primaryContainer = MiuixColors.BlueLight,
    onPrimaryContainer = Color.White,
    secondary = MiuixColors.Secondary,
    onSecondary = MiuixColors.OnSecondaryVariant,
    secondaryContainer = MiuixColors.SecondaryVariant,
    onSecondaryContainer = MiuixColors.OnSecondaryVariant,
    background = MiuixColors.Background,
    onBackground = MiuixColors.Ink,
    surface = MiuixColors.Surface,
    onSurface = MiuixColors.Ink,
    surfaceVariant = MiuixColors.SurfaceHigh,
    onSurfaceVariant = MiuixColors.InkSoft,
    outline = MiuixColors.Outline,
    outlineVariant = MiuixColors.Line,
    error = MiuixColors.Danger,
    onError = Color.White,
    errorContainer = MiuixColors.ErrorContainer,
    onErrorContainer = MiuixColors.OnErrorContainer,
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
    MiuixKmpTheme(colors = miuixLightColorScheme()) {
        MaterialTheme(
            colorScheme = LightColors,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
