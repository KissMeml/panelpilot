package com.panelpilot.android.ui.screens

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Refresh
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Text
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.panelpilot.android.data.PanelApi
import com.panelpilot.android.data.TerminalClient
import com.panelpilot.android.data.TerminalState
import com.panelpilot.android.ui.components.MiuixCard
import com.panelpilot.android.ui.components.MiuixPill
import com.panelpilot.android.ui.components.MiuixTextField
import com.panelpilot.android.ui.theme.PanelPilotColors
import kotlinx.coroutines.delay
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun TerminalScreen(
    api: PanelApi,
    title: String,
    path: String,
    query: Map<String, String> = emptyMap(),
    onBack: () -> Unit,
) {
    var rawOutput by remember { mutableStateOf("") }
    var state by remember { mutableStateOf(TerminalState.CONNECTING) }
    var stateMessage by remember { mutableStateOf<String?>(null) }
    var input by remember { mutableStateOf("") }
    var reconnectKey by remember { mutableIntStateOf(0) }
    var stickBottom by remember { mutableStateOf(true) }
    var clientRef by remember { mutableStateOf<TerminalClient?>(null) }
    val scrollState = rememberScrollState()
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    BackHandler { onBack() }

    LaunchedEffect(api, path, query) {
        rawOutput = ""
        input = ""
    }

    DisposableEffect(api, path, query, reconnectKey) {
        var disposed = false
        state = TerminalState.CONNECTING
        stateMessage = null
        val client = TerminalClient(
            api = api,
            path = path,
            query = query,
            onOutput = { chunk ->
                mainHandler.post {
                    if (!disposed) {
                        stickBottom = scrollState.maxValue - scrollState.value < 120
                        rawOutput = (rawOutput + chunk).let {
                            if (it.length > 200_000) it.takeLast(150_000) else it
                        }
                    }
                }
            },
            onState = { s, msg ->
                mainHandler.post {
                    if (!disposed) {
                        state = s
                        stateMessage = msg
                    }
                }
            },
        )
        clientRef = client
        client.connect()
        onDispose {
            disposed = true
            client.close()
            if (clientRef === client) clientRef = null
        }
    }

    LaunchedEffect(rawOutput.length) {
        if (rawOutput.isEmpty() || !stickBottom) return@LaunchedEffect
        delay(60)
        try {
            scrollState.animateScrollTo(scrollState.maxValue)
        } catch (_: Exception) {
        }
    }

    val stateLabel = when (state) {
        TerminalState.CONNECTING -> "连接中…"
        TerminalState.CONNECTED -> "已连接"
        TerminalState.RECONNECTING -> "重连中…"
        TerminalState.EXPIRED -> "会话已过期"
        TerminalState.KICKED -> "已被其他端接管"
        TerminalState.CLOSED -> "已断开"
    }
    val stateColor = when (state) {
        TerminalState.CONNECTED -> MiuixTheme.colorScheme.primary
        TerminalState.CONNECTING, TerminalState.RECONNECTING -> MiuixTheme.colorScheme.primaryContainer
        else -> MiuixTheme.colorScheme.error
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PanelPilotColors.TerminalBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = Color.White)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (stateColor == MiuixTheme.colorScheme.error) Color(0xFFFF6B6B) else stateColor)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = stateLabel,
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 11.sp,
                    )
                }
            }
            IconButton(onClick = { reconnectKey++ }) {
                Icon(Icons.Rounded.Refresh, contentDescription = "重新连接", tint = Color.White.copy(alpha = 0.8f))
            }
        }
        MiuixCard(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            padding = PaddingValues(12.dp),
            color = PanelPilotColors.TerminalBackground,
            radius = 18.dp,
        ) {
            if (state == TerminalState.EXPIRED || state == TerminalState.KICKED || state == TerminalState.CLOSED) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(stateLabel, color = Colors.white, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    stateMessage?.takeIf { it.isNotBlank() }?.let {
                        Spacer(Modifier.height(6.dp))
                        Text(it, color = Colors.white60, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(14.dp))
                    ActionButton(text = "重新连接", onClick = { reconnectKey++ })
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                ) {
                    AnsiLogText(
                        text = rawOutput.ifEmpty { "等待终端输出…" },
                        color = PanelPilotColors.TerminalForeground,
                        fontSize = 12.sp,
                        lineHeight = 19.sp,
                    )
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf("Ctrl+C" to "\u0003", "Tab" to "\t", "Esc" to "\u001b", "↑" to "\u001b[A", "↓" to "\u001b[B").forEach { (label, data) ->
                MiuixCard(
                    padding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                    radius = 10.dp,
                    color = Color(0xFF1E252F),
                    onClick = { clientRef?.sendInput(data) },
                ) {
                    Text(label, color = Colors.white70, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
                .padding(bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MiuixTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = "输入命令后发送",
                modifier = Modifier.weight(1f),
                textStyle = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant).copy(
                    fontFamily = FontFamily.Monospace,
                    color = Color.White,
                ),
                backgroundColor = Color(0xFF333333),
                labelColor = Color(0xFF9E9E9E),
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                enabled = state == TerminalState.CONNECTED,
                onClick = {
                    clientRef?.sendInput(input + "\n")
                    input = ""
                },
                backgroundColor = if (state == TerminalState.CONNECTED) {
                    top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.primary
                } else {
                    Color(0xFF3A4450)
                },
                cornerRadius = 14.dp,
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.Send,
                    "发送",
                    tint = if (state == TerminalState.CONNECTED) Color.White else Color.White.copy(alpha = 0.4f),
                )
            }
        }
    }
}

private object Colors {
    val white = Color.White
    val white60 = Color.White.copy(alpha = 0.6f)
    val white70 = Color.White.copy(alpha = 0.7f)
}
