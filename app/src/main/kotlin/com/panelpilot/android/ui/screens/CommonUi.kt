package com.panelpilot.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.panelpilot.android.ui.components.MiuixCard
import com.panelpilot.android.ui.components.MiuixSpinner
import com.panelpilot.android.ui.components.MiuixTextField
import com.panelpilot.android.ui.theme.MiuixColors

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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (isSelected) MiuixColors.BlueSoft else MiuixColors.Surface)
                    .clickable { onSelect(value) }
                    .padding(horizontal = 14.dp, vertical = 7.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (isSelected) MiuixColors.BlueDeep else MiuixColors.Ink,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    ),
                )
            }
        }
    }
}

@Composable
fun ErrorBanner(message: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MiuixColors.ErrorContainer)
            .padding(12.dp)
    ) {
        Text(text = message, color = MiuixColors.OnErrorContainer, fontSize = 12.sp)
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
            color = MiuixColors.InkSoft,
            fontSize = 12.5.sp,
            modifier = Modifier.width(84.dp),
        )
        Text(
            text = value,
            color = MiuixColors.Ink,
            fontSize = if (mono) 12.sp else 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
fun LogPanel(text: String, modifier: Modifier = Modifier, maxHeight: Int = 420) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(maxHeight.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF242424))
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Text(
            text = text.ifEmpty { "暂无日志" },
            color = Color(0xFFE6E6E6),
            fontSize = 11.5.sp,
            lineHeight = 17.sp,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
        )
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
    if (outlined) {
        OutlinedButton(
            onClick = onClick,
            enabled = enabled && !loading,
            modifier = modifier.height(44.dp),
            shape = RoundedCornerShape(999.dp),
            contentPadding = PaddingValues(horizontal = 14.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = if (danger) MiuixColors.Danger else MiuixColors.BlueDeep,
            ),
        ) {
            if (loading) {
                MiuixSpinner(size = 16.dp, strokeWidth = 2.dp)
            } else if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(4.dp))
            }
            Text(text, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
        }
    } else {
        Button(
            onClick = onClick,
            enabled = enabled && !loading,
            modifier = modifier.height(44.dp),
            shape = RoundedCornerShape(999.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (danger) MiuixColors.Danger else MiuixColors.Blue,
                contentColor = Color.White,
            ),
        ) {
            if (loading) {
                MiuixSpinner(size = 16.dp, strokeWidth = 2.dp, color = Color.White)
            } else if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(5.dp))
            }
            Text(text, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun EmptyCard(text: String) {
    MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(24.dp)) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(text, style = MaterialTheme.typography.bodyMedium, color = MiuixColors.InkSoft)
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        com.panelpilot.android.ui.components.MiuixIconBadge(icon = icon, size = 42.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, maxLines = 1)
        }
    }
}

@Composable
fun NoticeBanner(message: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MiuixColors.MintSoft)
            .padding(12.dp)
    ) {
        Text(text = message, color = MiuixColors.MintInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
