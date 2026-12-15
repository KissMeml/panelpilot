package com.panelpilot.android.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.panelpilot.android.ui.theme.MiuixColors

@Composable
fun MiuixBackground(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFF9FBFF),
                        Color(0xFFEDF4FF),
                        Color(0xFFF6FAFF),
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            fun blob(cx: Float, cy: Float, radius: Float, color: Color) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color, color.copy(alpha = 0f)),
                        center = Offset(cx, cy),
                        radius = radius,
                    ),
                    radius = radius,
                    center = Offset(cx, cy),
                )
            }
            blob(w * 0.95f, h * 0.02f, w * 0.55f, MiuixColors.Blue.copy(alpha = 0.22f))
            blob(w * 0.05f, h * 0.3f, w * 0.5f, Color(0xFF62B6FF).copy(alpha = 0.18f))
            blob(w * 0.95f, h * 0.78f, w * 0.5f, Color(0xFF7C9BFF).copy(alpha = 0.14f))
            blob(w * 0.25f, h * 0.98f, w * 0.45f, Color(0xFFB7DCFF).copy(alpha = 0.25f))
        }
        content()
    }
}

@Composable
fun MiuixCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(16.dp),
    radius: Dp = 24.dp,
    color: Color = Color.White.copy(alpha = 0.92f),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    val base = modifier
        .shadow(
            elevation = 8.dp,
            shape = shape,
            ambientColor = MiuixColors.Blue.copy(alpha = 0.12f),
            spotColor = MiuixColors.Blue.copy(alpha = 0.12f),
        )
        .clip(shape)
        .background(color)
        .border(1.dp, Color.White.copy(alpha = 0.95f), shape)
    val clickable = if (onClick != null) {
        base.clickable(onClick = onClick)
    } else {
        base
    }
    Box(modifier = clickable.padding(padding)) {
        content()
    }
}

@Composable
fun MiuixHeroCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(18.dp),
    radius: Dp = 28.dp,
    gradient: Brush = Brush.linearGradient(
        colors = listOf(Color(0xFF4C8FFF), Color(0xFF2F6BEB), Color(0xFF2358D8))
    ),
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    Box(
        modifier = modifier
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = MiuixColors.Blue.copy(alpha = 0.28f),
                spotColor = MiuixColors.Blue.copy(alpha = 0.28f),
            )
            .clip(shape)
            .background(gradient)
            .border(1.2.dp, Color.White.copy(alpha = 0.38f), shape)
            .padding(padding)
    ) {
        content()
    }
}

@Composable
fun MiuixIconBadge(
    icon: ImageVector,
    size: Dp = 42.dp,
    gradient: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(size * 0.32f)
    val base = if (gradient) {
        modifier.size(size).shadow(
            elevation = 6.dp,
            shape = shape,
            ambientColor = MiuixColors.Blue.copy(alpha = 0.25f),
            spotColor = MiuixColors.Blue.copy(alpha = 0.25f),
        )
    } else {
        modifier.size(size)
    }
    Box(
        modifier = base
            .clip(shape)
            .background(
                if (gradient) {
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF5A9BFF), MiuixColors.Blue)
                    )
                } else {
                    Brush.linearGradient(colors = listOf(MiuixColors.BlueSoft, MiuixColors.BlueSoft))
                }
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (gradient) Color.White else MiuixColors.Blue,
            modifier = Modifier.size(size * 0.52f),
        )
    }
}

@Composable
fun MiuixSectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(width = 4.dp, height = 16.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(MiuixColors.BlueLight, MiuixColors.BlueDeep)
                    )
                )
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp),
            modifier = Modifier.weight(1f),
        )
        if (trailing != null) trailing()
    }
}

@Composable
fun MiuixPill(text: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = TextStyle(
                color = color,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
    }
}

@Composable
fun MiuixTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = true,
    minLines: Int = 1,
    textStyle: TextStyle = TextStyle(fontSize = 14.sp, color = MiuixColors.Ink),
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = label?.let { { Text(it) } },
        placeholder = placeholder?.let { { Text(it, color = MiuixColors.InkSoft.copy(alpha = 0.65f)) } },
        leadingIcon = leadingIcon?.let { { Icon(it, contentDescription = null) } },
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        singleLine = singleLine,
        minLines = minLines,
        shape = RoundedCornerShape(18.dp),
        textStyle = textStyle,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White.copy(alpha = 0.82f),
            focusedBorderColor = MiuixColors.Blue,
            unfocusedBorderColor = MiuixColors.Line,
            focusedLabelColor = MiuixColors.Blue,
            unfocusedLabelColor = MiuixColors.InkSoft,
            cursorColor = MiuixColors.Blue,
            focusedLeadingIconColor = MiuixColors.Blue,
            unfocusedLeadingIconColor = MiuixColors.Blue,
        ),
    )
}

@Composable
fun MiuixGlassButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    Box(
        modifier = modifier
            .size(42.dp)
            .shadow(
                elevation = 6.dp,
                shape = CircleShape,
                ambientColor = MiuixColors.Blue.copy(alpha = 0.14f),
                spotColor = MiuixColors.Blue.copy(alpha = 0.14f),
            )
            .clip(CircleShape)
            .background(Color.White)
            .border(1.dp, Color(0xFFE3EDFF), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MiuixColors.Ink,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
fun MiuixSpinner(
    size: Dp = 32.dp,
    color: Color = MiuixColors.Blue,
    strokeWidth: Dp = 3.dp,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "miuix-spinner")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1150, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "rotation",
    )
    Canvas(modifier = modifier.size(size)) {
        val stroke = strokeWidth.toPx()
        val radius = (this.size.minDimension - stroke) / 2f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        drawCircle(
            color = color.copy(alpha = 0.12f),
            radius = radius,
            center = center,
            style = Stroke(width = stroke),
        )
        rotate(degrees = progress * 360f, pivot = center) {
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        color.copy(alpha = 0.05f),
                        MiuixColors.BlueLight,
                        color,
                    ),
                    center = center,
                ),
                startAngle = 0f,
                sweepAngle = 250f,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
    }
}

@Composable
fun MiuixLoadingView(label: String = "加载中…", modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        MiuixSpinner(size = 38.dp)
        Spacer(Modifier.height(14.dp))
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun MiuixErrorView(message: String, onRetry: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        MiuixCard(padding = PaddingValues(24.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                MiuixIconBadge(
                    icon = Icons.Rounded.WifiOff,
                    size = 54.dp,
                    gradient = true,
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "连接出了点问题",
                    style = MaterialTheme.typography.titleSmall,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
                if (onRetry != null) {
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onRetry,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MiuixColors.Blue,
                            contentColor = Color.White,
                        ),
                    ) {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("重试")
                    }
                }
            }
        }
    }
}

data class MiuixNavItem(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
)

@Composable
fun MiuixGlassBottomBar(
    items: List<MiuixNavItem>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(34.dp)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp)
            .shadow(
                elevation = 16.dp,
                shape = shape,
                ambientColor = MiuixColors.Blue.copy(alpha = 0.25f),
                spotColor = MiuixColors.Blue.copy(alpha = 0.25f),
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.86f),
                        Color.White.copy(alpha = 0.58f),
                        Color(0xFFE8F2FF).copy(alpha = 0.72f),
                    )
                )
            )
            .border(1.3.dp, Color.White.copy(alpha = 0.95f), shape)
    ) {
        val itemWidth = maxWidth / items.size
        val indicatorOffset by animateDpAsState(
            targetValue = itemWidth * selectedIndex + 6.dp,
            animationSpec = tween(280),
            label = "nav-indicator",
        )
        // Capsule selection indicator
        Box(
            modifier = Modifier
                .offset { IntOffset(indicatorOffset.roundToPx(), 0) }
                .padding(top = 11.dp)
                .width(itemWidth - 12.dp)
                .height(46.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(23.dp),
                    ambientColor = MiuixColors.Blue.copy(alpha = 0.4f),
                    spotColor = MiuixColors.Blue.copy(alpha = 0.4f),
                )
                .clip(RoundedCornerShape(23.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF5A9BFF),
                            MiuixColors.Blue,
                            MiuixColors.BlueDeep,
                        )
                    )
                )
        )
        Row(modifier = Modifier.fillMaxSize()) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                val scale by animateFloatAsState(
                    targetValue = if (selected) 1.08f else 1f,
                    animationSpec = tween(220),
                    label = "icon-scale",
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onSelected(index) },
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.icon,
                        contentDescription = item.label,
                        tint = if (selected) Color.White else MiuixColors.InkSoft,
                        modifier = Modifier.size((23 * scale).dp),
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = item.label,
                        style = TextStyle(
                            color = if (selected) Color.White else MiuixColors.InkSoft,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                    )
                }
            }
        }
    }
}

@Composable
fun MiuixGlassActionButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    MiuixGlassButton(
        icon = icon,
        onClick = onClick,
        modifier = modifier,
        contentDescription = contentDescription,
    )
}

@Composable
fun MiuixTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(64.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            MiuixGlassButton(
                icon = Icons.Rounded.ArrowBack,
                onClick = onBack,
                contentDescription = "返回",
            )
            Spacer(Modifier.width(12.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        actions()
    }
}

@Composable
fun MiuixModuleScaffold(
    title: String,
    onBack: () -> Unit,
    actions: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = { MiuixTopBar(title = title, onBack = onBack, actions = actions) },
        content = content,
    )
}
