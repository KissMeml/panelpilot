package com.panelpilot.android.data

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun saveBytesToDownloads(
    context: Context,
    fileName: String,
    bytes: ByteArray,
    mimeType: String = "application/octet-stream",
): String = withContext(Dispatchers.IO) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, mimeType)
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: throw PanelApiException("无法写入下载目录")
        resolver.openOutputStream(uri)?.use { it.write(bytes) }
            ?: throw PanelApiException("无法写入下载目录")
        values.clear()
        values.put(MediaStore.Downloads.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        var savedName = fileName
        resolver.query(uri, arrayOf(MediaStore.Downloads.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) savedName = cursor.getString(0) ?: fileName
        }
        "Download/$savedName"
    } else {
        val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (!dir.exists()) dir.mkdirs()
        val dest = File(dir, fileName)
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
