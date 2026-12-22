package com.panelpilot.android.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.panelpilot.android.R
import com.panelpilot.android.ui.theme.PanelPilotColors
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun PanelPilotMark(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    elevated: Boolean = false,
) {
    val shape = RoundedCornerShape(size * 0.24f)
    Box(
        modifier = modifier
            .size(size)
            .then(
                if (elevated) {
                    Modifier.shadow(
                        elevation = (size.value * 0.18f).dp,
                        shape = shape,
                        ambientColor = PanelPilotColors.BrandBlue.copy(alpha = 0.28f),
                        spotColor = PanelPilotColors.BrandBlue.copy(alpha = 0.28f),
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        PanelPilotColors.BrandBlueLight,
                        PanelPilotColors.BrandBlue,
                        PanelPilotColors.BrandBlueDeep,
                    )
                )
            )
    ) {
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
fun MiuixLaunchScreen(modifier: Modifier = Modifier) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 920, easing = FastOutSlowInEasing),
        )
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MiuixTheme.colorScheme.surface),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            PanelPilotMark(
                size = 96.dp,
                elevated = true,
                modifier = Modifier.graphicsLayer {
                    // Read the animation in the layer phase so the splash does not recompose per frame.
                    val p = progress.value
                    alpha = p
                    val scale = 0.82f + 0.18f * p
                    scaleX = scale
                    scaleY = scale
                    rotationZ = (1f - p) * -8f
                },
            )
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
    PanelPilotMark(modifier = modifier, size = size)
}
