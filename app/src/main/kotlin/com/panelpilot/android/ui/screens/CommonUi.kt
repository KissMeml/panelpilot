package com.panelpilot.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.panelpilot.android.ui.components.MiuixCard
import com.panelpilot.android.ui.theme.PanelPilotColors
import com.panelpilot.android.ui.components.MiuixIconBadge
import com.panelpilot.android.ui.components.MiuixSpinner
import com.panelpilot.android.ui.components.MiuixTextField
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.TabRow
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

fun fmtBytes(bytes: Long): String {
    if (bytes <= 0) return "0 B"
    val units = listOf("B", "KB", "MB", "GB", "TB")
    var value = bytes.toDouble()
    var index = 0
    while (value >= 1024 && index < units.lastIndex) {
        value /= 1024
        index++
    }
    val digits = if (index == 0) 0 else 1
    return "%.${digits}f %s".format(value, units[index])
}

fun fmtPercent(value: Double): String {
    if (value.isNaN() || value.isInfinite()) return "0%"
    return "%.1f%%".format(value)
}

fun fmtUptime(seconds: Long): String {
    if (seconds <= 0) return "-"
    val days = seconds / 86400
    val hours = (seconds % 86400) / 3600
    val minutes = (seconds % 3600) / 60
    return when {
        days > 0 -> "$days 天 $hours 小时"
        hours > 0 -> "$hours 小时 $minutes 分"
        else -> "$minutes 分钟"
    }
}

@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onSearch: () -> Unit = {},
) {
    MiuixTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        modifier = modifier,
        leadingIcon = null,
    )
}

@Composable
fun ChipRow(
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    val selectedIndex = options.indexOfFirst { it.first == selected }.coerceAtLeast(0)
    val longestLabel = options.maxOfOrNull { it.second.length } ?: 2
    val compact = longestLabel <= 5
    TabRow(
        tabs = options.map { it.second },
        selectedTabIndex = selectedIndex,
        onTabSelected = { index -> options.getOrNull(index)?.let { onSelect(it.first) } },
        minWidth = if (compact) 76.dp else 112.dp,
        maxWidth = if (compact) 98.dp else 160.dp,
    )
}

@Composable
fun ErrorBanner(message: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MiuixTheme.colorScheme.errorContainer,
        contentColor = MiuixTheme.colorScheme.onErrorContainer,
    ) {
        Box(Modifier.padding(12.dp)) {
            Text(
                text = message,
                color = MiuixTheme.colorScheme.onErrorContainer,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
fun InfoRow(label: String, value: String, mono: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            color = MiuixTheme.colorScheme.onBackgroundVariant,
            fontSize = 12.5.sp,
            modifier = Modifier.width(84.dp),
        )
        Text(
            text = value,
            color = MiuixTheme.colorScheme.onSurface,
            fontSize = if (mono) 12.sp else 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
fun LogPanel(text: String, modifier: Modifier = Modifier, maxHeight: Int = 420) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(maxHeight.dp),
        shape = RoundedCornerShape(16.dp),
        color = PanelPilotColors.TerminalBackground,
        contentColor = PanelPilotColors.TerminalForeground,
    ) {
        Box(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            AnsiLogText(
                text = text.ifEmpty { "暂无日志" },
                color = PanelPilotColors.TerminalForeground,
                fontSize = 11.5.sp,
                lineHeight = 17.sp,
            )
        }
    }
}

@Composable
fun ActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    outlined: Boolean = false,
    danger: Boolean = false,
) {
    val colors = if (outlined) {
        ButtonDefaults.buttonColors(
            color = if (danger) MiuixTheme.colorScheme.errorContainer else MiuixTheme.colorScheme.secondaryVariant,
            disabledColor = MiuixTheme.colorScheme.disabledSecondaryVariant,
            contentColor = if (danger) MiuixTheme.colorScheme.error else MiuixTheme.colorScheme.onSecondaryVariant,
            disabledContentColor = MiuixTheme.colorScheme.disabledOnSecondaryVariant,
        )
    } else {
        ButtonDefaults.buttonColors(
            color = if (danger) MiuixTheme.colorScheme.error else MiuixTheme.colorScheme.primary,
            disabledColor = if (danger) MiuixTheme.colorScheme.disabledSecondaryVariant else MiuixTheme.colorScheme.disabledPrimaryButton,
            contentColor = MiuixTheme.colorScheme.onPrimary,
            disabledContentColor = MiuixTheme.colorScheme.disabledOnPrimaryButton,
        )
    }
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.height(44.dp),
        cornerRadius = 16.dp,
        minHeight = 36.dp,
        colors = colors,
        insideMargin = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    ) {
        if (loading) {
            MiuixSpinner(size = 16.dp, strokeWidth = 2.dp, color = if (outlined) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onPrimary)
        } else if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(5.dp))
        }
        Text(text, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun EmptyCard(text: String) {
    MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(24.dp)) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onBackgroundVariant,
            )
        }
    }
}

@Composable
fun IconActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    BasicComponent(
        title = title,
        summary = subtitle,
        startAction = { MiuixIconBadge(icon = icon, size = 42.dp) },
        endActions = {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MiuixTheme.colorScheme.onSurfaceContainerVariant,
            )
        },
        onClick = onClick,
        insideMargin = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    )
}

@Composable
fun NoticeBanner(message: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MiuixTheme.colorScheme.tertiaryContainer,
        contentColor = MiuixTheme.colorScheme.primary,
    ) {
        Box(Modifier.padding(12.dp)) {
            Text(
                text = message,
                color = MiuixTheme.colorScheme.primary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
