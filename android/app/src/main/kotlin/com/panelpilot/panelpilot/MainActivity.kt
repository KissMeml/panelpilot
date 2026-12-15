package com.panelpilot.panelpilot

import android.content.ContentValues
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel
import java.io.File

class MainActivity : FlutterActivity() {
    private val channelName = "com.panelpilot/downloads"

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, channelName)
            .setMethodCallHandler { call, result ->
                if (call.method != "saveToDownloads") {
                    result.notImplemented()
                    return@setMethodCallHandler
                }
                val tempPath = call.argument<String>("tempPath")
                val fileName = call.argument<String>("fileName")
                val mimeType = call.argument<String>("mimeType") ?: "application/octet-stream"
                if (tempPath.isNullOrEmpty() || fileName.isNullOrEmpty()) {
                    result.error("INVALID_ARGS", "missing tempPath or fileName", null)
                    return@setMethodCallHandler
                }
                try {
                    val source = File(tempPath)
                    if (!source.exists()) {
                        result.error("NO_FILE", "temp file not found", null)
                        return@setMethodCallHandler
                    }
                    val downloadDir = Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOWNLOADS
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val resolver = contentResolver
                        val values = ContentValues().apply {
                            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                            put(MediaStore.Downloads.MIME_TYPE, mimeType)
                            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                            put(MediaStore.Downloads.IS_PENDING, 1)
                        }
                        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                            ?: throw IllegalStateException("MediaStore insert failed")
                        resolver.openOutputStream(uri)?.use { output ->
                            source.inputStream().use { input -> input.copyTo(output) }
                        } ?: throw IllegalStateException("openOutputStream failed")
                        values.clear()
                        values.put(MediaStore.Downloads.IS_PENDING, 0)
                        resolver.update(uri, values, null, null)

                        var savedName = fileName
                        resolver.query(
                            uri,
                            arrayOf(MediaStore.Downloads.DISPLAY_NAME),
                            null,
                            null,
                            null
                        )?.use { cursor ->
                            if (cursor.moveToFirst()) {
                                savedName = cursor.getString(0) ?: fileName
                            }
                        }
                        try {
                            source.delete()
                        } catch (_: Exception) {
                        }
                        result.success(
                            mapOf(
                                "uri" to uri.toString(),
                                "name" to savedName,
                                "path" to File(downloadDir, savedName).absolutePath
                            )
                        )
                    } else {
                        if (!downloadDir.exists()) {
                            downloadDir.mkdirs()
                        }
                        val dest = File(downloadDir, fileName)
                        source.copyTo(dest, overwrite = true)
                        try {
                            source.delete()
                        } catch (_: Exception) {
                        }
                        result.success(
                            mapOf(
                                "uri" to "file://${dest.absolutePath}",
                                "name" to dest.name,
                                "path" to dest.absolutePath
                            )
                        )
                    }
                } catch (e: Exception) {
                    result.error("SAVE_FAILED", e.message ?: "save failed", null)
                }
            }
    }
}
