package com.panelpilot.android.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.panelpilot.android.data.UpdateInfo
import com.panelpilot.android.ui.AppViewModel
import com.panelpilot.android.ui.UpdateUiState
import com.panelpilot.android.ui.components.MiuixCard
import com.panelpilot.android.ui.components.MiuixDialog
import com.panelpilot.android.ui.components.MiuixIconBadge
import com.panelpilot.android.ui.components.MiuixSpinner
import com.panelpilot.android.ui.components.MiuixTextButton
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun UpdateBanner(
    info: UpdateInfo,
    downloading: Boolean,
    progress: Int,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MiuixCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp),
        padding = PaddingValues(12.dp),
        onClick = onOpen,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MiuixIconBadge(icon = Icons.Rounded.Refresh, size = 36.dp, gradient = true)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "发现新版本 v${info.versionName}",
                    style = MiuixTheme.textStyles.headline1,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (downloading) "正在下载 $progress%" else "点击查看并更新",
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                )
            }
            Text(
                text = "更新",
                style = MiuixTheme.textStyles.footnote1,
                color = MiuixTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun UpdateDialog(
    viewModel: AppViewModel,
    show: Boolean,
    onDismiss: () -> Unit,
) {
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val info = updateState.info
    MiuixDialog(
        show = show,
        // Downloading continues in the view model, so closing the dialog (including with
        // the system back gesture) is always safe; the banner keeps showing progress.
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (info != null) "发现新版本 v${info.versionName}" else "检查更新",
                style = MiuixTheme.textStyles.headline1,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                if (updateState.checking) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MiuixSpinner(size = 18.dp, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "正在检查更新…",
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        )
                    }
                } else {
                    updateState.error?.let { err ->
                        ErrorBanner(err)
                        if (info != null) Spacer(Modifier.height(10.dp))
                    }
                    if (info != null) {
                        Text(
                            text = "当前 v${viewModel.appVersionName()} → 新版本 v${info.versionName}",
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = info.notes.ifEmpty { "包含最新功能与修复" },
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        )
                        updateState.message?.let { msg ->
                            Spacer(Modifier.height(10.dp))
                            NoticeBanner(msg)
                        }
                        if (updateState.downloading) {
                            Spacer(Modifier.height(12.dp))
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                progress = updateState.progress / 100f,
                                height = 6.dp,
                                colors = ProgressIndicatorDefaults.progressIndicatorColors(
                                    foregroundColor = MiuixTheme.colorScheme.primary,
                                ),
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "正在下载 ${updateState.progress}%",
                                style = MiuixTheme.textStyles.footnote2,
                                color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                            )
                        }
                        if (updateState.downloadedFile != null) {
                            Spacer(Modifier.height(10.dp))
                            NoticeBanner("下载完成，点击下方「安装」完成更新")
                        }
                    } else if (updateState.error == null) {
                        Text(
                            text = updateState.message ?: "当前已是最新版本",
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (info != null) {
                MiuixTextButton(
                    enabled = !updateState.downloading && !updateState.checking,
                    onClick = {
                        if (updateState.downloadedFile != null) {
                            viewModel.installDownloadedUpdate()
                        } else {
                            viewModel.downloadUpdate()
                        }
                    },
                ) {
                    Text(
                        text = when {
                            updateState.downloading -> "下载中…"
                            updateState.downloadedFile != null -> "安装"
                            else -> "立即更新"
                        },
                        color = if (updateState.downloading) {
                            MiuixTheme.colorScheme.onSurfaceContainerVariant
                        } else {
                            MiuixTheme.colorScheme.primary
                        },
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        },
        dismissButton = {
            MiuixTextButton(onClick = onDismiss) {
                Text(
                    when {
                        updateState.downloading -> "后台下载"
                        info != null -> "稍后"
                        else -> "关闭"
                    },
                )
            }
        },
    )
}

