package com.panelpilot.android.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.panelpilot.android.data.PanelApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest

/**
 * Loads and caches 1Panel app-store icons.
 *
 * - Memory cache is a bounded LRU (so long browsing sessions do not leak bitmaps).
 * - Disk cache lives under `cacheDir/app-icons`, keyed by panel base URL + app key,
 *   so icons survive app restarts and work offline.
 * - Concurrent requests for the same key share a single network call.
 * - Icons are decoded downsampled to at most [MAX_ICON_PX] pixels.
 */
internal object AppIconLoader {
    private const val MAX_ICON_PX = 192
    private const val MAX_MEMORY_ENTRIES = 160

    private val memory = object : LinkedHashMap<String, ImageBitmap>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ImageBitmap>?): Boolean =
            size > MAX_MEMORY_ENTRIES
    }
    private val mutex = Mutex()
    private val inFlight = mutableMapOf<String, CompletableDeferred<ImageBitmap?>>()

    fun peek(baseUrl: String, appKey: String): ImageBitmap? {
        if (appKey.isBlank()) return null
        return synchronized(memory) { memory["$baseUrl|$appKey"] }
    }

    suspend fun load(api: PanelApi, appKey: String, cacheDir: File): ImageBitmap? {
        if (appKey.isBlank()) return null
        val baseUrl = api.config.baseUrl
        val cacheKey = "$baseUrl|$appKey"
        peek(baseUrl, appKey)?.let { return it }

        val deferred: CompletableDeferred<ImageBitmap?>
        var owner = false
        mutex.withLock {
            val existing = inFlight[cacheKey]
            if (existing != null) {
                deferred = existing
            } else {
                deferred = CompletableDeferred()
                inFlight[cacheKey] = deferred
                owner = true
            }
        }
        if (!owner) return deferred.await()

        try {
            val file = File(File(cacheDir, "app-icons"), diskName(cacheKey))
            var bytes = readDisk(file)
            var bitmap = bytes?.let { decode(it) }
            if (bitmap == null) {
                // Cache miss, or a corrupt entry that must be replaced by a fresh download.
                if (bytes != null) runCatching { file.delete() }
                bytes = api.loadAppIcon(appKey)
                if (bytes != null) {
                    saveDisk(file, bytes)
                    bitmap = decode(bytes)
                    if (bitmap == null) runCatching { file.delete() }
                }
            }
            if (bitmap != null) {
                synchronized(memory) { memory[cacheKey] = bitmap }
            }
            deferred.complete(bitmap)
            return bitmap
        } catch (e: CancellationException) {
            deferred.complete(null)
            throw e
        } catch (_: Exception) {
            deferred.complete(null)
            return null
        } finally {
            mutex.withLock { inFlight.remove(cacheKey) }
            if (!deferred.isCompleted) deferred.complete(null)
        }
    }

    private suspend fun readDisk(file: File): ByteArray? = withContext(Dispatchers.IO) {
        try {
            if (file.isFile) file.readBytes() else null
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun saveDisk(file: File, bytes: ByteArray) {
        withContext(Dispatchers.IO) {
            try {
                file.parentFile?.mkdirs()
                val tmp = File(file.parentFile, "${file.name}.tmp")
                tmp.writeBytes(bytes)
                if (!tmp.renameTo(file)) {
                    file.writeBytes(bytes)
                    tmp.delete()
                }
            } catch (_: Exception) {
                // Cache write failure is non-fatal.
            }
        }
    }

    private suspend fun decode(bytes: ByteArray): ImageBitmap? = withContext(Dispatchers.Default) {
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
            var sample = 1
            while (bounds.outWidth / sample > MAX_ICON_PX || bounds.outHeight / sample > MAX_ICON_PX) {
                sample *= 2
            }
            val options = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)?.asImageBitmap()
        }.getOrNull()
    }

    private fun diskName(cacheKey: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(cacheKey.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }.take(40) + ".img"
    }
}
