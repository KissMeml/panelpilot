package com.panelpilot.android.ui.screens

import android.content.ClipData
import com.panelpilot.android.ui.components.rememberLastNonNull
import com.panelpilot.android.ui.components.MiuixDialog
import com.panelpilot.android.ui.components.MiuixTextButton
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import top.yukonga.miuix.kmp.basic.Surface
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Storage
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.Text
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.panelpilot.android.data.BackupAccountItem
import com.panelpilot.android.data.BackupRecordItem
import com.panelpilot.android.data.CronjobItem
import com.panelpilot.android.data.CronjobRecord
import com.panelpilot.android.data.DatabaseEntry
import com.panelpilot.android.data.DbConnection
import com.panelpilot.android.data.FirewallBaseData
import com.panelpilot.android.data.FirewallRule
import com.panelpilot.android.data.PanelApi
import com.panelpilot.android.data.changeDatabasePassword
import com.panelpilot.android.data.createDatabase
import com.panelpilot.android.data.createFirewallRule
import com.panelpilot.android.data.deleteBackupRecord
import com.panelpilot.android.data.deleteCronjob
import com.panelpilot.android.data.deleteDatabase
import com.panelpilot.android.data.deleteFirewallRule
import com.panelpilot.android.data.downloadBackupRecord
import com.panelpilot.android.data.loadBackupAccounts
import com.panelpilot.android.data.loadBackupRecords
import com.panelpilot.android.data.loadCronjobRecordLog
import com.panelpilot.android.data.loadCronjobRecords
import com.panelpilot.android.data.loadCronjobs
import com.panelpilot.android.data.loadDatabases
import com.panelpilot.android.data.loadDbConnections
import com.panelpilot.android.data.loadFirewallBase
import com.panelpilot.android.data.loadFirewallRules
import com.panelpilot.android.data.loadLocalBackupDir
import com.panelpilot.android.data.operateFirewall
import com.panelpilot.android.data.randomPassword
import com.panelpilot.android.data.runCronjobOnce
import com.panelpilot.android.data.saveCronjob
import com.panelpilot.android.data.setCronjobStatus
import com.panelpilot.android.ui.components.MiuixCard
import com.panelpilot.android.ui.components.MiuixErrorView
import com.panelpilot.android.ui.components.MiuixHeroCard
import com.panelpilot.android.ui.components.MiuixIconBadge
import com.panelpilot.android.ui.components.MiuixLoadingView
import com.panelpilot.android.ui.components.MiuixPill
import com.panelpilot.android.ui.components.MiuixSectionTitle
import com.panelpilot.android.ui.components.MiuixSpinner
import com.panelpilot.android.ui.components.MiuixTextField
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
private fun ModuleHeader(
    title: String,
    onBack: () -> Unit,
    onRefresh: (() -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
) {
    com.panelpilot.android.ui.components.MiuixTopBar(
        title = title,
        onBack = onBack,
        actions = {
            action?.invoke()
            if (onRefresh != null) {
                IconButton(onClick = onRefresh) {
                    Icon(
                        Icons.Rounded.Refresh,
                        "刷新",
                        tint = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.onSurface,
                    )
                }
            }
        },
    )
}

@Composable
fun CronjobsScreen(api: PanelApi, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var items by remember { mutableStateOf<List<CronjobItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf<CronjobItem?>(null) }
    var showCreate by remember { mutableStateOf(false) }
    var recordsFor by remember { mutableStateOf<CronjobItem?>(null) }
    var deleteTarget by remember { mutableStateOf<CronjobItem?>(null) }
    var operating by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }
    var enabledFilter by remember { mutableStateOf("all") }

    val gate = remember { LoadGate() }

    fun load() {
        val token = gate.next()
        loading = true
        error = null
        notice = null
        scope.launch {
            try {
                val data = api.loadCronjobs()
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

    recordsFor?.let { job ->
        CronjobRecordsView(api, job, onBack = { recordsFor = null })
        return
    }

    Column(Modifier.fillMaxSize()) {
        ModuleHeader(
            title = "计划任务",
            onBack = onBack,
            onRefresh = { load() },
            action = { ActionButton(text = "新建", onClick = { showCreate = true }) },
        )
        Spacer(Modifier.height(6.dp))
        when {
            loading && items.isEmpty() -> MiuixLoadingView("正在加载计划任务…")
            error != null && items.isEmpty() -> MiuixErrorView(error ?: "加载失败", onRetry = { load() })
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "共 ${items.size} 个 · 启用 ${items.count { it.isEnabled }}",
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                            modifier = Modifier.weight(1f),
                        )
                        if (operating) MiuixSpinner(size = 16.dp, strokeWidth = 2.dp)
                    }
                }
                item {
                    ChipRow(
                        options = listOf("all" to "全部", "enabled" to "已启用", "disabled" to "已禁用"),
                        selected = enabledFilter,
                        onSelect = { enabledFilter = it },
                    )
                }
                error?.let { item { ErrorBanner(it) } }
                notice?.let { item { NoticeBanner(it) } }
                val filteredItems = items.filter {
                    when (enabledFilter) {
                        "enabled" -> it.isEnabled
                        "disabled" -> !it.isEnabled
                        else -> true
                    }
                }
                if (filteredItems.isEmpty()) item { EmptyCard(if (items.isEmpty()) "还没有计划任务" else "没有匹配的计划任务") }
                items(filteredItems, key = { it.id }) { item ->
                    val recordStatusKey = item.lastRecordStatus.lowercase()
                    val recordColor = when (recordStatusKey) {
                        "success" -> MiuixTheme.colorScheme.primary
                        "failed", "error" -> MiuixTheme.colorScheme.error
                        else -> MiuixTheme.colorScheme.onSurfaceContainerVariant
                    }
                    MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(12.dp)) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MiuixIconBadge(icon = Icons.Rounded.Schedule, size = 40.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(item.name, style = MiuixTheme.textStyles.headline1, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Spacer(Modifier.height(2.dp))
                                    Text("${item.typeLabel} · ${item.spec}", style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Spacer(Modifier.width(8.dp))
                                Switch(
                                    checked = item.isEnabled,
                                    onCheckedChange = { enabled ->
                                        scope.launch {
                                            try { api.setCronjobStatus(item.id, enabled); load() } catch (e: Exception) { error = e.message ?: "操作失败" }
                                        }
                                    },
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            if (item.lastRecordStatus.isNotEmpty()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    MiuixPill(
                                        text = when (recordStatusKey) {
                                            "success" -> "成功"
                                            "failed" -> "失败"
                                            else -> item.lastRecordStatus
                                        },
                                        color = recordColor,
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = item.lastRecordTime.ifEmpty { "上次执行" },
                                        style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                                    )
                                }
                            } else {
                                Text(if (item.isEnabled) "已启用，尚未执行" else "已禁用", style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant))
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ActionButton(text = "执行", icon = Icons.Rounded.PlayArrow, outlined = true, enabled = !operating, onClick = {
                                    operating = true
                                    notice = null
                                    error = null
                                    scope.launch {
                                        try {
                                            api.runCronjobOnce(item.id)
                                            notice = "${item.name}：已触发执行"
                                        } catch (e: Exception) {
                                            error = e.message ?: "执行失败"
                                        }
                                        operating = false
                                    }
                                })
                                ActionButton(text = "记录", outlined = true, onClick = { recordsFor = item })
                                ActionButton(text = "编辑", outlined = true, onClick = { editing = item })
                                ActionButton(text = "删除", icon = Icons.Rounded.DeleteOutline, outlined = true, danger = true, onClick = { deleteTarget = item })
                            }
                        }
                    }
                }
            }
        }
    }

    CronjobEditDialog(
        api = api,
        show = showCreate || editing != null,
        item = editing,
        onDismiss = { showCreate = false; editing = null },
        onSaved = { showCreate = false; editing = null; load() },
    )

    val deleteCronjobTarget = rememberLastNonNull(deleteTarget)
    MiuixDialog(
        show = deleteTarget != null,
        onDismissRequest = { deleteTarget = null },
        title = { Text("删除计划任务") },
        text = { deleteCronjobTarget?.let { Text("确定删除「${it.name}」吗？") } },
        confirmButton = {
            MiuixTextButton(onClick = {
                val target = deleteCronjobTarget ?: return@MiuixTextButton
                deleteTarget = null
                scope.launch {
                    try { api.deleteCronjob(target.id); load() } catch (e: Exception) { error = e.message ?: "删除失败" }
                }
            }) { Text("删除", color = MiuixTheme.colorScheme.error) }
        },
        dismissButton = { MiuixTextButton(onClick = { deleteTarget = null }) { Text("取消") } },
    )
}

@Composable
private fun CronjobEditDialog(
    api: PanelApi,
    show: Boolean,
    item: CronjobItem?,
    onDismiss: () -> Unit,
    onSaved: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var spec by remember { mutableStateOf("0 3 * * *") }
    var script by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    val displayItem = rememberLastNonNull(item)
    val isShell = displayItem == null || displayItem.type == "shell"
    LaunchedEffect(show, item?.id) {
        if (show) {
            name = item?.name ?: ""
            spec = item?.spec ?: "0 3 * * *"
            script = item?.script ?: ""
            error = null
            saving = false
        }
    }

    MiuixDialog(
        show = show,
        onDismissRequest = onDismiss,
        title = { Text(if (displayItem == null) "新建计划任务" else "编辑计划任务") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                MiuixTextField(value = name, onValueChange = { name = it }, label = "任务名称")
                Spacer(Modifier.height(10.dp))
                MiuixTextField(value = spec, onValueChange = { spec = it }, label = "Cron 表达式", placeholder = "分 时 日 月 周")
                if (isShell) {
                    Spacer(Modifier.height(10.dp))
                    MiuixTextField(
                        value = script,
                        onValueChange = { script = it },
                        label = "Shell 脚本",
                        singleLine = false,
                        minLines = 5,
                        textStyle = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant).copy(fontFamily = FontFamily.Monospace),
                    )
                } else {
                    Spacer(Modifier.height(8.dp))
                    Text("该任务类型仅支持修改名称和 Cron 表达式", style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant))
                }
                error?.let {
                    Spacer(Modifier.height(8.dp))
                    ErrorBanner(it)
                }
            }
        },
        confirmButton = {
            MiuixTextButton(enabled = !saving, onClick = {
                if (name.trim().isEmpty() || spec.trim().isEmpty() || (displayItem == null && script.trim().isEmpty())) {
                    error = "请填写名称、Cron 表达式和脚本"
                    return@MiuixTextButton
                }
                saving = true
                scope.launch {
                    try {
                        api.saveCronjob(
                            id = item?.id,
                            name = name.trim(),
                            spec = spec.trim(),
                            script = if (isShell) script else displayItem.script,
                            type = item?.type ?: "shell",
                            originalRaw = item?.raw ?: "",
                        )
                        onSaved()
                    } catch (e: Exception) {
                        error = e.message ?: "保存失败"
                        saving = false
                    }
                }
            }) {
                if (saving) MiuixSpinner(size = 16.dp, strokeWidth = 2.dp) else Text("保存")
            }
        },
        dismissButton = { MiuixTextButton(onClick = onDismiss) { Text("取消") } },
    )
}

@Composable
private fun CronjobRecordsView(api: PanelApi, job: CronjobItem, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var records by remember { mutableStateOf<List<CronjobRecord>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var logTitle by remember { mutableStateOf<String?>(null) }
    var logText by remember { mutableStateOf("") }
    val gate = remember { LoadGate() }
    val logGate = remember { LoadGate() }
    var logLoading by remember { mutableStateOf(false) }

    BackHandler { onBack() }

    fun load() {
        val token = gate.next()
        loading = true
        error = null
        scope.launch {
            try {
                val data = api.loadCronjobRecords(job.id)
                if (!gate.isCurrent(token)) return@launch
                records = data
                loading = false
            } catch (e: Exception) {
                if (!gate.isCurrent(token)) return@launch
                error = e.message ?: "加载失败"
                loading = false
            }
        }
    }

    LaunchedEffect(job.id) { load() }

    Column(Modifier.fillMaxSize()) {
        ModuleHeader(title = "执行记录 · ${job.name}", onBack = onBack, onRefresh = { load() })
        when {
            loading && records.isEmpty() -> MiuixLoadingView()
            error != null && records.isEmpty() -> MiuixErrorView(error ?: "加载失败", onRetry = { load() })
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                error?.let { item { ErrorBanner(it) } }
                if (records.isEmpty()) item { EmptyCard("暂无执行记录") }
                items(records, key = { it.id }) { record ->
                    val recordStatusKey = record.status.lowercase()
                    val color = when (recordStatusKey) {
                        "success" -> MiuixTheme.colorScheme.primary
                        "failed", "error" -> MiuixTheme.colorScheme.error
                        else -> MiuixTheme.colorScheme.onSurfaceContainerVariant
                    }
                    MiuixCard(
                        modifier = Modifier.fillMaxWidth(),
                        padding = PaddingValues(12.dp),
                        onClick = {
                            val token = logGate.next()
                            logLoading = true
                            logText = ""
                            logTitle = record.startTime.ifEmpty { "记录 #${record.id}" }
                            scope.launch {
                                try {
                                    val data = api.loadCronjobRecordLog(record.id)
                                    if (!logGate.isCurrent(token)) return@launch
                                    logText = data
                                    logLoading = false
                                } catch (e: Exception) {
                                    if (!logGate.isCurrent(token)) return@launch
                                    logText = e.message ?: "日志加载失败"
                                    logLoading = false
                                }
                            }
                        },
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(record.startTime.ifEmpty { "记录 #${record.id}" }, style = MiuixTheme.textStyles.body2)
                                Text(
                                    listOf(record.status, record.message, record.records).filter { it.isNotEmpty() }.joinToString(" · "),
                                    style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            MiuixPill(
                                when (recordStatusKey) {
                                    "success" -> "成功"
                                    "failed" -> "失败"
                                    else -> record.status.ifEmpty { "未知" }
                                },
                                color,
                            )
                        }
                    }
                }
            }
        }
    }

    val logDialogTitle = rememberLastNonNull(logTitle)
    MiuixDialog(
        show = logTitle != null,
        onDismissRequest = { logGate.next(); logTitle = null },
        title = { logDialogTitle?.let { Text(it) } },
        text = {
            if (logLoading) {
                Box(Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.Center) {
                    MiuixSpinner(size = 26.dp, strokeWidth = 2.dp)
                }
            } else {
                LogPanel(text = logText, maxHeight = 320)
            }
        },
        confirmButton = { MiuixTextButton(onClick = { logGate.next(); logTitle = null }) { Text("关闭") } },
    )
}

@Composable
fun DatabasesScreen(api: PanelApi, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var engine by remember { mutableStateOf("mysql") }
    var connections by remember { mutableStateOf<List<DbConnection>>(emptyList()) }
    var selected by remember { mutableStateOf<DbConnection?>(null) }
    var entries by remember { mutableStateOf<List<DatabaseEntry>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var showCreate by remember { mutableStateOf(false) }
    var passwordTarget by remember { mutableStateOf<DatabaseEntry?>(null) }
    var deleteTarget by remember { mutableStateOf<DatabaseEntry?>(null) }
    val gate = remember { LoadGate() }

    fun loadConnections() {
        val token = gate.next()
        val currentEngine = engine
        loading = true
        error = null
        scope.launch {
            try {
                val engines = if (currentEngine == "postgresql") "postgresql,postgresql-cluster" else "mysql,mariadb,mysql-cluster"
                val conns = api.loadDbConnections(engines)
                if (!gate.isCurrent(token)) return@launch
                val next = conns.firstOrNull { it.from == "local" } ?: conns.firstOrNull()
                val nextEntries = if (next != null) api.loadDatabases(currentEngine, next.database) else emptyList()
                if (!gate.isCurrent(token)) return@launch
                connections = conns
                selected = next
                entries = nextEntries
                loading = false
            } catch (e: Exception) {
                if (!gate.isCurrent(token)) return@launch
                error = e.message ?: "加载失败"
                loading = false
            }
        }
    }

    fun loadEntries() {
        val conn = selected ?: return
        val token = gate.next()
        val currentEngine = engine
        loading = true
        error = null
        scope.launch {
            try {
                val data = api.loadDatabases(currentEngine, conn.database)
                if (!gate.isCurrent(token)) return@launch
                entries = data
                loading = false
            } catch (e: Exception) {
                if (!gate.isCurrent(token)) return@launch
                error = e.message ?: "加载失败"
                loading = false
            }
        }
    }

    LaunchedEffect(engine) { loadConnections() }

    Column(Modifier.fillMaxSize()) {
        ModuleHeader(
            title = "数据库",
            onBack = onBack,
            onRefresh = { loadConnections() },
            action = { if (selected != null) ActionButton(text = "新建", onClick = { showCreate = true }) },
        )
        Column(Modifier.padding(horizontal = 16.dp)) {
            ChipRow(listOf("mysql" to "MySQL / MariaDB", "postgresql" to "PostgreSQL"), engine) { engine = it }
            if (connections.size > 1) {
                Spacer(Modifier.height(8.dp))
                ChipRow(
                    options = connections.map { it.database to "${it.database} · ${it.type}" },
                    selected = selected?.database ?: "",
                    onSelect = { name ->
                        selected = connections.firstOrNull { it.database == name }
                        loadEntries()
                    },
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${connections.size} 个连接 · ${entries.size} 个数据库",
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    modifier = Modifier.weight(1f),
                )
                if (loading && entries.isNotEmpty()) MiuixSpinner(size = 16.dp, strokeWidth = 2.dp)
            }
        }
        Spacer(Modifier.height(6.dp))
        when {
            loading && entries.isEmpty() -> MiuixLoadingView("正在加载数据库…")
            error != null && entries.isEmpty() -> MiuixErrorView(error ?: "加载失败", onRetry = { loadConnections() })
            selected == null -> Box(Modifier.fillMaxSize().padding(16.dp)) {
                EmptyCard("没有找到数据库实例，可以先去应用商店安装")
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                error?.let { item { ErrorBanner(it) } }
                if (entries.isEmpty()) item { EmptyCard("还没有数据库") }
                items(entries, key = { it.id }) { entry ->
                    MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MiuixIconBadge(icon = Icons.Rounded.Storage, size = 40.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(entry.name, style = MiuixTheme.textStyles.headline1, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = listOf("用户 ${entry.username.ifEmpty { "-" }}", entry.description).filter { it.isNotEmpty() }.joinToString(" · "),
                                        style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                MiuixPill(
                                    text = if (engine == "postgresql") "PostgreSQL" else "MySQL",
                                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = MiuixTheme.colorScheme.secondaryContainer,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("密码", style = MiuixTheme.textStyles.footnote2, color = MiuixTheme.colorScheme.onSurfaceContainerVariant)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = entry.password.ifEmpty { "未设置" },
                                        style = MiuixTheme.textStyles.footnote1.copy(fontFamily = FontFamily.Monospace, color = MiuixTheme.colorScheme.onSurface),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ActionButton(text = "修改密码", outlined = true, onClick = { passwordTarget = entry })
                                ActionButton(text = "删除", icon = Icons.Rounded.DeleteOutline, outlined = true, danger = true, onClick = { deleteTarget = entry })
                            }
                        }
                    }
                }
            }
        }
    }

    var newDbName by remember { mutableStateOf("") }
    var newDbPassword by remember { mutableStateOf("") }
    var newDbError by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(showCreate) {
        if (showCreate) {
            newDbName = ""
            newDbPassword = randomPassword(16)
            newDbError = null
        }
    }
    MiuixDialog(
        show = showCreate && selected != null,
        onDismissRequest = { showCreate = false },
        title = { Text("新建数据库") },
        text = {
            Column {
                MiuixTextField(value = newDbName, onValueChange = { newDbName = it }, label = "数据库名")
                Spacer(Modifier.height(10.dp))
                MiuixTextField(value = newDbPassword, onValueChange = { newDbPassword = it }, label = "用户密码")
                newDbError?.let { Spacer(Modifier.height(8.dp)); ErrorBanner(it) }
            }
        },
        confirmButton = {
            MiuixTextButton(onClick = {
                if (newDbName.trim().isEmpty() || newDbPassword.isEmpty()) {
                    newDbError = "名称和密码不能为空"
                    return@MiuixTextButton
                }
                val conn = selected ?: return@MiuixTextButton
                scope.launch {
                    try {
                        api.createDatabase(engine, conn, newDbName.trim(), newDbPassword)
                        showCreate = false
                        loadEntries()
                    } catch (e: Exception) { newDbError = e.message ?: "创建失败" }
                }
            }) { Text("创建") }
        },
        dismissButton = { MiuixTextButton(onClick = { showCreate = false }) { Text("取消") } },
    )

    var changedPassword by remember { mutableStateOf("") }
    LaunchedEffect(passwordTarget) {
        if (passwordTarget != null) changedPassword = randomPassword(16)
    }
    val passwordDb = rememberLastNonNull(passwordTarget)
    MiuixDialog(
        show = passwordTarget != null,
        onDismissRequest = { passwordTarget = null },
        title = { passwordDb?.let { Text("修改 ${it.name} 的密码") } },
        text = { MiuixTextField(value = changedPassword, onValueChange = { changedPassword = it }, label = "新密码") },
        confirmButton = {
            MiuixTextButton(onClick = {
                val conn = selected ?: return@MiuixTextButton
                val target = passwordDb ?: return@MiuixTextButton
                scope.launch {
                    try {
                        api.changeDatabasePassword(engine, conn, target.id, changedPassword)
                        passwordTarget = null
                        loadEntries()
                    } catch (e: Exception) { error = e.message ?: "修改失败" }
                }
            }) { Text("修改") }
        },
        dismissButton = { MiuixTextButton(onClick = { passwordTarget = null }) { Text("取消") } },
    )

    val deleteDatabaseTarget = rememberLastNonNull(deleteTarget)
    MiuixDialog(
        show = deleteTarget != null,
        onDismissRequest = { deleteTarget = null },
        title = { Text("删除数据库") },
        text = {
            deleteDatabaseTarget?.let {
                Text("确定删除数据库「${it.name}」吗？\n仅删除数据库，备份文件默认保留。")
            }
        },
        confirmButton = {
            MiuixTextButton(onClick = {
                val conn = selected ?: return@MiuixTextButton
                val target = deleteDatabaseTarget ?: return@MiuixTextButton
                scope.launch {
                    try {
                        api.deleteDatabase(engine, conn, target.id)
                        deleteTarget = null
                        loadEntries()
                    } catch (e: Exception) { error = e.message ?: "删除失败" }
                }
            }) { Text("删除", color = MiuixTheme.colorScheme.error) }
        },
        dismissButton = { MiuixTextButton(onClick = { deleteTarget = null }) { Text("取消") } },
    )
}

@Composable
fun FirewallScreen(api: PanelApi, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var base by remember { mutableStateOf<FirewallBaseData?>(null) }
    var rules by remember { mutableStateOf<List<FirewallRule>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var operating by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }
    var ruleFilter by remember { mutableStateOf("all") }
    var deleteTarget by remember { mutableStateOf<FirewallRule?>(null) }
    val gate = remember { LoadGate() }

    fun load() {
        val token = gate.next()
        loading = true
        error = null
        scope.launch {
            try {
                val b = api.loadFirewallBase()
                val nextRules = if (b.isActive) api.loadFirewallRules(b) else emptyList()
                if (!gate.isCurrent(token)) return@launch
                base = b
                rules = nextRules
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
        ModuleHeader(
            title = "防火墙",
            onBack = onBack,
            onRefresh = { load() },
            action = { if (base?.isActive == true) ActionButton(text = "添加", onClick = { showAdd = true }) },
        )
        when {
            loading && base == null -> MiuixLoadingView("正在读取防火墙状态…")
            error != null && base == null -> MiuixErrorView(error ?: "加载失败", onRetry = { load() })
            else -> {
                val current = base
                if (current != null) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        item {
                            MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    MiuixIconBadge(icon = Icons.Rounded.Security, size = 46.dp, gradient = true)
                                    Spacer(Modifier.width(14.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            text = if (current.backend.isEmpty()) "防火墙" else "防火墙 · ${current.backend}",
                                            style = MiuixTheme.textStyles.headline1,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = if (current.isActive) "已启动 · 共 ${rules.size} 条规则" else "未启动",
                                            style = MiuixTheme.textStyles.footnote1,
                                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                                        )
                                    }
                                    Switch(
                                        checked = current.isActive,
                                        enabled = !operating,
                                        onCheckedChange = { start ->
                                            operating = true
                                            scope.launch {
                                                try { api.operateFirewall(start); load() } catch (e: Exception) { error = e.message ?: "操作失败" }
                                                operating = false
                                            }
                                        },
                                    )
                                }
                            }
                        }
                        error?.let { item { ErrorBanner(it) } }
                        if (!current.isActive) {
                            item { EmptyCard("防火墙未启动，启动后可以管理规则") }
                        } else {
                            val filteredRules = rules.filter { rule ->
                                when (ruleFilter) {
                                    "accept" -> rule.isAllow
                                    "drop" -> !rule.isAllow
                                    else -> true
                                }
                            }
                            item {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    MiuixSectionTitle(title = "规则列表", modifier = Modifier.weight(1f))
                                    Text(
                                        text = "共 ${rules.size} 条",
                                        style = MiuixTheme.textStyles.footnote2,
                                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                                    )
                                }
                            }
                            item {
                                ChipRow(
                                    options = listOf("all" to "全部", "accept" to "允许", "drop" to "拒绝"),
                                    selected = ruleFilter,
                                    onSelect = { ruleFilter = it },
                                )
                            }
                            if (filteredRules.isEmpty()) item { EmptyCard(if (rules.isEmpty()) "暂无防火墙规则" else "没有匹配的规则") }
                            itemsIndexed(filteredRules, key = { index, rule -> "${rule.protocol}|${rule.destinationPort}|${rule.sourceAddress}|${rule.description}|$index" }) { _, rule ->
                                val actionColor = if (rule.isAllow) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.error
                                MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(12.dp)) {
                                    Row(verticalAlignment = Alignment.Top) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(actionColor.copy(alpha = 0.12f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = if (rule.isAllow) Icons.Rounded.Check else Icons.Rounded.Close,
                                                contentDescription = null,
                                                tint = actionColor,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Column(Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                MiuixPill(if (rule.isAllow) "允许" else "拒绝", actionColor)
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    listOf(rule.protocol.uppercase(), if (rule.destinationPort.isNotEmpty()) "端口 ${rule.destinationPort}" else "").filter { it.isNotEmpty() }.joinToString(" · "),
                                                    style = MiuixTheme.textStyles.body2.copy(fontWeight = FontWeight.Bold),
                                                )
                                            }
                                            if (rule.sourceAddress.isNotEmpty()) Text("来源 ${rule.sourceAddress}", style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant))
                                            if (rule.description.isNotEmpty()) Text(rule.description, style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant))
                                            if (rule.protected || rule.isWhitelist) {
                                                Spacer(Modifier.height(5.dp))
                                                MiuixPill(
                                                    text = if (rule.isWhitelist) "面板白名单" else "系统保护",
                                                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                                                )
                                            }
                                        }
                                        if (rule.canDelete) {
                                            Spacer(Modifier.width(6.dp))
                                            IconButton(
                                                onClick = { deleteTarget = rule },
                                                modifier = Modifier.size(34.dp),
                                                backgroundColor = MiuixTheme.colorScheme.errorContainer,
                                                cornerRadius = 999.dp,
                                                minWidth = 34.dp,
                                                minHeight = 34.dp,
                                            ) {
                                                Icon(Icons.Rounded.DeleteOutline, "删除", tint = MiuixTheme.colorScheme.error, modifier = Modifier.size(17.dp))
                                            }
                                        } else {
                                            Icon(Icons.Rounded.Security, null, tint = MiuixTheme.colorScheme.onSurfaceContainerVariant, modifier = Modifier.padding(8.dp).size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    var rulePorts by remember { mutableStateOf("") }
    var ruleProtocol by remember { mutableStateOf("tcp") }
    var ruleAction by remember { mutableStateOf("accept") }
    var ruleSource by remember { mutableStateOf("") }
    var ruleDescription by remember { mutableStateOf("") }
    var ruleFamily by remember { mutableStateOf("auto") }
    var ruleError by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(showAdd) {
        if (showAdd) {
            rulePorts = ""
            ruleProtocol = "tcp"
            ruleAction = "accept"
            ruleSource = ""
            ruleDescription = ""
            ruleFamily = "auto"
            ruleError = null
        }
    }
    MiuixDialog(
        show = showAdd && base != null,
        onDismissRequest = { showAdd = false },
        title = { Text("添加防火墙规则") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    MiuixTextField(value = rulePorts, onValueChange = { rulePorts = it }, label = "端口", placeholder = "例如 8080 或 8000-8010，多端口用逗号分隔")
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "支持单个端口、端口段（如 8000-8010），多个用逗号分隔",
                        style = MiuixTheme.textStyles.footnote2,
                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("协议", style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant))
                    ChipRow(listOf("tcp" to "TCP", "udp" to "UDP"), ruleProtocol) { ruleProtocol = it }
                    Spacer(Modifier.height(8.dp))
                    Text("动作", style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant))
                    ChipRow(listOf("accept" to "允许", "drop" to "拒绝"), ruleAction) { ruleAction = it }
                    Spacer(Modifier.height(8.dp))
                    Text("地址族", style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant))
                    ChipRow(listOf("auto" to "自动", "ipv4" to "IPv4", "ipv6" to "IPv6"), ruleFamily) { ruleFamily = it }
                    Spacer(Modifier.height(8.dp))
                    MiuixTextField(value = ruleSource, onValueChange = { ruleSource = it }, label = "来源 IP（可选）")
                    Spacer(Modifier.height(8.dp))
                    MiuixTextField(value = ruleDescription, onValueChange = { ruleDescription = it }, label = "备注（可选）")
                    ruleError?.let { Spacer(Modifier.height(8.dp)); ErrorBanner(it) }
                }
            },
            confirmButton = {
                MiuixTextButton(onClick = {
                    val tokens = rulePorts.split(',', '，', ';', '；', ' ', '\n').map { it.trim() }.filter { it.isNotEmpty() }
                    if (tokens.isEmpty()) { ruleError = "请输入至少一个端口"; return@MiuixTextButton }
                    val normalized = mutableListOf<String>()
                    for (token in tokens) {
                        val parts = token.split(':', '-')
                        val start = parts.getOrNull(0)?.toIntOrNull()
                        val end = if (parts.size > 1) parts.getOrNull(1)?.toIntOrNull() else start
                        if (start == null || end == null || start !in 1..65535 || end !in start..65535) {
                            ruleError = "端口格式不正确：$token"
                            return@MiuixTextButton
                        }
                        val value = if (start == end) "$start" else "$start-$end"
                        if (!normalized.contains(value)) normalized.add(value)
                    }
                    val firewallBase = base ?: return@MiuixTextButton
                    scope.launch {
                        try {
                            api.createFirewallRule(firewallBase, normalized, ruleProtocol, ruleSource.trim(), ruleAction, ruleDescription.trim(), ruleFamily)
                            showAdd = false
                            load()
                        } catch (e: Exception) { ruleError = e.message ?: "添加失败" }
                    }
                }) { Text("添加") }
            },
        dismissButton = { MiuixTextButton(onClick = { showAdd = false }) { Text("取消") } },
    )

    val deleteRuleTarget = rememberLastNonNull(deleteTarget)
    MiuixDialog(
        show = deleteTarget != null,
        onDismissRequest = { deleteTarget = null },
        title = { Text("删除规则") },
        text = { deleteRuleTarget?.let { Text("确定删除规则「${it.protocol}/${it.destinationPort}」吗？") } },
        confirmButton = {
            MiuixTextButton(onClick = {
                val target = deleteRuleTarget ?: return@MiuixTextButton
                scope.launch {
                    try { api.deleteFirewallRule(target); deleteTarget = null; load() } catch (e: Exception) { error = e.message ?: "删除失败" }
                }
            }) { Text("删除", color = MiuixTheme.colorScheme.error) }
        },
        dismissButton = { MiuixTextButton(onClick = { deleteTarget = null }) { Text("取消") } },
    )
}

@Composable
fun BackupsScreen(api: PanelApi, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboard.current
    var tab by remember { mutableStateOf("accounts") }
    var accounts by remember { mutableStateOf<List<BackupAccountItem>>(emptyList()) }
    var records by remember { mutableStateOf<List<BackupRecordItem>>(emptyList()) }
    var localDir by remember { mutableStateOf("") }
    var recordType by remember { mutableStateOf("") }
    var recordKeyword by remember { mutableStateOf("") }
    var recordStatusFilter by remember { mutableStateOf("all") }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var downloadUrl by remember { mutableStateOf<String?>(null) }
    var deleteTarget by remember { mutableStateOf<BackupRecordItem?>(null) }
    val gate = remember { LoadGate() }

    fun loadAccounts() {
        val token = gate.next()
        loading = true
        error = null
        scope.launch {
            try {
                val data = api.loadBackupAccounts()
                val dir = try { api.loadLocalBackupDir() } catch (_: Exception) { "" }
                if (!gate.isCurrent(token)) return@launch
                accounts = data
                localDir = dir
                loading = false
            } catch (e: Exception) {
                if (!gate.isCurrent(token)) return@launch
                error = e.message ?: "加载失败"
                loading = false
            }
        }
    }

    fun loadRecords() {
        val token = gate.next()
        val currentType = recordType
        loading = true
        error = null
        scope.launch {
            try {
                val data = api.loadBackupRecords(currentType)
                if (!gate.isCurrent(token)) return@launch
                records = data
                loading = false
            } catch (e: Exception) {
                if (!gate.isCurrent(token)) return@launch
                error = e.message ?: "加载失败"
                loading = false
            }
        }
    }

    LaunchedEffect(tab, recordType) {
        if (tab == "accounts") loadAccounts() else loadRecords()
    }

    Column(Modifier.fillMaxSize()) {
        ModuleHeader(title = "备份管理", onBack = onBack, onRefresh = { if (tab == "accounts") loadAccounts() else loadRecords() })
        Column(Modifier.padding(horizontal = 16.dp)) {
            ChipRow(listOf("accounts" to "备份账号", "records" to "备份记录"), tab) { tab = it }
            if (tab == "records") {
                Spacer(Modifier.height(8.dp))
                ChipRow(
                    listOf("" to "全部", "website" to "网站", "app" to "应用", "mysql" to "MySQL", "postgresql" to "PostgreSQL", "redis" to "Redis", "mongodb" to "MongoDB", "container" to "容器", "compose" to "Compose"),
                    recordType,
                ) { recordType = it }
                Spacer(Modifier.height(8.dp))
                MiuixTextField(
                    value = recordKeyword,
                    onValueChange = { recordKeyword = it },
                    placeholder = "搜索文件名 / 账号 / 备注",
                    leadingIcon = Icons.Rounded.Search,
                    trailingIcon = if (recordKeyword.isNotEmpty()) {
                        {
                            IconButton(onClick = { recordKeyword = "" }) {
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
                    listOf("all" to "全部结果", "success" to "成功", "failed" to "失败"),
                    recordStatusFilter,
                ) { recordStatusFilter = it }
            }
        }
        Spacer(Modifier.height(10.dp))
        when {
            loading && (if (tab == "accounts") accounts.isEmpty() else records.isEmpty()) -> MiuixLoadingView()
            error != null && (if (tab == "accounts") accounts.isEmpty() else records.isEmpty()) -> MiuixErrorView(error ?: "加载失败", onRetry = { if (tab == "accounts") loadAccounts() else loadRecords() })
            tab == "accounts" -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                error?.let { item { ErrorBanner(it) } }
                item {
                    Text(
                        "共 ${accounts.size} 个备份账号",
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    )
                }
                if (localDir.isNotEmpty()) {
                    item {
                        MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MiuixIconBadge(icon = Icons.Rounded.Backup, size = 40.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("本地备份目录", style = MiuixTheme.textStyles.headline1, fontWeight = FontWeight.Medium)
                                        Spacer(Modifier.width(6.dp))
                                        MiuixPill("本地", MiuixTheme.colorScheme.primary)
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(localDir, style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
                if (accounts.isEmpty()) item { EmptyCard("还没有备份账号") }
                items(accounts, key = { it.id }) { account ->
                    MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MiuixIconBadge(icon = Icons.Rounded.Backup, size = 40.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(account.name, style = MiuixTheme.textStyles.headline1, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    listOf(account.type, account.bucket, account.backupPath).filter { it.isNotEmpty() }.joinToString(" · "),
                                    style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            if (account.isPublic) MiuixPill("公共", MiuixTheme.colorScheme.primary)
                        }
                    }
                }
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                error?.let { item { ErrorBanner(it) } }
                val filteredRecords = records.filter { record ->
                    val matchStatus = when (recordStatusFilter) {
                        "success" -> record.status.equals("Success", ignoreCase = true)
                        "failed" -> record.status.equals("Failed", ignoreCase = true) || record.status.equals("Error", ignoreCase = true)
                        else -> true
                    }
                    val matchKeyword = recordKeyword.isBlank() ||
                        record.fileName.contains(recordKeyword, true) ||
                        record.accountName.contains(recordKeyword, true) ||
                        record.description.contains(recordKeyword, true) ||
                        record.message.contains(recordKeyword, true)
                    matchStatus && matchKeyword
                }
                item {
                    Text(
                        "共 ${filteredRecords.size} 条备份记录",
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    )
                }
                if (filteredRecords.isEmpty()) item { EmptyCard(if (records.isEmpty()) "还没有备份记录" else "没有找到匹配的备份记录") }
                items(filteredRecords, key = { it.id }) { record ->
                    val backupStatusKey = record.status.lowercase()
                    val color = when (backupStatusKey) {
                        "success" -> MiuixTheme.colorScheme.primary
                        "failed", "error" -> MiuixTheme.colorScheme.error
                        else -> MiuixTheme.colorScheme.onSurfaceContainerVariant
                    }
                    val statusText = when (backupStatusKey) {
                        "success" -> "成功"
                        "failed" -> "失败"
                        "error" -> "异常"
                        else -> record.status.ifEmpty { "未知" }
                    }
                    MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(12.dp)) {
                        Column {
                            Row(verticalAlignment = Alignment.Top) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(color.copy(alpha = 0.13f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Rounded.Backup, null, tint = color, modifier = Modifier.size(19.dp))
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(record.fileName, style = MiuixTheme.textStyles.headline1, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                        Spacer(Modifier.width(6.dp))
                                        MiuixPill(statusText, color)
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(listOf(record.accountName, record.createdAt).filter { it.isNotEmpty() }.joinToString(" · "), style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant))
                                    if (record.description.isNotEmpty()) Text(record.description, style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant))
                                    if (record.message.isNotEmpty()) Text(record.message, style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant), color = if (backupStatusKey == "failed" || backupStatusKey == "error") MiuixTheme.colorScheme.error else MiuixTheme.colorScheme.onSurfaceContainerVariant)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ActionButton(text = "获取下载地址", outlined = true, onClick = {
                                    scope.launch {
                                        try { downloadUrl = api.downloadBackupRecord(record) } catch (e: Exception) { error = e.message ?: "获取失败" }
                                    }
                                })
                                ActionButton(text = "删除记录", icon = Icons.Rounded.DeleteOutline, outlined = true, danger = true, onClick = { deleteTarget = record })
                            }
                        }
                    }
                }
            }
        }
    }

    val backupUrl = rememberLastNonNull(downloadUrl)
    MiuixDialog(
        show = downloadUrl != null,
        onDismissRequest = { downloadUrl = null },
        title = { Text("备份下载地址") },
        text = {
            Column {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MiuixTheme.colorScheme.secondaryContainer,
                ) {
                    Text(
                        text = backupUrl?.ifEmpty { "没有获取到下载地址" } ?: "",
                        style = MiuixTheme.textStyles.footnote1.copy(fontFamily = FontFamily.Monospace, color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text("复制链接后可在浏览器中下载备份文件。", style = MiuixTheme.textStyles.footnote2, color = MiuixTheme.colorScheme.onSurfaceContainerVariant)
            }
        },
        confirmButton = {
            MiuixTextButton(onClick = {
                val url = backupUrl
                if (!url.isNullOrEmpty()) {
                    scope.launch {
                        clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("backup-url", url)))
                    }
                }
                downloadUrl = null
            }) { Text("复制") }
        },
        dismissButton = { MiuixTextButton(onClick = { downloadUrl = null }) { Text("关闭") } },
    )

    val deleteRecordTarget = rememberLastNonNull(deleteTarget)
    MiuixDialog(
        show = deleteTarget != null,
        onDismissRequest = { deleteTarget = null },
        title = { Text("删除备份记录") },
        text = {
            deleteRecordTarget?.let {
                Text("确定删除「${it.fileName}」的备份记录吗？\n仅删除记录，不会删除备份文件本身。")
            }
        },
        confirmButton = {
            MiuixTextButton(onClick = {
                val target = deleteRecordTarget ?: return@MiuixTextButton
                deleteTarget = null
                scope.launch {
                    try { api.deleteBackupRecord(target.id); loadRecords() } catch (e: Exception) { error = e.message ?: "删除失败" }
                }
            }) { Text("删除", color = MiuixTheme.colorScheme.error) }
        },
        dismissButton = { MiuixTextButton(onClick = { deleteTarget = null }) { Text("取消") } },
    )
}
