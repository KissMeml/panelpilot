package com.panelpilot.android.ui.screens

import com.panelpilot.android.ui.components.rememberLastNonNull
import com.panelpilot.android.ui.components.MiuixDialog
import com.panelpilot.android.ui.components.MiuixTextButton
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Html
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SwapHoriz
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Text
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.panelpilot.android.data.PanelApi
import com.panelpilot.android.data.WebsiteItem
import com.panelpilot.android.data.WebsiteLogResult
import com.panelpilot.android.data.loadWebsiteLog
import com.panelpilot.android.data.loadWebsites
import com.panelpilot.android.data.deleteWebsite
import com.panelpilot.android.data.operateWebsite
import com.panelpilot.android.ui.components.LocalBottomBarClearance
import com.panelpilot.android.ui.components.MiuixCard
import com.panelpilot.android.ui.components.MiuixErrorView
import com.panelpilot.android.ui.components.MiuixHeroCard
import com.panelpilot.android.ui.components.MiuixIconBadge
import com.panelpilot.android.ui.components.MiuixLoadingView
import com.panelpilot.android.ui.components.MiuixPill
import com.panelpilot.android.ui.components.MiuixSectionTitle
import com.panelpilot.android.ui.components.MiuixSpinner
import com.panelpilot.android.ui.components.MiuixTextField
import com.panelpilot.android.ui.components.MiuixTopBar
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Switch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import top.yukonga.miuix.kmp.theme.MiuixTheme

private fun websiteIcon(type: String): ImageVector = when (type) {
    "proxy" -> Icons.Rounded.SwapHoriz
    "static" -> Icons.Rounded.Html
    "stream" -> Icons.Rounded.Lan
    else -> Icons.Rounded.Language
}

@Composable
fun WebsitesScreen(api: PanelApi, onDetailChanged: (Boolean) -> Unit = {}) {
    val scope = rememberCoroutineScope()
    var items by remember { mutableStateOf<List<WebsiteItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var keyword by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("all") }
    var statusFilter by remember { mutableStateOf("all") }
    var selected by remember { mutableStateOf<WebsiteItem?>(null) }
    var operating by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf<WebsiteItem?>(null) }
    val gate = remember { LoadGate() }

    fun load() {
        val token = gate.next()
        loading = true
        error = null
        scope.launch {
            try {
                val data = api.loadWebsites()
                if (!gate.isCurrent(token)) return@launch
                items = data
                loading = false
            } catch (e: Exception) {
                if (!gate.isCurrent(token)) return@launch
                error = e.message ?: "加载失败"
                loading = false
            }
        }
    }

    LaunchedEffect(Unit) { load() }

    fun operate(item: WebsiteItem, op: String) {
        operating = true
        scope.launch {
            try {
                api.operateWebsite(item.id, op)
                val updated = item.copy(status = if (op == "start") "Running" else "Stopped")
                items = items.map { if (it.id == item.id) updated else it }
                if (selected?.id == item.id) selected = updated
                operating = false
            } catch (e: Exception) {
                error = e.message ?: "操作失败"
                operating = false
            }
        }
    }

    fun delete(item: WebsiteItem) {
        operating = true
        scope.launch {
            try {
                api.deleteWebsite(item.id)
                items = items.filter { it.id != item.id }
                selected = null
                operating = false
                confirmDelete = null
            } catch (e: Exception) {
                error = e.message ?: "删除失败"
                operating = false
            }
        }
    }

    LaunchedEffect(selected?.id) { onDetailChanged(selected != null) }

    val current = selected
    if (current != null) {
        WebsiteDetail(
            api = api,
            item = current,
            operating = operating,
            error = error,
            onBack = { selected = null; error = null },
            onOperate = { operate(current, it) },
            onDelete = { confirmDelete = current },
        )
    } else {
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(horizontal = 16.dp)) {
                MiuixTextField(
                    value = keyword,
                    onValueChange = { keyword = it },
                    placeholder = "搜索域名 / 别名",
                    leadingIcon = Icons.Rounded.Search,
                    trailingIcon = if (keyword.isNotEmpty()) {
                        {
                            IconButton(onClick = { keyword = "" }) {
                                Icon(
                                    Icons.Rounded.Clear,
                                    contentDescription = "清空搜索",
                                    tint = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                                )
                            }
                        }
                    } else {
                        null
                    },
                )
                Spacer(Modifier.height(10.dp))
                ChipRow(
                    options = listOf(
                        "all" to "全部", "static" to "静态",
                        "proxy" to "反向代理", "runtime" to "运行环境", "stream" to "TCP/UDP",
                    ),
                    selected = filter,
                    onSelect = { filter = it },
                )
                Spacer(Modifier.height(6.dp))
                ChipRow(
                    options = listOf("all" to "全部状态", "running" to "运行中", "stopped" to "已停止"),
                    selected = statusFilter,
                    onSelect = { statusFilter = it },
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val runningCount = items.count { it.isRunning }
                    Text(
                        text = "共 ${items.size} 个 · 运行中 $runningCount",
                        style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                        modifier = Modifier.weight(1f),
                    )
                    if (operating) MiuixSpinner(size = 18.dp, strokeWidth = 2.dp)
                }
            }
            val bottomClearance = LocalBottomBarClearance.current
            val filtered = items.filter {
                val matchType = filter == "all" || it.type == filter
                val matchStatus = when (statusFilter) {
                    "running" -> it.isRunning
                    "stopped" -> !it.isRunning
                    else -> true
                }
                matchType && matchStatus &&
                    (keyword.isBlank() || it.primaryDomain.contains(keyword, true) || it.alias.contains(keyword, true))
            }
            when {
                loading && items.isEmpty() -> MiuixLoadingView("正在加载网站…")
                error != null && items.isEmpty() -> MiuixErrorView(error ?: "加载失败", onRetry = { load() })
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = maxOf(8.dp, bottomClearance)),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    error?.let { errorMsg ->
                        item { ErrorBanner(errorMsg) }
                    }
                    if (filtered.isEmpty()) {
                        item { EmptyCard(if (items.isEmpty()) "还没有网站" else "没有找到匹配的网站") }
                    } else {
                        items(filtered, key = { it.id }) { item ->
                            WebsiteCard(
                                item = item,
                                operating = operating,
                                onOpen = { selected = item },
                                onStartStop = { operate(item, if (item.isRunning) "stop" else "start") },
                                onDelete = { confirmDelete = item },
                            )
                        }
                    }
                }
            }
        }
    }

    val websiteToDelete = rememberLastNonNull(confirmDelete)
    MiuixDialog(
        show = confirmDelete != null,
        onDismissRequest = { confirmDelete = null },
        title = { Text("删除网站") },
        text = {
            websiteToDelete?.let { target ->
                Text("确定删除网站「${target.primaryDomain}」吗？\n仅删除网站配置，关联应用、数据库和备份不会一并删除。")
            }
        },
        confirmButton = {
            MiuixTextButton(onClick = {
                val target = websiteToDelete ?: return@MiuixTextButton
                delete(target)
            }) {
                Text("删除", color = MiuixTheme.colorScheme.error)
            }
        },
        dismissButton = {
            MiuixTextButton(onClick = { confirmDelete = null }) { Text("取消") }
        },
    )
}

@Composable
private fun WebsiteCard(
    item: WebsiteItem,
    operating: Boolean,
    onOpen: () -> Unit,
    onStartStop: () -> Unit,
    onDelete: () -> Unit,
) {
    val statusColor = if (item.isRunning) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurfaceContainerVariant
    MiuixCard(
        modifier = Modifier.fillMaxWidth(),
        padding = PaddingValues(14.dp),
        onClick = onOpen,
    ) {
        Column {
            Row(verticalAlignment = Alignment.Top) {
                MiuixIconBadge(icon = websiteIcon(item.type), size = 40.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = item.primaryDomain.ifEmpty { item.alias },
                        style = MiuixTheme.textStyles.headline1,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = listOf(
                            item.typeLabel,
                            item.alias,
                            item.protocol.uppercase(),
                        ).filter { it.isNotEmpty() }.joinToString(" · "),
                        style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                    )
                    if (item.remark.isNotEmpty()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.remark,
                            style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(Modifier.width(6.dp))
                MiuixPill(text = if (item.isRunning) "运行中" else "已停止", color = statusColor)
                Spacer(Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionButton(
                    text = if (item.isRunning) "停止" else "启动",
                    icon = if (item.isRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                    outlined = true,
                    enabled = !operating,
                    onClick = onStartStop,
                )
                ActionButton(
                    text = "删除",
                    icon = Icons.Rounded.DeleteOutline,
                    outlined = true,
                    danger = true,
                    enabled = !operating,
                    onClick = onDelete,
                )
            }
        }
    }
}

@Composable
private fun WebsiteDetail(
    api: PanelApi,
    item: WebsiteItem,
    operating: Boolean,
    error: String?,
    onBack: () -> Unit,
    onOperate: (String) -> Unit,
    onDelete: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var logType by remember { mutableStateOf("access.log") }
    var log by remember { mutableStateOf<WebsiteLogResult?>(null) }
    var loadingLog by remember { mutableStateOf(true) }
    var logError by remember { mutableStateOf<String?>(null) }
    var autoRefresh by remember { mutableStateOf(true) }
    var refreshing by remember { mutableStateOf(false) }
    var logUpdatedAt by remember { mutableStateOf("") }
    var logRefreshFailed by remember { mutableStateOf(false) }
    var logRequest by remember { mutableIntStateOf(0) }
    val lifecycleOwner = LocalLifecycleOwner.current

    BackHandler { onBack() }

    suspend fun fetchLog(silent: Boolean, type: String) {
        if (silent && (loadingLog || refreshing)) return
        val request = ++logRequest
        if (!silent) {
            loadingLog = true
            logError = null
            logRefreshFailed = false
        }
        refreshing = true
        try {
            val result = api.loadWebsiteLog(item.id, type)
            if (request != logRequest || type != logType) return
            log = result
            logError = null
            logRefreshFailed = false
            logUpdatedAt = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (request == logRequest) {
                if (silent) logRefreshFailed = true else logError = e.message ?: "日志加载失败"
            }
        } finally {
            if (request == logRequest) {
                loadingLog = false
                refreshing = false
            }
        }
    }

    LaunchedEffect(logType) { fetchLog(false, logType) }
    LaunchedEffect(logType, autoRefresh, lifecycleOwner) {
        if (!autoRefresh) return@LaunchedEffect
        // Only poll while the app is resumed; resume refreshes once before the timer restarts.
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            // Refresh on resume (no-op while the initial load is still running), then poll.
            fetchLog(true, logType)
            while (true) {
                delay(5_000)
                fetchLog(true, logType)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        MiuixTopBar(
            title = item.primaryDomain.ifEmpty { item.alias },
            onBack = onBack,
            actions = {
                IconButton(enabled = !loadingLog, onClick = {
                    scope.launch { fetchLog(false, logType) }
                }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "刷新", tint = MiuixTheme.colorScheme.onSurface)
                }
            },
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp)
        ) {
        Spacer(Modifier.height(4.dp))
        val statusColor = if (item.isRunning) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurfaceContainerVariant
        MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MiuixIconBadge(icon = websiteIcon(item.type), size = 48.dp, gradient = true)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = item.alias.ifEmpty { item.primaryDomain },
                        style = MiuixTheme.textStyles.title4,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = item.primaryDomain,
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiuixPill(
                            text = if (item.isRunning) "运行中" else "已停止",
                            color = if (item.isRunning) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        )
                        MiuixPill(item.typeLabel, MiuixTheme.colorScheme.onSurfaceContainerVariant)
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ActionButton(
                text = if (item.isRunning) "停止" else "启动",
                icon = if (item.isRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                enabled = !operating,
                loading = operating,
                onClick = { onOperate(if (item.isRunning) "stop" else "start") },
                modifier = Modifier.weight(1f),
            )
            ActionButton(
                text = "删除",
                icon = Icons.Rounded.DeleteOutline,
                outlined = true,
                danger = true,
                enabled = !operating,
                onClick = onDelete,
            )
        }
        error?.let {
            Spacer(Modifier.height(10.dp))
            ErrorBanner(it)
        }
        Spacer(Modifier.height(18.dp))
        MiuixSectionTitle("站点信息")
        Spacer(Modifier.height(8.dp))
        MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
            Column {
                InfoRow("主域名", item.primaryDomain)
                InfoRow("类型", item.typeLabel)
                if (item.protocol.isNotEmpty()) InfoRow("协议", item.protocol.uppercase())
                if (item.sitePath.isNotEmpty()) InfoRow("站点目录", item.sitePath, mono = true)
                if (item.appName.isNotEmpty()) InfoRow("应用", item.appName)
                if (item.runtimeName.isNotEmpty()) InfoRow("运行环境", item.runtimeName)
                if (item.sslStatus.isNotEmpty()) InfoRow("SSL", item.sslStatus)
                if (item.createdAt.isNotEmpty()) InfoRow("创建时间", item.createdAt)
                if (item.expireDate.isNotEmpty()) InfoRow("到期时间", item.expireDate)
                if (item.remark.isNotEmpty()) InfoRow("备注", item.remark)
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            MiuixSectionTitle(title = "网站日志", modifier = Modifier.weight(1f))
            if (autoRefresh && refreshing && !loadingLog) {
                MiuixSpinner(size = 14.dp, strokeWidth = 2.dp)
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = "自动刷新",
                style = MiuixTheme.textStyles.footnote1,
                color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
            )
            Spacer(Modifier.width(6.dp))
            Switch(
                checked = autoRefresh,
                onCheckedChange = { autoRefresh = it },
            )
        }
        Spacer(Modifier.height(8.dp))
        ChipRow(
            options = listOf("access.log" to "访问", "error.log" to "错误"),
            selected = logType,
            onSelect = { logType = it },
        )
        if (logUpdatedAt.isNotEmpty() || logRefreshFailed) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = when {
                    logRefreshFailed -> "自动刷新失败，可点右上角刷新重试"
                    autoRefresh -> "更新于 $logUpdatedAt · 每 5 秒自动刷新"
                    else -> "更新于 $logUpdatedAt"
                },
                style = MiuixTheme.textStyles.footnote2,
                color = if (logRefreshFailed) MiuixTheme.colorScheme.error else MiuixTheme.colorScheme.onSurfaceContainerVariant,
            )
        }
        Spacer(Modifier.height(8.dp))
        MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(12.dp)) {
            when {
                loadingLog -> MiuixLoadingView("正在加载日志…", modifier = Modifier.height(160.dp))
                logError != null -> ErrorBanner(logError ?: "日志加载失败")
                log != null && !log!!.enable -> Text(
                    "该日志未启用",
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    modifier = Modifier.padding(16.dp),
                )
                else -> LogPanel(text = log?.content ?: "", maxHeight = 380)
            }
        }
    }
    }
}
