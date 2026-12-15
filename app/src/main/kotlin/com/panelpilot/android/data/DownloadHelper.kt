package com.panelpilot.android.data

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun hasLegacyStoragePermission(context: Context): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) return true
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.WRITE_EXTERNAL_STORAGE,
    ) == PackageManager.PERMISSION_GRANTED
}

private fun sanitizeFileName(fileName: String): String {
    val base = fileName.replace('\\', '/').substringAfterLast('/').replace("\u0000", "").trim()
    return if (base.isEmpty() || base == "." || base == "..") "download.bin" else base
}

suspend fun saveBytesToDownloads(
    context: Context,
    fileName: String,
    bytes: ByteArray,
    mimeType: String = "application/octet-stream",
): String = withContext(Dispatchers.IO) {
    val safeName = sanitizeFileName(fileName)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, safeName)
            put(MediaStore.Downloads.MIME_TYPE, mimeType)
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: throw PanelApiException("无法写入下载目录")
        try {
            val out = resolver.openOutputStream(uri)
                ?: throw PanelApiException("无法写入下载目录")
            out.use { it.write(bytes) }
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } catch (e: Exception) {
            runCatching { resolver.delete(uri, null, null) }
            throw e
        }
        var savedName = safeName
        resolver.query(uri, arrayOf(MediaStore.Downloads.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) savedName = cursor.getString(0) ?: safeName
        }
        "Download/$savedName"
    } else {
        if (!hasLegacyStoragePermission(context)) {
            throw PanelApiException("需要存储权限才能保存到 Download 目录")
        }
        val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (!dir.exists() && !dir.mkdirs()) throw PanelApiException("无法创建下载目录")
        val dest = File(dir, safeName)
        dest.writeBytes(bytes)
        "Download/${dest.name}"
    }
}

suspend fun PanelApi.downloadFileToDownloads(
    context: Context,
    remotePath: String,
    fileName: String,
    mimeType: String = "application/octet-stream",
): String {
    val bytes = downloadRaw("/api/v2/files/download", mapOf("path" to remotePath))
    return saveBytesToDownloads(context, fileName, bytes, mimeType)
}
