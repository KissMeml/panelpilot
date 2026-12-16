package com.panelpilot.android.data

import java.io.IOException
import java.io.InputStream
import java.net.SocketTimeoutException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.ResponseBody
import okhttp3.RequestBody.Companion.toRequestBody
import okio.BufferedSink
import okio.source

data class UploadPart(
    val name: String,
    val mimeType: String,
    val size: Long,
    val open: () -> InputStream?,
)

class PanelApi(val config: PanelConfig) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        explicitNulls = false
        coerceInputValues = true
    }

    private val client: OkHttpClient = sharedClient

    private fun authHeaders(): Map<String, String> {
        val timestamp = (System.currentTimeMillis() / 1000).toString()
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(config.apiKey.toByteArray(Charsets.UTF_8), "HmacSHA256"))
        val token = mac.doFinal("1panel:$timestamp".toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        return mapOf(
            "1Panel-Token" to token,
            "1Panel-Timestamp" to timestamp,
            "1Panel-Signature-Version" to "hmac-sha256",
            "Accept" to "application/json",
        )
    }

    private fun buildUrl(path: String, query: Map<String, String>? = null): String {
        val base = "${config.baseUrl}$path"
        if (query.isNullOrEmpty()) return base
        val urlBuilder = base.toHttpUrlOrNull()?.newBuilder() ?: return base
        query.forEach { (key, value) -> urlBuilder.addQueryParameter(key, value) }
        return urlBuilder.build().toString()
    }

    private fun parseResponse(body: String, statusCode: Int): JsonElement {
        val root = try {
            json.parseToJsonElement(body)
        } catch (e: Exception) {
            throw PanelApiException("面板返回了非 JSON 响应（HTTP $statusCode）", statusCode)
        }
        val obj = root as? JsonObject
            ?: throw PanelApiException("面板响应格式异常", statusCode)
        val code = obj["code"]?.jsonPrimitive?.contentOrNull?.toIntOrNull() ?: statusCode
        if (code == 200) {
            return obj["data"] ?: JsonObject(emptyMap())
        }
        val message = obj["message"]?.jsonPrimitive?.contentOrNull
        throw PanelApiException(
            if (message.isNullOrEmpty()) "请求失败（code $code）" else message,
            code,
        )
    }

    private fun describeError(e: Exception): PanelApiException {
        return when (e) {
            is PanelApiException -> e
            is SocketTimeoutException -> PanelApiException("请求超时，请检查面板地址和网络")
            is IOException -> PanelApiException("无法连接面板，请检查地址、端口和网络")
            else -> PanelApiException("请求出错：${e.message ?: e.javaClass.simpleName}")
        }
    }

    suspend fun get(path: String, query: Map<String, String>? = null): JsonElement =
        withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder()
                    .url(buildUrl(path, query))
                    .apply { authHeaders().forEach { (k, v) -> header(k, v) } }
                    .get()
                    .build()
                client.newCall(request).execute().use { response ->
                    parseResponse(response.body?.string().orEmpty(), response.code)
                }
            } catch (e: Exception) {
                throw describeError(e)
            }
        }

    suspend fun post(path: String, body: JsonObject? = null): JsonElement =
        withContext(Dispatchers.IO) {
            try {
                val payload = (body ?: buildJsonObject { }).toString()
                val request = Request.Builder()
                    .url(buildUrl(path))
                    .apply { authHeaders().forEach { (k, v) -> header(k, v) } }
                    .post(payload.toRequestBody("application/json".toMediaType()))
                    .build()
                client.newCall(request).execute().use { response ->
                    parseResponse(response.body?.string().orEmpty(), response.code)
                }
            } catch (e: Exception) {
                throw describeError(e)
            }
        }

    suspend fun loadDashboard(): DashboardData {
        val base = get("/api/v2/dashboard/base/all/all")
        val obj = base.jsonObject
        val merged = if (obj["currentInfo"] == null) {
            val current = get("/api/v2/dashboard/current/all/all")
            buildJsonObject {
                obj.forEach { (k, v) -> put(k, v) }
                put("currentInfo", current)
            }
        } else {
            obj
        }
        return json.decodeFromJsonElement(DashboardData.serializer(), merged)
    }

    suspend fun loadContainers(
        name: String = "",
        state: String = "all",
        page: Int = 1,
        pageSize: Int = 100,
    ): List<ContainerItem> {
        val data = post(
            "/api/v2/containers/search",
            buildJsonObject {
                put("page", page)
                put("pageSize", pageSize)
                put("name", name)
                put("state", state)
                put("orderBy", "name")
                put("order", "null")
                put("filters", "")
                put("excludeAppStore", false)
            }
        )
        val items = data.jsonObject["items"]?.jsonArray ?: return emptyList()
        return items.map {
            json.decodeFromJsonElement(ContainerItem.serializer(), it)
        }
    }

    suspend fun operateContainer(names: List<String>, operation: String) {
        post(
            "/api/v2/containers/operate",
            buildJsonObject {
                put("names", buildJsonArray { names.forEach { add(JsonPrimitive(it)) } })
                put("operation", operation)
            }
        )
    }

    fun authHeaderMap(): Map<String, String> = authHeaders()

    suspend fun loadAppIcon(appKey: String): ByteArray? = withContext(Dispatchers.IO) {
        if (appKey.isBlank()) return@withContext null
        try {
            val encoded = URLEncoder.encode(appKey, "UTF-8")
            val request = Request.Builder()
                .url(buildUrl("/api/v2/apps/icon/$encoded"))
                .apply { authHeaders().forEach { (k, v) -> header(k, v) } }
                .header("Accept", "image/*")
                .get()
                .build()
            iconClient.newCall(request).execute().use { response ->
                when {
                    response.isRedirect -> {
                        val location = response.header("Location").orEmpty()
                        if (location.isBlank()) return@use null
                        // 1Panel may redirect to the store CDN. Never forward auth headers there,
                        // and resolve relative Location values against the original request URL.
                        val target = response.request.url.resolve(location) ?: return@use null
                        if (target.scheme != "http" && target.scheme != "https") return@use null
                        val iconRequest = Request.Builder().url(target).header("Accept", "image/*").get().build()
                        sharedClient.newCall(iconRequest).execute().use { iconResponse ->
                            if (iconResponse.isSuccessful) iconResponse.body?.let { boundedBytes(it) } else null
                        }
                    }
                    response.isSuccessful -> response.body?.let { boundedBytes(it) }
                    else -> null
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun boundedBytes(body: ResponseBody): ByteArray? {
        val bytes = body.bytes()
        return if (bytes.isEmpty() || bytes.size > MAX_ICON_BYTES) null else bytes
    }

    fun logStreamRequest(path: String, query: Map<String, String>): Request =
        Request.Builder()
            .url(buildUrl(path, query))
            .apply { authHeaders().forEach { (k, v) -> header(k, v) } }
            .header("Accept", "text/event-stream")
            .get()
            .build()

    fun webSocketUrl(path: String, query: Map<String, String> = emptyMap()): String {
        val base = "${config.wsBaseUrl}$path"
        if (query.isEmpty()) return base
        val params = query.entries.joinToString("&") {
            val key = URLEncoder.encode(it.key, "UTF-8")
            val value = URLEncoder.encode(it.value, "UTF-8")
            "$key=$value"
        }
        return "$base?$params"
    }

    suspend fun uploadFiles(
        targetDir: String,
        files: List<UploadPart>,
        overwrite: Boolean = false,
    ): JsonElement =
        withContext(Dispatchers.IO) {
            try {
                val builder = MultipartBody.Builder().setType(MultipartBody.FORM)
                builder.addFormDataPart("path", targetDir)
                builder.addFormDataPart("overwrite", overwrite.toString())
                files.forEach { part ->
                    val body = object : RequestBody() {
                        override fun contentType(): MediaType? = part.mimeType.toMediaTypeOrNull()
                        override fun contentLength(): Long = part.size
                        override fun writeTo(sink: BufferedSink) {
                            val stream = part.open() ?: throw IOException("无法读取 ${part.name}")
                            stream.use { input ->
                                sink.writeAll(input.source())
                            }
                        }
                    }
                    builder.addFormDataPart("file", part.name, body)
                }
                val request = Request.Builder()
                    .url(buildUrl("/api/v2/files/upload"))
                    .apply { authHeaders().forEach { (k, v) -> header(k, v) } }
                    .post(builder.build())
                    .build()
                client.newCall(request).execute().use { response ->
                    parseResponse(response.body?.string().orEmpty(), response.code)
                }
            } catch (e: Exception) {
                throw describeError(e)
            }
        }

    suspend fun downloadRaw(path: String, query: Map<String, String>? = null): ByteArray =
        withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder()
                    .url(buildUrl(path, query))
                    .apply { authHeaders().forEach { (k, v) -> header(k, v) } }
                    .get()
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw PanelApiException("下载失败（HTTP ${response.code}）", response.code)
                    }
                    response.body?.bytes() ?: ByteArray(0)
                }
            } catch (e: Exception) {
                throw describeError(e)
            }
        }

    companion object {
        private const val MAX_ICON_BYTES = 3 * 1024 * 1024

        private val iconClient: OkHttpClient by lazy {
            sharedClient.newBuilder()
                .followRedirects(false)
                .followSslRedirects(false)
                .build()
        }

        private val sharedClient: OkHttpClient by lazy {
            OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build()
        }
    }
}
