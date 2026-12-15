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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.panelpilot.android.ui.AppViewModel
import com.panelpilot.android.ui.components.MiuixCard
import com.panelpilot.android.ui.components.MiuixIconBadge
import com.panelpilot.android.ui.components.MiuixSpinner
import com.panelpilot.android.ui.components.MiuixTextField
import com.panelpilot.android.ui.components.MiuixTextButton
import androidx.compose.foundation.text.KeyboardOptions
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun SetupScreen(viewModel: AppViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.setupState.collectAsState()
    val updateState by viewModel.updateState.collectAsState()
    var showUpdateDialog by remember { mutableStateOf(false) }
    var url by remember { mutableStateOf("") }
    var apiKey by remember { mutableStateOf("") }
    var obscureKey by remember { mutableStateOf(true) }
    var showScanner by remember { mutableStateOf(false) }
    var scanError by remember { mutableStateOf<String?>(null) }

    if (showScanner) {
        QrScannerScreen(
            onBack = { showScanner = false },
            onScanned = { raw ->
                val config = parsePanelQr(raw)
                if (config != null) {
                    url = config.url
                    if (config.apiKey.isNotEmpty()) apiKey = config.apiKey
                    viewModel.clearSetupMessage()
                    scanError = null
                } else {
                    scanError = "无法识别二维码内容"
                }
                showScanner = false
            },
        )
        return
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(26.dp),
                        ambientColor = Color.Black.copy(alpha = 0.08f),
                        spotColor = Color.Black.copy(alpha = 0.08f),
                    )
            ) {
                MiuixIconBadge(
                    icon = Icons.Rounded.Dns,
                    size = 80.dp,
                    gradient = true,
                )
            }
            Spacer(Modifier.height(22.dp))
            Text(
                text = "PanelPilot",
                style = MiuixTheme.textStyles.title1,
            )
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(MiuixTheme.colorScheme.tertiaryContainer)
                    .padding(horizontal = 14.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "非官方 1Panel 管理客户端",
                    color = MiuixTheme.colorScheme.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(26.dp))

            MiuixCard(
                modifier = Modifier.fillMaxWidth(),
                padding = PaddingValues(20.dp),
                radius = 30.dp,
            ) {
                Column {
                    Button(
                        onClick = { showScanner = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        cornerRadius = 16.dp,
                        minHeight = 40.dp,
                        colors = ButtonDefaults.buttonColors(),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCodeScanner,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("扫码导入面板配置", fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(14.dp))
                    scanError?.let {
                        ErrorBanner(it)
                        Spacer(Modifier.height(10.dp))
                    }
                    MiuixTextField(
                        value = url,
                        onValueChange = {
                            url = it
                            viewModel.clearSetupMessage()
                        },
                        label = "面板地址",
                        placeholder = "http://1.2.3.4:12345",
                        leadingIcon = Icons.Rounded.Link,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    )
                    Spacer(Modifier.height(14.dp))
                    MiuixTextField(
                        value = apiKey,
                        onValueChange = {
                            apiKey = it
                            viewModel.clearSetupMessage()
                        },
                        label = "API Key",
                        placeholder = "在面板「API 接口」中生成",
                        leadingIcon = Icons.Rounded.Key,
                        visualTransformation = if (obscureKey) {
                            PasswordVisualTransformation()
                        } else {
                            VisualTransformation.None
                        },
                        trailingIcon = {
                            IconButton(onClick = { obscureKey = !obscureKey }) {
                                Icon(
                                    imageVector = if (obscureKey) {
                                        Icons.Rounded.Visibility
                                    } else {
                                        Icons.Rounded.VisibilityOff
                                    },
                                    contentDescription = null,
                                    tint = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                                )
                            }
                        },
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MiuixTheme.colorScheme.tertiaryContainer)
                            .padding(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MiuixTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "API Key 在 1Panel 左下角用户信息 → API 接口中生成并启用，同时把本机 IP 加入白名单（或临时填 0.0.0.0/0）。",
                            style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant).copy(
                                color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                                lineHeight = 18.sp,
                            ),
                        )
                    }
                    state.error?.let { error ->
                        Spacer(Modifier.height(14.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MiuixTheme.colorScheme.errorContainer)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = error,
                                color = MiuixTheme.colorScheme.onErrorContainer,
                                fontSize = 13.sp,
                            )
                        }
                    }
                    state.success?.let { success ->
                        Spacer(Modifier.height(14.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MiuixTheme.colorScheme.tertiaryContainer)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = success,
                                color = MiuixTheme.colorScheme.primary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = { viewModel.saveAndTest(url, apiKey) },
                        enabled = !state.loading,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        cornerRadius = 16.dp,
                        colors = ButtonDefaults.buttonColorsPrimary(),
                    ) {
                        if (state.loading) {
                            MiuixSpinner(
                                size = 18.dp,
                                color = Color.White,
                                strokeWidth = 2.dp,
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("正在验证…")
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Login,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "验证并保存",
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = "独立开源客户端，与 1Panel 官方无关，不使用其商标与代码。",
                style = MiuixTheme.textStyles.footnote1.copy(color = MiuixTheme.colorScheme.onSurfaceContainerVariant).copy(
                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant.copy(alpha = 0.75f),
                ),
            )
            Spacer(Modifier.height(12.dp))
            updateState.info?.let { info ->
                UpdateBanner(
                    info = info,
                    downloading = updateState.downloading,
                    progress = updateState.progress,
                    onOpen = { showUpdateDialog = true },
                )
            } ?: MiuixTextButton(
                onClick = {
                    showUpdateDialog = true
                    viewModel.checkUpdate()
                },
            ) {
                Text(
                    text = "检查更新 · v${viewModel.appVersionName()}",
                    color = MiuixTheme.colorScheme.primary,
                )
            }
        }
    }

    if (showUpdateDialog) {
        UpdateDialog(viewModel = viewModel, onDismiss = { showUpdateDialog = false })
    }
}
