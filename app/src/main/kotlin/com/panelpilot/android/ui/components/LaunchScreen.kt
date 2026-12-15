package com.panelpilot.android.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

private data class LaunchTile(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val radius: Float,
    val color: Color,
    val delayMs: Long,
)

private val launchTiles = listOf(
    LaunchTile(31f, 23f, 13f, 13f, 4f, Color(0xFFFFFFFF), 0L),
    LaunchTile(47f, 23f, 13f, 13f, 4f, Color(0xFFFFFFFF), 45L),
    LaunchTile(63f, 23f, 13f, 13f, 4f, Color(0xFFD6E8FF), 90L),
    LaunchTile(31f, 39f, 13f, 13f, 4f, Color(0xFFFFFFFF), 135L),
    LaunchTile(63f, 39f, 13f, 13f, 4f, Color(0xFFD6E8FF), 180L),
    LaunchTile(31f, 55f, 13f, 13f, 4f, Color(0xFFFFFFFF), 225L),
    LaunchTile(47f, 55f, 13f, 13f, 4f, Color(0xFFD6E8FF), 270L),
    LaunchTile(63f, 55f, 13f, 13f, 4f, Color(0xFFD6E8FF), 315L),
    LaunchTile(31f, 71f, 13f, 13f, 4f, Color(0xFFFFFFFF), 360L),
)

@Composable
fun MiuixLaunchScreen(modifier: Modifier = Modifier) {
    val progress = remember { List(launchTiles.size) { Animatable(0f) } }
    LaunchedEffect(Unit) {
        launchTiles.forEachIndexed { index, tile ->
            launch {
                delay(tile.delayMs)
                progress[index].animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing),
                )
            }
        }
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MiuixTheme.colorScheme.surface),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(108.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF4C8FFF), Color(0xFF2F6BEB))
                            )
                        )
                )
                launchTiles.forEachIndexed { index, spec ->
                    val p = progress[index].value
                    val cx = spec.x + spec.w / 2f - 54f
                    val cy = spec.y + spec.h / 2f - 54f
                    val startX = cx * 2.4f
                    val startY = cy * 2.2f
                    val dx = spec.x + startX * (1f - p)
                    val dy = spec.y + startY * (1f - p)
                    val rotation = (if ((index % 2) == 0) -1f else 1f) * 42f * (1f - p)
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(dx.dp.roundToPx(), dy.dp.roundToPx()) }
                            .size(spec.w.dp, spec.h.dp)
                            .graphicsLayer {
                                rotationZ = rotation
                                alpha = 0.15f + 0.85f * p
                            }
                            .clip(RoundedCornerShape(spec.radius.dp))
                            .background(spec.color)
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = "PanelPilot",
                style = MiuixTheme.textStyles.title2,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "1Panel 移动管理台",
                style = MiuixTheme.textStyles.footnote1,
                color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
            )
            Spacer(Modifier.height(28.dp))
            MiuixSpinner(size = 22.dp, strokeWidth = 2.dp)
        }
    }
}

@Composable
fun PanelPilotLogo(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
) {
    val scale = size.value / 108f
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape((26f * scale).dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF4C8FFF), Color(0xFF2F6BEB))
                )
            )
    ) {
        launchTiles.forEach { tile ->
            val x = (tile.x * scale).dp
            val y = (tile.y * scale).dp
            val w = (tile.w * scale).dp
            val h = (tile.h * scale).dp
            val r = (tile.radius * scale).dp
            Box(
                modifier = Modifier
                    .offset { IntOffset(x.roundToPx(), y.roundToPx()) }
                    .size(w, h)
                    .clip(RoundedCornerShape(r))
                    .background(tile.color)
            )
        }
    }
}
