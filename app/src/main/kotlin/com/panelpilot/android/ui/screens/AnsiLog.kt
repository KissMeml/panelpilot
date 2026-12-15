package com.panelpilot.android.ui.screens

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

private val ansiPalette = listOf(
    Color(0xFF8A8A8A), Color(0xFFE06C75), Color(0xFF98C379), Color(0xFFE5C07B),
    Color(0xFF61AFEF), Color(0xFFC678DD), Color(0xFF56B6C2), Color(0xFFE6E6E6),
)

private val ansiBrightPalette = listOf(
    Color(0xFF9A9A9A), Color(0xFFFF7B86), Color(0xFFB5E890), Color(0xFFFFD68A),
    Color(0xFF82C4FF), Color(0xFFDF9BFF), Color(0xFF7BE0EA), Color(0xFFFFFFFF),
)

private fun color256(index: Int): Color {
    val n = index.coerceIn(0, 255)
    return when {
        n < 8 -> ansiPalette[n]
        n < 16 -> ansiBrightPalette[n - 8]
        n < 232 -> {
            val c = n - 16
            val r = c / 36
            val g = (c % 36) / 6
            val b = c % 6
            fun component(v: Int) = if (v == 0) 0 else 55 + v * 40
            Color(component(r), component(g), component(b))
        }
        else -> {
            val gray = 8 + (n - 232) * 10
            Color(gray, gray, gray)
        }
    }
}

fun parseAnsi(text: String): AnnotatedString {
    val builder = AnnotatedString.Builder()
    var fg: Color? = null
    var bg: Color? = null
    var bold = false
    var dim = false
    var italic = false
    var underline = false
    val defaultColor = Color(0xFFE6E6E6)

    fun applySgr(params: List<Int>) {
        var i = 0
        if (params.isEmpty()) {
            fg = null; bg = null; bold = false; dim = false; italic = false; underline = false
            return
        }
        while (i < params.size) {
            val p = params[i]
            when {
                p == 0 -> { fg = null; bg = null; bold = false; dim = false; italic = false; underline = false }
                p == 1 -> bold = true
                p == 2 -> dim = true
                p == 3 -> italic = true
                p == 4 -> underline = true
                p == 22 -> { bold = false; dim = false }
                p == 23 -> italic = false
                p == 24 -> underline = false
                p == 39 -> fg = null
                p == 49 -> bg = null
                p in 30..37 -> fg = ansiPalette[p - 30]
                p in 90..97 -> fg = ansiBrightPalette[p - 90]
                p in 40..47 -> bg = ansiPalette[p - 40]
                p in 100..107 -> bg = ansiBrightPalette[p - 100]
                p == 38 || p == 48 -> {
                    val next = params.getOrNull(i + 1)
                    val color = when (next) {
                        5 -> {
                            val idx = params.getOrNull(i + 2) ?: 0
                            i += 2
                            color256(idx)
                        }
                        2 -> {
                            val r = params.getOrNull(i + 2) ?: 0
                            val g = params.getOrNull(i + 3) ?: 0
                            val b = params.getOrNull(i + 4) ?: 0
                            i += 4
                            Color(r.coerceIn(0, 255), g.coerceIn(0, 255), b.coerceIn(0, 255))
                        }
                        else -> null
                    }
                    if (color != null) {
                        if (p == 38) fg = color else bg = color
                    }
                }
            }
            i++
        }
    }

    val normalized = text.replace("\r\n", "\n").replace('\r', '\n')
    var i = 0
    while (i < normalized.length) {
        if (normalized[i] == '\u001B') {
            if (i + 1 < normalized.length && normalized[i + 1] == '[') {
                var j = i + 2
                while (j < normalized.length && (normalized[j].isDigit() || normalized[j] == ';')) j++
                if (j < normalized.length && normalized[j] == 'm') {
                    val raw = normalized.substring(i + 2, j)
                    val params = if (raw.isEmpty()) listOf(0) else raw.split(';').map { it.toIntOrNull() ?: 0 }
                    applySgr(params)
                    i = j + 1
                    continue
                }
                var k = j
                while (k < normalized.length && normalized[k] !in '@'..'~') k++
                i = if (k < normalized.length) k + 1 else normalized.length
                continue
            }
            if (i + 1 < normalized.length && normalized[i + 1] == ']') {
                var k = i + 2
                while (k < normalized.length && normalized[k] != '\u0007' &&
                    !(normalized[k] == '\u001B' && k + 1 < normalized.length && normalized[k + 1] == '\\')
                ) k++
                i = when {
                    k >= normalized.length -> normalized.length
                    normalized[k] == '\u0007' -> k + 1
                    else -> k + 2
                }
                continue
            }
            i++
            continue
        }
        var start = i
        while (i < normalized.length && normalized[i] != '\u001B') i++
        val chunk = normalized.substring(start, i)
        val base = fg ?: defaultColor
        val color = if (dim) base.copy(alpha = base.alpha * 0.65f) else base
        builder.pushStyle(
            SpanStyle(
                color = color,
                background = bg ?: Color.Unspecified,
                fontWeight = if (bold) FontWeight.Bold else null,
                fontStyle = if (italic) FontStyle.Italic else null,
                textDecoration = if (underline) TextDecoration.Underline else null,
            )
        )
        builder.append(chunk)
        builder.pop()
    }
    return builder.toAnnotatedString()
}

@Composable
fun AnsiLogText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color(0xFFE6E6E6),
    fontSize: TextUnit = 11.5.sp,
    lineHeight: TextUnit = 17.sp,
) {
    val annotated = remember(text) { parseAnsi(text) }
    BasicText(
        text = annotated,
        modifier = modifier,
        style = TextStyle(
            color = color,
            fontSize = fontSize,
            lineHeight = lineHeight,
            fontFamily = FontFamily.Monospace,
        ),
    )
}
