package com.panelpilot.android.ui.screens

import com.panelpilot.android.ui.components.rememberLastNonNull
import com.panelpilot.android.ui.components.MiuixDialog
import com.panelpilot.android.ui.components.MiuixTextButton
import android.Manifest
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.automirrored.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.panelpilot.android.data.FileEntry
import com.panelpilot.android.data.PanelApi
import com.panelpilot.android.data.RecycleBinItem
import com.panelpilot.android.data.UploadPart
import com.panelpilot.android.data.clearRecycleBin
import com.panelpilot.android.data.createFile
import com.panelpilot.android.data.deleteFile
import com.panelpilot.android.data.downloadFileToDownloads
import com.panelpilot.android.data.hasLegacyStoragePermission
import com.panelpilot.android.data.loadFileContent
import com.panelpilot.android.data.loadFiles
import com.panelpilot.android.data.loadRecycleBin
import com.panelpilot.android.data.loadRecycleStatus
import com.panelpilot.android.data.renameFile
import com.panelpilot.android.data.restoreRecycleItem
import com.panelpilot.android.data.saveFileContent
import com.panelpilot.android.ui.components.LocalBottomBarClearance
import com.panelpilot.android.ui.components.MiuixCard
import com.panelpilot.android.ui.components.MiuixErrorView
import com.panelpilot.android.ui.components.MiuixIconBadge
import com.panelpilot.android.ui.components.MiuixLoadingView
import com.panelpilot.android.ui.components.MiuixSpinner
import com.panelpilot.android.ui.components.MiuixPill
import com.panelpilot.android.ui.components.MiuixTextField
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.theme.MiuixTheme

private fun fileIcon(entry: FileEntry): ImageVector {
    if (entry.isDir) return Icons.Rounded.Folder
    return when (entry.extension.lowercase()) {
        "jpg", "jpeg", "png", "gif", "webp", "svg" -> Icons.Rounded.Image
        "zip", "tar", "gz", "7z", "rar" -> Icons.Rounded.Archive
        "txt", "md", "conf", "json", "yaml", "yml", "log", "sh" -> Icons.Rounded.Description
        else -> Icons.AutoMirrored.Rounded.InsertDriveFile
    }
}

@Composable
fun FilesScreen(
    api: PanelApi,
    onDetailChanged: (Boolean) -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    var path by remember { mutableStateOf("/") }
    var items by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var keyword by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<FileEntry?>(null) }
    var showRecycle by remember { mutableStateOf(false) }
    var createDir by remember { mutableStateOf<Boolean?>(null) }
    var renameTarget by remember { mutableStateOf<FileEntry?>(null) }
    var deleteTarget by remember { mutableStateOf<FileEntry?>(null) }
    var actionLoading by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val loadToken = remember { intArrayOf(0) }
    var searchJob by remember { mutableStateOf<Job?>(null) }
    fun load(target: String = path, search: String = keyword) {
        val token = ++loadToken[0]
        loading = true
        error = null
        scope.launch {
            try {
                val listing = api.loadFiles(target, search)
                if (token != loadToken[0]) return@launch
                items = listing.items.sortedWith(compareBy<FileEntry> { !it.isDir }.thenBy { it.name.lowercase() })
                loading = false
            } catch (e: Exception) {
                if (token != loadToken[0]) return@launch
                error = e.message ?: "加载失败"
                loading = false
            }
        }
    }

    LaunchedEffect(Unit) { load() }
    // Hide the shell bars while the editor or recycle bin owns the whole page.
    LaunchedEffect(editing != null || showRecycle) {
        onDetailChanged(editing != null || showRecycle)
    }

    fun startDownload(entry: FileEntry) {
        actionLoading = true
        notice = null
        scope.launch {
            try {
                val saved = api.downloadFileToDownloads(
                    context, entry.path, entry.name, mimeFor(entry.name)
                )
                notice = "已保存到 $saved"
            } catch (e: Exception) {
                error = e.message ?: "下载失败"
            }
            actionLoading = false
        }
    }

    var pendingDownload by remember { mutableStateOf<FileEntry?>(null) }
    val storagePermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val target = pendingDownload
        pendingDownload = null
        if (target != null) {
            if (granted) startDownload(target) else error = "未授予存储权限，无法保存到 Download 目录"
        }
    }

    val uploadLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            actionLoading = true
            notice = null
            error = null
            scope.launch {
                try {
                    val files = withContext(Dispatchers.IO) {
                        uris.map { uri ->
                            val name = queryDisplayName(context, uri)
                            val size = queryDisplaySize(context, uri)
                            UploadPart(name, mimeFor(name), size) {
                                context.contentResolver.openInputStream(uri)
                            }
                        }
                    }
                    api.uploadFiles(path, files, overwrite = false)
                    notice = "已上传 ${files.size} 个文件到 $path"
                    actionLoading = false
                    load()
                } catch (e: Exception) {
                    error = e.message ?: "上传失败"
                    actionLoading = false
                }
            }
        }
    }


    fun parentPath(): String {
        if (path == "/" || path.isEmpty()) return "/"
        val idx = path.lastIndexOf('/')
        return if (idx <= 0) "/" else path.substring(0, idx)
    }

    fun joinPath(name: String): String = if (path == "/") "/$name" else "$path/$name"

    if (editing != null) {
        FileEditor(
            api = api,
            entry = editing!!,
            onBack = { editing = null; load() },
        )
        return
    }

    if (showRecycle) {
        RecycleBinView(api = api, onBack = { showRecycle = false; load() })
        return
    }

    val bottomClearance = LocalBottomBarClearance.current
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    if (path != "/") {
                        searchJob?.cancel()
                        path = parentPath()
                        keyword = ""
                        notice = null
                        load(path, "")
                    }
                }, enabled = path != "/") {
                    Icon(Icons.Rounded.ArrowUpward, contentDescription = "上一级", tint = MiuixTheme.colorScheme.onSurface)
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MiuixTheme.colorScheme.secondaryContainer,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Folder,
                            contentDescription = null,
                            tint = MiuixTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = path,
                            style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant).copy(fontFamily = FontFamily.Monospace),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                IconButton(onClick = { load() }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "刷新", tint = MiuixTheme.colorScheme.onSurface)
                }
            }
            Spacer(Modifier.height(8.dp))
            MiuixTextField(
                value = keyword,
                onValueChange = { newKeyword ->
                    keyword = newKeyword
                    searchJob?.cancel()
                    searchJob = scope.launch {
                        delay(300)
                        load(path, keyword)
                    }
                },
                placeholder = "在当前目录搜索",
                leadingIcon = Icons.Rounded.Search,
                trailingIcon = if (keyword.isNotEmpty()) {
                    {
                        IconButton(onClick = {
                            searchJob?.cancel()
                            keyword = ""
                            load(path, "")
                        }) {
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
            Spacer(Modifier.height(2.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MiuixTextButton(onClick = { uploadLauncher.launch("*/*") }) {
                    Icon(Icons.Rounded.UploadFile, null, tint = MiuixTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("上传", color = MiuixTheme.colorScheme.primary)
                }
                MiuixTextButton(onClick = { createDir = true }) {
                    Icon(Icons.Rounded.CreateNewFolder, null, tint = MiuixTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("文件夹", color = MiuixTheme.colorScheme.primary)
                }
                MiuixTextButton(onClick = { createDir = false }) {
                    Icon(Icons.AutoMirrored.Rounded.InsertDriveFile, null, tint = MiuixTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("文件", color = MiuixTheme.colorScheme.primary)
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = "${items.size} 项",
                    style = MiuixTheme.textStyles.footnote2,
                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                )
                Spacer(Modifier.width(6.dp))
                if (actionLoading) MiuixSpinner(size = 18.dp, strokeWidth = 2.dp)
                MiuixTextButton(onClick = { showRecycle = true }) {
                    Icon(Icons.Rounded.RestoreFromTrash, null, tint = MiuixTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("回收站", color = MiuixTheme.colorScheme.primary)
                }
            }
        }
        when {
            loading && items.isEmpty() -> MiuixLoadingView("正在读取目录…")
            error != null && items.isEmpty() -> MiuixErrorView(error ?: "加载失败", onRetry = { load() })
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = maxOf(2.dp, bottomClearance)),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                error?.let { item { ErrorBanner(it) } }
                notice?.let { item { NoticeBanner(it) } }
                if (items.isEmpty()) {
                    item { EmptyCard("目录为空") }
                } else {
                    items(items, key = { it.path }) { entry ->
                        MiuixCard(
                            modifier = Modifier.fillMaxWidth(),
                            padding = PaddingValues(10.dp),
                            onClick = {
                                if (entry.isDir) {
                                    searchJob?.cancel()
                                    path = entry.path
                                    keyword = ""
                                    notice = null
                                    load(entry.path, "")
                                } else {
                                    editing = entry
                                }
                            },
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MiuixIconBadge(icon = fileIcon(entry), size = 34.dp)
                                Spacer(Modifier.width(9.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = entry.name,
                                        style = MiuixTheme.textStyles.body1.copy(fontWeight = FontWeight.Medium),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (!entry.isDir) {
                                        Text(
                                            text = listOf(fmtBytes(entry.size), entry.mode).filter { it.isNotEmpty() }.joinToString(" · "),
                                            style = MiuixTheme.textStyles.footnote2.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                                        )
                                    }
                                }
                                Spacer(Modifier.width(4.dp))
                                if (!entry.isDir) {
                                    IconButton(
                                        onClick = {
                                            if (!hasLegacyStoragePermission(context)) {
                                                pendingDownload = entry
                                                storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                                            } else {
                                                startDownload(entry)
                                            }
                                        },
                                        modifier = Modifier.size(32.dp),
                                        backgroundColor = MiuixTheme.colorScheme.tertiaryContainer,
                                        cornerRadius = 999.dp,
                                        minWidth = 32.dp,
                                        minHeight = 32.dp,
                                    ) {
                                        Icon(Icons.Rounded.Download, contentDescription = "下载", tint = MiuixTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                    }
                                    Spacer(Modifier.width(1.dp))
                                }
                                IconButton(
                                    onClick = { renameTarget = entry },
                                    modifier = Modifier.size(32.dp),
                                    backgroundColor = MiuixTheme.colorScheme.secondaryContainer,
                                    cornerRadius = 999.dp,
                                    minWidth = 32.dp,
                                    minHeight = 32.dp,
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "重命名", tint = MiuixTheme.colorScheme.onSurfaceContainerVariant, modifier = Modifier.size(16.dp))
                                }
                                Spacer(Modifier.width(1.dp))
                                IconButton(
                                    onClick = { deleteTarget = entry },
                                    modifier = Modifier.size(32.dp),
                                    backgroundColor = MiuixTheme.colorScheme.errorContainer,
                                    cornerRadius = 999.dp,
                                    minWidth = 32.dp,
                                    minHeight = 32.dp,
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "删除", tint = MiuixTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val createDirEntry = rememberLastNonNull(createDir)
    NameDialog(
        show = createDir != null,
        title = if (createDirEntry == true) "新建文件夹" else "新建文件",
        initial = "",
        confirmText = "创建",
        onDismiss = { createDir = null },
        onConfirm = { name ->
            val isDir = createDirEntry ?: return@NameDialog
            createDir = null
            actionLoading = true
            scope.launch {
                try {
                    api.createFile(joinPath(name), isDir)
                    actionLoading = false
                    load()
                } catch (e: Exception) {
                    error = e.message ?: "创建失败"
                    actionLoading = false
                }
            }
        },
    )

    val entryToRename = rememberLastNonNull(renameTarget)
    NameDialog(
        show = renameTarget != null,
        title = "重命名",
        initial = entryToRename?.name.orEmpty(),
        confirmText = "保存",
        onDismiss = { renameTarget = null },
        onConfirm = { name ->
            val target = entryToRename ?: return@NameDialog
            renameTarget = null
            actionLoading = true
            scope.launch {
                try {
                    api.renameFile(target.path, joinPath(name))
                    actionLoading = false
                    load()
                } catch (e: Exception) {
                    error = e.message ?: "重命名失败"
                    actionLoading = false
                }
            }
        },
    )

    val deleteFileTarget = rememberLastNonNull(deleteTarget)
    MiuixDialog(
        show = deleteTarget != null,
        onDismissRequest = { deleteTarget = null },
        title = { Text("删除") },
        text = {
            deleteFileTarget?.let { target ->
                Text("确定删除「${target.name}」吗？${if (target.isDir) "\n文件夹内的内容会一起删除。" else ""}")
            }
        },
        confirmButton = {
            MiuixTextButton(onClick = {
                val target = deleteFileTarget ?: return@MiuixTextButton
                deleteTarget = null
                actionLoading = true
                scope.launch {
                    try {
                        api.deleteFile(target.path, target.isDir)
                        actionLoading = false
                        load()
                    } catch (e: Exception) {
                        error = e.message ?: "删除失败"
                        actionLoading = false
                    }
                }
            }) { Text("删除", color = MiuixTheme.colorScheme.error) }
        },
        dismissButton = { MiuixTextButton(onClick = { deleteTarget = null }) { Text("取消") } },
    )
}

@Composable
private fun NameDialog(
    show: Boolean,
    title: String,
    initial: String,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var value by remember { mutableStateOf(initial) }
    LaunchedEffect(show, initial) {
        if (show) value = initial
    }
    MiuixDialog(
        show = show,
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            MiuixTextField(value = value, onValueChange = { value = it }, label = "名称")
        },
        confirmButton = {
            MiuixTextButton(onClick = { if (value.trim().isNotEmpty()) onConfirm(value.trim()) }) {
                Text(confirmText)
            }
        },
        dismissButton = { MiuixTextButton(onClick = onDismiss) { Text("取消") } },
    )
}

@Composable
private fun FileEditor(api: PanelApi, entry: FileEntry, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var content by remember { mutableStateOf("") }
    var original by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var loaded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    val dirty = loaded && content != original

    LaunchedEffect(entry.path) {
        loading = true
        try {
            val file = api.loadFileContent(entry.path)
            content = file.content
            original = file.content
            loaded = true
            error = null
            notice = null
            loading = false
        } catch (e: Exception) {
            error = e.message ?: "无法以文本方式打开"
            loading = false
        }
    }

    BackHandler(enabled = loading || saving) { /* ignore back while busy */ }
    BackHandler(enabled = !loading && !saving && dirty) { showDiscardDialog = true }
    BackHandler(enabled = !loading && !saving && !dirty) { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { if (dirty) showDiscardDialog = true else onBack() }) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回", tint = MiuixTheme.colorScheme.onSurface)
            }
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = entry.name,
                        style = MiuixTheme.textStyles.headline1,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (dirty) {
                        Spacer(Modifier.width(6.dp))
                        MiuixPill("未保存", MiuixTheme.colorScheme.error)
                    }
                }
                Text(entry.path, style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(
                enabled = !loading && !saving && dirty,
                onClick = {
                    val snapshot = content
                    saving = true
                    error = null
                    notice = null
                    scope.launch {
                        try {
                            api.saveFileContent(entry.path, snapshot)
                            original = snapshot
                            notice = "已保存 ${entry.name}"
                        } catch (e: Exception) {
                            error = e.message ?: "保存失败"
                        }
                        saving = false
                    }
                },
            ) {
                if (saving) {
                    MiuixSpinner(size = 18.dp, strokeWidth = 2.dp)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Save,
                        contentDescription = "保存",
                        tint = if (dirty) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurfaceContainerVariant.copy(alpha = 0.4f),
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        when {
            loading -> MiuixLoadingView("正在打开文件…")
            !loaded -> MiuixErrorView(error ?: "无法打开")
            else -> Column(Modifier.fillMaxSize()) {
                error?.let {
                    ErrorBanner(it)
                    Spacer(Modifier.height(8.dp))
                }
                notice?.let {
                    NoticeBanner(it)
                    Spacer(Modifier.height(8.dp))
                }
                MiuixCard(modifier = Modifier.fillMaxSize(), padding = PaddingValues(10.dp)) {
                    MiuixTextField(
                        value = content,
                        onValueChange = {
                            content = it
                            error = null
                            notice = null
                        },
                        modifier = Modifier.fillMaxSize(),
                        singleLine = false,
                        minLines = 12,
                        textStyle = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant).copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                        ),
                    )
                }
            }
        }
    }

    MiuixDialog(
        show = showDiscardDialog,
        onDismissRequest = { showDiscardDialog = false },
        title = { Text("放弃未保存的修改？") },
        text = { Text("「${entry.name}」还有修改尚未保存，返回后这些修改会丢失。") },
        confirmButton = {
            MiuixTextButton(onClick = {
                showDiscardDialog = false
                onBack()
            }) { Text("放弃", color = MiuixTheme.colorScheme.error) }
        },
        dismissButton = { MiuixTextButton(onClick = { showDiscardDialog = false }) { Text("继续编辑") } },
    )
}

@Composable
private fun RecycleBinView(api: PanelApi, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf("") }
    var items by remember { mutableStateOf<List<RecycleBinItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var confirmClear by remember { mutableStateOf(false) }
    val gate = remember { LoadGate() }

    BackHandler { onBack() }

    fun load() {
        val token = gate.next()
        loading = true
        error = null
        scope.launch {
            try {
                val nextStatus = api.loadRecycleStatus()
                val nextItems = api.loadRecycleBin()
                if (!gate.isCurrent(token)) return@launch
                status = nextStatus
                items = nextItems
                loading = false
            } catch (e: Exception) {
                if (!gate.isCurrent(token)) return@launch
                error = e.message ?: "加载失败"
                loading = false
            }
        }
    }

    LaunchedEffect(Unit) { load() }

    val enabled = status.equals("enable", true) || status.equals("enabled", true)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回", tint = MiuixTheme.colorScheme.onSurface)
            }
            Text("回收站", style = MiuixTheme.textStyles.headline1, modifier = Modifier.weight(1f))
            if (items.isNotEmpty()) {
                MiuixTextButton(onClick = { confirmClear = true }) {
                    Text("清空", color = MiuixTheme.colorScheme.error)
                }
            }
            IconButton(onClick = { load() }) {
                Icon(Icons.Rounded.Refresh, contentDescription = "刷新", tint = MiuixTheme.colorScheme.onSurface)
            }
        }
        Text(
            text = if (enabled) "回收站已开启，删除的文件会先进入这里" else "回收站未开启，需在面板设置中开启",
            style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
        )
        Spacer(Modifier.height(10.dp))
        when {
            loading && items.isEmpty() -> MiuixLoadingView()
            error != null && items.isEmpty() -> MiuixErrorView(error ?: "加载失败", onRetry = { load() })
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                error?.let { item { ErrorBanner(it) } }
                if (items.isEmpty()) item { EmptyCard("回收站为空") }
                items(items, key = { "${it.sourcePath}|${it.name}|${it.deleteTime}" }) { entry ->
                    MiuixCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MiuixIconBadge(
                                icon = if (entry.isDir) Icons.Rounded.Folder else Icons.Rounded.Description,
                                size = 38.dp,
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(entry.name, style = MiuixTheme.textStyles.headline1, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(entry.sourcePath, style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    listOf(fmtBytes(entry.size), entry.deleteTime).filter { it.isNotEmpty() }.joinToString(" · "),
                                    style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant),
                                )
                            }
                            IconButton(onClick = {
                                scope.launch {
                                    try {
                                        api.restoreRecycleItem(entry)
                                        load()
                                    } catch (e: Exception) {
                                        error = e.message ?: "还原失败"
                                    }
                                }
                            }) {
                                Icon(Icons.Rounded.RestoreFromTrash, contentDescription = "还原", tint = MiuixTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }

    MiuixDialog(
        show = confirmClear,
        onDismissRequest = { confirmClear = false },
        title = { Text("清空回收站") },
        text = { Text("确定永久删除回收站里的所有文件吗？此操作不可恢复。") },
        confirmButton = {
            MiuixTextButton(onClick = {
                confirmClear = false
                scope.launch {
                    try {
                        api.clearRecycleBin()
                        load()
                    } catch (e: Exception) {
                        error = e.message ?: "清空失败"
                    }
                }
            }) { Text("清空", color = MiuixTheme.colorScheme.error) }
        },
        dismissButton = { MiuixTextButton(onClick = { confirmClear = false }) { Text("取消") } },
    )
}


private fun queryDisplayName(context: Context, uri: Uri): String {
    var name = "upload.bin"
    try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) cursor.getString(index)?.let { if (it.isNotEmpty()) name = it }
            }
        }
    } catch (_: Exception) {
    }
    if (name == "upload.bin") {
        name = uri.lastPathSegment?.substringAfterLast('/') ?: name
    }
    return name
}

private fun queryDisplaySize(context: Context, uri: Uri): Long {
    try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (index >= 0 && !cursor.isNull(index)) {
                    val size = cursor.getLong(index)
                    if (size >= 0) return size
                }
            }
        }
    } catch (_: Exception) {
    }
    return -1L
}

private fun mimeFor(name: String): String = when (name.substringAfterLast('.', "").lowercase()) {
    "txt", "log", "md", "conf" -> "text/plain"
    "json" -> "application/json"
    "xml" -> "application/xml"
    "pdf" -> "application/pdf"
    "png" -> "image/png"
    "jpg", "jpeg" -> "image/jpeg"
    "gif" -> "image/gif"
    "webp" -> "image/webp"
    "zip" -> "application/zip"
    "gz" -> "application/gzip"
    "tar" -> "application/x-tar"
    "mp4" -> "video/mp4"
    "mp3" -> "audio/mpeg"
    else -> "application/octet-stream"
}
