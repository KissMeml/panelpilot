package com.panelpilot.android.ui.components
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.runtime.Composable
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
        colors = CardDefaults.defaultColors(color = color, contentColor = Color.White),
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
        contentColor = if (gradient) Color.White else MiuixTheme.colorScheme.onTertiaryContainer,
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (gradient) Color.White else MiuixTheme.colorScheme.primary,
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

@Composable
fun MiuixGlassBottomBar(
    items: List<MiuixNavItem>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(999.dp)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(66.dp)
            .shadow(
                elevation = 18.dp,
                shape = shape,
                ambientColor = Color(0xFF3482FF).copy(alpha = 0.22f),
                spotColor = Color(0xFF3482FF).copy(alpha = 0.22f),
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.86f),
                        Color.White.copy(alpha = 0.66f),
                        Color(0xFFEAF2FF).copy(alpha = 0.74f),
                    )
                )
            )
            .border(
                width = 1.2.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.98f),
                        Color.White.copy(alpha = 0.42f),
                    )
                ),
                shape = shape,
            )
    ) {
        val itemWidth = maxWidth / items.size
        val indicatorOffset by animateDpAsState(
            targetValue = itemWidth * selectedIndex + 5.dp,
            animationSpec = tween(300),
            label = "nav-indicator",
        )
        val indicatorShape = RoundedCornerShape(25.dp)
        Box(
            modifier = Modifier
                .offset { IntOffset(indicatorOffset.roundToPx(), 0) }
                .padding(top = 7.dp)
                .width(itemWidth - 10.dp)
                .height(50.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = indicatorShape,
                    ambientColor = Color(0xFF3482FF).copy(alpha = 0.35f),
                    spotColor = Color(0xFF3482FF).copy(alpha = 0.35f),
                )
                .clip(indicatorShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF5D9BFF), Color(0xFF3482FF))
                    )
                )
        )
        Row(modifier = Modifier.fillMaxSize()) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                val scale by animateFloatAsState(
                    targetValue = if (selected) 1.06f else 1f,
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
                        tint = if (selected) Color.White else MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        modifier = Modifier.size(23.dp * scale),
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = item.label,
                        color = if (selected) Color.White else MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        style = MiuixTheme.textStyles.footnote2,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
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
    SmallTopAppBar(
        title = title,
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowBack,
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
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
    containerColor: Color = Color.Unspecified,
    shape: Shape = RoundedCornerShape(28.dp),
) {
    WindowDialog(
        show = true,
        onDismissRequest = onDismissRequest,
        title = null,
        backgroundColor = MiuixTheme.colorScheme.background,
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
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                dismissButton?.invoke()
                confirmButton()
            }
        }
    }
}
