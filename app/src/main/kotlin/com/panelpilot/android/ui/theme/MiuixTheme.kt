package com.panelpilot.android.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

/**
 * App-level colors that are not part of Miuix's semantic [top.yukonga.miuix.kmp.theme.Colors]
 * roles: brand gradient stops for the launcher mark and the terminal surface palette.
 */
object PanelPilotColors {
    val BrandBlueLight = Color(0xFF65ADFF)
    val BrandBlue = Color(0xFF3B84FF)
    val BrandBlueDeep = Color(0xFF1E57DD)
    val BrandBlueDark = Color(0xFF1748C4)
    val IndicatorStart = Color(0xFF6FB8FF)
    val IndicatorEnd = Color(0xFF2F7BF6)

    val TerminalBackground = Color(0xFF242424)
    val TerminalForeground = Color(0xFFE6E6E6)
    val TerminalMuted = Color(0xFF8A8A8A)
}

@Composable
fun PanelPilotTheme(content: @Composable () -> Unit) {
    MiuixTheme(
        colors = lightColorScheme(),
        content = content,
    )
}
