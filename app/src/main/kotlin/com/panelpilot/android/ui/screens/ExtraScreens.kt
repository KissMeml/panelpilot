package com.panelpilot.android.ui.screens
import java.util.Locale
import java.util.Date
import java.text.SimpleDateFormat
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.graphics.Brush

import com.panelpilot.android.ui.components.rememberLastNonNull
import com.panelpilot.android.ui.components.MiuixDialog
import com.panelpilot.android.ui.components.MiuixTextButton
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Sync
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.panelpilot.android.data.ImageItem
import com.panelpilot.android.data.MonitorPoint
import com.panelpilot.android.data.NodeModuleItem
import com.panelpilot.android.data.PanelApi
import com.panelpilot.android.data.PhpExtensionsData
import com.panelpilot.android.data.RuntimeItem
import com.panelpilot.android.data.deleteRuntime
import com.panelpilot.android.data.loadImages
import com.panelpilot.android.data.loadMonitor
import com.panelpilot.android.data.loadNodeModules
import com.panelpilot.android.data.loadPhpExtensions
import com.panelpilot.android.data.loadRuntimes
import com.panelpilot.android.data.operateNodeModule
import com.panelpilot.android.data.operatePhpExtension
import com.panelpilot.android.data.operateRuntime
import com.panelpilot.android.data.pullImage
import com.panelpilot.android.data.removeImage
import com.panelpilot.android.data.syncRuntimes
import com.panelpilot.android.ui.components.MiuixCard
import com.panelpilot.android.ui.components.MiuixErrorView
import com.panelpilot.android.ui.components.MiuixIconBadge
import com.panelpilot.android.ui.components.MiuixLoadingView
import com.panelpilot.android.ui.components.MiuixPill
import com.panelpilot.android.ui.components.MiuixSectionTitle
import com.panelpilot.android.ui.components.MiuixSpinner
import com.panelpilot.android.ui.components.MiuixTextField
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun ImagesScreen(api: PanelApi, onBack: () -> Unit, embedded: Boolean = false) {
    val scope = rememberCoroutineScope()
    var items by remember { mutableStateOf<List<ImageItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var keyword by remember { mutableStateOf("") }
    var usageFilter by remember { mutableStateOf("all") }
    var showPull by remember { mutableStateOf(false) }
    var operating by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }
    var deleteTarget by remember { mutableStateOf<ImageItem?>(null) }
    val gate = remember { LoadGate() }

    fun load() {
        val token = gate.next()
        loading = true
        error = null
        scope.launch {
            try {
                val data = api.loadImages()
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

    Column(Modifier.fillMaxSize()) {
        if (!embedded) {
            com.panelpilot.android.ui.components.MiuixTopBar(
                title = "容器镜像",
                onBack = onBack,
                actions = { ActionButton(text = "拉取", icon = Icons.Rounded.Download, onClick = { showPull = true }) },
            )
        } else {
            Row(Modifier.padding(horizontal = 16.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("共 ${items.size} 个镜像 · 占用 ${fmtBytes(items.sumOf { it.size })}", style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant), modifier = Modifier.weight(1f))
                if (operating) { MiuixSpinner(size = 16.dp, strokeWidth = 2.dp); Spacer(Modifier.width(8.dp)) }
                ActionButton(text = "拉取镜像", icon = Icons.Rounded.Download, onClick = { showPull = true })
            }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            MiuixTextField(
                value = keyword,
                onValueChange = { keyword = it },
                placeholder = "搜索镜像名称 / 标签",
                leadingIcon = Icons.Rounded.Search,
                trailingIcon = if (keyword.isNotEmpty()) {
                    {
                        IconButton(onClick = { keyword = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Clear,
                                contentDescription = "清空搜索",
                                tint = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                            )
                        }
                    }
                } else {
                    null
                },
            )
            Spacer(Modifier.height(6.dp))
            ChipRow(
                options = listOf("all" to "全部", "used" to "使用中", "unused" to "未使用"),
                selected = usageFilter,
                onSelect = { usageFilter = it },
            )
        }
        Spacer(Modifier.height(8.dp))
        val filtered = items.filter { image ->
            val matchUsage = when (usageFilter) {
                "used" -> image.isUsed
                "unused" -> !image.isUsed
                else -> true
            }
            matchUsage && (keyword.isBlank() || image.displayName.contains(keyword, true))
        }
        when {
            loading && items.isEmpty() -> MiuixLoadingView("正在加载镜像…")
            error != null && items.isEmpty() -> MiuixErrorView(error ?: "加载失败", onRetry = { load() })
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                error?.let { item { ErrorBanner(it) } }
                notice?.let { item { NoticeBanner(it) } }
                if (!embedded) {
                    item {
                        Text(
                            "共 ${filtered.size} 个镜像 · 占用 ${fmtBytes(filtered.sumOf { it.size })}",
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        )
                    }
                }
                if (filtered.isEmpty()) item { EmptyCard(if (items.isEmpty()) "还没有镜像" else "没有找到匹配的镜像") }
                items(filtered, key = { it.id }) { image ->
                    MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MiuixIconBadge(icon = Icons.Rounded.Layers, size = 38.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(image.displayName, style = MiuixTheme.textStyles.headline1, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.height(2.dp))
                                Text(listOf(fmtBytes(image.size), image.createdAt).filter { it.isNotEmpty() }.joinToString(" · "), style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant))
                            }
                            Spacer(Modifier.width(6.dp))
                            if (image.isUsed) {
                                MiuixPill("使用中", MiuixTheme.colorScheme.primary)
                                Spacer(Modifier.width(6.dp))
                            }
                            IconButton(
                                onClick = { deleteTarget = image },
                                modifier = Modifier.size(34.dp),
                                backgroundColor = MiuixTheme.colorScheme.errorContainer,
                                cornerRadius = 999.dp,
                                minWidth = 34.dp,
                                minHeight = 34.dp,
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, "删除", tint = MiuixTheme.colorScheme.error, modifier = Modifier.size(17.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    var imageName by remember { mutableStateOf("") }
    var pullError by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(showPull) {
        if (showPull) {
            imageName = ""
            pullError = null
        }
    }
    MiuixDialog(
        show = showPull,
        onDismissRequest = { showPull = false },
        title = { Text("拉取镜像") },
            text = {
                Column {
                    MiuixTextField(value = imageName, onValueChange = { imageName = it; pullError = null }, label = "镜像名称", placeholder = "例如 nginx:latest")
                    Spacer(Modifier.height(4.dp))
                    Text("支持 Docker Hub 名称或完整仓库地址，可附加标签。", style = MiuixTheme.textStyles.footnote2, color = MiuixTheme.colorScheme.onSurfaceContainerVariant)
                    pullError?.let { Spacer(Modifier.height(8.dp)); ErrorBanner(it) }
                }
            },
            confirmButton = {
                MiuixTextButton(onClick = {
                    val name = imageName.trim()
                    if (name.isEmpty()) {
                        pullError = "请输入镜像名称"
                        return@MiuixTextButton
                    }
                    showPull = false
                    operating = true
                    notice = null
                    error = null
                    scope.launch {
                        try {
                            api.pullImage(name)
                            notice = "已提交拉取：$name"
                            load()
                        } catch (e: Exception) { error = e.message ?: "拉取失败" }
                        operating = false
                    }
                }) { Text("拉取") }
            },
            dismissButton = { MiuixTextButton(onClick = { showPull = false }) { Text("取消") } },
    )

    val deleteImageTarget = rememberLastNonNull(deleteTarget)
    MiuixDialog(
        show = deleteTarget != null,
        onDismissRequest = { deleteTarget = null },
        title = { Text("删除镜像") },
        text = { deleteImageTarget?.let { Text("确定删除镜像「${it.displayName}」吗？") } },
        confirmButton = {
            MiuixTextButton(onClick = {
                val target = deleteImageTarget ?: return@MiuixTextButton
                deleteTarget = null
                operating = true
                scope.launch {
                    try { api.removeImage(target); load() } catch (e: Exception) { error = e.message ?: "删除失败" }
                    operating = false
                }
            }) { Text("删除", color = MiuixTheme.colorScheme.error) }
        },
        dismissButton = { MiuixTextButton(onClick = { deleteTarget = null }) { Text("取消") } },
    )
}

@Composable
fun RuntimesScreen(api: PanelApi, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var items by remember { mutableStateOf<List<RuntimeItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var filter by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("all") }
    var operating by remember { mutableStateOf(false) }
    var nodeRuntime by remember { mutableStateOf<RuntimeItem?>(null) }
    var phpRuntime by remember { mutableStateOf<RuntimeItem?>(null) }
    var deleteTarget by remember { mutableStateOf<RuntimeItem?>(null) }
    val gate = remember { LoadGate() }

    fun load() {
        val token = gate.next()
        val currentFilter = filter
        loading = true
        error = null
        scope.launch {
            try {
                val data = api.loadRuntimes(currentFilter)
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

    LaunchedEffect(filter) { load() }

    nodeRuntime?.let { rt ->
        NodeModulesView(api, rt, onBack = { nodeRuntime = null })
        return
    }
    phpRuntime?.let { rt ->
        PhpExtensionsView(api, rt, onBack = { phpRuntime = null })
        return
    }

    Column(Modifier.fillMaxSize()) {
        com.panelpilot.android.ui.components.MiuixTopBar(
            title = "运行环境",
            onBack = onBack,
            actions = {
                IconButton(enabled = !operating, onClick = {
                    operating = true
                    scope.launch {
                        try { api.syncRuntimes(); load() } catch (e: Exception) { error = e.message ?: "同步失败" }
                        operating = false
                    }
                }) { Icon(Icons.Rounded.Sync, "同步", tint = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.onSurface) }
                if (operating) MiuixSpinner(size = 18.dp, strokeWidth = 2.dp)
                IconButton(onClick = { load() }) {
                    Icon(Icons.Rounded.Refresh, "刷新", tint = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.onSurface)
                }
            },
        )
        Column(Modifier.padding(horizontal = 16.dp)) {
            ChipRow(
                options = listOf("" to "全部", "php" to "PHP", "node" to "Node.js", "java" to "Java", "go" to "Go", "python" to "Python", "dotnet" to ".NET"),
                selected = filter,
                onSelect = { filter = it },
            )
            Spacer(Modifier.height(6.dp))
            ChipRow(
                options = listOf("all" to "全部状态", "running" to "运行中", "stopped" to "已停止"),
                selected = statusFilter,
                onSelect = { statusFilter = it },
            )
        }
        Spacer(Modifier.height(8.dp))
        when {
            loading && items.isEmpty() -> MiuixLoadingView("正在加载运行环境…")
            error != null && items.isEmpty() -> MiuixErrorView(error ?: "加载失败", onRetry = { load() })
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                error?.let { item { ErrorBanner(it) } }
                val statusFiltered = items.filter {
                    when (statusFilter) {
                        "running" -> it.isRunning
                        "stopped" -> !it.isRunning
                        else -> true
                    }
                }
                item {
                    Text(
                        "共 ${statusFiltered.size} 个运行环境 · 运行 ${statusFiltered.count { it.isRunning }}",
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    )
                }
                if (statusFiltered.isEmpty()) item { EmptyCard(if (items.isEmpty()) "还没有运行环境" else "没有匹配的运行环境") }
                items(statusFiltered, key = { it.id }) { item ->
                    val statusKey = item.status.lowercase()
                    val statusColor = when (statusKey) {
                        "running" -> MiuixTheme.colorScheme.primary
                        "stopped" -> MiuixTheme.colorScheme.onSurfaceContainerVariant
                        "error", "starterr", "uperr", "installerr", "downloaderr", "upgradeerr" -> MiuixTheme.colorScheme.error
                        else -> MiuixTheme.colorScheme.onSurfaceContainerVariant
                    }
                    MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
                        Column {
                            Row(verticalAlignment = Alignment.Top) {
                                MiuixIconBadge(icon = Icons.Rounded.Memory, size = 42.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(item.name, style = MiuixTheme.textStyles.headline1, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        listOf(item.typeLabel, item.version, if (item.port.isNotEmpty()) "端口 ${item.port}" else "").filter { it.isNotEmpty() }.joinToString(" · "),
                                        style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (item.codeDir.isNotEmpty()) Text(item.codeDir, style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Spacer(Modifier.width(6.dp))
                                MiuixPill(
                                    when (statusKey) {
                                        "running" -> "运行中"
                                        "stopped" -> "已停止"
                                        else -> item.status.ifEmpty { "未知" }
                                    },
                                    statusColor,
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ActionButton(
                                    text = if (item.isRunning) "停止" else "启动",
                                    icon = if (item.isRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    outlined = true,
                                    enabled = !operating,
                                    onClick = {
                                        operating = true
                                        scope.launch {
                                            try { api.operateRuntime(item.id, if (item.isRunning) "down" else "up"); load() } catch (e: Exception) { error = e.message ?: "操作失败" }
                                            operating = false
                                        }
                                    },
                                )
                                ActionButton(
                                    text = "重启", icon = Icons.Rounded.RestartAlt, outlined = true, enabled = !operating,
                                    onClick = {
                                        operating = true
                                        scope.launch {
                                            try { api.operateRuntime(item.id, "restart"); load() } catch (e: Exception) { error = e.message ?: "操作失败" }
                                            operating = false
                                        }
                                    },
                                )
                                if (item.type == "node") {
                                    ActionButton(text = "模块", outlined = true, onClick = { nodeRuntime = item })
                                }
                                if (item.type == "php") {
                                    ActionButton(text = "扩展", outlined = true, onClick = { phpRuntime = item })
                                }
                                ActionButton(text = "删除", icon = Icons.Rounded.DeleteOutline, outlined = true, danger = true, onClick = { deleteTarget = item })
                            }
                        }
                    }
                }
            }
        }
    }

    val deleteRuntimeTarget = rememberLastNonNull(deleteTarget)
    MiuixDialog(
        show = deleteTarget != null,
        onDismissRequest = { deleteTarget = null },
        title = { Text("删除运行环境") },
        text = { deleteRuntimeTarget?.let { Text("确定删除「${it.name}」吗？\n会删除运行环境及其容器，代码目录和镜像默认保留。") } },
        confirmButton = {
            MiuixTextButton(onClick = {
                val target = deleteRuntimeTarget ?: return@MiuixTextButton
                deleteTarget = null
                scope.launch {
                    try { api.deleteRuntime(target.id); load() } catch (e: Exception) { error = e.message ?: "删除失败" }
                }
            }) { Text("删除", color = MiuixTheme.colorScheme.error) }
        },
        dismissButton = { MiuixTextButton(onClick = { deleteTarget = null }) { Text("取消") } },
    )
}

@Composable
private fun NodeModulesView(api: PanelApi, runtime: RuntimeItem, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var items by remember { mutableStateOf<List<NodeModuleItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var showInstall by remember { mutableStateOf(false) }
    var operating by remember { mutableStateOf(false) }

    val gate = remember { LoadGate() }

    BackHandler { onBack() }

    fun load() {
        val token = gate.next()
        loading = true
        error = null
        scope.launch {
            try {
                val data = api.loadNodeModules(runtime.id)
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

    Column(Modifier.fillMaxSize()) {
        com.panelpilot.android.ui.components.MiuixTopBar(
            title = "Node 模块 · ${runtime.name}",
            onBack = onBack,
            actions = {
                if (operating) MiuixSpinner(size = 18.dp, strokeWidth = 2.dp)
                IconButton(onClick = { load() }) {
                    Icon(Icons.Rounded.Refresh, "刷新", tint = MiuixTheme.colorScheme.onSurface)
                }
                ActionButton(text = "安装", onClick = { showInstall = true })
            },
        )
        Spacer(Modifier.height(8.dp))
        when {
            loading && items.isEmpty() -> MiuixLoadingView("正在加载 Node 模块…")
            error != null && items.isEmpty() -> MiuixErrorView(error ?: "加载失败", onRetry = { load() })
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                error?.let { item { ErrorBanner(it) } }
                item {
                    Text(
                        "共 ${items.size} 个模块",
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    )
                }
                if (items.isEmpty()) item { EmptyCard("还没有安装 Node 模块") }
                items(items, key = { it.name }) { module ->
                    MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(12.dp)) {
                        Column {
                            Row(verticalAlignment = Alignment.Top) {
                                MiuixIconBadge(icon = Icons.Rounded.Extension, size = 38.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(module.name, style = MiuixTheme.textStyles.headline1, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                        if (module.version.isNotEmpty()) {
                                            Spacer(Modifier.width(6.dp))
                                            MiuixPill(module.version, MiuixTheme.colorScheme.primary)
                                        }
                                    }
                                    if (module.description.isNotEmpty()) {
                                        Spacer(Modifier.height(2.dp))
                                        Text(module.description, style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant), maxLines = 3, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ActionButton(text = "更新", outlined = true, enabled = !operating, onClick = {
                                    operating = true
                                    scope.launch {
                                        try { api.operateNodeModule(runtime.id, "update", module.name); load() } catch (e: Exception) { error = e.message ?: "更新失败" }
                                        operating = false
                                    }
                                })
                                ActionButton(text = "卸载", icon = Icons.Rounded.DeleteOutline, outlined = true, danger = true, enabled = !operating, onClick = {
                                    operating = true
                                    scope.launch {
                                        try { api.operateNodeModule(runtime.id, "uninstall", module.name); load() } catch (e: Exception) { error = e.message ?: "卸载失败" }
                                        operating = false
                                    }
                                })
                            }
                        }
                    }
                }
            }
        }
    }

    var name by remember { mutableStateOf("") }
    var pkgManager by remember { mutableStateOf("npm") }
    var installError by remember { mutableStateOf<String?>(null) }
    var installing by remember { mutableStateOf(false) }
    LaunchedEffect(showInstall) {
        if (showInstall) {
            name = ""
            pkgManager = "npm"
            installError = null
        }
    }
    MiuixDialog(
        show = showInstall,
        onDismissRequest = { if (!installing) showInstall = false },
        title = { Text("安装 Node 模块") },
            text = {
                Column {
                    MiuixTextField(value = name, onValueChange = { name = it; installError = null }, label = "模块名", placeholder = "例如 axios@1.7.0")
                    Spacer(Modifier.height(8.dp))
                    Text("包管理器", style = MiuixTheme.textStyles.footnote1, color = MiuixTheme.colorScheme.onSurfaceContainerVariant)
                    ChipRow(listOf("npm" to "npm", "yarn" to "yarn"), pkgManager) { pkgManager = it }
                    installError?.let { Spacer(Modifier.height(8.dp)); ErrorBanner(it) }
                }
            },
            confirmButton = {
                MiuixTextButton(enabled = !installing, onClick = {
                    val module = name.trim()
                    if (module.isEmpty()) {
                        installError = "请输入模块名"
                        return@MiuixTextButton
                    }
                    installing = true
                    installError = null
                    scope.launch {
                        try {
                            api.operateNodeModule(runtime.id, "install", module, pkgManager)
                            showInstall = false
                            load()
                        } catch (e: Exception) {
                            installError = e.message ?: "安装失败"
                        }
                        installing = false
                    }
                }) {
                    if (installing) MiuixSpinner(size = 16.dp, strokeWidth = 2.dp) else Text("安装")
                }
            },
            dismissButton = { MiuixTextButton(enabled = !installing, onClick = { showInstall = false }) { Text("取消") } },
    )
}

@Composable
private fun PhpExtensionsView(api: PanelApi, runtime: RuntimeItem, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var data by remember { mutableStateOf<PhpExtensionsData?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var keyword by remember { mutableStateOf("") }
    var operating by remember { mutableStateOf(false) }

    val gate = remember { LoadGate() }

    BackHandler { onBack() }

    fun load() {
        val token = gate.next()
        loading = true
        error = null
        scope.launch {
            try {
                val loaded = api.loadPhpExtensions(runtime.id)
                if (!gate.isCurrent(token)) return@launch
                data = loaded
                loading = false
            } catch (e: Exception) {
                if (!gate.isCurrent(token)) return@launch
                error = e.message ?: "加载失败"
                loading = false
            }
        }
    }

    LaunchedEffect(Unit) { load() }

    Column(Modifier.fillMaxSize()) {
        com.panelpilot.android.ui.components.MiuixTopBar(
            title = "PHP 扩展 · ${runtime.name}",
            onBack = onBack,
            actions = {
                if (operating) MiuixSpinner(size = 18.dp, strokeWidth = 2.dp)
                IconButton(onClick = { load() }) {
                    Icon(Icons.Rounded.Refresh, "刷新", tint = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.onSurface)
                }
            },
        )
        Spacer(Modifier.height(6.dp))
        when {
            loading && data == null -> MiuixLoadingView()
            error != null && data == null -> MiuixErrorView(error ?: "加载失败", onRetry = { load() })
            else -> {
                val current = data
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    error?.let { item { ErrorBanner(it) } }
                    item {
                        MiuixTextField(
                            value = keyword,
                            onValueChange = { keyword = it },
                            placeholder = "搜索可安装扩展",
                            leadingIcon = Icons.Rounded.Search,
                            trailingIcon = if (keyword.isNotEmpty()) {
                                {
                                    IconButton(onClick = { keyword = "" }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Clear,
                                            contentDescription = "清空搜索",
                                            tint = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                                        )
                                    }
                                }
                            } else {
                                null
                            },
                        )
                    }
                    item {
                        MiuixSectionTitle("已加载扩展（${current?.extensions?.size ?: 0}）")
                        MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(12.dp)) {
                            Text(
                                text = current?.extensions?.joinToString("  ·  ").orEmpty().ifEmpty { "暂无已加载扩展" },
                                style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                            )
                        }
                    }
                    val support = current?.supportExtensions.orEmpty().filter {
                        keyword.isBlank() || it.name.contains(keyword, true) || it.description.contains(keyword, true)
                    }
                    item {
                        Text(
                            text = "可安装扩展 · 共 ${support.size} 个",
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        )
                    }
                    if (support.isEmpty()) item { EmptyCard("没有找到匹配的扩展") }
                    items(support, key = { it.name }) { ext ->
                        MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MiuixIconBadge(icon = Icons.Rounded.Code, size = 36.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(ext.name, style = MiuixTheme.textStyles.headline1, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                        if (ext.installed) {
                                            Spacer(Modifier.width(6.dp))
                                            MiuixPill("已安装", MiuixTheme.colorScheme.primary)
                                        }
                                    }
                                    if (ext.description.isNotEmpty()) {
                                        Spacer(Modifier.height(2.dp))
                                        Text(ext.description, style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                if (ext.installed) {
                                    ActionButton(text = "卸载", outlined = true, danger = true, enabled = !operating, onClick = {
                                        operating = true
                                        scope.launch {
                                            try { api.operatePhpExtension(runtime.id, ext.name, false); load() } catch (e: Exception) { error = e.message ?: "卸载失败" }
                                            operating = false
                                        }
                                    })
                                } else {
                                    ActionButton(text = "安装", outlined = true, enabled = !operating, onClick = {
                                        operating = true
                                        scope.launch {
                                            try { api.operatePhpExtension(runtime.id, ext.name, true); load() } catch (e: Exception) { error = e.message ?: "安装失败" }
                                            operating = false
                                        }
                                    })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MonitorScreen(api: PanelApi, onBack: () -> Unit) {
    var rangeIndex by remember { mutableIntStateOf(1) }
    val ranges = listOf(1 to "1 小时", 6 to "6 小时", 24 to "24 小时", 168 to "7 天")
    var points by remember { mutableStateOf<List<MonitorPoint>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadKey by remember { mutableIntStateOf(0) }

    val lifecycleOwner = LocalLifecycleOwner.current
    // One cancellable loop per range / manual refresh: switching ranges cancels the old
    // request, auto refresh can never overlap with itself, and polling pauses while backgrounded.
    LaunchedEffect(rangeIndex, reloadKey, lifecycleOwner) {
        loading = true
        error = null
        var first = true
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                try {
                    val end = System.currentTimeMillis()
                    val start = end - ranges[rangeIndex].first * 3600_000L
                    points = api.loadMonitor(start, end)
                    error = null
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    error = e.message ?: "加载失败"
                }
                if (first) {
                    loading = false
                    first = false
                }
                delay(30_000)
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        com.panelpilot.android.ui.components.MiuixTopBar(
            title = "系统监控",
            onBack = onBack,
            actions = {
                IconButton(onClick = { reloadKey++ }) {
                    Icon(
                        Icons.Rounded.Refresh,
                        "刷新",
                        tint = MiuixTheme.colorScheme.onSurface,
                    )
                }
            },
        )
        Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            ChipRow(ranges.mapIndexed { i, r -> i.toString() to r.second }, rangeIndex.toString()) { rangeIndex = it.toInt() }
        }
        when {
            loading && points.isEmpty() -> MiuixLoadingView("正在读取监控数据…")
            error != null && points.isEmpty() -> MiuixErrorView(error ?: "加载失败", onRetry = { reloadKey++ })
            points.isEmpty() -> Box(Modifier.padding(horizontal = 16.dp)) { EmptyCard("这段区间没有监控数据") }
            else -> {
                val times = points.map { it.timeMillis }
                val last = points.last()
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        ChartCard(
                            title = "CPU 与内存",
                            legends = listOf(
                                "CPU ${fmtPercent(last.cpu)}" to MiuixTheme.colorScheme.primary,
                                "内存 ${fmtPercent(last.memory)}" to MiuixTheme.colorScheme.onBackgroundVariant,
                            ),
                            series = listOf(
                                points.map { it.cpu } to MiuixTheme.colorScheme.primary,
                                points.map { it.memory } to MiuixTheme.colorScheme.onBackgroundVariant,
                            ),
                            times = times,
                            maxY = 100.0,
                            fillIndex = 0,
                            yLabel = { "${it.toInt()}%" },
                        )
                    }
                    item {
                        ChartCard(
                            title = "网络",
                            legends = listOf(
                                "上行 ${fmtBytes(last.netUp.toLong())}/s" to MiuixTheme.colorScheme.onBackgroundVariant,
                                "下行 ${fmtBytes(last.netDown.toLong())}/s" to MiuixTheme.colorScheme.primary,
                            ),
                            series = listOf(
                                points.map { it.netUp } to MiuixTheme.colorScheme.onBackgroundVariant,
                                points.map { it.netDown } to MiuixTheme.colorScheme.primary,
                            ),
                            times = times,
                            fillIndex = 1,
                            yLabel = { fmtBytes(it.toLong()) },
                        )
                    }
                    item {
                        ChartCard(
                            title = "磁盘 I/O",
                            legends = listOf(
                                "读 ${fmtBytes(last.ioRead.toLong())}/s" to MiuixTheme.colorScheme.primary,
                                "写 ${fmtBytes(last.ioWrite.toLong())}/s" to MiuixTheme.colorScheme.error,
                            ),
                            series = listOf(
                                points.map { it.ioRead } to MiuixTheme.colorScheme.primary,
                                points.map { it.ioWrite } to MiuixTheme.colorScheme.error,
                            ),
                            times = times,
                            fillIndex = 0,
                            yLabel = { fmtBytes(it.toLong()) },
                        )
                    }
                    item {
                        ChartCard(
                            title = "系统负载",
                            legends = listOf(
                                "1 分钟 ${"%.2f".format(last.load1)}" to MiuixTheme.colorScheme.primary,
                                "5 分钟 ${"%.2f".format(last.load5)}" to MiuixTheme.colorScheme.onBackgroundVariant,
                                "15 分钟 ${"%.2f".format(last.load15)}" to MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            ),
                            series = listOf(
                                points.map { it.load1 } to MiuixTheme.colorScheme.primary,
                                points.map { it.load5 } to MiuixTheme.colorScheme.onBackgroundVariant,
                                points.map { it.load15 } to MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            ),
                            times = times,
                            fillIndex = 0,
                            yLabel = { "%.1f".format(it) },
                        )
                    }
                    item {
                        Text(
                            text = "每 30 秒自动刷新",
                            style = MiuixTheme.textStyles.footnote2,
                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartCard(
    title: String,
    legends: List<Pair<String, Color>>,
    series: List<Pair<List<Double>, Color>>,
    times: List<Long>,
    maxY: Double? = null,
    fillIndex: Int = 0,
    yLabel: (Double) -> String,
) {
    val labelStyle = MiuixTheme.textStyles.footnote2.copy(
        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
    )
    val textMeasurer = rememberTextMeasurer()
    val dataMax = series.flatMap { it.first }.filter { !it.isNaN() }.maxOrNull() ?: 1.0
    val topValue = maxY ?: ((dataMax * 1.15).coerceAtLeast(1.0))
    val timeFormat = remember(times.firstOrNull(), times.lastOrNull()) {
        val span = ((times.lastOrNull() ?: 0L) - (times.firstOrNull() ?: 0L))
        SimpleDateFormat(if (span > 48 * 3600_000L) "MM/dd" else "HH:mm", Locale.getDefault())
    }
    MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
        Column {
            Text(
                text = title,
                style = MiuixTheme.textStyles.headline1,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                legends.forEach { (text, color) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(color)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = text,
                            style = MiuixTheme.textStyles.footnote2,
                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            val gridColor = MiuixTheme.colorScheme.dividerLine
            val surfaceColor = MiuixTheme.colorScheme.surfaceContainer
            val axisWidth = 40.dp
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
            ) {
                val left = axisWidth.toPx()
                val chartW = size.width - left
                val chartH = size.height
                val gridFractions = listOf(0f, 0.5f, 1f)
                gridFractions.forEach { fraction ->
                    val y = chartH * fraction
                    drawLine(
                        color = gridColor,
                        start = Offset(left, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx(),
                    )
                    val label = yLabel(topValue * (1f - fraction))
                    val layout = textMeasurer.measure(label, labelStyle)
                    drawText(
                        textLayoutResult = layout,
                        topLeft = Offset(0f, (y - layout.size.height / 2f).coerceIn(0f, chartH - layout.size.height)),
                    )
                }
                series.forEachIndexed { seriesIndex, (values, color) ->
                    if (values.size < 2) return@forEachIndexed
                    val count = values.size
                    val points = values.mapIndexed { index, value ->
                        val x = left + chartW * index / (count - 1).toFloat()
                        val y = chartH - (value.coerceIn(0.0, topValue) / topValue * chartH).toFloat()
                        Offset(x, y)
                    }
                    val path = Path()
                    path.moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        val prev = points[i - 1]
                        val cur = points[i]
                        val midX = (prev.x + cur.x) / 2f
                        path.cubicTo(midX, prev.y, midX, cur.y, cur.x, cur.y)
                    }
                    if (seriesIndex == fillIndex) {
                        val fillPath = Path().apply {
                            addPath(path)
                            lineTo(points.last().x, chartH)
                            lineTo(points.first().x, chartH)
                            close()
                        }
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(color.copy(alpha = 0.22f), color.copy(alpha = 0f)),
                                startY = 0f,
                                endY = chartH,
                            ),
                        )
                    }
                    drawPath(
                        path = path,
                        color = color,
                        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
                    )
                    val endPoint = points.last()
                    drawCircle(
                        color = surfaceColor,
                        radius = 5.dp.toPx(),
                        center = endPoint,
                    )
                    drawCircle(
                        color = color,
                        radius = 3.dp.toPx(),
                        center = endPoint,
                    )
                }
            }
            if (times.size >= 2) {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = axisWidth),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    val midTime = times[times.size / 2]
                    listOf(times.first(), midTime, times.last()).forEach { t ->
                        Text(
                            text = timeFormat.format(Date(t)),
                            style = MiuixTheme.textStyles.footnote2,
                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        )
                    }
                }
            }
        }
    }
}
