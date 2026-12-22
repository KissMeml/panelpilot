package com.panelpilot.android.ui.screens

import com.panelpilot.android.ui.components.rememberLastNonNull
import com.panelpilot.android.ui.components.MiuixDialog
import com.panelpilot.android.ui.components.MiuixTextButton
import android.Manifest
import android.util.Base64

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.PeopleAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SettingsSuggest
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Terminal
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.panelpilot.android.data.AppDetailData
import com.panelpilot.android.data.AppInstalledItem
import com.panelpilot.android.data.AppStoreItem
import com.panelpilot.android.data.GroupItem
import com.panelpilot.android.data.HostItem
import com.panelpilot.android.data.PanelApi
import com.panelpilot.android.data.SshCertItem
import com.panelpilot.android.data.SshInfo
import com.panelpilot.android.data.SshLogItem
import com.panelpilot.android.data.SupervisorProcessItem
import com.panelpilot.android.data.SupervisorStatus
import com.panelpilot.android.data.UserAccount
import com.panelpilot.android.data.cleanSshLogs
import com.panelpilot.android.data.downloadFileToDownloads
import com.panelpilot.android.data.exportSshLogs
import com.panelpilot.android.data.createGroup
import com.panelpilot.android.data.createSshCert
import com.panelpilot.android.data.deleteGroup
import com.panelpilot.android.data.deleteHost
import com.panelpilot.android.data.deleteSshCert
import com.panelpilot.android.data.hasLegacyStoragePermission
import com.panelpilot.android.data.installApp
import com.panelpilot.android.data.loadAppByKey
import com.panelpilot.android.data.loadAppDetail
import com.panelpilot.android.data.loadApps
import com.panelpilot.android.data.loadCurrentUser
import com.panelpilot.android.data.loadGroups
import com.panelpilot.android.data.loadHosts
import com.panelpilot.android.data.loadInstalledApps
import com.panelpilot.android.data.loadSshCerts
import com.panelpilot.android.data.loadSupervisorProcessConfig
import com.panelpilot.android.data.loadSupervisorServiceConfig
import com.panelpilot.android.data.loadSshInfo
import com.panelpilot.android.data.loadSshLogs
import com.panelpilot.android.data.loadSupervisorProcessFile
import com.panelpilot.android.data.loadSupervisorProcesses
import com.panelpilot.android.data.loadSupervisorStatus
import com.panelpilot.android.data.operateInstalledApp
import com.panelpilot.android.data.operateSsh
import com.panelpilot.android.data.operateSupervisor
import com.panelpilot.android.data.operateSupervisorProcess
import com.panelpilot.android.data.saveHost
import com.panelpilot.android.data.testHostById
import com.panelpilot.android.data.updateCurrentUser
import com.panelpilot.android.data.updateSshCert
import com.panelpilot.android.data.updateSshSetting
import com.panelpilot.android.data.updateSupervisorProcessConfig
import com.panelpilot.android.data.updateSupervisorServiceConfig
import com.panelpilot.android.ui.components.MiuixCard
import com.panelpilot.android.ui.components.MiuixErrorView
import com.panelpilot.android.ui.components.MiuixHeroCard
import com.panelpilot.android.ui.components.MiuixIconBadge
import com.panelpilot.android.ui.components.MiuixLoadingView
import com.panelpilot.android.ui.components.MiuixPill
import com.panelpilot.android.ui.components.MiuixSectionTitle
import com.panelpilot.android.ui.components.MiuixSpinner
import com.panelpilot.android.ui.components.MiuixTextField
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
private fun HeaderRow(title: String, onBack: (() -> Unit)?, onRefresh: (() -> Unit)? = null, action: (@Composable () -> Unit)? = null) {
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
fun AppStoreScreen(api: PanelApi, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf("store") }
    var apps by remember { mutableStateOf<List<AppStoreItem>>(emptyList()) }
    var installed by remember { mutableStateOf<List<AppInstalledItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var keyword by remember { mutableStateOf("") }
    var detailApp by remember { mutableStateOf<AppStoreItem?>(null) }
    var operating by remember { mutableStateOf(false) }
    var deleteAppTarget by remember { mutableStateOf<AppInstalledItem?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    val gate = remember { LoadGate() }

    fun loadStore() {
        val token = gate.next()
        loading = true
        error = null
        scope.launch {
            try {
                val data = api.loadApps()
                if (!gate.isCurrent(token)) return@launch
                apps = data
                loading = false
            } catch (e: Exception) {
                if (!gate.isCurrent(token)) return@launch
                error = e.message ?: "加载失败"
                loading = false
            }
        }
    }
    fun loadInstalled() {
        val token = gate.next()
        loading = true
        error = null
        scope.launch {
            try {
                val data = api.loadInstalledApps()
                if (!gate.isCurrent(token)) return@launch
                installed = data
                loading = false
            } catch (e: Exception) {
                if (!gate.isCurrent(token)) return@launch
                error = e.message ?: "加载失败"
                loading = false
            }
        }
    }
    LaunchedEffect(tab) {
        notice = null
        if (tab == "store") loadStore() else loadInstalled()
    }

    Column(Modifier.fillMaxSize()) {
        HeaderRow("应用商店", onBack, onRefresh = {
            notice = null
            if (tab == "store") loadStore() else loadInstalled()
        })
        Column(Modifier.padding(horizontal = 16.dp)) {
            ChipRow(listOf("store" to "应用商店", "installed" to "已安装"), tab) {
                if (it != tab) {
                    tab = it
                    error = null
                    keyword = ""
                }
            }
            Spacer(Modifier.height(8.dp))
            MiuixTextField(
                value = keyword,
                onValueChange = { keyword = it },
                placeholder = if (tab == "store") "搜索应用名称" else "搜索已安装应用",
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
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val installedFiltered = installed.filter {
                    keyword.isBlank() || it.appName.contains(keyword, true) || it.name.contains(keyword, true) || it.version.contains(keyword, true)
                }
                val summary = if (tab == "store") {
                    val count = apps.count { keyword.isBlank() || it.name.contains(keyword, true) || it.description.contains(keyword, true) }
                    "共 $count 个应用"
                } else {
                    "共 ${installedFiltered.size} 个 · 运行 ${installedFiltered.count { it.isRunning }} · 可更新 ${installedFiltered.count { it.canUpdate }}"
                }
                Text(
                    text = summary,
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    modifier = Modifier.weight(1f),
                )
                if (operating) MiuixSpinner(size = 18.dp, strokeWidth = 2.dp)
            }
        }
        Spacer(Modifier.height(6.dp))
        when {
            loading && (if (tab == "store") apps.isEmpty() else installed.isEmpty()) -> MiuixLoadingView("正在加载应用…")
            error != null && (if (tab == "store") apps.isEmpty() else installed.isEmpty()) -> MiuixErrorView(error ?: "加载失败", onRetry = { if (tab == "store") loadStore() else loadInstalled() })
            tab == "store" -> {
                val filtered = apps.filter { keyword.isBlank() || it.name.contains(keyword, true) || it.description.contains(keyword, true) }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    error?.let { item { ErrorBanner(it) } }
                    notice?.let { item { NoticeBanner(it) } }
                    if (filtered.isEmpty()) item { EmptyCard(if (apps.isEmpty()) "还没有应用" else "没有找到匹配的应用") }
                    items(filtered, key = { it.id }) { app ->
                        MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(12.dp), onClick = { detailApp = app }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PanelAppIcon(api = api, appKey = app.key, name = app.name, size = 42.dp, gradient = app.installed)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = app.name,
                                            style = MiuixTheme.textStyles.headline1,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (app.installed) MiuixPill("已安装", MiuixTheme.colorScheme.primary)
                                    }
                                    Spacer(Modifier.height(3.dp))
                                    Text(app.description, style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    if (app.tags.isNotEmpty()) {
                                        Spacer(Modifier.height(6.dp))
                                        Row(
                                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        ) {
                                            app.tags.take(4).forEach { tag ->
                                                MiuixPill(tag, MiuixTheme.colorScheme.onSurfaceContainerVariant)
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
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
                notice?.let { item { NoticeBanner(it) } }
                val installedFiltered = installed.filter {
                    keyword.isBlank() || it.appName.contains(keyword, true) || it.name.contains(keyword, true) || it.version.contains(keyword, true)
                }
                if (installedFiltered.isEmpty()) item { EmptyCard(if (installed.isEmpty()) "还没有已安装的应用" else "没有找到匹配的应用") }
                items(installedFiltered, key = { it.id }) { item ->
                    val color = when {
                        item.isRunning -> MiuixTheme.colorScheme.primary
                        item.status.equals("failed", true) || item.status.equals("error", true) -> MiuixTheme.colorScheme.error
                        item.status.equals("stopped", true) -> MiuixTheme.colorScheme.onSurfaceContainerVariant
                        else -> MiuixTheme.colorScheme.primary
                    }
                    MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(12.dp)) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PanelAppIcon(api = api, appKey = item.appKey, name = item.appName.ifEmpty { item.name }, size = 40.dp, gradient = true)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = item.appName.ifEmpty { item.name },
                                        style = MiuixTheme.textStyles.headline1,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        listOf("实例 ${item.name}", if (item.version.isNotEmpty()) "v${item.version}" else "", if (item.httpPort > 0) "端口 ${item.httpPort}" else "").filter { it.isNotEmpty() }.joinToString(" · "),
                                        style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.height(5.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        MiuixPill(installedStatusLabel(item.status), color)
                                        if (item.canUpdate) MiuixPill("有可用更新", MiuixTheme.colorScheme.primary)
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                ActionButton(
                                    text = if (item.isRunning) "停止" else "启动",
                                    icon = if (item.isRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    outlined = item.isRunning, enabled = !operating,
                                    onClick = {
                                        operating = true
                                        scope.launch {
                                            try {
                                                api.operateInstalledApp(item.id, if (item.isRunning) "stop" else "start")
                                                notice = "「${item.appName.ifEmpty { item.name }}」已发送${if (item.isRunning) "停止" else "启动"}指令"
                                                error = null
                                                loadInstalled()
                                            } catch (e: Exception) { error = e.message ?: "操作失败" }
                                            operating = false
                                        }
                                    },
                                )
                                ActionButton(text = "重启", icon = Icons.Rounded.RestartAlt, outlined = true, enabled = !operating, onClick = {
                                    operating = true
                                    scope.launch {
                                        try {
                                            api.operateInstalledApp(item.id, "restart")
                                            notice = "「${item.appName.ifEmpty { item.name }}」已发送重启指令"
                                            error = null
                                            loadInstalled()
                                        } catch (e: Exception) { error = e.message ?: "操作失败" }
                                        operating = false
                                    }
                                })
                                if (item.canUpdate) {
                                    ActionButton(text = "升级", outlined = true, onClick = {
                                        scope.launch {
                                            try {
                                                api.operateInstalledApp(item.id, "upgrade")
                                                notice = "「${item.appName.ifEmpty { item.name }}」已发送升级指令"
                                                error = null
                                                loadInstalled()
                                            } catch (e: Exception) { error = e.message ?: "升级失败" }
                                        }
                                    })
                                }
                                ActionButton(text = "删除", icon = Icons.Rounded.DeleteOutline, outlined = true, danger = true, onClick = {
                                    deleteAppTarget = item
                                })
                            }
                        }
                    }
                }
            }
        }
    }

    AppDetailDialog(api = api, app = detailApp, onDismiss = { detailApp = null }, onInstalled = { installedName ->
        detailApp = null
        notice = "「$installedName」安装任务已提交，可在「已安装」中查看状态"
        error = null
        loadStore()
    })

    val appToDelete = rememberLastNonNull(deleteAppTarget)
    MiuixDialog(
        show = deleteAppTarget != null,
        onDismissRequest = { deleteAppTarget = null },
        title = { Text("删除应用") },
        text = {
            appToDelete?.let { target ->
                Text("确定删除已安装应用「${target.appName.ifEmpty { target.name }}」吗？\n仅删除应用容器和配置，备份、数据库和镜像默认保留。")
            }
        },
        confirmButton = {
            MiuixTextButton(onClick = {
                val target = appToDelete ?: return@MiuixTextButton
                deleteAppTarget = null
                operating = true
                scope.launch {
                    try {
                        api.operateInstalledApp(target.id, "delete")
                        notice = "「${target.appName.ifEmpty { target.name }}」已发送删除指令"
                        error = null
                        loadInstalled()
                    } catch (e: Exception) { error = e.message ?: "删除失败" }
                    operating = false
                }
            }) { Text("删除", color = MiuixTheme.colorScheme.error) }
        },
        dismissButton = { MiuixTextButton(onClick = { deleteAppTarget = null }) { Text("取消") } },
    )
}

private fun installedStatusLabel(status: String): String = when (status.lowercase()) {
    "running" -> "运行中"
    "stopped" -> "已停止"
    "starting" -> "启动中"
    "restarting" -> "重启中"
    "upgrading" -> "升级中"
    "failed", "error" -> "异常"
    "unhealthy" -> "不健康"
    else -> status.ifEmpty { "未知" }
}

private fun appTypeLabel(type: String): String = when (type) {
    "website" -> "网站"
    "runtime" -> "运行环境"
    "database" -> "数据库"
    "tool" -> "工具"
    else -> type
}

@Composable
private fun AppDetailDialog(
    api: PanelApi,
    app: AppStoreItem?,
    onDismiss: () -> Unit,
    onInstalled: (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val storeApp = rememberLastNonNull(app)
    val appKey = storeApp?.key.orEmpty()
    var versions by remember { mutableStateOf<List<String>>(emptyList()) }
    var appType by remember { mutableStateOf("") }
    var selectedVersion by remember { mutableStateOf("") }
    var detail by remember { mutableStateOf<AppDetailData?>(null) }
    var loadingInfo by remember { mutableStateOf(true) }
    var loadingDetail by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showInstall by remember { mutableStateOf(false) }

    LaunchedEffect(app?.key) {
        val current = app ?: return@LaunchedEffect
        showInstall = false
        versions = emptyList()
        appType = ""
        selectedVersion = ""
        detail = null
        loadingInfo = true
        loadingDetail = false
        error = null
        try {
            val info = api.loadAppByKey(current.key)
            val list = info["versions"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNullSafe() } ?: emptyList()
            val type = info["type"]?.jsonPrimitive?.contentOrNullSafe().orEmpty().ifEmpty { current.type.ifEmpty { "website" } }
            versions = list
            appType = type
            if (list.isEmpty()) {
                error = "没有找到可安装的版本"
            } else {
                selectedVersion = list.first()
            }
            loadingInfo = false
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = e.message ?: "加载详情失败"
            loadingInfo = false
        }
    }

    LaunchedEffect(selectedVersion, appType, app?.key) {
        val current = app ?: return@LaunchedEffect
        val version = selectedVersion
        val type = appType
        if (version.isBlank() || type.isBlank()) return@LaunchedEffect
        loadingDetail = true
        detail = null
        error = null
        try {
            detail = api.loadAppDetail(current.id, version, type)
            loadingDetail = false
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = e.message ?: "加载版本详情失败"
            loadingDetail = false
        }
    }

    MiuixDialog(
        show = app != null,
        onDismissRequest = onDismiss,
        title = {
            storeApp?.let { current ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PanelAppIcon(api = api, appKey = current.key, name = current.name, size = 34.dp, gradient = current.installed)
                    Spacer(Modifier.width(8.dp))
                    Text(current.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    val typeText = appType.ifEmpty { storeApp?.type.orEmpty() }
                    if (typeText.isNotEmpty()) MiuixPill(appTypeLabel(typeText), MiuixTheme.colorScheme.onSurfaceContainerVariant)
                    if (storeApp?.installed == true) MiuixPill("已安装", MiuixTheme.colorScheme.primary)
                }
                val description = storeApp?.description.orEmpty()
                if (description.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        description,
                        style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                    )
                }
                Spacer(Modifier.height(10.dp))
                when {
                    loadingInfo || loadingDetail -> Row(verticalAlignment = Alignment.CenterVertically) {
                        MiuixSpinner(size = 18.dp, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (loadingInfo) "加载版本信息…" else "加载版本详情…",
                            style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                        )
                    }
                    error != null -> ErrorBanner(error ?: "")
                    detail != null -> {
                        val d = detail!!
                        if (versions.size > 1) {
                            Text(
                                "选择版本",
                                style = MiuixTheme.textStyles.footnote1,
                                color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                            )
                            Spacer(Modifier.height(6.dp))
                            ChipRow(versions.map { it to it }, selectedVersion) { selectedVersion = it }
                            Spacer(Modifier.height(8.dp))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            MiuixPill("当前版本 ${d.version}", MiuixTheme.colorScheme.primary)
                            if (d.defaultParams.isNotEmpty()) {
                                MiuixPill("默认参数 ${d.defaultParams.size} 项", MiuixTheme.colorScheme.onSurfaceContainerVariant)
                            }
                        }
                        if (d.image.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = MiuixTheme.colorScheme.secondaryContainer,
                            ) {
                                Text(
                                    text = d.image,
                                    style = MiuixTheme.textStyles.footnote2.copy(
                                        fontFamily = FontFamily.Monospace,
                                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "安装时会使用所选版本的默认参数，空密码会自动生成。",
                            style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                        )
                    }
                }
            }
        },
        confirmButton = {
            MiuixTextButton(enabled = storeApp != null && detail != null && !loadingInfo && !loadingDetail, onClick = { showInstall = true }) {
                Text("安装")
            }
        },
        dismissButton = { MiuixTextButton(onClick = onDismiss) { Text("关闭") } },
    )

    var installName by remember(appKey) { mutableStateOf(appKey) }
    var installing by remember { mutableStateOf(false) }
    var installError by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(showInstall) {
        if (showInstall) {
            installName = appKey
            installError = null
        }
    }
    val installDetail = rememberLastNonNull(detail)
    MiuixDialog(
        show = showInstall && app != null && detail != null,
        onDismissRequest = { if (!installing) showInstall = false },
        title = { Text("安装 ${storeApp?.name.orEmpty()}") },
        text = {
            installDetail?.let { d ->
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        PanelAppIcon(api = api, appKey = appKey, name = storeApp?.name.orEmpty(), size = 28.dp, gradient = true)
                        MiuixPill("版本 ${d.version}", MiuixTheme.colorScheme.primary)
                        if (appType.isNotEmpty()) MiuixPill(appTypeLabel(appType), MiuixTheme.colorScheme.onSurfaceContainerVariant)
                    }
                    Spacer(Modifier.height(10.dp))
                    MiuixTextField(
                        value = installName,
                        onValueChange = { installName = it; installError = null },
                        label = "实例名称",
                        placeholder = appKey,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "实例名称用于生成容器名，建议使用字母、数字、短横线或下划线。",
                        style = MiuixTheme.textStyles.footnote2,
                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MiuixTheme.colorScheme.secondaryContainer,
                    ) {
                        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                            Text(
                                "安装参数",
                                style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                if (d.defaultParams.isEmpty()) "该应用没有额外参数" else "将使用 ${d.defaultParams.size} 项默认参数，空密码自动生成随机密码",
                                style = MiuixTheme.textStyles.footnote1,
                            )
                        }
                    }
                    installError?.let {
                        Spacer(Modifier.height(8.dp))
                        ErrorBanner(it)
                    }
                }
            }
        },
        confirmButton = {
            MiuixTextButton(enabled = !installing, onClick = {
                val d = installDetail ?: return@MiuixTextButton
                val trimmed = installName.trim()
                if (trimmed.isEmpty()) {
                    installError = "实例名称不能为空"
                    return@MiuixTextButton
                }
                installError = null
                installing = true
                scope.launch {
                    try {
                        api.installApp(d.id, trimmed, d.defaultParams)
                        onInstalled(trimmed)
                    } catch (e: Exception) {
                        installError = e.message ?: "安装失败"
                        installing = false
                    }
                }
            }) {
                if (installing) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MiuixSpinner(size = 16.dp, strokeWidth = 2.dp)
                        Spacer(Modifier.width(6.dp))
                        Text("安装中…")
                    }
                } else {
                    Text("开始安装")
                }
            }
        },
        dismissButton = { MiuixTextButton(enabled = !installing, onClick = { showInstall = false }) { Text("取消") } },
    )
}

@Composable
private fun PanelAppIcon(
    api: PanelApi,
    appKey: String,
    name: String,
    size: Dp = 42.dp,
    gradient: Boolean = false,
) {
    val context = LocalContext.current
    val cacheDir = remember(context) { context.cacheDir }
    val bitmap by produceState<ImageBitmap?>(
        initialValue = AppIconLoader.peek(api.config.baseUrl, appKey),
        api.config.baseUrl,
        appKey,
    ) {
        if (value == null && appKey.isNotBlank()) {
            value = AppIconLoader.load(api, appKey, cacheDir)
        }
    }
    val shape = RoundedCornerShape(8.dp)
    val bmp = bitmap
    if (bmp != null) {
        Image(
            bitmap = bmp,
            contentDescription = name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(shape)
                .background(MiuixTheme.colorScheme.secondaryContainer),
        )
    } else {
        MiuixIconBadge(icon = Icons.Rounded.Apps, size = size, gradient = gradient)
    }
}

private fun kotlinx.serialization.json.JsonPrimitive.contentOrNullSafe(): String? =
    try { content } catch (_: Exception) { null }

@Composable
fun HostsScreen(api: PanelApi, onBack: () -> Unit, openTerminal: (HostItem) -> Unit) {
    val scope = rememberCoroutineScope()
    var items by remember { mutableStateOf<List<HostItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var testingId by remember { mutableStateOf<Int?>(null) }
    var editTarget by remember { mutableStateOf<HostItem?>(null) }
    var showAdd by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<HostItem?>(null) }
    var keyword by remember { mutableStateOf("") }
    val gate = remember { LoadGate() }

    fun load() {
        val token = gate.next()
        loading = true
        error = null
        scope.launch {
            try {
                val data = api.loadHosts()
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

    val filteredHosts = items.filter { host ->
        keyword.isBlank() ||
            host.name.contains(keyword, true) ||
            host.addr.contains(keyword, true) ||
            host.user.contains(keyword, true) ||
            host.description.contains(keyword, true)
    }

    Column(Modifier.fillMaxSize()) {
        HeaderRow("主机 SSH", onBack, onRefresh = { load() }, action = { ActionButton(text = "添加", onClick = { showAdd = true }) })
        Spacer(Modifier.height(6.dp))
        Column(Modifier.padding(horizontal = 16.dp)) {
            MiuixTextField(
                value = keyword,
                onValueChange = { keyword = it },
                placeholder = "搜索主机名称 / 地址 / 用户名",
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
        Spacer(Modifier.height(6.dp))
        when {
            loading && items.isEmpty() -> MiuixLoadingView("正在加载主机…")
            error != null && items.isEmpty() -> MiuixErrorView(error ?: "加载失败", onRetry = { load() })
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "共 ${filteredHosts.size} 台主机",
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                            modifier = Modifier.weight(1f),
                        )
                        if (testingId != null) MiuixSpinner(size = 16.dp, strokeWidth = 2.dp)
                    }
                }
                error?.let { item { ErrorBanner(it) } }
                notice?.let { item { NoticeBanner(it) } }
                if (filteredHosts.isEmpty()) item { EmptyCard(if (items.isEmpty()) "还没有保存的主机" else "没有找到匹配的主机") }
                items(filteredHosts, key = { it.id }) { host ->
                    MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(12.dp)) {
                        Column {
                            Row(verticalAlignment = Alignment.Top) {
                                MiuixIconBadge(icon = Icons.Rounded.Dns, size = 40.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = host.name,
                                            style = MiuixTheme.textStyles.headline1,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        MiuixPill(
                                            text = when (host.authMode) { "key" -> "密钥认证"; "passwordless" -> "免密登录"; else -> "密码认证" },
                                            color = if (host.authMode == "password") MiuixTheme.colorScheme.onSurfaceContainerVariant else MiuixTheme.colorScheme.primary,
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "${host.user}@${host.addr}:${host.port}",
                                        style = MiuixTheme.textStyles.footnote1.copy(fontFamily = FontFamily.Monospace, color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (host.description.isNotEmpty()) {
                                        Spacer(Modifier.height(2.dp))
                                        Text(host.description, style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ActionButton(text = "终端", icon = Icons.Rounded.Terminal, enabled = testingId == null, onClick = { openTerminal(host) })
                                ActionButton(
                                    text = "测试",
                                    outlined = true,
                                    enabled = testingId == null,
                                    loading = testingId == host.id,
                                    onClick = {
                                        testingId = host.id
                                        notice = null
                                        error = null
                                        scope.launch {
                                            try {
                                                api.testHostById(host.id)
                                                notice = "${host.name}：连接成功"
                                            } catch (e: Exception) {
                                                error = "${host.name}：${e.message ?: "连接失败"}"
                                            }
                                            testingId = null
                                        }
                                    },
                                )
                                ActionButton(text = "编辑", outlined = true, enabled = testingId == null, onClick = { editTarget = host })
                                ActionButton(text = "删除", icon = Icons.Rounded.DeleteOutline, outlined = true, danger = true, enabled = testingId == null, onClick = { deleteTarget = host })
                            }
                        }
                    }
                }
            }
        }
    }

    HostEditDialog(
        api = api,
        show = showAdd || editTarget != null,
        host = editTarget,
        onDismiss = { showAdd = false; editTarget = null },
        onSaved = { showAdd = false; editTarget = null; load() },
    )

    val hostToDelete = rememberLastNonNull(deleteTarget)
    MiuixDialog(
        show = deleteTarget != null,
        onDismissRequest = { deleteTarget = null },
        title = { Text("删除主机") },
        text = { hostToDelete?.let { Text("确定删除主机「${it.name}」吗？") } },
        confirmButton = {
            MiuixTextButton(onClick = {
                val target = hostToDelete ?: return@MiuixTextButton
                deleteTarget = null
                scope.launch {
                    try {
                        api.deleteHost(target.id)
                        notice = "已删除主机 ${target.name}"
                        load()
                    } catch (e: Exception) {
                        error = e.message ?: "删除失败"
                    }
                }
            }) { Text("删除", color = MiuixTheme.colorScheme.error) }
        },
        dismissButton = { MiuixTextButton(onClick = { deleteTarget = null }) { Text("取消") } },
    )
}

@Composable
private fun HostEditDialog(
    api: PanelApi,
    show: Boolean,
    host: HostItem?,
    onDismiss: () -> Unit,
    onSaved: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var addr by remember { mutableStateOf("") }
    var port by remember { mutableStateOf("22") }
    var user by remember { mutableStateOf("root") }
    var authMode by remember { mutableStateOf("password") }
    var password by remember { mutableStateOf("") }
    var privateKey by remember { mutableStateOf("") }
    var passPhrase by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    val displayHost = rememberLastNonNull(host)
    LaunchedEffect(show, host?.id) {
        if (show) {
            name = host?.name ?: ""
            addr = host?.addr ?: ""
            port = (host?.port ?: 22).toString()
            user = host?.user ?: "root"
            authMode = host?.authMode?.ifEmpty { "password" } ?: "password"
            password = host?.password ?: ""
            privateKey = host?.privateKey ?: ""
            passPhrase = host?.passPhrase ?: ""
            description = host?.description ?: ""
            error = null
            saving = false
        }
    }

    MiuixDialog(
        show = show,
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text(if (displayHost == null) "添加主机" else "编辑主机") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                MiuixTextField(value = name, onValueChange = { name = it }, label = "主机名称")
                Spacer(Modifier.height(8.dp))
                Row {
                    Box(Modifier.weight(2f)) { MiuixTextField(value = addr, onValueChange = { addr = it }, label = "地址") }
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.weight(1f)) { MiuixTextField(value = port, onValueChange = { port = it }, label = "端口") }
                }
                Spacer(Modifier.height(8.dp))
                MiuixTextField(value = user, onValueChange = { user = it }, label = "用户名")
                Spacer(Modifier.height(8.dp))
                Text("认证方式", style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant))
                Spacer(Modifier.height(4.dp))
                ChipRow(listOf("password" to "密码", "key" to "私钥", "passwordless" to "免密"), authMode) { authMode = it }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = when (authMode) {
                        "key" -> "使用 PEM 私钥登录，如私钥加密请填写口令"
                        "passwordless" -> "目标主机已配置免密登录，无需填写密码"
                        else -> "使用用户名和密码登录"
                    },
                    style = MiuixTheme.textStyles.footnote2,
                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                )
                if (authMode == "password") {
                    Spacer(Modifier.height(8.dp))
                    MiuixTextField(value = password, onValueChange = { password = it }, label = "密码", visualTransformation = PasswordVisualTransformation())
                }
                if (authMode == "key") {
                    Spacer(Modifier.height(8.dp))
                    MiuixTextField(value = privateKey, onValueChange = { privateKey = it }, label = "私钥（PEM）", singleLine = false, minLines = 4)
                    Spacer(Modifier.height(8.dp))
                    MiuixTextField(value = passPhrase, onValueChange = { passPhrase = it }, label = "私钥口令（可选）")
                }
                Spacer(Modifier.height(8.dp))
                MiuixTextField(value = description, onValueChange = { description = it }, label = "备注（可选）")
                error?.let { Spacer(Modifier.height(8.dp)); ErrorBanner(it) }
            }
        },
        confirmButton = {
            MiuixTextButton(enabled = !saving, onClick = {
                val portVal = port.trim().toIntOrNull()
                if (name.trim().isEmpty() || addr.trim().isEmpty() || user.trim().isEmpty() || portVal == null) {
                    error = "名称、地址、端口和用户名不能为空"
                    return@MiuixTextButton
                }
                if (portVal !in 1..65535) {
                    error = "端口范围应为 1-65535"
                    return@MiuixTextButton
                }
                error = null
                saving = true
                scope.launch {
                    try {
                        api.saveHost(host?.id, name.trim(), addr.trim(), portVal, user.trim(), authMode, password, privateKey, passPhrase, description.trim())
                        onSaved()
                    } catch (e: Exception) { error = e.message ?: "保存失败"; saving = false }
                }
            }) { if (saving) MiuixSpinner(size = 16.dp, strokeWidth = 2.dp) else Text("保存") }
        },
        dismissButton = { MiuixTextButton(enabled = !saving, onClick = onDismiss) { Text("取消") } },
    )
}

@Composable
fun SupervisorScreen(api: PanelApi, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<SupervisorStatus?>(null) }
    var processes by remember { mutableStateOf<List<SupervisorProcessItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var operating by remember { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<SupervisorProcessItem?>(null) }
    var showAdd by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<SupervisorProcessItem?>(null) }
    var logTarget by remember { mutableStateOf<SupervisorProcessItem?>(null) }
    var logFile by remember { mutableStateOf("out.log") }
    var logContent by remember { mutableStateOf("") }
    var logTitle by remember { mutableStateOf<String?>(null) }
    var serviceConfigDialog by remember { mutableStateOf(false) }
    var serviceConfigText by remember { mutableStateOf("") }
    var configTarget by remember { mutableStateOf<SupervisorProcessItem?>(null) }
    var processConfigText by remember { mutableStateOf("") }
    var logLoading by remember { mutableStateOf(false) }
    val gate = remember { LoadGate() }
    val logGate = remember { LoadGate() }

    fun load() {
        val token = gate.next()
        loading = true
        error = null
        scope.launch {
            try {
                val nextStatus = api.loadSupervisorStatus()
                val nextProcesses = api.loadSupervisorProcesses()
                if (!gate.isCurrent(token)) return@launch
                status = nextStatus
                processes = nextProcesses
                loading = false
            } catch (e: Exception) {
                if (!gate.isCurrent(token)) return@launch
                error = e.message ?: "加载失败"
                loading = false
            }
        }
    }

    fun loadProcessLog(item: SupervisorProcessItem, file: String) {
        val token = logGate.next()
        logLoading = true
        logContent = ""
        scope.launch {
            try {
                val data = api.loadSupervisorProcessFile(item.name, file)
                if (!logGate.isCurrent(token)) return@launch
                logContent = data
                logLoading = false
            } catch (e: Exception) {
                if (!logGate.isCurrent(token)) return@launch
                logContent = e.message ?: "日志加载失败"
                logLoading = false
            }
        }
    }

    LaunchedEffect(Unit) { load() }

    Column(Modifier.fillMaxSize()) {
        HeaderRow("Supervisor 进程", onBack, onRefresh = { load() }, action = {
            if (operating) {
                MiuixSpinner(size = 18.dp, strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
            }
            ActionButton(text = "添加", onClick = { showAdd = true })
        })
        when {
            loading && status == null -> MiuixLoadingView("正在读取 Supervisor…")
            error != null && status == null -> MiuixErrorView(error ?: "加载失败", onRetry = { load() })
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                status?.let { s ->
                    item {
                        MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(16.dp)) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    MiuixIconBadge(icon = Icons.Rounded.SettingsSuggest, size = 46.dp, gradient = true)
                                    Spacer(Modifier.width(14.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            text = if (s.isExist) "Supervisor" else "Supervisor 未安装",
                                            style = MiuixTheme.textStyles.headline1,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = listOf(if (s.version.isNotEmpty()) "v${s.version}" else "", s.status).filter { it.isNotEmpty() }.joinToString(" · "),
                                            style = MiuixTheme.textStyles.footnote1,
                                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                                        )
                                    }
                                }
                                if (s.configPath.isNotEmpty()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = s.configPath,
                                        style = MiuixTheme.textStyles.footnote2,
                                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("start" to "启动", "restart" to "重启", "stop" to "停止").forEach { (op, label) ->
                                        ActionButton(text = label, outlined = true, enabled = !operating, onClick = {
                                            operating = true
                                            scope.launch {
                                                try { api.operateSupervisor(op); load() } catch (e: Exception) { error = e.message ?: "操作失败" }
                                                operating = false
                                            }
                                        })
                                    }
                                    ActionButton(text = "服务配置", outlined = true, onClick = {
                                        scope.launch {
                                            try {
                                                serviceConfigText = api.loadSupervisorServiceConfig()
                                                serviceConfigDialog = true
                                            } catch (e: Exception) { error = e.message ?: "加载配置失败" }
                                        }
                                    })
                                }
                            }
                        }
                    }
                }
                error?.let { item { ErrorBanner(it) } }
                if (processes.isEmpty()) item { EmptyCard("还没有 Supervisor 进程") }
                items(processes, key = { it.name }) { item ->
                    MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
                        Column {
                            Row(verticalAlignment = Alignment.Top) {
                                Column(Modifier.weight(1f)) {
                                    Text(item.name, style = MiuixTheme.textStyles.headline1)
                                    Text(item.command, style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text("用户 ${item.user} · 目录 ${item.dir} · 进程数 ${item.numprocs}", style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            if (item.statuses.isNotEmpty()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    item.statuses.joinToString("  ") { "${it.first}: ${it.second}" },
                                    style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                                    color = if (item.isRunning) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurfaceContainerVariant,
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                ActionButton(
                                    text = if (item.isRunning) "停止" else "启动",
                                    icon = if (item.isRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    outlined = true,
                                    enabled = !operating,
                                    onClick = {
                                        operating = true
                                        scope.launch {
                                            try {
                                                api.operateSupervisorProcess(if (item.isRunning) "stop" else "start", item.name)
                                                load()
                                            } catch (e: Exception) { error = e.message ?: "操作失败" }
                                            operating = false
                                        }
                                    },
                                )
                                ActionButton(
                                    text = "重启",
                                    icon = Icons.Rounded.RestartAlt,
                                    outlined = true,
                                    enabled = !operating,
                                    onClick = {
                                        operating = true
                                        scope.launch {
                                            try {
                                                api.operateSupervisorProcess("restart", item.name)
                                                load()
                                            } catch (e: Exception) { error = e.message ?: "操作失败" }
                                            operating = false
                                        }
                                    },
                                )
                                ActionButton(text = "日志", outlined = true, onClick = {
                                    logTarget = item
                                    logFile = "out.log"
                                    logTitle = "${item.name} · out.log"
                                    loadProcessLog(item, "out.log")
                                })
                                ActionButton(text = "编辑", outlined = true, enabled = !operating, onClick = { editTarget = item })
                                ActionButton(text = "配置", outlined = true, enabled = !operating, onClick = {
                                    scope.launch {
                                        try {
                                            processConfigText = api.loadSupervisorProcessConfig(item.name)
                                            configTarget = item
                                        } catch (e: Exception) { error = e.message ?: "加载配置失败" }
                                    }
                                })
                                ActionButton(text = "删除", icon = Icons.Rounded.DeleteOutline, outlined = true, danger = true, enabled = !operating, onClick = {
                                    deleteTarget = item
                                })
                            }
                        }
                    }
                }
            }
        }
    }

    SupervisorEditDialog(
        api = api,
        show = showAdd || editTarget != null,
        item = editTarget,
        onDismiss = { showAdd = false; editTarget = null },
        onSaved = { showAdd = false; editTarget = null; load() },
    )

    val supervisorLogTitle = rememberLastNonNull(logTitle)
    MiuixDialog(
        show = logTitle != null,
        onDismissRequest = { logGate.next(); logTitle = null; logTarget = null },
        title = { supervisorLogTitle?.let { Text(it) } },
        text = {
            Column {
                ChipRow(listOf("out.log" to "标准输出", "err.log" to "错误输出"), logFile) { file ->
                    logFile = file
                    logTarget?.let { item ->
                        logTitle = "${item.name} · $file"
                        loadProcessLog(item, file)
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (logLoading) {
                    Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                        MiuixSpinner(size = 26.dp, strokeWidth = 2.dp)
                    }
                } else {
                    LogPanel(text = logContent, maxHeight = 300)
                }
            }
        },
        confirmButton = { MiuixTextButton(onClick = { logGate.next(); logTitle = null; logTarget = null }) { Text("关闭") } },
    )
    var serviceConfigDraft by remember { mutableStateOf("") }
    var serviceConfigError by remember { mutableStateOf<String?>(null) }
    var serviceConfigSaving by remember { mutableStateOf(false) }
    LaunchedEffect(serviceConfigDialog, serviceConfigText) {
        if (serviceConfigDialog) {
            serviceConfigDraft = serviceConfigText
            serviceConfigError = null
            serviceConfigSaving = false
        }
    }
    MiuixDialog(
        show = serviceConfigDialog,
        onDismissRequest = { serviceConfigDialog = false },
        title = { Text("Supervisor 服务配置") },
        text = {
            Column {
                MiuixTextField(
                    value = serviceConfigDraft, onValueChange = { serviceConfigDraft = it },
                    label = "配置文件", singleLine = false, minLines = 10,
                    textStyle = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant).copy(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace),
                )
                serviceConfigError?.let { Spacer(Modifier.height(8.dp)); ErrorBanner(it) }
            }
        },
        confirmButton = {
            MiuixTextButton(enabled = !serviceConfigSaving, onClick = {
                serviceConfigSaving = true
                scope.launch {
                    try {
                        api.updateSupervisorServiceConfig(serviceConfigDraft)
                        serviceConfigDialog = false
                        load()
                    } catch (e: Exception) {
                        serviceConfigError = e.message ?: "保存失败"
                        serviceConfigSaving = false
                    }
                }
            }) { if (serviceConfigSaving) MiuixSpinner(size = 16.dp, strokeWidth = 2.dp) else Text("保存") }
        },
        dismissButton = { MiuixTextButton(enabled = !serviceConfigSaving, onClick = { serviceConfigDialog = false }) { Text("取消") } },
    )

    var processConfigDraft by remember { mutableStateOf("") }
    var processConfigError by remember { mutableStateOf<String?>(null) }
    var processConfigSaving by remember { mutableStateOf(false) }
    LaunchedEffect(configTarget?.name, processConfigText) {
        if (configTarget != null) {
            processConfigDraft = processConfigText
            processConfigError = null
            processConfigSaving = false
        }
    }
    val configProcess = rememberLastNonNull(configTarget)
    MiuixDialog(
        show = configTarget != null,
        onDismissRequest = { configTarget = null },
        title = { configProcess?.let { Text("进程配置 · ${it.name}") } },
        text = {
            Column {
                MiuixTextField(
                    value = processConfigDraft, onValueChange = { processConfigDraft = it },
                    label = "配置文件", singleLine = false, minLines = 10,
                    textStyle = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant).copy(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace),
                )
                processConfigError?.let { Spacer(Modifier.height(8.dp)); ErrorBanner(it) }
            }
        },
        confirmButton = {
            MiuixTextButton(enabled = !processConfigSaving, onClick = {
                val target = configProcess ?: return@MiuixTextButton
                processConfigSaving = true
                scope.launch {
                    try {
                        api.updateSupervisorProcessConfig(target.name, processConfigDraft)
                        configTarget = null
                        load()
                    } catch (e: Exception) {
                        processConfigError = e.message ?: "保存失败"
                        processConfigSaving = false
                    }
                }
            }) { if (processConfigSaving) MiuixSpinner(size = 16.dp, strokeWidth = 2.dp) else Text("保存") }
        },
        dismissButton = { MiuixTextButton(enabled = !processConfigSaving, onClick = { configTarget = null }) { Text("取消") } },
    )

    val supervisorProcessToDelete = rememberLastNonNull(deleteTarget)
    MiuixDialog(
        show = deleteTarget != null,
        onDismissRequest = { deleteTarget = null },
        title = { Text("删除进程") },
        text = { supervisorProcessToDelete?.let { Text("确定删除 Supervisor 进程「${it.name}」吗？") } },
        confirmButton = {
            MiuixTextButton(onClick = {
                val target = supervisorProcessToDelete ?: return@MiuixTextButton
                deleteTarget = null
                operating = true
                scope.launch {
                    try {
                        api.operateSupervisorProcess("delete", target.name)
                        load()
                    } catch (e: Exception) { error = e.message ?: "删除失败" }
                    operating = false
                }
            }) { Text("删除", color = MiuixTheme.colorScheme.error) }
        },
        dismissButton = { MiuixTextButton(onClick = { deleteTarget = null }) { Text("取消") } },
    )
}

@Composable
private fun SupervisorEditDialog(
    api: PanelApi,
    show: Boolean,
    item: SupervisorProcessItem?,
    onDismiss: () -> Unit,
    onSaved: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var command by remember { mutableStateOf("") }
    var dir by remember { mutableStateOf("/root") }
    var user by remember { mutableStateOf("root") }
    var numprocs by remember { mutableStateOf("1") }
    var autoStart by remember { mutableStateOf("true") }
    var autoRestart by remember { mutableStateOf("true") }
    var environment by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    val displayItem = rememberLastNonNull(item)
    LaunchedEffect(show, item?.name) {
        if (show) {
            name = item?.name ?: ""
            command = item?.command ?: ""
            dir = item?.dir ?: "/root"
            user = item?.user ?: "root"
            numprocs = item?.numprocs ?: "1"
            autoStart = item?.autoStart?.lowercase() ?: "true"
            autoRestart = item?.autoRestart?.lowercase() ?: "true"
            environment = item?.environment ?: ""
            error = null
            saving = false
        }
    }

    MiuixDialog(
        show = show,
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text(if (displayItem == null) "添加进程" else "编辑进程") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                MiuixTextField(value = name, onValueChange = { name = it }, label = "进程名称")
                Spacer(Modifier.height(8.dp))
                MiuixTextField(value = command, onValueChange = { command = it }, label = "启动命令")
                Spacer(Modifier.height(8.dp))
                MiuixTextField(value = dir, onValueChange = { dir = it }, label = "工作目录")
                Spacer(Modifier.height(8.dp))
                Row {
                    Box(Modifier.weight(1f)) { MiuixTextField(value = user, onValueChange = { user = it }, label = "运行用户") }
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.weight(1f)) { MiuixTextField(value = numprocs, onValueChange = { numprocs = it }, label = "进程数") }
                }
                Spacer(Modifier.height(8.dp))
                Text("自动启动", style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant))
                ChipRow(listOf("true" to "自动", "false" to "不自动"), autoStart) { autoStart = it }
                Spacer(Modifier.height(8.dp))
                Text("自动重启", style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant))
                ChipRow(listOf("true" to "自动", "false" to "不自动", "unexpected" to "异常退出时"), autoRestart) { autoRestart = it }
                Spacer(Modifier.height(8.dp))
                MiuixTextField(value = environment, onValueChange = { environment = it }, label = "环境变量（可选）")
                error?.let { Spacer(Modifier.height(8.dp)); ErrorBanner(it) }
            }
        },
        confirmButton = {
            MiuixTextButton(enabled = !saving, onClick = {
                if (name.trim().isEmpty() || command.trim().isEmpty() || dir.trim().isEmpty() || user.trim().isEmpty()) {
                    error = "名称、命令、目录、用户必填"
                    return@MiuixTextButton
                }
                error = null
                saving = true
                scope.launch {
                    try {
                        api.operateSupervisorProcess(if (item == null) "create" else "update", name.trim(), command.trim(), user.trim(), dir.trim(), numprocs.trim().ifEmpty { "1" }, autoRestart, autoStart, environment.trim())
                        onSaved()
                    } catch (e: Exception) { error = e.message ?: "保存失败"; saving = false }
                }
            }) { if (saving) MiuixSpinner(size = 16.dp, strokeWidth = 2.dp) else Text("保存") }
        },
        dismissButton = { MiuixTextButton(enabled = !saving, onClick = onDismiss) { Text("取消") } },
    )

}

@Composable
fun SshConfigScreen(api: PanelApi, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf("config") }
    var info by remember { mutableStateOf<SshInfo?>(null) }
    var certs by remember { mutableStateOf<List<SshCertItem>>(emptyList()) }
    var logs by remember { mutableStateOf<List<SshLogItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var operating by remember { mutableStateOf(false) }
    var portDialog by remember { mutableStateOf(false) }
    var rootDialog by remember { mutableStateOf(false) }
    var certDialog by remember { mutableStateOf(false) }
    var editCert by remember { mutableStateOf<SshCertItem?>(null) }
    var deleteCert by remember { mutableStateOf<SshCertItem?>(null) }
    var confirmClean by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }
    var logStatus by remember { mutableStateOf("All") }
    val context = LocalContext.current

    val gate = remember { LoadGate() }

    fun loadConfig() {
        val token = gate.next()
        loading = true
        error = null
        scope.launch {
            try {
                val data = api.loadSshInfo()
                if (!gate.isCurrent(token)) return@launch
                info = data
                loading = false
            } catch (e: Exception) {
                if (!gate.isCurrent(token)) return@launch
                error = e.message ?: "加载失败"
                loading = false
            }
        }
    }
    fun loadCerts() {
        val token = gate.next()
        loading = true
        error = null
        scope.launch {
            try {
                val data = api.loadSshCerts()
                if (!gate.isCurrent(token)) return@launch
                certs = data
                loading = false
            } catch (e: Exception) {
                if (!gate.isCurrent(token)) return@launch
                error = e.message ?: "加载失败"
                loading = false
            }
        }
    }
    fun loadLogs() {
        val token = gate.next()
        val currentStatus = logStatus
        loading = true
        error = null
        scope.launch {
            try {
                val data = api.loadSshLogs(currentStatus)
                if (!gate.isCurrent(token)) return@launch
                logs = data
                loading = false
            } catch (e: Exception) {
                if (!gate.isCurrent(token)) return@launch
                error = e.message ?: "加载失败"
                loading = false
            }
        }
    }

    fun exportLogs() {
        notice = null
        error = null
        scope.launch {
            try {
                val remote = api.exportSshLogs(logStatus)
                if (remote.isEmpty()) throw Exception("没有可导出的日志")
                val name = remote.substringAfterLast('/').substringBefore('?')
                val saved = api.downloadFileToDownloads(context, remote, name, "text/csv")
                notice = "日志已导出到 $saved"
            } catch (e: Exception) { error = e.message ?: "导出失败" }
        }
    }

    val exportPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) exportLogs() else error = "未授予存储权限，无法导出日志"
    }

    LaunchedEffect(tab, logStatus) {
        when (tab) {
            "config" -> loadConfig()
            "certs" -> loadCerts()
            else -> loadLogs()
        }
    }

    Column(Modifier.fillMaxSize()) {
        HeaderRow("SSH 配置", onBack, onRefresh = { when (tab) { "config" -> loadConfig(); "certs" -> loadCerts(); else -> loadLogs() } })
        Column(Modifier.padding(horizontal = 16.dp)) {
            ChipRow(listOf("config" to "配置", "certs" to "密钥", "logs" to "登录日志"), tab) { tab = it }
        }
        Spacer(Modifier.height(8.dp))
        when {
            loading && when (tab) { "config" -> info == null; "certs" -> certs.isEmpty(); else -> logs.isEmpty() } -> MiuixLoadingView()
            error != null && when (tab) { "config" -> info == null; "certs" -> certs.isEmpty(); else -> logs.isEmpty() } -> MiuixErrorView(error ?: "加载失败", onRetry = { when (tab) { "config" -> loadConfig(); "certs" -> loadCerts(); else -> loadLogs() } })
            tab == "config" -> {
                val current = info ?: return@Column
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                ) {
                    error?.let { ErrorBanner(it); Spacer(Modifier.height(8.dp)) }
                    MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(16.dp)) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MiuixIconBadge(icon = Icons.Rounded.Terminal, size = 46.dp, gradient = true)
                                Spacer(Modifier.width(14.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = if (current.isActive) "SSH 服务运行中" else "SSH 服务未运行",
                                        style = MiuixTheme.textStyles.headline1,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    if (current.message.isNotEmpty()) {
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = current.message,
                                            style = MiuixTheme.textStyles.footnote1,
                                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                MiuixPill(
                                    text = if (current.isActive) "运行中" else "未运行",
                                    color = if (current.isActive) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurfaceContainerVariant,
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ActionButton(text = if (current.isActive) "停止" else "启动", outlined = current.isActive, enabled = !operating, onClick = {
                                    operating = true
                                    scope.launch {
                                        try { api.operateSsh(if (current.isActive) "stop" else "start"); loadConfig() } catch (e: Exception) { error = e.message ?: "操作失败" }
                                        operating = false
                                    }
                                })
                                ActionButton(text = "重启", icon = Icons.Rounded.RestartAlt, outlined = true, enabled = !operating, onClick = {
                                    operating = true
                                    scope.launch {
                                        try { api.operateSsh("restart"); loadConfig() } catch (e: Exception) { error = e.message ?: "操作失败" }
                                        operating = false
                                    }
                                })
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
                                Text("开机自启", style = MiuixTheme.textStyles.body2, modifier = Modifier.weight(1f))
                                Switch(checked = current.autoStart, onCheckedChange = { on ->
                                    scope.launch { try { api.operateSsh(if (on) "enable" else "disable"); loadConfig() } catch (e: Exception) { error = e.message ?: "操作失败" } }
                                })
                            }
                            Box(Modifier.fillMaxWidth().height(1.dp).background(MiuixTheme.colorScheme.dividerLine))
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).clickable { portDialog = true }, verticalAlignment = Alignment.CenterVertically) {
                                Text("端口", style = MiuixTheme.textStyles.body2, modifier = Modifier.weight(1f))
                                Text(current.port, style = MiuixTheme.textStyles.body2, color = MiuixTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = MiuixTheme.colorScheme.onSurfaceContainerVariant, modifier = Modifier.size(20.dp))
                            }
                            Box(Modifier.fillMaxWidth().height(1.dp).background(MiuixTheme.colorScheme.dividerLine))
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).clickable { rootDialog = true }, verticalAlignment = Alignment.CenterVertically) {
                                Text("Root 登录", style = MiuixTheme.textStyles.body2, modifier = Modifier.weight(1f))
                                Text(current.permitRootLogin, style = MiuixTheme.textStyles.body2, color = MiuixTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = MiuixTheme.colorScheme.onSurfaceContainerVariant, modifier = Modifier.size(20.dp))
                            }
                            Box(Modifier.fillMaxWidth().height(1.dp).background(MiuixTheme.colorScheme.dividerLine))
                            listOf(
                                Triple("密码登录", "PasswordAuthentication", current.passwordAuthentication),
                                Triple("密钥登录", "PubkeyAuthentication", current.pubkeyAuthentication),
                                Triple("反向 DNS 解析", "UseDNS", current.useDNS),
                            ).forEachIndexed { index, (label, key, value) ->
                                if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(MiuixTheme.colorScheme.dividerLine))
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
                                    Text(label, style = MiuixTheme.textStyles.body2, modifier = Modifier.weight(1f))
                                    Switch(checked = value == "yes", onCheckedChange = { on ->
                                        scope.launch {
                                            try { api.updateSshSetting(key, if (on) "yes" else "no"); loadConfig() } catch (e: Exception) { error = e.message ?: "更新失败" }
                                        }
                                    })
                                }
                            }
                            if (current.listenAddress.isNotEmpty()) {
                                Box(Modifier.fillMaxWidth().height(1.dp).background(MiuixTheme.colorScheme.dividerLine))
                                InfoRow("监听地址", current.listenAddress)
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }
            tab == "certs" -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                error?.let { item { ErrorBanner(it) } }
                notice?.let { item { NoticeBanner(it) } }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("共 ${certs.size} 个密钥", style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant), modifier = Modifier.weight(1f))
                        ActionButton(text = "新建密钥", onClick = { certDialog = true })
                    }
                }
                if (certs.isEmpty()) item { EmptyCard("还没有 SSH 密钥") }
                items(certs, key = { it.id }) { cert ->
                    MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MiuixIconBadge(icon = Icons.Rounded.Key, size = 38.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(cert.name, style = MiuixTheme.textStyles.headline1, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f, fill = false), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    if (cert.encryptionMode.isNotEmpty()) {
                                        Spacer(Modifier.width(6.dp))
                                        MiuixPill(cert.encryptionMode.uppercase(), MiuixTheme.colorScheme.primary)
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(listOf(cert.description, cert.createdAt).filter { it.isNotEmpty() }.joinToString(" · "), style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant), maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(Modifier.width(4.dp))
                            IconButton(
                                onClick = { editCert = cert },
                                modifier = Modifier.size(34.dp),
                                backgroundColor = MiuixTheme.colorScheme.secondaryContainer,
                                cornerRadius = 999.dp,
                                minWidth = 34.dp,
                                minHeight = 34.dp,
                            ) {
                                Icon(Icons.Rounded.Edit, "编辑", tint = MiuixTheme.colorScheme.onSurfaceContainerVariant, modifier = Modifier.size(17.dp))
                            }
                            Spacer(Modifier.width(2.dp))
                            IconButton(
                                onClick = { deleteCert = cert },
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
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                error?.let { item { ErrorBanner(it) } }
                notice?.let { item { NoticeBanner(it) } }
                item {
                    ChipRow(listOf("All" to "全部", "Success" to "成功", "Failed" to "失败"), logStatus) { logStatus = it }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("共 ${logs.size} 条登录日志", style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant), modifier = Modifier.weight(1f))
                        ActionButton(text = "导出", icon = Icons.Rounded.FileDownload, outlined = true, onClick = {
                            if (!hasLegacyStoragePermission(context)) {
                                exportPermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                            } else {
                                exportLogs()
                            }
                        })
                        ActionButton(text = "清理", outlined = true, danger = true, onClick = {
                            confirmClean = true
                        })
                    }
                }
                if (logs.isEmpty()) item { EmptyCard("暂无登录日志") }
                itemsIndexed(logs, key = { index, log -> "${log.date}|${log.user}|${log.address}|${log.port}|$index" }) { _, log ->
                    val logOk = log.status.equals("Success", ignoreCase = true)
                    val logFailed = log.status.equals("Failed", ignoreCase = true)
                    val color = if (logOk) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.error
                    MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(color.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (logOk) Icons.Rounded.Check else Icons.Rounded.Close,
                                    contentDescription = null,
                                    tint = color,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("${log.user}@${log.address}${if (log.port.isNotEmpty()) ":${log.port}" else ""}", style = MiuixTheme.textStyles.headline1, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Spacer(Modifier.width(6.dp))
                                    MiuixPill(
                                        when {
                                            logOk -> "成功"
                                            logFailed -> "失败"
                                            else -> log.status.ifEmpty { "未知" }
                                        },
                                        color,
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(listOf(log.date, log.authMode, log.area).filter { it.isNotEmpty() }.joinToString(" · "), style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (log.message.isNotEmpty()) Text(log.message, style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant), maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }

    var sshPortDraft by remember { mutableStateOf("") }
    var sshPortError by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(portDialog, info?.port) {
        if (portDialog) {
            sshPortDraft = info?.port.orEmpty()
            sshPortError = null
        }
    }
    MiuixDialog(
        show = portDialog && info != null,
        onDismissRequest = { portDialog = false },
        title = { Text("修改 SSH 端口") },
        text = {
            Column {
                MiuixTextField(value = sshPortDraft, onValueChange = { sshPortDraft = it }, label = "端口")
                sshPortError?.let { Spacer(Modifier.height(8.dp)); ErrorBanner(it) }
            }
        },
        confirmButton = {
            MiuixTextButton(onClick = {
                val valid = sshPortDraft.split(',').all { (it.trim().toIntOrNull() ?: 0) in 1..65535 } && sshPortDraft.isNotBlank()
                if (!valid) { sshPortError = "端口需为 1-65535 的数字"; return@MiuixTextButton }
                scope.launch {
                    try { api.updateSshSetting("Port", sshPortDraft.trim()); portDialog = false; loadConfig() } catch (e: Exception) { sshPortError = e.message ?: "更新失败" }
                }
            }) { Text("保存") }
        },
        dismissButton = { MiuixTextButton(onClick = { portDialog = false }) { Text("取消") } },
    )

    val rootLoginOptions = listOf("yes" to "允许 root 密码和密钥登录", "no" to "禁止 root 登录", "without-password" to "仅允许 root 使用密钥登录", "forced-commands-only" to "仅允许 root 执行指定命令")
    MiuixDialog(
        show = rootDialog && info != null,
        onDismissRequest = { rootDialog = false },
        title = { Text("Root 登录方式") },
        text = {
            Column {
                rootLoginOptions.forEach { (value, label) ->
                    MiuixTextButton(onClick = {
                        rootDialog = false
                        scope.launch {
                            try { api.updateSshSetting("PermitRootLogin", value); loadConfig() } catch (e: Exception) { error = e.message ?: "更新失败" }
                        }
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text(label, color = if (value == info?.permitRootLogin) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        },
        confirmButton = { MiuixTextButton(onClick = { rootDialog = false }) { Text("关闭") } },
    )

    var newCertName by remember { mutableStateOf("") }
    var newCertMode by remember { mutableStateOf("generate") }
    var newCertAlg by remember { mutableStateOf("ed25519") }
    var newCertPassPhrase by remember { mutableStateOf("") }
    var newCertPrivateKey by remember { mutableStateOf("") }
    var newCertPublicKey by remember { mutableStateOf("") }
    var newCertDescription by remember { mutableStateOf("") }
    var newCertError by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(certDialog) {
        if (certDialog) {
            newCertName = ""
            newCertMode = "generate"
            newCertAlg = "ed25519"
            newCertPassPhrase = ""
            newCertPrivateKey = ""
            newCertPublicKey = ""
            newCertDescription = ""
            newCertError = null
        }
    }
    MiuixDialog(
        show = certDialog,
        onDismissRequest = { certDialog = false },
        title = { Text("新建 SSH 密钥") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    MiuixTextField(value = newCertName, onValueChange = { newCertName = it }, label = "名称")
                    Spacer(Modifier.height(8.dp))
                    ChipRow(listOf("generate" to "生成", "input" to "导入"), newCertMode) { newCertMode = it }
                    if (newCertMode == "generate") {
                        Spacer(Modifier.height(8.dp))
                        Text("算法", style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant))
                        ChipRow(listOf("ed25519" to "ED25519", "ecdsa" to "ECDSA", "rsa" to "RSA", "dsa" to "DSA"), newCertAlg) { newCertAlg = it }
                        Spacer(Modifier.height(8.dp))
                        MiuixTextField(value = newCertPassPhrase, onValueChange = { newCertPassPhrase = it }, label = "私钥口令（可选）")
                    } else {
                        Spacer(Modifier.height(8.dp))
                        MiuixTextField(value = newCertPrivateKey, onValueChange = { newCertPrivateKey = it }, label = "私钥（PEM）", singleLine = false, minLines = 4)
                        Spacer(Modifier.height(8.dp))
                        MiuixTextField(value = newCertPublicKey, onValueChange = { newCertPublicKey = it }, label = "公钥", singleLine = false, minLines = 3)
                        Spacer(Modifier.height(8.dp))
                        MiuixTextField(value = newCertPassPhrase, onValueChange = { newCertPassPhrase = it }, label = "私钥口令（可选）")
                    }
                    Spacer(Modifier.height(8.dp))
                    MiuixTextField(value = newCertDescription, onValueChange = { newCertDescription = it }, label = "备注（可选）")
                    newCertError?.let { Spacer(Modifier.height(8.dp)); ErrorBanner(it) }
                }
            },
            confirmButton = {
                MiuixTextButton(onClick = {
                    if (newCertName.trim().isEmpty()) { newCertError = "名称不能为空"; return@MiuixTextButton }
                    if (newCertMode == "input" && (newCertPrivateKey.trim().isEmpty() || newCertPublicKey.trim().isEmpty())) {
                        newCertError = "导入密钥需要填写私钥和公钥"; return@MiuixTextButton
                    }
                    scope.launch {
                        try {
                            api.createSshCert(
                                name = newCertName.trim(),
                                mode = newCertMode,
                                encryptionMode = if (newCertMode == "generate") newCertAlg else "",
                                passPhrase = newCertPassPhrase,
                                privateKey = if (newCertMode == "input") newCertPrivateKey.trim() else "",
                                publicKey = if (newCertMode == "input") newCertPublicKey.trim() else "",
                                description = newCertDescription.trim(),
                            )
                            certDialog = false
                            loadCerts()
                        } catch (e: Exception) { newCertError = e.message ?: "保存失败" }
                    }
                }) { Text("保存") }
            },
        dismissButton = { MiuixTextButton(onClick = { certDialog = false }) { Text("取消") } },
    )

    fun decode64(value: String): String {
        if (value.isEmpty()) return ""
        return try { String(Base64.decode(value, Base64.DEFAULT), Charsets.UTF_8) } catch (_: Exception) { value }
    }
    val certBeingEdited = rememberLastNonNull(editCert)
    var editCertName by remember(certBeingEdited?.id) { mutableStateOf(certBeingEdited?.name.orEmpty()) }
    var editCertPrivateKey by remember(certBeingEdited?.id) { mutableStateOf(decode64(certBeingEdited?.privateKey.orEmpty())) }
    var editCertPublicKey by remember(certBeingEdited?.id) { mutableStateOf(decode64(certBeingEdited?.publicKey.orEmpty())) }
    var editCertPassPhrase by remember(certBeingEdited?.id) {
        mutableStateOf(decode64(certBeingEdited?.passPhrase.orEmpty()).let { if (it == "<UN-SET>") "" else it })
    }
    var editCertDescription by remember(certBeingEdited?.id) { mutableStateOf(certBeingEdited?.description.orEmpty()) }
    var editCertError by remember(certBeingEdited?.id) { mutableStateOf<String?>(null) }
    MiuixDialog(
        show = editCert != null,
        onDismissRequest = { editCert = null },
        title = { certBeingEdited?.let { Text("编辑密钥 · ${it.name}") } },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                MiuixTextField(value = editCertName, onValueChange = { editCertName = it }, label = "名称")
                Spacer(Modifier.height(8.dp))
                MiuixTextField(value = editCertPrivateKey, onValueChange = { editCertPrivateKey = it }, label = "私钥", singleLine = false, minLines = 4)
                Spacer(Modifier.height(8.dp))
                MiuixTextField(value = editCertPublicKey, onValueChange = { editCertPublicKey = it }, label = "公钥", singleLine = false, minLines = 3)
                Spacer(Modifier.height(8.dp))
                MiuixTextField(value = editCertPassPhrase, onValueChange = { editCertPassPhrase = it }, label = "私钥口令（可选）")
                Spacer(Modifier.height(8.dp))
                MiuixTextField(value = editCertDescription, onValueChange = { editCertDescription = it }, label = "备注（可选）")
                editCertError?.let { Spacer(Modifier.height(8.dp)); ErrorBanner(it) }
            }
        },
        confirmButton = {
            MiuixTextButton(onClick = {
                val cert = certBeingEdited ?: return@MiuixTextButton
                if (editCertName.trim().isEmpty() || editCertPrivateKey.trim().isEmpty() || editCertPublicKey.trim().isEmpty()) {
                    editCertError = "名称、私钥和公钥不能为空"; return@MiuixTextButton
                }
                scope.launch {
                    try {
                        api.updateSshCert(cert.id, editCertName.trim(), editCertPassPhrase, editCertPrivateKey.trim(), editCertPublicKey.trim(), editCertDescription.trim())
                        editCert = null
                        notice = "密钥已更新"
                        loadCerts()
                    } catch (e: Exception) { editCertError = e.message ?: "保存失败" }
                }
            }) { Text("保存") }
        },
        dismissButton = { MiuixTextButton(onClick = { editCert = null }) { Text("取消") } },
    )

    val certToDelete = rememberLastNonNull(deleteCert)
    MiuixDialog(
        show = deleteCert != null,
        onDismissRequest = { deleteCert = null },
        title = { Text("删除 SSH 密钥") },
        text = { certToDelete?.let { Text("确定删除密钥「${it.name}」吗？") } },
        confirmButton = {
            MiuixTextButton(onClick = {
                val cert = certToDelete ?: return@MiuixTextButton
                deleteCert = null
                scope.launch {
                    try { api.deleteSshCert(cert.id); loadCerts() } catch (e: Exception) { error = e.message ?: "删除失败" }
                }
            }) { Text("删除", color = MiuixTheme.colorScheme.error) }
        },
        dismissButton = { MiuixTextButton(onClick = { deleteCert = null }) { Text("取消") } },
    )

    MiuixDialog(
        show = confirmClean,
        onDismissRequest = { confirmClean = false },
        title = { Text("清理登录日志") },
        text = { Text("确定清理全部 SSH 登录日志吗？此操作不可恢复。") },
        confirmButton = {
            MiuixTextButton(onClick = {
                confirmClean = false
                scope.launch {
                    try { api.cleanSshLogs(); loadLogs() } catch (e: Exception) { error = e.message ?: "清理失败" }
                }
            }) { Text("清理", color = MiuixTheme.colorScheme.error) }
        },
        dismissButton = { MiuixTextButton(onClick = { confirmClean = false }) { Text("取消") } },
    )
}

@Composable
fun AccountScreen(api: PanelApi, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf("account") }
    var user by remember { mutableStateOf<UserAccount?>(null) }
    var groups by remember { mutableStateOf<List<GroupItem>>(emptyList()) }
    var groupType by remember { mutableStateOf("website") }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var editDialog by remember { mutableStateOf(false) }
    var addGroupDialog by remember { mutableStateOf(false) }
    var deleteGroupTarget by remember { mutableStateOf<GroupItem?>(null) }

    val gate = remember { LoadGate() }

    fun loadUser() {
        val token = gate.next()
        loading = true
        error = null
        scope.launch {
            try {
                val data = api.loadCurrentUser()
                if (!gate.isCurrent(token)) return@launch
                user = data
                loading = false
            } catch (e: Exception) {
                if (!gate.isCurrent(token)) return@launch
                error = e.message ?: "加载失败"
                loading = false
            }
        }
    }
    fun loadGroups() {
        val token = gate.next()
        val currentType = groupType
        loading = true
        error = null
        scope.launch {
            try {
                val data = api.loadGroups(currentType)
                if (!gate.isCurrent(token)) return@launch
                groups = data
                loading = false
            } catch (e: Exception) {
                if (!gate.isCurrent(token)) return@launch
                error = e.message ?: "加载失败"
                loading = false
            }
        }
    }

    LaunchedEffect(tab, groupType) { if (tab == "account") loadUser() else loadGroups() }

    Column(Modifier.fillMaxSize()) {
        HeaderRow("用户与权限", onBack, onRefresh = { if (tab == "account") loadUser() else loadGroups() })
        Column(Modifier.padding(horizontal = 16.dp)) {
            ChipRow(listOf("account" to "账号", "groups" to "分组"), tab) { tab = it }
        }
        Spacer(Modifier.height(8.dp))
        when {
            loading && (if (tab == "account") user == null else groups.isEmpty()) -> MiuixLoadingView()
            error != null && (if (tab == "account") user == null else groups.isEmpty()) -> MiuixErrorView(error ?: "加载失败", onRetry = { if (tab == "account") loadUser() else loadGroups() })
            tab == "account" -> {
                val current = user ?: return@Column
                Column(Modifier.padding(horizontal = 16.dp).verticalScroll(rememberScrollState())) {
                    MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(16.dp)) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MiuixIconBadge(icon = Icons.Rounded.PeopleAlt, size = 46.dp, gradient = true)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(current.name, style = MiuixTheme.textStyles.title4, fontWeight = FontWeight.SemiBold)
                                    Text("当前登录用户", style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant))
                                }
                                MiuixPill(current.role.ifEmpty { "用户" }, MiuixTheme.colorScheme.primary)
                            }
                            Spacer(Modifier.height(10.dp))
                            Box(Modifier.fillMaxWidth().height(1.dp).background(MiuixTheme.colorScheme.dividerLine))
                            Spacer(Modifier.height(4.dp))
                            InfoRow("两步验证", if (current.mfaStatus.contains("nable", true)) "已开启" else "未开启")
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    ActionButton(text = "修改用户名或密码", onClick = { editDialog = true }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "1Panel 社区版是单用户面板，多用户与角色权限属于专业版/企业版功能；分组用于给网站、脚本等资源归类。",
                        style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                    )
                    Spacer(Modifier.height(20.dp))
                }
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                error?.let { item { ErrorBanner(it) } }
                item {
                    ChipRow(
                        listOf("website" to "网站", "script" to "脚本", "command" to "命令", "host" to "主机", "cronjob" to "计划任务"),
                        groupType,
                    ) { groupType = it }
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${groups.size} 个分组", style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant), modifier = Modifier.weight(1f))
                        ActionButton(text = "新建", onClick = { addGroupDialog = true })
                    }
                }
                if (groups.isEmpty()) item { EmptyCard("这个类型还没有分组") }
                items(groups, key = { it.id }) { group ->
                    MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MiuixIconBadge(icon = Icons.Rounded.Apps, size = 38.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(group.name, style = MiuixTheme.textStyles.headline1, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (group.isDefault) {
                                    Spacer(Modifier.height(3.dp))
                                    MiuixPill("默认分组", MiuixTheme.colorScheme.primary)
                                }
                            }
                            Spacer(Modifier.width(4.dp))
                            IconButton(
                                onClick = { deleteGroupTarget = group },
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

    var accountName by remember { mutableStateOf("") }
    var accountOldPassword by remember { mutableStateOf("") }
    var accountNewPassword by remember { mutableStateOf("") }
    var accountError by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(editDialog, user?.name) {
        if (editDialog) {
            accountName = user?.name.orEmpty()
            accountOldPassword = ""
            accountNewPassword = ""
            accountError = null
        }
    }
    MiuixDialog(
        show = editDialog && user != null,
        onDismissRequest = { editDialog = false },
        title = { Text("修改账号") },
        text = {
            Column {
                MiuixTextField(value = accountName, onValueChange = { accountName = it }, label = "用户名")
                Spacer(Modifier.height(8.dp))
                MiuixTextField(value = accountOldPassword, onValueChange = { accountOldPassword = it }, label = "当前密码（改密码时必填）", visualTransformation = PasswordVisualTransformation())
                Spacer(Modifier.height(8.dp))
                MiuixTextField(value = accountNewPassword, onValueChange = { accountNewPassword = it }, label = "新密码（不改留空）", visualTransformation = PasswordVisualTransformation())
                accountError?.let { Spacer(Modifier.height(8.dp)); ErrorBanner(it) }
            }
        },
        confirmButton = {
            MiuixTextButton(onClick = {
                if (accountName.trim().isEmpty()) { accountError = "用户名不能为空"; return@MiuixTextButton }
                if (accountNewPassword.isNotEmpty() && accountNewPassword.length < 8) { accountError = "新密码至少 8 位"; return@MiuixTextButton }
                scope.launch {
                    try { api.updateCurrentUser(accountName.trim(), accountNewPassword, accountOldPassword); editDialog = false; loadUser() } catch (e: Exception) { accountError = e.message ?: "更新失败" }
                }
            }) { Text("保存") }
        },
        dismissButton = { MiuixTextButton(onClick = { editDialog = false }) { Text("取消") } },
    )

    var newGroupName by remember { mutableStateOf("") }
    var newGroupError by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(addGroupDialog) {
        if (addGroupDialog) {
            newGroupName = ""
            newGroupError = null
        }
    }
    MiuixDialog(
        show = addGroupDialog,
        onDismissRequest = { addGroupDialog = false },
        title = { Text("新建分组") },
        text = {
            Column {
                MiuixTextField(value = newGroupName, onValueChange = { newGroupName = it }, label = "分组名称")
                newGroupError?.let { Spacer(Modifier.height(8.dp)); ErrorBanner(it) }
            }
        },
        confirmButton = {
            MiuixTextButton(onClick = {
                if (newGroupName.trim().isEmpty()) { newGroupError = "名称不能为空"; return@MiuixTextButton }
                scope.launch {
                    try { api.createGroup(newGroupName.trim(), groupType); addGroupDialog = false; loadGroups() } catch (e: Exception) { newGroupError = e.message ?: "创建失败" }
                }
            }) { Text("创建") }
        },
        dismissButton = { MiuixTextButton(onClick = { addGroupDialog = false }) { Text("取消") } },
    )

    val groupToDelete = rememberLastNonNull(deleteGroupTarget)
    MiuixDialog(
        show = deleteGroupTarget != null,
        onDismissRequest = { deleteGroupTarget = null },
        title = { Text("删除分组") },
        text = { groupToDelete?.let { Text("确定删除分组「${it.name}」吗？") } },
        confirmButton = {
            MiuixTextButton(onClick = {
                val target = groupToDelete ?: return@MiuixTextButton
                deleteGroupTarget = null
                scope.launch {
                    try { api.deleteGroup(target.id); loadGroups() } catch (e: Exception) { error = e.message ?: "删除失败" }
                }
            }) { Text("删除", color = MiuixTheme.colorScheme.error) }
        },
        dismissButton = { MiuixTextButton(onClick = { deleteGroupTarget = null }) { Text("取消") } },
    )
}
