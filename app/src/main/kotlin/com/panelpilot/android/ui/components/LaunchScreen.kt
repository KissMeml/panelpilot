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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun MiuixLaunchScreen(modifier: Modifier = Modifier) {
    val progress = remember { List(4) { Animatable(0f) } }
    LaunchedEffect(Unit) {
        progress.forEachIndexed { index, animatable ->
            launch {
                delay(index * 90L)
                animatable.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing),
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
            Box(modifier = Modifier.size(104.dp)) {
                val tileSize = 44.dp
                val starts = listOf(
                    OffsetDp(-90f, -90f),
                    OffsetDp(90f, -90f),
                    OffsetDp(-90f, 90f),
                    OffsetDp(90f, 90f),
                )
                val rotations = listOf(-35f, 35f, 35f, -35f)
                val colors = listOf(
                    Color(0xFF3482FF),
                    Color(0xFF5D9BFF),
                    Color(0xFF5D9BFF),
                    Color(0xFF3482FF),
                )
                val positions = listOf(
                    OffsetDp(4f, 4f),
                    OffsetDp(56f, 4f),
                    OffsetDp(4f, 56f),
                    OffsetDp(56f, 56f),
                )
                progress.forEachIndexed { index, animatable ->
                    val p = animatable.value
                    val dx = positions[index].x + starts[index].x * (1f - p)
                    val dy = positions[index].y + starts[index].y * (1f - p)
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(dx.dp.roundToPx(), dy.dp.roundToPx()) }
                            .size(tileSize)
                            .graphicsLayer {
                                rotationZ = rotations[index] * (1f - p)
                                alpha = 0.15f + 0.85f * p
                            }
                            .clip(RoundedCornerShape(11.dp))
                            .background(colors[index])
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

private data class OffsetDp(val x: Float, val y: Float)
