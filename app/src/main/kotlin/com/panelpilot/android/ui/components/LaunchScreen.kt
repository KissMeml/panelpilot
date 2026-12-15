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
            Box(modifier = Modifier.size(108.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                colors = listOf(Color(0xFF4C8FFF), Color(0xFF2F6BEB))
                            )
                        )
                )
                val starts = listOf(
                    OffsetDp(-110f, -100f),
                    OffsetDp(-95f, 95f),
                    OffsetDp(95f, -95f),
                    OffsetDp(110f, 100f),
                )
                val rotations = listOf(-38f, 32f, -28f, 40f)
                val specs = listOf(
                    TileSpec(24f, 24f, 26f, 34f, 8f, Color.White),
                    TileSpec(24f, 62f, 26f, 22f, 8f, Color(0xFFDCEAFF)),
                    TileSpec(54f, 24f, 30f, 22f, 6f, Color(0xFFDCEAFF)),
                    TileSpec(54f, 50f, 30f, 34f, 6f, Color.White),
                )
                progress.forEachIndexed { index, animatable ->
                    val p = animatable.value
                    val spec = specs[index]
                    val dx = spec.x + starts[index].x * (1f - p)
                    val dy = spec.y + starts[index].y * (1f - p)
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(dx.dp.roundToPx(), dy.dp.roundToPx()) }
                            .size(spec.w.dp, spec.h.dp)
                            .graphicsLayer {
                                rotationZ = rotations[index] * (1f - p)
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

private data class OffsetDp(val x: Float, val y: Float)

private data class TileSpec(val x: Float, val y: Float, val w: Float, val h: Float, val radius: Float, val color: Color)
