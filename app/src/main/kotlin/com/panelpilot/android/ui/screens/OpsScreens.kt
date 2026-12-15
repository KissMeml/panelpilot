package com.panelpilot.android.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalClipboardManager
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
import com.panelpilot.android.ui.theme.MiuixColors
import kotlinx.coroutines.launch

@Composable
private fun ModuleHeader(
    title: String,
    onBack: () -> Unit,
    onRefresh: (() -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 8.dp, top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, null, tint = MiuixColors.Ink) }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        action?.invoke()
        if (onRefresh != null) {
            IconButton(onClick = onRefresh) { Icon(Icons.Rounded.Refresh, "刷新", tint = MiuixColors.Ink) }
        }
    }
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

    fun load() {
        loading = true
        error = null
        scope.launch {
            try { items = api.loadCronjobs(); loading = false } catch (e: Exception) { error = e.message ?: "加载失败"; loading = false }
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
                error?.let { item { ErrorBanner(it) } }
                if (items.isEmpty()) item { EmptyCard("还没有计划任务") }
                items(items, key = { it.id }) { item ->
                    val recordColor = when (item.lastRecordStatus) {
                        "Success" -> MiuixColors.Mint
                        "Failed", "Error" -> MiuixColors.Danger
                        else -> MiuixColors.InkSoft
                    }
                    MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MiuixIconBadge(icon = Icons.Rounded.Schedule, size = 40.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(item.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${item.typeLabel} · ${item.spec}", style = MaterialTheme.typography.bodySmall)
                                }
                                Switch(
                                    checked = item.isEnabled,
                                    onCheckedChange = { enabled ->
                                        scope.launch {
                                            try { api.setCronjobStatus(item.id, enabled); load() } catch (e: Exception) { error = e.message ?: "操作失败" }
                                        }
                                    },
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            if (item.lastRecordStatus.isNotEmpty()) {
                                Text(
                                    text = "上次：${if (item.lastRecordStatus == "Success") "成功" else if (item.lastRecordStatus == "Failed") "失败" else item.lastRecordStatus}  ${item.lastRecordTime}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = recordColor,
                                )
                            } else {
                                Text(if (item.isEnabled) "已启用，尚未执行" else "已禁用", style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                ActionButton(text = "执行", icon = Icons.Rounded.PlayArrow, outlined = true, enabled = !operating, onClick = {
                                    operating = true
                                    scope.launch {
                                        try { api.runCronjobOnce(item.id); error = "${item.name}：已触发执行" } catch (e: Exception) { error = e.message ?: "执行失败" }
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

    if (showCreate || editing != null) {
        CronjobEditDialog(
            api = api,
            item = editing,
            onDismiss = { showCreate = false; editing = null },
            onSaved = { showCreate = false; editing = null; load() },
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("删除计划任务") },
            text = { Text("确定删除「${target.name}」吗？") },
            confirmButton = {
                TextButton(onClick = {
                    deleteTarget = null
                    scope.launch {
                        try { api.deleteCronjob(target.id); load() } catch (e: Exception) { error = e.message ?: "删除失败" }
                    }
                }) { Text("删除", color = MiuixColors.Danger) }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("取消") } },
            containerColor = Color.White,
            shape = RoundedCornerShape(28.dp),
        )
    }
}

@Composable
private fun CronjobEditDialog(
    api: PanelApi,
    item: CronjobItem?,
    onDismiss: () -> Unit,
    onSaved: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf(item?.name ?: "") }
    var spec by remember { mutableStateOf(item?.spec ?: "0 3 * * *") }
    var script by remember { mutableStateOf(item?.script ?: "") }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    val isShell = item == null || item.type == "shell"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (item == null) "新建计划任务" else "编辑计划任务") },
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
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    )
                } else {
                    Spacer(Modifier.height(8.dp))
                    Text("该任务类型仅支持修改名称和 Cron 表达式", style = MaterialTheme.typography.bodySmall)
                }
                error?.let {
                    Spacer(Modifier.height(8.dp))
                    ErrorBanner(it)
                }
            }
        },
        confirmButton = {
            TextButton(enabled = !saving, onClick = {
                if (name.trim().isEmpty() || spec.trim().isEmpty() || (item == null && script.trim().isEmpty())) {
                    error = "请填写名称、Cron 表达式和脚本"
                    return@TextButton
                }
                saving = true
                scope.launch {
                    try {
                        api.saveCronjob(
                            id = item?.id,
                            name = name.trim(),
                            spec = spec.trim(),
                            script = if (isShell) script else (item?.script ?: ""),
                            type = item?.type ?: "shell",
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
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } },
        containerColor = Color.White,
        shape = RoundedCornerShape(28.dp),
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

    fun load() {
        loading = true
        scope.launch {
            try { records = api.loadCronjobRecords(job.id); loading = false } catch (e: Exception) { error = e.message ?: "加载失败"; loading = false }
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
                    val color = when (record.status) {
                        "Success" -> MiuixColors.Mint
                        "Failed", "Error" -> MiuixColors.Danger
                        else -> MiuixColors.Blue
                    }
                    MiuixCard(
                        modifier = Modifier.fillMaxWidth(),
                        padding = PaddingValues(12.dp),
                        onClick = {
                            scope.launch {
                                try {
                                    logText = api.loadCronjobRecordLog(record.id)
                                    logTitle = record.startTime.ifEmpty { "记录 #${record.id}" }
                                } catch (e: Exception) {
                                    error = e.message ?: "日志加载失败"
                                }
                            }
                        },
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(record.startTime.ifEmpty { "记录 #${record.id}" }, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    listOf(record.status, record.message, record.records).filter { it.isNotEmpty() }.joinToString(" · "),
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            MiuixPill(if (record.status == "Success") "成功" else if (record.status == "Failed") "失败" else record.status, color)
                        }
                    }
                }
            }
        }
    }

    logTitle?.let { title ->
        AlertDialog(
            onDismissRequest = { logTitle = null },
            title = { Text(title) },
            text = { LogPanel(text = logText, maxHeight = 320) },
            confirmButton = { TextButton(onClick = { logTitle = null }) { Text("关闭") } },
            containerColor = Color.White,
            shape = RoundedCornerShape(28.dp),
        )
    }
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

    fun loadConnections() {
        loading = true
        error = null
        scope.launch {
            try {
                val engines = if (engine == "postgresql") "postgresql,postgresql-cluster" else "mysql,mariadb,mysql-cluster"
                connections = api.loadDbConnections(engines)
                selected = connections.firstOrNull { it.from == "local" } ?: connections.firstOrNull()
                if (selected != null) {
                    entries = api.loadDatabases(engine, selected!!.database)
                } else {
                    entries = emptyList()
                }
                loading = false
            } catch (e: Exception) {
                error = e.message ?: "加载失败"
                loading = false
            }
        }
    }

    fun loadEntries() {
        val conn = selected ?: return
        loading = true
        error = null
        scope.launch {
            try { entries = api.loadDatabases(engine, conn.database); loading = false } catch (e: Exception) { error = e.message ?: "加载失败"; loading = false }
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
        }
        Spacer(Modifier.height(10.dp))
        when {
            loading && entries.isEmpty() -> MiuixLoadingView("正在加载数据库…")
            error != null && entries.isEmpty() -> MiuixErrorView(error ?: "加载失败", onRetry = { loadConnections() })
            selected == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("没有找到数据库实例，可以先去应用商店安装。", style = MaterialTheme.typography.bodyMedium)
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
                                    Text(entry.name, style = MaterialTheme.typography.titleSmall)
                                    Text("用户：${entry.username.ifEmpty { "-" }}", style = MaterialTheme.typography.bodySmall)
                                    Text("密码：${entry.password.ifEmpty { "-" }}", style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    if (entry.description.isNotEmpty()) Text(entry.description, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ActionButton(text = "修改密码", outlined = true, onClick = { passwordTarget = entry })
                                ActionButton(text = "删除", icon = Icons.Rounded.DeleteOutline, outlined = true, danger = true, onClick = { deleteTarget = entry })
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate && selected != null) {
        var name by remember { mutableStateOf("") }
        var password by remember { mutableStateOf((1..16).map { "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".random() }.joinToString("")) }
        var err by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("新建数据库") },
            text = {
                Column {
                    MiuixTextField(value = name, onValueChange = { name = it }, label = "数据库名")
                    Spacer(Modifier.height(10.dp))
                    MiuixTextField(value = password, onValueChange = { password = it }, label = "用户密码")
                    err?.let { Spacer(Modifier.height(8.dp)); ErrorBanner(it) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.trim().isEmpty() || password.isEmpty()) { err = "名称和密码不能为空"; return@TextButton }
                    scope.launch {
                        try {
                            api.createDatabase(engine, selected!!, name.trim(), password)
                            showCreate = false
                            loadEntries()
                        } catch (e: Exception) { err = e.message ?: "创建失败" }
                    }
                }) { Text("创建") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("取消") } },
            containerColor = Color.White,
            shape = RoundedCornerShape(28.dp),
        )
    }

    passwordTarget?.let { target ->
        var password by remember { mutableStateOf((1..16).map { "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".random() }.joinToString("")) }
        AlertDialog(
            onDismissRequest = { passwordTarget = null },
            title = { Text("修改 ${target.name} 的密码") },
            text = { MiuixTextField(value = password, onValueChange = { password = it }, label = "新密码") },
            confirmButton = {
                TextButton(onClick = {
                    val conn = selected ?: return@TextButton
                    scope.launch {
                        try {
                            api.changeDatabasePassword(engine, conn, target.id, password)
                            passwordTarget = null
                            loadEntries()
                        } catch (e: Exception) { error = e.message ?: "修改失败" }
                    }
                }) { Text("修改") }
            },
            dismissButton = { TextButton(onClick = { passwordTarget = null }) { Text("取消") } },
            containerColor = Color.White,
            shape = RoundedCornerShape(28.dp),
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("删除数据库") },
            text = { Text("确定删除数据库「${target.name}」吗？\n仅删除数据库，备份文件默认保留。") },
            confirmButton = {
                TextButton(onClick = {
                    val conn = selected ?: return@TextButton
                    scope.launch {
                        try {
                            api.deleteDatabase(engine, conn, target.id)
                            deleteTarget = null
                            loadEntries()
                        } catch (e: Exception) { error = e.message ?: "删除失败" }
                    }
                }) { Text("删除", color = MiuixColors.Danger) }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("取消") } },
            containerColor = Color.White,
            shape = RoundedCornerShape(28.dp),
        )
    }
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
    var deleteTarget by remember { mutableStateOf<FirewallRule?>(null) }

    fun load() {
        loading = true
        error = null
        scope.launch {
            try {
                val b = api.loadFirewallBase()
                base = b
                rules = if (b.isActive) api.loadFirewallRules(b) else emptyList()
                loading = false
            } catch (e: Exception) {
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
                            MiuixHeroCard(modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    MiuixIconBadge(icon = Icons.Rounded.Security, size = 50.dp)
                                    Spacer(Modifier.width(14.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            text = if (current.backend.isEmpty()) "防火墙" else "防火墙 · ${current.backend}",
                                            color = Color.White,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                        Text(
                                            text = if (current.isActive) "已启动" else "未启动",
                                            color = Color.White.copy(alpha = 0.86f),
                                            fontSize = 12.5.sp,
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
                            item { MiuixSectionTitle("规则列表") }
                            if (rules.isEmpty()) item { EmptyCard("暂无防火墙规则") }
                            items(rules) { rule ->
                                val actionColor = if (rule.isAllow) MiuixColors.Mint else MiuixColors.Danger
                                MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(12.dp)) {
                                    Row(verticalAlignment = Alignment.Top) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(13.dp))
                                                .background(actionColor.copy(alpha = 0.13f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                if (rule.isAllow) "✓" else "✕",
                                                color = actionColor,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Column(Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                MiuixPill(if (rule.isAllow) "允许" else "拒绝", actionColor)
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    listOf(rule.protocol.uppercase(), if (rule.destinationPort.isNotEmpty()) "端口 ${rule.destinationPort}" else "").filter { it.isNotEmpty() }.joinToString(" · "),
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                )
                                            }
                                            if (rule.sourceAddress.isNotEmpty()) Text("来源 ${rule.sourceAddress}", style = MaterialTheme.typography.bodySmall)
                                            if (rule.description.isNotEmpty()) Text(rule.description, style = MaterialTheme.typography.bodySmall)
                                            if (rule.protected || rule.isWhitelist) Text(if (rule.isWhitelist) "面板端口白名单规则" else "系统保护规则", style = MaterialTheme.typography.bodySmall)
                                        }
                                        if (rule.canDelete) {
                                            IconButton(onClick = { deleteTarget = rule }) {
                                                Icon(Icons.Rounded.DeleteOutline, "删除", tint = MiuixColors.InkSoft, modifier = Modifier.size(20.dp))
                                            }
                                        } else {
                                            Icon(Icons.Rounded.Security, null, tint = MiuixColors.InkSoft, modifier = Modifier.padding(8.dp).size(18.dp))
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

    if (showAdd && base != null) {
        var ports by remember { mutableStateOf("") }
        var protocol by remember { mutableStateOf("tcp") }
        var action by remember { mutableStateOf("accept") }
        var source by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var family by remember { mutableStateOf("auto") }
        var err by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("添加防火墙规则") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    MiuixTextField(value = ports, onValueChange = { ports = it }, label = "端口", placeholder = "例如 8080 或 8000-8010，多端口用逗号分隔")
                    Spacer(Modifier.height(8.dp))
                    Text("协议", style = MaterialTheme.typography.bodySmall)
                    ChipRow(listOf("tcp" to "TCP", "udp" to "UDP"), protocol) { protocol = it }
                    Spacer(Modifier.height(8.dp))
                    Text("动作", style = MaterialTheme.typography.bodySmall)
                    ChipRow(listOf("accept" to "允许", "drop" to "拒绝"), action) { action = it }
                    Spacer(Modifier.height(8.dp))
                    Text("地址族", style = MaterialTheme.typography.bodySmall)
                    ChipRow(listOf("auto" to "自动", "ipv4" to "IPv4", "ipv6" to "IPv6"), family) { family = it }
                    Spacer(Modifier.height(8.dp))
                    MiuixTextField(value = source, onValueChange = { source = it }, label = "来源 IP（可选）")
                    Spacer(Modifier.height(8.dp))
                    MiuixTextField(value = description, onValueChange = { description = it }, label = "备注（可选）")
                    err?.let { Spacer(Modifier.height(8.dp)); ErrorBanner(it) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val tokens = ports.split(',', '，', ';', '；', ' ', '\n').map { it.trim() }.filter { it.isNotEmpty() }
                    if (tokens.isEmpty()) { err = "请输入至少一个端口"; return@TextButton }
                    val normalized = mutableListOf<String>()
                    for (token in tokens) {
                        val parts = token.split(':', '-')
                        val start = parts.getOrNull(0)?.toIntOrNull()
                        val end = if (parts.size > 1) parts.getOrNull(1)?.toIntOrNull() else start
                        if (start == null || end == null || start !in 1..65535 || end !in start..65535) {
                            err = "端口格式不正确：$token"
                            return@TextButton
                        }
                        val value = if (start == end) "$start" else "$start-$end"
                        if (!normalized.contains(value)) normalized.add(value)
                    }
                    scope.launch {
                        try {
                            api.createFirewallRule(base!!, normalized, protocol, source.trim(), action, description.trim(), family)
                            showAdd = false
                            load()
                        } catch (e: Exception) { err = e.message ?: "添加失败" }
                    }
                }) { Text("添加") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("取消") } },
            containerColor = Color.White,
            shape = RoundedCornerShape(28.dp),
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("删除规则") },
            text = { Text("确定删除规则「${target.protocol}/${target.destinationPort}」吗？") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        try { api.deleteFirewallRule(target); deleteTarget = null; load() } catch (e: Exception) { error = e.message ?: "删除失败" }
                    }
                }) { Text("删除", color = MiuixColors.Danger) }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("取消") } },
            containerColor = Color.White,
            shape = RoundedCornerShape(28.dp),
        )
    }
}

@Composable
fun BackupsScreen(api: PanelApi, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    var tab by remember { mutableStateOf("accounts") }
    var accounts by remember { mutableStateOf<List<BackupAccountItem>>(emptyList()) }
    var records by remember { mutableStateOf<List<BackupRecordItem>>(emptyList()) }
    var localDir by remember { mutableStateOf("") }
    var recordType by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var downloadUrl by remember { mutableStateOf<String?>(null) }
    var deleteTarget by remember { mutableStateOf<BackupRecordItem?>(null) }

    fun loadAccounts() {
        loading = true
        scope.launch {
            try {
                accounts = api.loadBackupAccounts()
                localDir = try { api.loadLocalBackupDir() } catch (_: Exception) { "" }
                loading = false
            } catch (e: Exception) { error = e.message ?: "加载失败"; loading = false }
        }
    }

    fun loadRecords() {
        loading = true
        error = null
        scope.launch {
            try { records = api.loadBackupRecords(recordType); loading = false } catch (e: Exception) { error = e.message ?: "加载失败"; loading = false }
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
                if (localDir.isNotEmpty()) {
                    item {
                        MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MiuixIconBadge(icon = Icons.Rounded.Backup, size = 40.dp)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text("本地备份目录", style = MaterialTheme.typography.titleSmall)
                                    Text(localDir, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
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
                                Text(account.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    listOf(account.type, account.bucket, account.backupPath).filter { it.isNotEmpty() }.joinToString(" · "),
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (account.isPublic) MiuixPill("公共", MiuixColors.Blue)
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
                if (records.isEmpty()) item { EmptyCard("还没有备份记录") }
                items(records, key = { it.id }) { record ->
                    val color = when (record.status) {
                        "Success" -> MiuixColors.Mint
                        "Failed", "Error" -> MiuixColors.Danger
                        else -> MiuixColors.Blue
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
                                    Text(record.fileName, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text(listOf(record.accountName, record.createdAt).filter { it.isNotEmpty() }.joinToString(" · "), style = MaterialTheme.typography.bodySmall)
                                    if (record.description.isNotEmpty()) Text(record.description, style = MaterialTheme.typography.bodySmall)
                                    if (record.message.isNotEmpty()) Text(record.message, style = MaterialTheme.typography.bodySmall, color = if (record.status == "Failed") MiuixColors.Danger else MiuixColors.InkSoft)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

    downloadUrl?.let { url ->
        AlertDialog(
            onDismissRequest = { downloadUrl = null },
            title = { Text("备份下载地址") },
            text = { Text(url.ifEmpty { "没有获取到下载地址" }, style = MaterialTheme.typography.bodySmall) },
            confirmButton = {
                TextButton(onClick = {
                    if (url.isNotEmpty()) clipboard.setText(AnnotatedString(url))
                    downloadUrl = null
                }) { Text("复制") }
            },
            dismissButton = { TextButton(onClick = { downloadUrl = null }) { Text("关闭") } },
            containerColor = Color.White,
            shape = RoundedCornerShape(28.dp),
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("删除备份记录") },
            text = { Text("确定删除「${target.fileName}」的备份记录吗？\n仅删除记录，不会删除备份文件本身。") },
            confirmButton = {
                TextButton(onClick = {
                    deleteTarget = null
                    scope.launch {
                        try { api.deleteBackupRecord(target.id); loadRecords() } catch (e: Exception) { error = e.message ?: "删除失败" }
                    }
                }) { Text("删除", color = MiuixColors.Danger) }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("取消") } },
            containerColor = Color.White,
            shape = RoundedCornerShape(28.dp),
        )
    }
}
