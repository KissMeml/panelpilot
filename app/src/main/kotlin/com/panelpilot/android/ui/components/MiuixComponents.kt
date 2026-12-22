package com.panelpilot.android.ui.components
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Animatable
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.FloatingNavigationBar
import top.yukonga.miuix.kmp.basic.FloatingNavigationBarDisplayMode
import top.yukonga.miuix.kmp.basic.FloatingNavigationBarItem
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.window.WindowDialog
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.panelpilot.android.ui.theme.PanelPilotColors

@Composable
fun MiuixBackground(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MiuixTheme.colorScheme.surface)
    ) {
        content()
    }
}

@Composable
fun MiuixCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(16.dp),
    radius: Dp = 16.dp,
    color: Color = MiuixTheme.colorScheme.surfaceContainer,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val colors = CardDefaults.defaultColors(color = color)
    if (onClick != null) {
        Card(
            modifier = modifier,
            cornerRadius = radius,
            insideMargin = padding,
            colors = colors,
            pressFeedbackType = PressFeedbackType.Sink,
            onClick = onClick,
        ) {
            content()
        }
    } else {
        Card(
            modifier = modifier,
            cornerRadius = radius,
            insideMargin = padding,
            colors = colors,
        ) {
            content()
        }
    }
}

@Composable
fun MiuixHeroCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(18.dp),
    radius: Dp = 16.dp,
    color: Color = MiuixTheme.colorScheme.primary,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier,
        cornerRadius = radius,
        insideMargin = padding,
        colors = CardDefaults.defaultColors(color = color, contentColor = MiuixTheme.colorScheme.onPrimary),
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
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(size * 0.32f),
        color = if (gradient) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.tertiaryContainer,
        contentColor = if (gradient) MiuixTheme.colorScheme.onPrimary else MiuixTheme.colorScheme.onTertiaryContainer,
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (gradient) MiuixTheme.colorScheme.onPrimary else MiuixTheme.colorScheme.primary,
                modifier = Modifier.size(size * 0.52f),
            )
        }
    }
}

@Composable
fun MiuixSectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    if (trailing == null) {
        SmallTitle(
            text = title,
            modifier = modifier,
            insideMargin = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
        )
    } else {
        Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SmallTitle(
                text = title,
                modifier = Modifier.weight(1f),
                insideMargin = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
            )
            trailing()
        }
    }
}

@Composable
fun MiuixPill(text: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.14f),
    ) {
        Box(Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) {
            Text(
                text = text,
                color = color,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
            )
        }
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
    textStyle: TextStyle = TextStyle(fontSize = 14.sp, color = MiuixTheme.colorScheme.onSurface),
    backgroundColor: Color = MiuixTheme.colorScheme.secondaryContainer,
    labelColor: Color = MiuixTheme.colorScheme.onSecondaryContainer,
) {
    val labelText = label ?: placeholder ?: ""
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        backgroundColor = backgroundColor,
        cornerRadius = 16.dp,
        label = labelText,
        labelColor = labelColor,
        useLabelAsPlaceholder = label == null,
        textStyle = textStyle,
        leadingIcon = leadingIcon?.let {
            {
                Box(modifier = Modifier.padding(start = 16.dp, end = 10.dp)) {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                        tint = labelColor,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        },
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        singleLine = singleLine,
        minLines = minLines,
    )
}

@Composable
fun MiuixGlassButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier,
        backgroundColor = MiuixTheme.colorScheme.surfaceContainer,
        cornerRadius = 999.dp,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MiuixTheme.colorScheme.onSurfaceContainer,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
fun MiuixSpinner(
    size: Dp = 32.dp,
    color: Color = MiuixTheme.colorScheme.primary,
    strokeWidth: Dp = 3.dp,
    modifier: Modifier = Modifier,
) {
    CircularProgressIndicator(
        modifier = modifier.size(size),
        size = size,
        strokeWidth = strokeWidth,
        colors = ProgressIndicatorDefaults.progressIndicatorColors(
            foregroundColor = color,
            backgroundColor = color.copy(alpha = 0.15f),
        ),
    )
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
        Text(
            text = label,
            style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
            color = MiuixTheme.colorScheme.onBackgroundVariant,
        )
    }
}

@Composable
fun MiuixErrorView(message: String, onRetry: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(24.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                MiuixIconBadge(
                    icon = Icons.Rounded.WifiOff,
                    size = 54.dp,
                    gradient = true,
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "连接出了点问题",
                    style = MiuixTheme.textStyles.headline1,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = message,
                    style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                    modifier = Modifier.padding(horizontal = 8.dp),
                    textAlign = TextAlign.Center,
                )
                if (onRetry != null) {
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onRetry,
                        cornerRadius = 16.dp,
                        colors = ButtonDefaults.buttonColorsPrimary(),
                    ) {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.size(6.dp))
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

/**
 * Extra bottom room pages should reserve when the floating navigation bar overlays
 * their scroll container (bar height + bottom gap + system navigation inset).
 */
val LocalBottomBarClearance = compositionLocalOf { 0.dp }

/**
 * Keeps the last non-null value while a dialog plays its exit animation, so the
 * title/body do not blank out as soon as the nullable selection is cleared.
 */
@Composable
fun <T : Any> rememberLastNonNull(value: T?): T? {
    val holder = remember { LastNonNullHolder<T>() }
    if (value != null) holder.value = value
    return holder.value
}

private class LastNonNullHolder<T> {
    var value: T? = null
}

@Composable
fun MiuixGlassBottomBar(
    items: List<MiuixNavItem>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    backdropLayer: GraphicsLayer? = null,
) {
    val pillShape = CircleShape
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val indicatorX = remember { Animatable(0f) }
    var dragX by remember { mutableStateOf<Float?>(null) }
    var dragging by remember { mutableStateOf(false) }
    var barOffset by remember { mutableStateOf(Offset.Zero) }
    val supportsBlur = backdropLayer != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val blurRadiusPx = with(density) { 24.dp.toPx() }
    val accentColor = MiuixTheme.colorScheme.primary
    val idleColor = MiuixTheme.colorScheme.onSurface
    val stretch by animateFloatAsState(
        targetValue = if (dragging) 1.06f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 500f),
        label = "glass-stretch",
    )

    BoxWithConstraints(modifier = modifier) {
        // Compact centered pill (KSU / iOS liquid-glass style), not a full-width bar.
        val containerMaxWidth = maxWidth
        val itemWidth = minOf(72.dp, maxOf(56.dp, (containerMaxWidth - 8.dp) / items.size.coerceAtLeast(1)))
        val barWidth = itemWidth * items.size + 8.dp
        Box(
            modifier = Modifier
                .width(barWidth)
                .height(64.dp)
                .onGloballyPositioned { barOffset = it.positionInRoot() }
                .shadow(
                    elevation = 12.dp,
                    shape = pillShape,
                    ambientColor = Color.Black.copy(alpha = 0.10f),
                    spotColor = Color.Black.copy(alpha = 0.10f),
                )
                .clip(pillShape)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.88f),
                            Color.White.copy(alpha = 0.14f),
                            Color.White.copy(alpha = 0.44f),
                        )
                    ),
                    shape = pillShape,
                )
        ) {
            // 1. Real backdrop sampling: blur the page content recorded behind the pill.
            if (supportsBlur) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            renderEffect = BlurEffect(blurRadiusPx, blurRadiusPx, TileMode.Clamp)
                            clip = true
                        }
                        .drawBehind {
                            translate(left = -barOffset.x, top = -barOffset.y) {
                                drawLayer(backdropLayer)
                            }
                        }
                )
            }
            // 2. Clear glass surface: mostly transparent frost, like KSU's surfaceContainer @ 40%.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = if (supportsBlur) {
                                listOf(
                                    Color.White.copy(alpha = 0.36f),
                                    Color.White.copy(alpha = 0.18f),
                                    Color.White.copy(alpha = 0.26f),
                                )
                            } else {
                                listOf(
                                    Color.White.copy(alpha = 0.94f),
                                    Color.White.copy(alpha = 0.86f),
                                    Color(0xFFE9EEF6).copy(alpha = 0.92f),
                                )
                            }
                        )
                    )
            )
            // 3. Soft bottom inner shade for a little glass depth.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.05f))
                        )
                    )
            )

            val maxWidthPx = with(density) { containerMaxWidth.toPx() }
            val itemWidthPx = with(density) { itemWidth.toPx() }
            val startPaddingPx = with(density) { 4.dp.toPx() }
            val maxX = startPaddingPx + (items.size - 1).coerceAtLeast(0) * itemWidthPx
            fun indexForX(x: Float): Int {
                if (itemWidthPx <= 0f) return 0
                return ((x - startPaddingPx) / itemWidthPx).roundToInt().coerceIn(0, (items.size - 1).coerceAtLeast(0))
            }
            fun targetX(index: Int): Float = startPaddingPx + index * itemWidthPx

            LaunchedEffect(selectedIndex, maxWidthPx) {
                if (!dragging) {
                    indicatorX.animateTo(
                        targetValue = targetX(selectedIndex),
                        animationSpec = spring(dampingRatio = 0.62f, stiffness = 460f),
                    )
                }
            }

            val activeIndex = dragX?.let { indexForX(it) } ?: selectedIndex
            LaunchedEffect(activeIndex, dragging) {
                if (dragging) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }

            // 4. Sliding glass indicator: subtle translucent lens pill, not a solid accent blob.
            Box(
                modifier = Modifier
                    .offset { IntOffset((dragX ?: indicatorX.value).roundToInt(), 0) }
                    .padding(top = 4.dp)
                    .width(itemWidth)
                    .height(56.dp)
                    .graphicsLayer {
                        scaleX = stretch
                        scaleY = if (dragging) 0.95f else 1f
                    }
                    .shadow(
                        elevation = 6.dp,
                        shape = pillShape,
                        ambientColor = Color.Black.copy(alpha = 0.12f),
                        spotColor = Color.Black.copy(alpha = 0.12f),
                    )
                    .clip(pillShape)
                    .background(Color.Black.copy(alpha = if (dragging) 0.10f else 0.06f))
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.60f),
                                Color.White.copy(alpha = 0.10f),
                            )
                        ),
                        shape = pillShape,
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp)
                    .pointerInput(items.size, maxWidthPx) {
                        detectHorizontalDragGestures(
                            onDragStart = {
                                dragging = true
                                dragX = indicatorX.value
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                val next = ((dragX ?: indicatorX.value) + dragAmount)
                                    .coerceIn(startPaddingPx, maxX)
                                dragX = next
                            },
                            onDragEnd = {
                                val finalX = dragX ?: indicatorX.value
                                val nearest = indexForX(finalX)
                                dragging = false
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSelected(nearest)
                                scope.launch {
                                    indicatorX.snapTo(finalX)
                                    dragX = null
                                    indicatorX.animateTo(
                                        targetValue = targetX(nearest),
                                        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                                    )
                                }
                            },
                            onDragCancel = {
                                val finalX = dragX ?: indicatorX.value
                                dragging = false
                                scope.launch {
                                    indicatorX.snapTo(finalX)
                                    dragX = null
                                    indicatorX.animateTo(
                                        targetValue = targetX(selectedIndex),
                                        animationSpec = spring(dampingRatio = 0.58f, stiffness = 420f),
                                    )
                                }
                            },
                        )
                    }
            ) {
                items.forEachIndexed { index, item ->
                    val selected = index == activeIndex
                    val scale by animateFloatAsState(
                        targetValue = if (selected && dragging) 1.12f else 1f,
                        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
                        label = "icon-scale",
                    )
                    val tint by animateColorAsState(
                        targetValue = if (selected) accentColor else idleColor,
                        animationSpec = tween(180),
                        label = "nav-tint",
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .semantics(mergeDescendants = true) {
                                role = Role.Tab
                                this.selected = selected
                                contentDescription = item.label
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelected(index)
                            },
                        verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = if (selected) item.selectedIcon else item.icon,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(22.dp * scale),
                        )
                        Text(
                            text = item.label,
                            color = tint,
                            style = MiuixTheme.textStyles.footnote2.copy(fontSize = 11.sp, lineHeight = 14.sp),
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                        )
                    }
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
    SmallTopAppBar(
        title = title,
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "返回",
                        tint = MiuixTheme.colorScheme.onSurface,
                    )
                }
            }
        },
        actions = { actions() },
    )
}

@Composable
fun MiuixModuleScaffold(
    title: String,
    onBack: () -> Unit,
    actions: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        containerColor = MiuixTheme.colorScheme.surface,
        topBar = { MiuixTopBar(title = title, onBack = onBack, actions = actions) },
        content = content,
    )
}

@Composable
fun MiuixTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        cornerRadius = 12.dp,
        minWidth = 40.dp,
        minHeight = 36.dp,
        colors = ButtonDefaults.buttonColors(
            color = Color.Transparent,
            disabledColor = Color.Transparent,
            contentColor = MiuixTheme.colorScheme.primary,
            disabledContentColor = MiuixTheme.colorScheme.disabledOnSecondaryVariant,
        ),
        insideMargin = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        content = content,
    )
}

@Composable
fun MiuixDialog(
    onDismissRequest: () -> Unit,
    show: Boolean = true,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
) {
    // Keep the dialog composed with `show` so WindowDialog can run its exit animation.
    WindowDialog(
        show = show,
        onDismissRequest = onDismissRequest,
        title = null,
        outsideMargin = DpSize(20.dp, 12.dp),
        insideMargin = DpSize(24.dp, 24.dp),
    ) {
        Column(Modifier.fillMaxWidth()) {
            title?.let {
                it()
                Spacer(Modifier.height(10.dp))
            }
            text?.invoke()
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (dismissButton != null) {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        dismissButton()
                    }
                } else {
                    Spacer(Modifier.weight(1f))
                }
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    confirmButton()
                }
            }
        }
    }
}
