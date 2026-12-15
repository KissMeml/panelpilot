package com.panelpilot.android.data

import android.util.Base64
import android.util.Log
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

enum class TerminalState { CONNECTING, CONNECTED, RECONNECTING, EXPIRED, KICKED, CLOSED }

class TerminalClient(
    private val api: PanelApi,
    private val path: String,
    private val query: Map<String, String>,
    private val onOutput: (String) -> Unit,
    private val onState: (TerminalState, String?) -> Unit,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .pingInterval(30, TimeUnit.SECONDS)
        .build()

    @Volatile private var socket: WebSocket? = null
    @Volatile private var sessionId: String? = null
    @Volatile private var manuallyClosed = false
    @Volatile private var revalidating = false
    @Volatile private var reconnecting = false
    private var reconnectAttempts = 0
    private var heartbeatJob: Job? = null
    private var reconnectJob: Job? = null

    fun connect() {
        manuallyClosed = false
        revalidating = false
        reconnecting = false
        open()
    }

    private fun open() {
        if (manuallyClosed) return
        if (!reconnecting) onState(TerminalState.CONNECTING, null)
        val params = mutableMapOf<String, String>()
        params.putAll(query)
        sessionId?.takeIf { it.isNotEmpty() }?.let { params["session"] = it }
        if (revalidating) params["terminalRevalidate"] = "1"
        val url = api.webSocketUrl(path, params)
        val request = Request.Builder().url(url).apply {
            api.authHeaderMap().forEach { (k, v) -> header(k, v) }
        }.build()
        socket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                if (webSocket !== socket) {
                    webSocket.close(1000, "stale")
                    return
                }
                if (manuallyClosed) {
                    webSocket.close(1000, "closed")
                    return
                }
                onState(TerminalState.CONNECTED, null)
                startHeartbeat()
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                if (webSocket !== socket) return
                try {
                    val msg = json.parseToJsonElement(text) as? JsonObject ?: return
                    when (msg["type"]?.jsonPrimitive?.contentOrNull) {
                        "cmd" -> {
                            val data = msg["data"]?.jsonPrimitive?.contentOrNull ?: return
                            val bytes = Base64.decode(data, Base64.DEFAULT)
                            onOutput(String(bytes, Charsets.UTF_8))
                        }
                        "session" -> {
                            sessionId = msg["id"]?.jsonPrimitive?.contentOrNull
                            val wasReconnect = reconnecting
                            val wasRevalidate = revalidating
                            reconnecting = false
                            revalidating = false
                            reconnectAttempts = 0
                            if (wasReconnect && !wasRevalidate) {
                                onOutput("\u001b[2J\u001b[H")
                            }
                        }
                        "ai_notice" -> {
                            val message = msg["message"]?.jsonPrimitive?.contentOrNull
                            if (!message.isNullOrBlank()) onOutput("\r\n$message\r\n")
                        }
                    }
                } catch (e: Exception) {
                    Log.w("TerminalClient", "parse message failed", e)
                }
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                if (webSocket !== socket) return
                // Only answer the close frame here; handleClose runs once in onClosed.
                webSocket.close(1000, null)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                if (webSocket !== socket) return
                handleClose(code, reason)
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (webSocket !== socket) return
                if (manuallyClosed) return
                stopHeartbeat()
                scheduleReconnect("连接失败：${t.message ?: "网络错误"}")
            }
        })
    }

    private fun handleClose(code: Int, reason: String) {
        stopHeartbeat()
        if (manuallyClosed) return
        when (code) {
            1000 -> {
                sessionId = null
                onState(TerminalState.CLOSED, reason)
            }
            4404 -> {
                sessionId = null
                reconnecting = false
                revalidating = false
                reconnectJob?.cancel()
                onState(TerminalState.EXPIRED, reason)
            }
            4409 -> {
                reconnecting = false
                revalidating = false
                reconnectJob?.cancel()
                onState(TerminalState.KICKED, reason)
            }
            4410 -> {
                revalidating = true
                if (!manuallyClosed && !sessionId.isNullOrEmpty()) {
                    open()
                } else {
                    revalidating = false
                    onState(TerminalState.EXPIRED, reason.ifEmpty { "会话已失效" })
                }
            }
            else -> scheduleReconnect(reason.ifEmpty { "连接已断开" })
        }
    }

    private fun scheduleReconnect(message: String) {
        if (manuallyClosed) return
        val sid = sessionId
        if (sid.isNullOrEmpty()) {
            reconnecting = false
            onState(TerminalState.EXPIRED, message)
            return
        }
        if (!reconnecting) {
            reconnecting = true
            reconnectAttempts = 0
        }
        if (reconnectAttempts > 12) {
            reconnecting = false
            sessionId = null
            onState(TerminalState.EXPIRED, "会话已过期")
            return
        }
        onState(TerminalState.RECONNECTING, message)
        val delayMs = minOf(1000L shl minOf(reconnectAttempts, 3), 8000L)
        reconnectAttempts++
        reconnectJob?.cancel()
        reconnectJob = scope.launch {
            delay(delayMs)
            if (!manuallyClosed && reconnecting) open()
        }
    }

    private fun startHeartbeat() {
        stopHeartbeat()
        heartbeatJob = scope.launch {
            while (true) {
                delay(10_000)
                sendRaw(buildJsonObject {
                    put("type", "heartbeat")
                    put("timestamp", System.currentTimeMillis().toString())
                })
            }
        }
    }

    private fun stopHeartbeat() {
        heartbeatJob?.cancel()
        heartbeatJob = null
    }

    private fun sendRaw(msg: JsonObject): Boolean {
        return socket?.send(msg.toString()) ?: false
    }

    fun sendInput(data: String) {
        val encoded = Base64.encodeToString(data.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        sendRaw(buildJsonObject { put("type", "cmd"); put("data", encoded) })
    }

    fun sendResize(cols: Int, rows: Int) {
        if (cols <= 0 || rows <= 0) return
        sendRaw(buildJsonObject { put("type", "resize"); put("cols", cols); put("rows", rows) })
    }

    fun close() {
        manuallyClosed = true
        reconnecting = false
        revalidating = false
        stopHeartbeat()
        reconnectJob?.cancel()
        sessionId = null
        val current = socket
        socket = null
        try {
            current?.close(1000, "closed by user")
        } catch (_: Exception) {
        }
        scope.cancel()
        try {
            client.dispatcher.executorService.shutdown()
            client.connectionPool.evictAll()
        } catch (_: Exception) {
        }
    }

    companion object {
        private val ansiRegex = Regex("\u001B\\[[0-9;?]*[ -/]*[@-~]")
        private val oscRegex = Regex("\u001B\\][^\u0007\u001B]*(\u0007|\u001B\\\\)")

        fun stripAnsi(input: String): String {
            var text = oscRegex.replace(input, "")
            text = ansiRegex.replace(text, "")
            return text.replace("\r\n", "\n").replace("\r", "\n")
        }
    }
}
