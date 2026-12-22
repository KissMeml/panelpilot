package com.panelpilot.android.ui.screens

import com.panelpilot.android.ui.components.rememberLastNonNull
import com.panelpilot.android.ui.components.MiuixDialog
import com.panelpilot.android.ui.components.MiuixTextButton
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PeopleAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsSuggest
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Widgets
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.panelpilot.android.data.ConfigRepository
import com.panelpilot.android.data.PanelProfile
import com.panelpilot.android.data.ContainerItem
import com.panelpilot.android.data.DashboardData
import com.panelpilot.android.data.DiskData
import com.panelpilot.android.ui.AppViewModel
import com.panelpilot.android.ui.components.MiuixCard
import com.panelpilot.android.ui.components.MiuixErrorView
import com.panelpilot.android.ui.components.MiuixGlassBottomBar
import com.panelpilot.android.ui.components.MiuixHeroCard
import com.panelpilot.android.ui.components.MiuixIconBadge
import com.panelpilot.android.ui.components.LocalBottomBarClearance
import com.panelpilot.android.ui.components.MiuixLoadingView
import com.panelpilot.android.ui.components.MiuixNavItem
import com.panelpilot.android.ui.components.MiuixPill
import com.panelpilot.android.ui.components.MiuixSectionTitle
import com.panelpilot.android.ui.components.MiuixTextField
import com.panelpilot.android.ui.components.MiuixSpinner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay

private val navItems = listOf(
    MiuixNavItem("概览", Icons.Rounded.GridView, Icons.Rounded.GridView),
    MiuixNavItem("网站", Icons.Rounded.Language, Icons.Rounded.Language),
    MiuixNavItem("容器", Icons.Rounded.Widgets, Icons.Rounded.Widgets),
    MiuixNavItem("文件", Icons.Rounded.Folder, Icons.Rounded.Folder),
    MiuixNavItem("更多", Icons.Rounded.MoreHoriz, Icons.Rounded.MoreHoriz),
)

@Composable
fun HomeScreen(viewModel: AppViewModel) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var tabDetailOpen by remember { mutableStateOf(false) }
    var showAddPanel by remember { mutableStateOf(false) }
    var editPanelTarget by remember { mutableStateOf<PanelProfile?>(null) }
    var openModule by remember { mutableStateOf<String?>(null) }
    var terminalRoute by remember { mutableStateOf<TerminalRoute?>(null) }
    val titles = listOf("概览", "网站", "容器", "文件", "更多")
    val config by viewModel.config.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val dashboardState by viewModel.dashboard.collectAsStateWithLifecycle()
    val containersState by viewModel.containers.collectAsStateWithLifecycle()
    var showUpdateDialog by remember { mutableStateOf(false) }
    val api = viewModel.apiOrNull

    if (api != null) {
        val route = terminalRoute
        if (route != null) {
            BackHandler { terminalRoute = null }
            TerminalScreen(
                api = api,
                title = route.title,
                path = route.path,
                query = route.query,
                onBack = { terminalRoute = null },
            )
            return
        }
        val module = openModule
        if (module != null) {
            BackHandler { openModule = null }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
            ) {
                when (module) {
                    "images" -> ImagesScreen(api, onBack = { openModule = null })
                    "apps" -> AppStoreScreen(api, onBack = { openModule = null })
                    "databases" -> DatabasesScreen(api, onBack = { openModule = null })
                    "monitor" -> MonitorScreen(api, onBack = { openModule = null })
                    "runtimes" -> RuntimesScreen(api, onBack = { openModule = null })
                    "supervisor" -> SupervisorScreen(api, onBack = { openModule = null })
                    "cronjobs" -> CronjobsScreen(api, onBack = { openModule = null })
                    "backups" -> BackupsScreen(api, onBack = { openModule = null })
                    "firewall" -> FirewallScreen(api, onBack = { openModule = null })
                    "ssh" -> SshConfigScreen(api, onBack = { openModule = null })
                    "hosts" -> HostsScreen(
                        api = api,
                        onBack = { openModule = null },
                        openTerminal = { host ->
                            terminalRoute = TerminalRoute(
                                title = "${host.name} · SSH",
                                path = "/api/v2/hosts/terminal/ssh",
                                query = mapOf("id" to host.id.toString()),
                            )
                        },
                    )
                    "account" -> AccountScreen(api, onBack = { openModule = null })
                    else -> openModule = null
                }
            }
            return
        }
    }

    if (showAddPanel || editPanelTarget != null) {
        val editing = editPanelTarget
        SetupScreen(
            viewModel = viewModel,
            profileId = editing?.id,
            initialName = editing?.name.orEmpty(),
            initialBaseUrl = editing?.baseUrl.orEmpty(),
            initialApiKey = editing?.apiKey.orEmpty(),
            onSaved = {
                showAddPanel = false
                editPanelTarget = null
                viewModel.clearSetupMessage()
            },
            onCancel = {
                showAddPanel = false
                editPanelTarget = null
                viewModel.clearSetupMessage()
            },
        )
        return
    }

    // On secondary tabs, system back returns to the overview tab first.
    BackHandler(enabled = selectedTab != 0 && !tabDetailOpen) {
        selectedTab = 0
    }

    val backdropLayer = rememberGraphicsLayer()
    // The floating bar overlays the scrolling content; pages reserve this extra bottom room.
    val barClearance = 84.dp
    val surfaceColor = MiuixTheme.colorScheme.surface

    CompositionLocalProvider(LocalBottomBarClearance provides barClearance) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        backdropLayer.record {
                            // Opaque base inside the recorded scene keeps the liquid-glass sample clean.
                            drawRect(surfaceColor)
                            this@drawWithContent.drawContent()
                        }
                        drawLayer(backdropLayer)
                    }
            ) {
                Scaffold(
                    containerColor = Color.Transparent,
                    topBar = {
                        if (!tabDetailOpen) {
                            SmallTopAppBar(
                                title = titles[selectedTab],
                                actions = {
                                    when (selectedTab) {
                                        0 -> {
                                            if (dashboardState.loading) {
                                                MiuixSpinner(size = 18.dp, strokeWidth = 2.dp)
                                                Spacer(Modifier.width(12.dp))
                                            } else {
                                                IconButton(onClick = { viewModel.loadDashboard() }) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Refresh,
                                                        contentDescription = "刷新",
                                                        tint = MiuixTheme.colorScheme.onSurface,
                                                    )
                                                }
                                            }
                                        }
                                        2 -> {
                                            if (containersState.loading) {
                                                MiuixSpinner(size = 18.dp, strokeWidth = 2.dp)
                                                Spacer(Modifier.width(12.dp))
                                            } else {
                                                IconButton(onClick = { viewModel.loadContainers() }) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Refresh,
                                                        contentDescription = "刷新",
                                                        tint = MiuixTheme.colorScheme.onSurface,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                },
                            )
                        }
                    },
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    ) {
                        updateState.info?.let { info ->
                            UpdateBanner(
                                info = info,
                                downloading = updateState.downloading,
                                progress = updateState.progress,
                                onOpen = { showUpdateDialog = true },
                            )
                        }
                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            when (selectedTab) {
                                0 -> OverviewScreen(viewModel)
                                1 -> if (api != null) {
                                    WebsitesScreen(api, onDetailChanged = { tabDetailOpen = it })
                                } else {
                                    MiuixLoadingView()
                                }
                                2 -> ContainersScreen(
                                    viewModel,
                                    onOpenImages = { openModule = "images" },
                                    onDetailChanged = { tabDetailOpen = it },
                                )
                                3 -> if (api != null) {
                                    FilesScreen(api, onDetailChanged = { tabDetailOpen = it })
                                } else {
                                    MiuixLoadingView()
                                }
                                4 -> MoreScreen(
                                    viewModel = viewModel,
                                    baseUrl = config?.baseUrl ?: "-",
                                    onOpenModule = { openModule = it },
                                    onAddPanel = {
                                        viewModel.clearSetupMessage()
                                        editPanelTarget = null
                                        showAddPanel = true
                                    },
                                    onEditPanel = { profile ->
                                        viewModel.clearSetupMessage()
                                        showAddPanel = false
                                        editPanelTarget = profile
                                    },
                                    onOpenUpdate = {
                                        showUpdateDialog = true
                                        viewModel.checkUpdate()
                                    },
                                    onOpenTerminal = {
                                        terminalRoute = TerminalRoute(
                                            title = "本机终端",
                                            path = "/api/v2/hosts/terminal/local",
                                            query = emptyMap(),
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = !tabDetailOpen,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(start = 24.dp, end = 24.dp, bottom = 8.dp),
                enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 2 },
                exit = fadeOut(tween(150)) + slideOutVertically(tween(180)) { it / 2 },
            ) {
                MiuixGlassBottomBar(
                    items = navItems,
                    selectedIndex = selectedTab,
                    onSelected = {
                        tabDetailOpen = false
                        selectedTab = it
                    },
                    backdropLayer = backdropLayer,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    UpdateDialog(
        viewModel = viewModel,
        show = showUpdateDialog,
        onDismiss = { showUpdateDialog = false },
    )
}

data class TerminalRoute(
    val title: String,
    val path: String,
    val query: Map<String, String>,
)

@Composable
private fun PlaceholderScreen(
    title: String,
    description: String,
    icon: ImageVector,
) {
    Box(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        MiuixCard(
            modifier = Modifier.fillMaxWidth(),
            padding = PaddingValues(24.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                MiuixIconBadge(icon = icon, size = 56.dp, gradient = true)
                Spacer(Modifier.height(14.dp))
                Text(title, style = MiuixTheme.textStyles.headline1)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = description,
                    style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                )
            }
        }
    }
}

@Composable
private fun OverviewScreen(viewModel: AppViewModel) {
    val state by viewModel.dashboard.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            // Refresh immediately on entering the screen or returning to foreground,
            // then keep polling every 5 seconds while the app stays resumed.
            viewModel.loadDashboard(silent = true)
            while (true) {
                delay(5000)
                viewModel.loadDashboard(silent = true)
            }
        }
    }

    when {
        state.data == null && state.loading -> MiuixLoadingView("正在读取面板信息…")
        state.data == null && state.error != null -> MiuixErrorView(
            message = state.error ?: "加载失败",
            onRetry = { viewModel.loadDashboard() },
        )
        state.data == null -> MiuixLoadingView("正在读取面板信息…")
        else -> {
            val data = state.data!!
            val bottomClearance = LocalBottomBarClearance.current
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = maxOf(28.dp, bottomClearance)),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                item {
                    HeroCard(data)
                    Spacer(Modifier.height(6.dp))
                    MiuixSectionTitle("实时状态")
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        StatCard(
                            modifier = Modifier.weight(1f),
                            title = "CPU",
                            value = fmtPercent(data.currentInfo.cpuUsedPercent),
                            subtitle = "${data.cpuCores} 核 · 负载 ${"%.2f".format(data.currentInfo.load1)}",
                            icon = Icons.Rounded.Memory,
                            progress = data.currentInfo.cpuUsedPercent / 100.0,
                            accent = if (data.currentInfo.cpuUsedPercent > 85) MiuixTheme.colorScheme.error else MiuixTheme.colorScheme.primary,
                        )
                        StatCard(
                            modifier = Modifier.weight(1f),
                            title = "内存",
                            value = fmtPercent(data.currentInfo.memoryUsedPercent),
                            subtitle = "${fmtBytes(data.currentInfo.memoryUsed)} / ${fmtBytes(data.currentInfo.memoryTotal)}",
                            icon = Icons.Rounded.Memory,
                            progress = data.currentInfo.memoryUsedPercent / 100.0,
                            accent = if (data.currentInfo.memoryUsedPercent > 85) MiuixTheme.colorScheme.error else MiuixTheme.colorScheme.primary,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        StatCard(
                            modifier = Modifier.weight(1f),
                            title = "交换分区",
                            value = fmtPercent(data.currentInfo.swapMemoryUsedPercent),
                            subtitle = "${fmtBytes(data.currentInfo.swapMemoryUsed)} / ${fmtBytes(data.currentInfo.swapMemoryTotal)}",
                            icon = Icons.Rounded.SwapHoriz,
                            progress = data.currentInfo.swapMemoryUsedPercent / 100.0,
                            accent = MiuixTheme.colorScheme.primary,
                        )
                        StatCard(
                            modifier = Modifier.weight(1f),
                            title = "运行时间",
                            value = data.currentInfo.timeSinceUptime.ifEmpty { fmtUptime(data.currentInfo.uptime) },
                            subtitle = "进程 ${data.currentInfo.procs}",
                            icon = Icons.Rounded.Schedule,
                            progress = null,
                            accent = MiuixTheme.colorScheme.primary,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    MiuixSectionTitle("资源计数")
                    MiuixCard(
                        modifier = Modifier.fillMaxWidth(),
                        padding = PaddingValues(horizontal = 8.dp, vertical = 16.dp),
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            MiniStat(Icons.Rounded.Language, "网站", data.websiteNumber, Modifier.weight(1f))
                            MiniStat(Icons.Rounded.Storage, "数据库", data.databaseNumber, Modifier.weight(1f))
                            MiniStat(Icons.Rounded.Schedule, "计划任务", data.cronjobNumber, Modifier.weight(1f))
                            MiniStat(Icons.Rounded.Apps, "应用", data.appInstalledNumber, Modifier.weight(1f))
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    MiuixSectionTitle("网络与磁盘 I/O")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        IoCard(
                            modifier = Modifier.weight(1f),
                            title = "网络",
                            rows = listOf(
                                "发送" to fmtBytes(data.currentInfo.netBytesSent),
                                "接收" to fmtBytes(data.currentInfo.netBytesRecv),
                            ),
                        )
                        IoCard(
                            modifier = Modifier.weight(1f),
                            title = "磁盘 I/O",
                            rows = listOf(
                                "读" to fmtBytes(data.currentInfo.ioReadBytes),
                                "写" to fmtBytes(data.currentInfo.ioWriteBytes),
                            ),
                        )
                    }
                    if (data.currentInfo.diskData.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        MiuixSectionTitle("磁盘")
                        MiuixCard(
                            modifier = Modifier.fillMaxWidth(),
                            padding = PaddingValues(16.dp),
                        ) {
                            Column {
                                data.currentInfo.diskData.forEachIndexed { index, disk ->
                                    if (index > 0) {
                                        Spacer(Modifier.height(14.dp))
                                    }
                                    DiskRow(disk)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "每 5 秒自动刷新",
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

@Composable
private fun HeroCard(data: DashboardData) {
    MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MiuixIconBadge(icon = Icons.Rounded.Dns, size = 48.dp, gradient = true)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = data.hostname.ifEmpty { "面板主机" },
                    style = MiuixTheme.textStyles.title4,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = listOf(
                        data.prettyDistro,
                        if (data.kernelVersion.isNotEmpty()) "Kernel ${data.kernelVersion}" else "",
                    ).filter { it.isNotEmpty() }.joinToString(" · "),
                    style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (data.ipV4Addr.isNotEmpty()) {
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MiuixTheme.colorScheme.secondaryContainer,
                ) {
                    Text(
                        text = data.ipV4Addr,
                        style = MiuixTheme.textStyles.footnote2,
                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    progress: Double?,
    accent: Color,
) {
    MiuixCard(
        modifier = modifier.height(132.dp),
        padding = PaddingValues(14.dp),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MiuixTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                style = MiuixTheme.textStyles.title3.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MiuixTheme.textStyles.footnote2,
                color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (progress != null) {
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    progress = progress.coerceIn(0.0, 1.0).toFloat(),
                    height = 6.dp,
                    colors = ProgressIndicatorDefaults.progressIndicatorColors(foregroundColor = accent),
                )
            }
        }
    }
}

@Composable
private fun MiniStat(icon: ImageVector, label: String, value: Int, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MiuixTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = value.toString(),
            style = MiuixTheme.textStyles.title3.copy(fontWeight = FontWeight.SemiBold),
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MiuixTheme.textStyles.footnote2,
            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
        )
    }
}

@Composable
private fun IoCard(modifier: Modifier = Modifier, title: String, rows: List<Pair<String, String>>) {
    MiuixCard(
        modifier = modifier,
        padding = PaddingValues(14.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MiuixIconBadge(
                    icon = if (title == "网络") Icons.Rounded.SwapHoriz else Icons.Rounded.Storage,
                    size = 28.dp,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MiuixTheme.textStyles.footnote1.copy(fontWeight = FontWeight.Medium, color = MiuixTheme.colorScheme.onSurfaceContainerVariant).copy(
                        color = MiuixTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                    ),
                )
            }
            Spacer(Modifier.height(10.dp))
            rows.forEach { (label, value) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(label, style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant))
                    Text(
                        value,
                        style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant).copy(
                            color = MiuixTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun DiskRow(disk: DiskData) {
    val danger = disk.usedPercent > 90
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Storage,
                contentDescription = null,
                tint = MiuixTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = disk.path.ifEmpty { disk.type },
                style = MiuixTheme.textStyles.body2.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.weight(1f),
            )
            Text(
                text = fmtPercent(disk.usedPercent),
                color = if (danger) MiuixTheme.colorScheme.error else MiuixTheme.colorScheme.primary,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(8.dp))
        val animatedDiskProgress by animateFloatAsState(
            targetValue = (disk.usedPercent / 100.0).coerceIn(0.0, 1.0).toFloat(),
            animationSpec = androidx.compose.animation.core.tween(600),
            label = "disk-progress",
        )
        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth(),
            progress = animatedDiskProgress,
            height = 8.dp,
            colors = ProgressIndicatorDefaults.progressIndicatorColors(
                foregroundColor = if (danger) MiuixTheme.colorScheme.error else MiuixTheme.colorScheme.primary,
            ),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${fmtBytes(disk.used)} / ${fmtBytes(disk.total)}",
            style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant).copy(fontSize = 11.5.sp),
        )
    }
}

@Composable
private fun ContainersScreen(
    viewModel: AppViewModel,
    onOpenImages: () -> Unit,
    onDetailChanged: (Boolean) -> Unit = {},
) {
    val state by viewModel.containers.collectAsStateWithLifecycle()
    var filter by rememberSaveable { mutableStateOf("all") }
    var containerKeyword by rememberSaveable { mutableStateOf("") }
    var logTarget by remember { mutableStateOf<ContainerItem?>(null) }
    val api = viewModel.apiOrNull
    val currentLog = logTarget
    LaunchedEffect(logTarget != null) { onDetailChanged(logTarget != null) }
    if (currentLog != null && api != null) {
        ContainerLogScreen(api = api, containerName = currentLog.name, onBack = { logTarget = null })
        return
    }

    when {
        state.items.isEmpty() && state.loading -> MiuixLoadingView("正在加载容器…")
        state.items.isEmpty() && state.error != null -> MiuixErrorView(
            message = state.error ?: "加载失败",
            onRetry = { viewModel.loadContainers() },
        )
        else -> {
            val filtered = state.items.filter { item ->
                val matchFilter = when (filter) {
                    "running" -> item.isRunning
                    "exited" -> item.state.equals("exited", ignoreCase = true)
                    else -> true
                }
                val matchKeyword = containerKeyword.isBlank() ||
                    item.name.contains(containerKeyword, true) ||
                    item.imageName.contains(containerKeyword, true) ||
                    item.ports.any { it.contains(containerKeyword, true) }
                matchFilter && matchKeyword
            }
            val bottomClearance = LocalBottomBarClearance.current
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = maxOf(28.dp, bottomClearance)),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val runningCount = state.items.count { it.isRunning }
                        Text(
                            text = "共 ${state.items.size} 个 · 运行中 $runningCount",
                            style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                            modifier = Modifier.weight(1f),
                        )
                        if (state.operating) {
                            MiuixSpinner(size = 18.dp, strokeWidth = 2.dp)
                        }
                        Spacer(Modifier.width(8.dp))
                        ActionButton(text = "镜像管理", outlined = true, onClick = onOpenImages)
                    }
                }
                item {
                    MiuixTextField(
                        value = containerKeyword,
                        onValueChange = { containerKeyword = it },
                        placeholder = "搜索容器名称 / 镜像",
                        leadingIcon = Icons.Rounded.Search,
                        trailingIcon = if (containerKeyword.isNotEmpty()) {
                            {
                                IconButton(onClick = { containerKeyword = "" }) {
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
                    ChipRow(
                        options = listOf("all" to "全部", "running" to "运行中", "exited" to "已停止"),
                        selected = filter,
                        onSelect = { filter = it },
                    )
                }
                state.error?.let { error ->
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MiuixTheme.colorScheme.errorContainer)
                                .padding(12.dp)
                        ) {
                            Text(error, color = MiuixTheme.colorScheme.onErrorContainer, fontSize = 12.sp)
                        }
                    }
                }
                if (filtered.isEmpty()) {
                    item {
                        MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(24.dp)) {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text(
                                    if (state.items.isEmpty()) "还没有容器" else if (containerKeyword.isNotBlank()) "没有找到匹配的容器" else "没有找到容器",
                                    style = MiuixTheme.textStyles.body2,
                                )
                            }
                        }
                    }
                } else {
                    items(filtered, key = { it.containerID.ifEmpty { it.name } }) { item ->
                        ContainerCard(
                            item = item,
                            operating = state.operating,
                            onStartStop = {
                                viewModel.operateContainer(
                                    item.name,
                                    if (item.isRunning) "stop" else "start",
                                )
                            },
                            onRestart = { viewModel.operateContainer(item.name, "restart") },
                            onOpenLog = { logTarget = item },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContainerCard(
    item: ContainerItem,
    operating: Boolean,
    onStartStop: () -> Unit,
    onRestart: () -> Unit,
    onOpenLog: () -> Unit,
) {
    val stateKey = item.state.lowercase()
    val stateColor = when (stateKey) {
        "running" -> MiuixTheme.colorScheme.primary
        "paused" -> MiuixTheme.colorScheme.onSurfaceContainerVariant
        "restarting", "created" -> MiuixTheme.colorScheme.primary
        else -> MiuixTheme.colorScheme.onSurfaceContainerVariant
    }
    val stateLabel = when (stateKey) {
        "running" -> "运行中"
        "exited" -> "已停止"
        "paused" -> "已暂停"
        "restarting" -> "重启中"
        "created" -> "已创建"
        else -> item.state.ifEmpty { "未知" }
    }
    MiuixCard(
        modifier = Modifier.fillMaxWidth(),
        padding = PaddingValues(12.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.Top) {
                MiuixIconBadge(icon = Icons.Rounded.Widgets, size = 40.dp)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MiuixTheme.textStyles.headline1,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = item.imageName,
                        style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (item.ports.isNotEmpty()) {
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = item.ports.joinToString(", "),
                            style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant).copy(color = MiuixTheme.colorScheme.primary),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                MiuixPill(text = stateLabel, color = stateColor)
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onStartStop,
                    enabled = !operating,
                    modifier = Modifier.height(34.dp),
                    cornerRadius = 16.dp,
                    minHeight = 34.dp,
                    colors = if (item.isRunning) ButtonDefaults.buttonColors() else ButtonDefaults.buttonColorsPrimary(),
                    insideMargin = PaddingValues(horizontal = 12.dp, vertical = 5.dp),
                ) {
                    Icon(
                        imageVector = if (item.isRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (item.isRunning) "停止" else "启动", fontSize = 12.5.sp)
                }
                Button(
                    onClick = onRestart,
                    enabled = !operating,
                    modifier = Modifier.height(34.dp),
                    cornerRadius = 16.dp,
                    minHeight = 34.dp,
                    colors = ButtonDefaults.buttonColors(),
                    insideMargin = PaddingValues(horizontal = 12.dp, vertical = 5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("重启", fontSize = 12.5.sp)
                }
                Button(
                    onClick = onOpenLog,
                    modifier = Modifier.height(34.dp),
                    cornerRadius = 16.dp,
                    minHeight = 34.dp,
                    colors = ButtonDefaults.buttonColors(),
                    insideMargin = PaddingValues(horizontal = 12.dp, vertical = 5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Terminal,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("日志", fontSize = 12.5.sp)
                }
            }
        }
    }
}

@Composable
private fun MoreScreen(
    viewModel: AppViewModel,
    baseUrl: String,
    onOpenModule: (String) -> Unit,
    onAddPanel: () -> Unit,
    onEditPanel: (PanelProfile) -> Unit,
    onOpenUpdate: () -> Unit,
    onOpenTerminal: () -> Unit,
) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    var deleteProfileTarget by remember { mutableStateOf<PanelProfile?>(null) }
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val groups = listOf(
        "常用" to listOf(
            Triple(Icons.Rounded.Apps, "应用商店", "浏览、安装和管理应用") to "apps",
            Triple(Icons.Rounded.Storage, "数据库", "MySQL / PostgreSQL 数据库管理") to "databases",
            Triple(Icons.Rounded.Memory, "运行环境", "PHP / Node / Java / Go / Python / .NET") to "runtimes",
            Triple(Icons.AutoMirrored.Rounded.ShowChart, "系统监控", "CPU、内存、网络、磁盘 I/O 曲线") to "monitor",
        ),
        "运维与安全" to listOf(
            Triple(Icons.Rounded.SettingsSuggest, "Supervisor 进程", "进程守护配置、启停与日志") to "supervisor",
            Triple(Icons.Rounded.Schedule, "计划任务", "Shell 脚本、启停、执行记录") to "cronjobs",
            Triple(Icons.Rounded.Backup, "备份管理", "备份账号与备份记录") to "backups",
            Triple(Icons.Rounded.Security, "防火墙", "状态开关与端口规则") to "firewall",
            Triple(Icons.Rounded.Terminal, "SSH 配置", "SSH 服务启停、端口与登录方式") to "ssh",
            Triple(Icons.Rounded.Dns, "主机 SSH", "保存主机、测试连接与 SSH 终端") to "hosts",
        ),
        "系统" to listOf(
            Triple(Icons.Rounded.PeopleAlt, "用户与权限", "当前账号、密码与资源分组") to "account",
        ),
    )

    val bottomClearance = LocalBottomBarClearance.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = maxOf(28.dp, bottomClearance)),
    ) {
        item {
            MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    com.panelpilot.android.ui.components.PanelPilotLogo(size = 46.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PanelPilot",
                            style = MiuixTheme.textStyles.title4,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "1Panel 移动管理台 · 原生 Android 版",
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        groups.forEach { (title, entries) ->
            item {
                MiuixSectionTitle(title)
                Spacer(Modifier.height(10.dp))
                MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(vertical = 6.dp)) {
                    Column {
                        entries.forEachIndexed { index, pair ->
                            if (index > 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 66.dp, end = 12.dp)
                                        .height(1.dp)
                                        .background(MiuixTheme.colorScheme.dividerLine.copy(alpha = 0.7f))
                                )
                            }
                            IconActionRow(pair.first.first, pair.first.second, pair.first.third) {
                                onOpenModule(pair.second)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
        }
        item {
            val profiles by viewModel.profiles.collectAsStateWithLifecycle()
            val activeId by viewModel.activeProfileId.collectAsStateWithLifecycle()
            MiuixSectionTitle("面板管理")
            Spacer(Modifier.height(10.dp))
            MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(vertical = 6.dp)) {
                Column {
                    profiles.forEachIndexed { index, profile ->
                        if (index > 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 66.dp, end = 12.dp)
                                    .height(1.dp)
                                    .background(MiuixTheme.colorScheme.dividerLine.copy(alpha = 0.7f))
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MiuixIconBadge(icon = Icons.Rounded.Dns, size = 38.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = profile.name.ifEmpty { ConfigRepository.defaultName(profile.baseUrl) },
                                    style = MiuixTheme.textStyles.headline1,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = profile.baseUrl,
                                    style = MiuixTheme.textStyles.footnote1,
                                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                            IconButton(
                                onClick = { onEditPanel(profile) },
                                modifier = Modifier.size(34.dp),
                                backgroundColor = MiuixTheme.colorScheme.secondaryContainer,
                                cornerRadius = 999.dp,
                                minWidth = 34.dp,
                                minHeight = 34.dp,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "编辑面板",
                                    tint = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                            if (profile.id == activeId) {
                                MiuixPill("当前", MiuixTheme.colorScheme.primary)
                            } else {
                                MiuixTextButton(onClick = { viewModel.switchProfile(profile.id) }) {
                                    Text("切换", color = MiuixTheme.colorScheme.primary)
                                }
                                if (profiles.size > 1) {
                                    Spacer(Modifier.width(4.dp))
                                    IconButton(
                                        onClick = { deleteProfileTarget = profile },
                                        modifier = Modifier.size(34.dp),
                                        backgroundColor = MiuixTheme.colorScheme.errorContainer,
                                        cornerRadius = 999.dp,
                                        minWidth = 34.dp,
                                        minHeight = 34.dp,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "删除面板",
                                            tint = MiuixTheme.colorScheme.error,
                                            modifier = Modifier.size(17.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 66.dp, end = 12.dp)
                            .height(1.dp)
                            .background(MiuixTheme.colorScheme.dividerLine.copy(alpha = 0.7f))
                    )
                    IconActionRow(Icons.Rounded.Add, "添加面板", "连接另一台服务器的 1Panel") {
                        onAddPanel()
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
        }
        item {
            MiuixSectionTitle("系统与设置")
            Spacer(Modifier.height(10.dp))
            MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(vertical = 6.dp)) {
                Column {
                    IconActionRow(Icons.Rounded.Code, "本机终端", "打开面板所在服务器的终端") {
                        onOpenTerminal()
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 66.dp, end = 12.dp)
                            .height(1.dp)
                            .background(MiuixTheme.colorScheme.dividerLine.copy(alpha = 0.7f))
                    )
                    val updateSubtitle = when {
                        updateState.downloading -> "正在下载更新 ${updateState.progress}%"
                        updateState.info != null -> "发现新版本 v${updateState.info?.versionName}"
                        else -> "当前版本 v${viewModel.appVersionName()}"
                    }
                    IconActionRow(Icons.Rounded.Refresh, "检查更新", updateSubtitle) {
                        onOpenUpdate()
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 66.dp, end = 12.dp)
                            .height(1.dp)
                            .background(MiuixTheme.colorScheme.dividerLine.copy(alpha = 0.7f))
                    )
                    IconActionRow(Icons.Rounded.Language, "官方网站", "kissmeml.github.io/panelpilot") {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://kissmeml.github.io/panelpilot/"))
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 66.dp, end = 12.dp)
                            .height(1.dp)
                            .background(MiuixTheme.colorScheme.dividerLine.copy(alpha = 0.7f))
                    )
                    Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Text("面板地址", style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant))
                        Spacer(Modifier.height(4.dp))
                        Text(baseUrl, style = MiuixTheme.textStyles.body2.copy(fontWeight = FontWeight.SemiBold))
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { showLogoutDialog = true },
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            cornerRadius = 16.dp,
                            minHeight = 36.dp,
                            colors = ButtonDefaults.buttonColors(
                                color = MiuixTheme.colorScheme.errorContainer,
                                contentColor = MiuixTheme.colorScheme.error,
                            ),
                        ) {
                            Text("清除配置并退出")
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = "PanelPilot ${viewModel.appVersionName()} · 独立开源项目，与 1Panel 官方无关",
                style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant).copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    val deleteProfile = rememberLastNonNull(deleteProfileTarget)
    MiuixDialog(
        show = deleteProfileTarget != null,
        onDismissRequest = { deleteProfileTarget = null },
        title = { Text("删除面板") },
        text = {
            deleteProfile?.let { target ->
                Text("确定删除面板「${target.name.ifEmpty { ConfigRepository.defaultName(target.baseUrl) }}」吗？\n保存的地址和 API Key 会从本机移除，不会影响服务器上的 1Panel。")
            }
        },
        confirmButton = {
            MiuixTextButton(onClick = {
                val target = deleteProfile ?: return@MiuixTextButton
                deleteProfileTarget = null
                viewModel.deleteProfile(target.id)
            }) { Text("删除", color = MiuixTheme.colorScheme.error) }
        },
        dismissButton = { MiuixTextButton(onClick = { deleteProfileTarget = null }) { Text("取消") } },
    )

    MiuixDialog(
        show = showLogoutDialog,
        onDismissRequest = { showLogoutDialog = false },
        title = { Text("清除配置") },
        text = { Text("将删除本机保存的面板地址和 API Key，确定继续吗？") },
        confirmButton = {
            MiuixTextButton(onClick = {
                showLogoutDialog = false
                viewModel.logout()
            }) { Text("清除", color = MiuixTheme.colorScheme.error) }
        },
        dismissButton = { MiuixTextButton(onClick = { showLogoutDialog = false }) { Text("取消") } },
    )
}
