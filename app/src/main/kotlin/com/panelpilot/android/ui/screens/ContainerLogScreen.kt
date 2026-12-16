package com.panelpilot.android.ui.screens

import android.os.Handler
import android.os.Looper
import android.util.Base64
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.panelpilot.android.data.PanelApi
import com.panelpilot.android.ui.components.MiuixSpinner
import com.panelpilot.android.ui.components.MiuixTextButton
import com.panelpilot.android.ui.components.MiuixTopBar
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.delay
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Response
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun ContainerLogScreen(
    api: PanelApi,
    containerName: String,
    onBack: () -> Unit,
) {
    var text by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var autoScroll by remember { mutableStateOf(true) }
    var stickBottom by remember { mutableStateOf(true) }
    var loading by remember { mutableStateOf(true) }
    var reloadKey by remember { mutableIntStateOf(0) }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val scrollState = rememberScrollState()

    BackHandler { onBack() }

    DisposableEffect(api, containerName, reloadKey) {
        var cancelled = false
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.MILLISECONDS)
            .build()
        val request = api.logStreamRequest(
            "/api/v2/containers/search/log",
            mapOf(
                "container" to containerName.trim().removePrefix("/"),
                "since" to "all",
                "tail" to "200",
                "follow" to "true",
                "timestamp" to "true",
            ),
        )
        val call = client.newCall(request)
        text = ""
        error = null
        loading = true
        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (cancelled) return
                mainHandler.post {
                    if (!cancelled) {
                        loading = false
                        error = "日志连接失败：${e.message ?: "网络错误"}"
                    }
                }
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { resp ->
                    if (!resp.isSuccessful) {
                        mainHandler.post {
                            if (!cancelled) {
                                loading = false
                                error = "日志请求失败（HTTP ${resp.code}）"
                            }
                        }
                        return
                    }
                    val source = resp.body?.source() ?: return
                    var event = ""
                    try {
                        while (!cancelled) {
                            val line = source.readUtf8Line() ?: break
                            when {
                                line.startsWith("event:") -> event = line.removePrefix("event:").trim()
                                line.startsWith("data:") -> {
                                    val data = line.removePrefix("data:").trim()
                                    when (event) {
                                        "error" -> mainHandler.post {
                                            if (!cancelled) {
                                                loading = false
                                                error = data.ifBlank { "读取日志失败" }
                                            }
                                        }
                                        "container-missing" -> mainHandler.post {
                                            if (!cancelled) {
                                                loading = false
                                                error = "容器不存在或已删除"
                                            }
                                        }
                                        "complete" -> mainHandler.post {
                                            if (!cancelled) loading = false
                                        }
                                        else -> if (data.isNotEmpty()) {
                                            val decoded = runCatching {
                                                String(Base64.decode(data, Base64.DEFAULT), Charsets.UTF_8)
                                            }.getOrElse { data }
                                            mainHandler.post {
                                                if (!cancelled) {
                                                    loading = false
                                                    // Remember whether the reader was at the bottom before appending;
                                                    // after scrolling up we must not yank the view back down.
                                                    stickBottom = scrollState.maxValue - scrollState.value < 120
                                                    text = (text + decoded).let {
                                                        if (it.length > 150_000) it.takeLast(120_000) else it
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                line.isEmpty() -> event = ""
                            }
                        }
                    } catch (_: Exception) {
                    }
                    mainHandler.post { if (!cancelled) loading = false }
                }
            }
        })
        onDispose {
            cancelled = true
            call.cancel()
            client.dispatcher.executorService.shutdown()
            client.connectionPool.evictAll()
        }
    }

    LaunchedEffect(text.length) {
        if (text.isEmpty() || !autoScroll || !stickBottom) return@LaunchedEffect
        delay(80)
        runCatching { scrollState.animateScrollTo(scrollState.maxValue) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        MiuixTopBar(title = "容器日志 · $containerName", onBack = onBack)
        error?.let {
            Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                ErrorBanner(it)
            }
        }
        Surface(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF000000),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(12.dp)
            ) {
                if (loading && text.isEmpty()) {
                    MiuixSpinner(
                        size = 26.dp,
                        strokeWidth = 2.dp,
                        modifier = Modifier.align(Alignment.Center),
                    )
                } else {
                    AnsiLogText(
                        text = text.ifEmpty {
                            if (loading) "" else "暂无日志"
                        },
                        color = Color(0xFFE6E6E6),
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp,
                    )
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = when {
                    loading -> "正在连接…"
                    autoScroll -> "实时跟随中"
                    else -> "已暂停滚动"
                },
                style = MiuixTheme.textStyles.footnote2,
                color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                modifier = Modifier.weight(1f),
            )
            MiuixTextButton(onClick = { autoScroll = !autoScroll }) {
                Text(
                    text = if (autoScroll) "暂停滚动" else "继续滚动",
                    color = MiuixTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.width(4.dp))
            MiuixTextButton(onClick = { reloadKey++ }) {
                Text(text = "刷新", color = MiuixTheme.colorScheme.primary)
            }
        }
    }
}
