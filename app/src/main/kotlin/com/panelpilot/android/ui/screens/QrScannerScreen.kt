package com.panelpilot.android.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

data class PanelQrConfig(val url: String, val apiKey: String = "")

private val qrJson = Json { ignoreUnknownKeys = true; isLenient = true }

fun parsePanelQr(raw: String): PanelQrConfig? {
    val text = raw.trim()
    if (text.isEmpty()) return null
    if (text.startsWith("{")) {
        val obj = runCatching { qrJson.parseToJsonElement(text).jsonObject }.getOrNull() ?: return null
        fun stringOf(vararg keys: String): String {
            for (key in keys) {
                val value = (obj[key] as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull
                if (!value.isNullOrBlank()) return value.trim()
            }
            return ""
        }
        val url = stringOf("url", "baseUrl", "baseURL", "panel", "panelUrl", "address")
        val key = stringOf("apiKey", "api_key", "key", "token", "secret")
        if (url.isNotEmpty()) return PanelQrConfig(url, key)
        return null
    }
    if (text.startsWith("panelpilot://", true) || text.startsWith("1panel://", true)) {
        val uri = runCatching { Uri.parse(text) }.getOrNull()
        val url = listOf("url", "baseUrl", "panel", "host").firstNotNullOfOrNull { uri?.getQueryParameter(it)?.takeIf(String::isNotBlank) }
        val key = listOf("apiKey", "api_key", "key", "token").firstNotNullOfOrNull { uri?.getQueryParameter(it)?.takeIf(String::isNotBlank) }.orEmpty()
        if (!url.isNullOrBlank()) return PanelQrConfig(url, key)
    }
    if (text.startsWith("http://", true) || text.startsWith("https://", true)) {
        val uri = runCatching { Uri.parse(text) }.getOrNull()
        val authority = uri?.authority.orEmpty()
        val key = listOf("apiKey", "api_key", "key", "token").firstNotNullOfOrNull {
            uri?.getQueryParameter(it)?.takeIf(String::isNotBlank)
        }.orEmpty()
        if (authority.isNotEmpty()) {
            val scheme = uri?.scheme?.takeIf { it.equals("https", true) || it.equals("http", true) } ?: "http"
            return PanelQrConfig("$scheme://$authority", key)
        }
        return PanelQrConfig(text, key)
    }
    if (text.contains("url=") || text.contains("apiKey=") || text.contains("key=")) {
        val uri = Uri.parse("panelpilot://import?$text")
        val url = uri.getQueryParameter("url")
        val key = listOf("apiKey", "api_key", "key", "token").firstNotNullOfOrNull {
            uri.getQueryParameter(it)?.takeIf(String::isNotBlank)
        }.orEmpty()
        if (!url.isNullOrBlank()) return PanelQrConfig(url, key)
    }
    if (text.startsWith("http", true) || (text.contains(".") || text.contains(":")) && !text.contains(" ")) {
        return PanelQrConfig(text)
    }
    return null
}

@Composable
fun QrScannerScreen(
    onBack: () -> Unit,
    onScanned: (String) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var permissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted
    }
    LaunchedEffect(Unit) {
        if (!permissionGranted) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    val previewView = remember {
        PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
    }
    val scannedOnce = remember { AtomicBoolean(false) }
    val mainHandler = remember { android.os.Handler(android.os.Looper.getMainLooper()) }
    var albumError by remember { mutableStateOf<String?>(null) }
    val albumLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            albumError = null
            kotlin.concurrent.thread(start = true) {
                try {
                    val image = InputImage.fromFilePath(context, uri)
                    val scanner = BarcodeScanning.getClient(
                        BarcodeScannerOptions.Builder()
                            .setBarcodeFormats(Barcode.FORMAT_QR_CODE, Barcode.FORMAT_AZTEC, Barcode.FORMAT_DATA_MATRIX)
                            .build()
                    )
                    scanner.process(image)
                        .addOnSuccessListener { barcodes ->
                            val value = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue
                            if (value != null) {
                                if (scannedOnce.compareAndSet(false, true)) {
                                    mainHandler.post { onScanned(value) }
                                }
                            } else {
                                mainHandler.post { albumError = "图片里没有识别到二维码" }
                            }
                        }
                        .addOnFailureListener {
                            mainHandler.post { albumError = "识别失败，请换一张图片" }
                        }
                        .addOnCompleteListener { scanner.close() }
                } catch (_: Exception) {
                    mainHandler.post { albumError = "无法读取所选图片" }
                }
            }
        }
    }

    DisposableEffect(permissionGranted) {
        if (!permissionGranted) {
            return@DisposableEffect onDispose { }
        }
        val providerFuture = ProcessCameraProvider.getInstance(context)
        val executor = Executors.newSingleThreadExecutor()
        val scanner = BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE, Barcode.FORMAT_AZTEC, Barcode.FORMAT_DATA_MATRIX)
                .build()
        )
        var cameraProvider: ProcessCameraProvider? = null
        providerFuture.addListener({
            try {
                val provider = providerFuture.get()
                cameraProvider = provider
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                analysis.setAnalyzer(executor) { imageProxy ->
                    if (scannedOnce.get()) {
                        imageProxy.close()
                        return@setAnalyzer
                    }
                    val mediaImage = imageProxy.image
                    if (mediaImage == null) {
                        imageProxy.close()
                        return@setAnalyzer
                    }
                    val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                    scanner.process(inputImage)
                        .addOnSuccessListener { barcodes ->
                            val value = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue
                            if (value != null && scannedOnce.compareAndSet(false, true)) {
                                mainHandler.post { onScanned(value) }
                            }
                        }
                        .addOnCompleteListener { imageProxy.close() }
                }
                provider.unbindAll()
                provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analysis,
                )
            } catch (_: Exception) {
                // 相机不可用或绑定失败
            }
        }, ContextCompat.getMainExecutor(context))
        onDispose {
            runCatching { cameraProvider?.unbindAll() }
            runCatching { scanner.close() }
            executor.shutdown()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (permissionGranted) {
            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(250.dp)
                    .border(2.dp, Color.White, RoundedCornerShape(24.dp))
            )
        } else {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "需要相机权限才能扫码",
                    color = Color.White,
                    style = MiuixTheme.textStyles.body1,
                )
                Spacer(Modifier.height(14.dp))
                ActionButton(
                    text = "授权相机",
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(Color.Black.copy(alpha = 0.45f))
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowBack,
                        contentDescription = "返回",
                        tint = Color.White,
                    )
                }
                Text(
                    text = "扫码导入配置",
                    color = Color.White,
                    style = MiuixTheme.textStyles.title4,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 36.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "对准面板地址 / API Key 二维码即可自动填充",
                color = Color.White.copy(alpha = 0.85f),
                style = MiuixTheme.textStyles.footnote1,
            )
            albumError?.let {
                Text(
                    text = it,
                    color = MiuixTheme.colorScheme.error,
                    style = MiuixTheme.textStyles.footnote2,
                )
            }
            ActionButton(
                text = "从相册选择二维码",
                icon = Icons.Rounded.Image,
                outlined = true,
                onClick = { albumLauncher.launch("image/*") },
            )
        }
    }
}
