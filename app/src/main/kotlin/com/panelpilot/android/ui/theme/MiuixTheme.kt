package com.panelpilot.android.ui.theme

import androidx.compose.runtime.Composable
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

@Composable
fun PanelPilotTheme(content: @Composable () -> Unit) {
    MiuixTheme(
        colors = lightColorScheme(),
        content = content,
    )
}
