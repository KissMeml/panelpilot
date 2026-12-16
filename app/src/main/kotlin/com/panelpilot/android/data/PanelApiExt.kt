package com.panelpilot.android.data

import android.util.Base64
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.int
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put

private fun JsonObject.s(key: String): String = (this[key] as? JsonPrimitive)?.contentOrNull ?: ""
private fun JsonObject.i(key: String): Int = (this[key] as? JsonPrimitive)?.intOrNull ?: 0
private fun JsonObject.l(key: String): Long = (this[key] as? JsonPrimitive)?.longOrNull ?: 0L
private fun JsonObject.d(key: String): Double = (this[key] as? JsonPrimitive)?.doubleOrNull ?: 0.0
private fun JsonObject.b(key: String): Boolean = (this[key] as? JsonPrimitive)?.booleanOrNull ?: false
private fun JsonObject.o(key: String): JsonObject? = this[key] as? JsonObject
private fun JsonObject.arr(key: String): List<JsonObject> =
    (this[key] as? JsonArray)?.mapNotNull { it as? JsonObject } ?: emptyList()
private fun JsonObject.strList(key: String): List<String> =
    (this[key] as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull } ?: emptyList()
private fun JsonObject.items(): List<JsonObject> = arr("items")
private val apiJson = Json { ignoreUnknownKeys = true; isLenient = true }
private val secureRandom = java.security.SecureRandom()

fun randomPassword(length: Int = 16): String {
    val chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
    return (1..length).map { chars[secureRandom.nextInt(chars.length)] }.joinToString("")
}

private fun b64(value: String): String =
    Base64.encodeToString(value.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)

private fun isoUtc(millis: Long): String {
    val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
    fmt.timeZone = TimeZone.getTimeZone("UTC")
    return fmt.format(Date(millis))
}

private val isoDateRegex = Regex("""^(\d{4}-\d{2}-\d{2})[T ](\d{2}:\d{2}:\d{2})(?:\.\d+)?(Z|[+-]\d{2}:?\d{2})?$""")

private fun parseUtcDate(text: String): Long? {
    val match = isoDateRegex.matchEntire(text.trim()) ?: return null
    val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
    fmt.timeZone = TimeZone.getTimeZone("UTC")
    val base = try {
        fmt.parse("${match.groupValues[1]} ${match.groupValues[2]}")?.time
    } catch (_: Exception) {
        null
    } ?: return null
    val zone = match.groupValues[3]
    val offsetMs = if (zone.isEmpty() || zone == "Z") {
        0L
    } else {
        val sign = if (zone.startsWith("-")) -1 else 1
        val digits = zone.substring(1).replace(":", "")
        val hours = digits.take(2).toIntOrNull() ?: 0
        val minutes = digits.drop(2).toIntOrNull() ?: 0
        sign * (hours * 60 + minutes) * 60_000L
    }
    return base - offsetMs
}

// Websites
suspend fun PanelApi.loadWebsites(name: String = "", type: String = ""): List<WebsiteItem> {
    val data = post("/api/v2/websites/search", buildJsonObject {
        put("page", 1); put("pageSize", 200); put("name", name); put("type", type)
        put("orderBy", "createdAt"); put("order", "null"); put("websiteGroupId", 0)
    })
    return data.jsonObject.items().map {
        WebsiteItem(
            id = it.i("id"), primaryDomain = it.s("primaryDomain"), alias = it.s("alias"),
            type = it.s("type"), protocol = it.s("protocol"), status = it.s("status"),
            remark = it.s("remark"), sitePath = it.s("sitePath"), appName = it.s("appName"),
            runtimeName = it.s("runtimeName"), sslStatus = it.s("sslStatus"), createdAt = it.s("createdAt"), expireDate = it.s("expireDate"),
        )
    }
}

suspend fun PanelApi.operateWebsite(id: Int, operate: String) {
    post("/api/v2/websites/operate", buildJsonObject { put("id", id); put("operate", operate) })
}

suspend fun PanelApi.deleteWebsite(id: Int) {
    post("/api/v2/websites/del", buildJsonObject {
        put("id", id); put("deleteApp", false); put("deleteBackup", false)
        put("forceDelete", false); put("deleteDB", false)
    })
}

suspend fun PanelApi.loadWebsiteLog(id: Int, logType: String = "access.log"): WebsiteLogResult {
    val data = post("/api/v2/websites/log/search", buildJsonObject {
        put("id", id); put("logType", logType); put("page", 1); put("pageSize", 300)
    }).jsonObject
    return WebsiteLogResult(data.b("enable"), data.s("content"), data.b("end"), data.s("path"))
}

// Files & recycle bin
suspend fun PanelApi.loadFiles(path: String = "/", search: String = ""): FileListing {
    val data = post("/api/v2/files/search", buildJsonObject {
        put("path", path); put("search", search); put("containSub", false); put("expand", true)
        put("showHidden", true); put("page", 1); put("pageSize", 200)
        put("sortBy", "name"); put("sortOrder", "ascending"); put("isDetail", false)
    }).jsonObject
    val items = data.items().map {
        FileEntry(it.s("name"), it.s("path"), it.b("isDir"), it.l("size"), it.s("extension"), it.s("mode"))
    }
    return FileListing(data.s("path").ifEmpty { path }, data.i("itemTotal"), items)
}

suspend fun PanelApi.loadFileContent(path: String): FileContent {
    val data = post("/api/v2/files/content", buildJsonObject {
        put("path", path); put("isDetail", false)
    }).jsonObject
    return FileContent(data.s("path"), data.s("content"), data.l("size"))
}

suspend fun PanelApi.saveFileContent(path: String, content: String) {
    post("/api/v2/files/save", buildJsonObject { put("path", path); put("content", content) })
}

suspend fun PanelApi.createFile(path: String, isDir: Boolean, content: String = "") {
    post("/api/v2/files", buildJsonObject {
        put("path", path); put("content", content); put("isDir", isDir)
        put("mode", if (isDir) 493 else 420); put("isLink", false); put("isSymlink", false)
        put("linkPath", ""); put("sub", false)
    })
}

suspend fun PanelApi.renameFile(oldName: String, newName: String) {
    post("/api/v2/files/rename", buildJsonObject { put("oldName", oldName); put("newName", newName) })
}

suspend fun PanelApi.deleteFile(path: String, isDir: Boolean) {
    post("/api/v2/files/del", buildJsonObject { put("path", path); put("isDir", isDir); put("forceDelete", false) })
}

suspend fun PanelApi.loadRecycleStatus(): String =
    get("/api/v2/files/recycle/status").jsonPrimitive.contentOrNull ?: ""

suspend fun PanelApi.loadRecycleBin(): List<RecycleBinItem> {
    val data = post("/api/v2/files/recycle/search", buildJsonObject { put("page", 1); put("pageSize", 200) })
    return data.jsonObject.items().map {
        RecycleBinItem(
            it.s("name"), it.l("size"), it.s("deleteTime"), it.s("rName"),
            it.s("sourcePath"), it.b("isDir"), it.s("from"),
        )
    }
}

suspend fun PanelApi.restoreRecycleItem(item: RecycleBinItem) {
    post("/api/v2/files/recycle/reduce", buildJsonObject {
        put("from", item.from); put("rName", item.rName); put("name", item.name)
    })
}

suspend fun PanelApi.clearRecycleBin() {
    post("/api/v2/files/recycle/clear", buildJsonObject { })
}

// Images
suspend fun PanelApi.loadImages(name: String = ""): List<ImageItem> {
    val data = post("/api/v2/containers/image/search", buildJsonObject {
        put("page", 1); put("pageSize", 200); put("name", name)
        put("orderBy", "createdAt"); put("order", "descending")
    })
    return data.jsonObject.items().map {
        ImageItem(it.s("id"), it.strList("tags"), it.l("size"), it.s("createdAt"), it.b("isUsed"))
    }
}

suspend fun PanelApi.pullImage(image: String) {
    post("/api/v2/containers/image/pull", buildJsonObject {
        put("repoID", 0); put("imageName", buildJsonArray { add(JsonPrimitive(image)) })
        put("taskID", System.currentTimeMillis().toString())
    })
}

suspend fun PanelApi.removeImage(image: ImageItem) {
    val names = if (image.tags.isNotEmpty()) image.tags else listOf(image.shortId)
    post("/api/v2/containers/image/remove", buildJsonObject {
        put("names", buildJsonArray { names.forEach { add(JsonPrimitive(it)) } })
        put("taskID", System.currentTimeMillis().toString()); put("force", false)
    })
}

// Runtimes
suspend fun PanelApi.loadRuntimes(type: String = ""): List<RuntimeItem> {
    val data = post("/api/v2/runtimes/search", buildJsonObject {
        put("page", 1); put("pageSize", 200); put("type", type); put("name", ""); put("status", "")
    })
    return data.jsonObject.items().map {
        RuntimeItem(
            it.i("id"), it.s("name"), it.s("type"), it.s("version"), it.s("status"),
            it.s("image"), it.s("codeDir"), it.s("port"), it.s("remark"), it.s("container"),
        )
    }
}

suspend fun PanelApi.operateRuntime(id: Int, operate: String) {
    post("/api/v2/runtimes/operate", buildJsonObject { put("ID", id); put("operate", operate) })
}

suspend fun PanelApi.deleteRuntime(id: Int) {
    post("/api/v2/runtimes/del", buildJsonObject {
        put("id", id); put("forceDelete", false); put("deleteImage", false)
        put("taskID", System.currentTimeMillis().toString())
    })
}

suspend fun PanelApi.syncRuntimes() {
    post("/api/v2/runtimes/sync", buildJsonObject { })
}

suspend fun PanelApi.loadNodeModules(runtimeId: Int): List<NodeModuleItem> {
    val data = post("/api/v2/runtimes/node/modules", buildJsonObject { put("ID", runtimeId) })
    val arr = data as? JsonArray ?: return emptyList()
    return arr.mapNotNull { it as? JsonObject }.map {
        NodeModuleItem(it.s("name"), it.s("version"), it.s("description"))
    }
}

suspend fun PanelApi.operateNodeModule(runtimeId: Int, operate: String, module: String, pkgManager: String = "npm") {
    post("/api/v2/runtimes/node/modules/operate", buildJsonObject {
        put("ID", runtimeId); put("Operate", operate); put("Module", module); put("PkgManager", pkgManager)
    })
}

suspend fun PanelApi.loadPhpExtensions(runtimeId: Int): PhpExtensionsData {
    val data = get("/api/v2/runtimes/php/$runtimeId/extensions").jsonObject
    return PhpExtensionsData(
        extensions = data.strList("extensions"),
        supportExtensions = data.arr("supportExtensions").map {
            PhpSupportExtension(it.s("name"), it.s("description"), it.b("installed"))
        },
    )
}

suspend fun PanelApi.operatePhpExtension(runtimeId: Int, name: String, install: Boolean) {
    post(
        if (install) "/api/v2/runtimes/php/extensions/install" else "/api/v2/runtimes/php/extensions/uninstall",
        buildJsonObject { put("ID", runtimeId); put("name", name); put("taskID", System.currentTimeMillis().toString()) },
    )
}

// Cronjobs
suspend fun PanelApi.loadCronjobs(info: String = ""): List<CronjobItem> {
    val data = post("/api/v2/cronjobs/search", buildJsonObject {
        put("page", 1); put("pageSize", 100); put("info", info)
        put("groupIDs", buildJsonArray { }); put("orderBy", "createdAt"); put("order", "null")
    })
    return data.jsonObject.items().map {
        CronjobItem(
            it.i("id"), it.s("name"), it.s("type"), it.s("spec"), it.s("status"),
            it.s("script"), it.s("lastRecordStatus"), it.s("lastRecordTime"),
            raw = it.toString(),
        )
    }
}

suspend fun PanelApi.saveCronjob(
    id: Int? = null, name: String, spec: String, script: String, type: String = "shell", originalRaw: String = "",
) {
    val original = originalRaw.takeIf { it.isNotEmpty() }
        ?.let { runCatching { apiJson.parseToJsonElement(it) as? JsonObject }.getOrNull() }
        ?.takeIf { id != null }
    val body = if (original != null) {
        buildJsonObject {
            original.forEach { (key, value) -> put(key, value) }
            put("id", id ?: original.i("id"))
            put("name", name)
            put("spec", spec)
            if (type == "shell") put("script", script)
        }
    } else {
        buildJsonObject {
            if (id != null) put("id", id)
            put("name", name); put("type", type); put("groupID", 0); put("specCustom", false); put("spec", spec)
            put("executor", "bash"); put("scriptMode", "custom"); put("script", script)
            put("command", ""); put("containerName", ""); put("user", "")
            put("retainCopies", 1); put("retryTimes", 0); put("timeout", 3600); put("ignoreErr", false)
            put("compressType", ""); put("secret", ""); put("args", ""); put("alertCount", 0); put("alertTriggerMode", "")
        }
    }
    post(if (id == null) "/api/v2/cronjobs" else "/api/v2/cronjobs/update", body)
}

suspend fun PanelApi.deleteCronjob(id: Int) {
    post("/api/v2/cronjobs/del", buildJsonObject {
        put("ids", buildJsonArray { add(JsonPrimitive(id)) }); put("cleanData", false); put("cleanRemoteData", false)
    })
}

suspend fun PanelApi.setCronjobStatus(id: Int, enabled: Boolean) {
    post("/api/v2/cronjobs/status", buildJsonObject { put("id", id); put("status", if (enabled) "Enable" else "Disable") })
}

suspend fun PanelApi.runCronjobOnce(id: Int) {
    post("/api/v2/cronjobs/handle", buildJsonObject { put("id", id) })
}

suspend fun PanelApi.loadCronjobRecords(cronjobId: Int): List<CronjobRecord> {
    val data = post("/api/v2/cronjobs/search/records", buildJsonObject {
        put("page", 1); put("pageSize", 50); put("cronjobID", cronjobId)
        put("startTime", ""); put("endTime", ""); put("status", "")
    })
    return data.jsonObject.items().map {
        CronjobRecord(it.i("id"), it.s("startTime"), it.s("status"), it.s("records"), it.s("message"))
    }
}

suspend fun PanelApi.loadCronjobRecordLog(recordId: Int): String =
    post("/api/v2/cronjobs/records/log", buildJsonObject { put("id", recordId) }).jsonPrimitive.contentOrNull ?: ""

// Databases
suspend fun PanelApi.loadDbConnections(engines: String): List<DbConnection> {
    val data = get("/api/v2/databases/db/list/$engines")
    val arr = data as? JsonArray ?: return emptyList()
    return arr.mapNotNull { it as? JsonObject }.map { DbConnection(it.i("id"), it.s("database"), it.s("type"), it.s("from")) }
}

suspend fun PanelApi.loadDatabases(engine: String, database: String): List<DatabaseEntry> {
    val path = if (engine == "postgresql") "/api/v2/databases/pg/search" else "/api/v2/databases/search"
    val data = post(path, buildJsonObject {
        put("page", 1); put("pageSize", 100); put("info", ""); put("database", database)
        put("orderBy", "name"); put("order", "null")
    })
    return data.jsonObject.items().map {
        DatabaseEntry(it.i("id"), it.s("name"), it.s("from"), it.s("username"), it.s("password"), it.s("format"), it.s("description"))
    }
}

suspend fun PanelApi.createDatabase(engine: String, connection: DbConnection, name: String, password: String) {
    val body = if (engine == "postgresql") {
        buildJsonObject {
            put("existingUser", false); put("name", name); put("from", "local")
            put("database", connection.database); put("format", ""); put("username", name)
            put("password", b64(password)); put("superUser", false); put("description", "")
        }
    } else {
        buildJsonObject {
            put("name", name); put("from", "local"); put("database", connection.database)
            put("format", "utf8mb4"); put("collation", "utf8mb4_general_ci"); put("username", name)
            put("password", b64(password)); put("permission", "%"); put("description", "")
        }
    }
    post(if (engine == "postgresql") "/api/v2/databases/pg" else "/api/v2/databases", body)
}

suspend fun PanelApi.deleteDatabase(engine: String, connection: DbConnection, id: Int) {
    val path = if (engine == "postgresql") "/api/v2/databases/pg/del" else "/api/v2/databases/del"
    post(path, buildJsonObject {
        put("id", id); put("type", connection.type); put("database", connection.database)
        put("forceDelete", false); put("deleteBackup", false)
    })
}

suspend fun PanelApi.changeDatabasePassword(engine: String, connection: DbConnection, id: Int, password: String) {
    val path = if (engine == "postgresql") "/api/v2/databases/pg/password" else "/api/v2/databases/change/password"
    post(path, buildJsonObject {
        put("id", id); put("from", "local"); put("type", connection.type)
        put("database", connection.database); put("value", b64(password))
    })
}

// Monitor
suspend fun PanelApi.loadMonitor(startMillis: Long, endMillis: Long): List<MonitorPoint> {
    val data = post("/api/v2/hosts/monitor/search", buildJsonObject {
        put("param", "all"); put("io", ""); put("network", "")
        put("startTime", isoUtc(startMillis)); put("endTime", isoUtc(endMillis))
    })
    val arr = data as? JsonArray ?: return emptyList()
    class Acc {
        var cpu = 0.0; var memory = 0.0; var l1 = 0.0; var l5 = 0.0; var l15 = 0.0
        var up = 0.0; var down = 0.0; var read = 0.0; var write = 0.0
    }
    val buckets = sortedMapOf<Long, Acc>()
    for (entry in arr) {
        val obj = entry as? JsonObject ?: continue
        val param = obj.s("param")
        val dates = obj["date"] as? JsonArray ?: continue
        val values = obj["value"] as? JsonArray ?: continue
        val count = minOf(dates.size, values.size)
        for (idx in 0 until count) {
            val millis = parseUtcDate(dates[idx].jsonPrimitive.contentOrNull ?: continue) ?: continue
            val v = values[idx] as? JsonObject ?: continue
            val acc = buckets.getOrPut(millis) { Acc() }
            when (param) {
                "base" -> {
                    acc.cpu = v.d("cpu"); acc.memory = v.d("memory")
                    acc.l1 = v.d("cpuLoad1"); acc.l5 = v.d("cpuLoad5"); acc.l15 = v.d("cpuLoad15")
                }
                "io" -> { acc.read += v.d("read"); acc.write += v.d("write") }
                "network" -> { acc.up += v.d("up"); acc.down += v.d("down") }
            }
        }
    }
    return buckets.map { (t, a) ->
        MonitorPoint(t, a.cpu, a.memory, a.l1, a.l5, a.l15, a.up, a.down, a.read, a.write)
    }
}

// Firewall
suspend fun PanelApi.loadFirewallBase(): FirewallBaseData {
    val data = post("/api/v2/hosts/firewall/base", buildJsonObject { put("name", "system") }).jsonObject
    return FirewallBaseData(data.s("backend"), data.b("isActive"))
}

suspend fun PanelApi.operateFirewall(start: Boolean) {
    post("/api/v2/hosts/firewall/operate", buildJsonObject {
        put("operation", if (start) "start" else "stop"); put("withDockerRestart", true)
    })
}

private fun firewallScopes(base: FirewallBaseData): List<JsonObject> = when (base.backend) {
    "iptables", "nftables" -> listOf("ipv4", "ipv6").flatMap { family ->
        listOf("1PANEL_BASIC_BEFORE", "1PANEL_BASIC", "1PANEL_BASIC_AFTER").map { chain ->
            buildJsonObject {
                put("provider", base.backend); put("family", family); put("table", "filter")
                put("chain", chain); put("direction", "input")
            }
        }
    }
    "firewalld" -> listOf(buildJsonObject {
        put("provider", "firewalld"); put("family", "inet"); put("zone", "public"); put("direction", "input")
    })
    "ufw" -> listOf(buildJsonObject {
        put("provider", "ufw"); put("family", "inet"); put("chain", "incoming"); put("direction", "input")
    })
    else -> emptyList()
}

suspend fun PanelApi.loadFirewallRules(base: FirewallBaseData): List<FirewallRule> {
    val scopes = firewallScopes(base)
    if (scopes.isEmpty()) return emptyList()
    val data = post("/api/v2/hosts/firewall/rules/search", buildJsonObject {
        put("page", 1); put("pageSize", 200); put("info", "")
        put("scopes", buildJsonArray { scopes.forEach { add(it) } })
    })
    return data.jsonObject.items().map { item ->
        val rule = item.o("rule") ?: JsonObject(emptyMap())
        val observed = item.o("observed") ?: JsonObject(emptyMap())
        val scope = rule.o("scope") ?: JsonObject(emptyMap())
        FirewallRule(
            protocol = rule.s("protocol"), sourceAddress = rule.s("sourceAddress"),
            destinationPort = rule.s("destinationPort"), action = rule.s("action"),
            description = rule.s("description").ifEmpty { observed.o("rule")?.s("description") ?: "" },
            protected = observed.b("protected"), isWhitelist = item.b("isWhitelist"),
            instanceKey = observed.s("instanceKey"), rawScope = scope.toString(), rawObserved = observed.toString(),
        )
    }
}

suspend fun PanelApi.createFirewallRule(
    base: FirewallBaseData, ports: List<String>, protocol: String,
    sourceAddress: String, action: String, description: String, family: String,
) {
    val scopes = firewallScopes(base)
    if (scopes.isEmpty()) throw PanelApiException("当前防火墙后端不支持添加规则")
    val baseScope = scopes.first()
    val familyName = if (base.backend == "firewalld" || base.backend == "ufw") "inet"
    else if (family == "ipv4" || family == "ipv6") family
    else if (sourceAddress.contains(':')) "ipv6" else "ipv4"
    fun buildItem(destPort: String): JsonObject = buildJsonObject {
        put("sourceKind", "user")
        put("rule", buildJsonObject {
            put("scope", buildJsonObject {
                baseScope.forEach { (k, v) -> put(k, v) }
                put("family", familyName)
                if (base.backend == "iptables" || base.backend == "nftables") put("chain", "1PANEL_BASIC")
            })
            put("protocol", protocol); put("sourceAddress", sourceAddress)
            put("destinationPort", destPort); put("action", action); put("description", description)
        })
    }
    val combined = base.backend == "ufw" || base.backend == "iptables"
    val items = if (combined) listOf(buildItem(ports.joinToString(","))) else ports.map { buildItem(it) }
    post("/api/v2/hosts/firewall/rules", buildJsonObject {
        put("items", buildJsonArray { items.forEach { add(it) } })
    })
}

suspend fun PanelApi.deleteFirewallRule(rule: FirewallRule) {
    if (!rule.canDelete) throw PanelApiException("该规则受保护，不能删除")
    post("/api/v2/hosts/firewall/rules/delete", buildJsonObject {
        put("targets", buildJsonArray {
            add(buildJsonObject {
                put("scope", apiJson.parseToJsonElement(rule.rawScope))
                put("instanceKey", rule.instanceKey)
                put("observed", apiJson.parseToJsonElement(rule.rawObserved))
            })
        })
    })
}

// Backups
suspend fun PanelApi.loadBackupAccounts(): List<BackupAccountItem> {
    val data = post("/api/v2/backups/search", buildJsonObject {
        put("page", 1); put("pageSize", 200); put("type", ""); put("info", "")
    })
    return data.jsonObject.items().map {
        BackupAccountItem(it.i("id"), it.s("name"), it.s("type"), it.s("bucket"), it.s("backupPath"), it.b("isPublic"))
    }
}

suspend fun PanelApi.loadBackupRecords(type: String = ""): List<BackupRecordItem> {
    val data = post("/api/v2/backups/record/search", buildJsonObject {
        put("page", 1); put("pageSize", 200); put("type", type); put("name", ""); put("detailName", "")
    })
    return data.jsonObject.items().map {
        BackupRecordItem(
            it.i("id"), it.s("createdAt"), it.s("accountName"), it.i("downloadAccountID"),
            it.s("fileDir"), it.s("fileName"), it.s("status"), it.s("message"), it.s("description"),
        )
    }
}

suspend fun PanelApi.deleteBackupRecord(id: Int) {
    post("/api/v2/backups/record/del", buildJsonObject {
        put("ids", buildJsonArray { add(JsonPrimitive(id)) })
    })
}

suspend fun PanelApi.downloadBackupRecord(item: BackupRecordItem): String {
    return post("/api/v2/backups/record/download", buildJsonObject {
        put("downloadAccountID", item.downloadAccountID); put("fileDir", item.fileDir); put("fileName", item.fileName)
    }).jsonPrimitive.contentOrNull ?: ""
}

suspend fun PanelApi.loadLocalBackupDir(): String =
    get("/api/v2/backups/local").jsonPrimitive.contentOrNull ?: ""

// Hosts
suspend fun PanelApi.loadHosts(): List<HostItem> {
    val data = post("/api/v2/hosts/search", buildJsonObject {
        put("page", 1); put("pageSize", 200); put("groupID", 0); put("info", "")
    })
    return data.jsonObject.items().map {
        HostItem(
            it.i("id"), it.s("name"), it.s("addr"), it.i("port"), it.s("user"), it.s("authMode"),
            it.s("password"), it.s("privateKey"), it.s("passPhrase"), it.s("description"),
        )
    }
}

suspend fun PanelApi.saveHost(
    id: Int?, name: String, addr: String, port: Int, user: String, authMode: String,
    password: String, privateKey: String, passPhrase: String, description: String,
) {
    val body = buildJsonObject {
        if (id != null) put("id", id)
        put("name", name); put("addr", addr); put("port", port); put("user", user); put("authMode", authMode)
        put("password", password); put("privateKey", privateKey); put("passPhrase", passPhrase)
        put("rememberPassword", true); put("description", description); put("groupID", 0)
        put("configurePasswordless", false); put("bootstrapAuth", "")
    }
    post(if (id == null) "/api/v2/hosts" else "/api/v2/hosts/update", body)
}

suspend fun PanelApi.deleteHost(id: Int) {
    post("/api/v2/hosts/del", buildJsonObject { put("ids", buildJsonArray { add(JsonPrimitive(id)) }) })
}

suspend fun PanelApi.testHostById(id: Int) {
    post("/api/v2/hosts/test/byid", buildJsonObject { put("id", id) })
}

suspend fun PanelApi.testHostByInfo(addr: String, port: Int, user: String, authMode: String, password: String, privateKey: String, passPhrase: String) {
    post("/api/v2/hosts/test/byinfo", buildJsonObject {
        put("addr", addr); put("port", port); put("user", user); put("authMode", authMode)
        put("password", password); put("privateKey", privateKey); put("passPhrase", passPhrase)
        put("configurePasswordless", false); put("bootstrapAuth", "")
    })
}

// Supervisor
suspend fun PanelApi.loadSupervisorStatus(): SupervisorStatus {
    val data = post("/api/v2/hosts/tool/status", buildJsonObject { put("type", "supervisord") }).jsonObject
    return SupervisorStatus(data.s("status"), data.s("version"), data.b("isExist"), data.s("configPath"))
}

suspend fun PanelApi.operateSupervisor(operate: String) {
    post("/api/v2/hosts/tool/operate", buildJsonObject { put("type", "supervisord"); put("operate", operate) })
}

suspend fun PanelApi.loadSupervisorProcesses(): List<SupervisorProcessItem> {
    val arr = get("/api/v2/hosts/tool/supervisor/process") as? JsonArray ?: return emptyList()
    return arr.mapNotNull { it as? JsonObject }.map { obj ->
        val statuses = obj.arr("status").map { s -> s.s("name") to s.s("status") }
        SupervisorProcessItem(
            obj.s("name"), obj.s("command"), obj.s("user"), obj.s("dir"), obj.s("numprocs"),
            obj.s("autoRestart"), obj.s("autoStart"), obj.s("environment"), obj.s("msg"), statuses,
        )
    }
}

suspend fun PanelApi.operateSupervisorProcess(
    operate: String, name: String, command: String = "", user: String = "", dir: String = "",
    numprocs: String = "1", autoRestart: String = "true", autoStart: String = "true", environment: String = "",
) {
    post("/api/v2/hosts/tool/supervisor/process", buildJsonObject {
        put("operate", operate); put("name", name); put("command", command); put("user", user)
        put("dir", dir); put("numprocs", numprocs); put("autoRestart", autoRestart)
        put("autoStart", autoStart); put("environment", environment)
    })
}

suspend fun PanelApi.loadSupervisorProcessFile(name: String, file: String): String {
    return post("/api/v2/hosts/tool/supervisor/process/file/get", buildJsonObject {
        put("name", name); put("file", file)
    }).jsonPrimitive.contentOrNull ?: ""
}

// SSH
suspend fun PanelApi.loadSshInfo(): SshInfo {
    val data = post("/api/v2/hosts/ssh/search", buildJsonObject { }).jsonObject
    return SshInfo(
        data.b("isActive"), data.b("autoStart"), data.s("message"), data.s("port"), data.s("listenAddress"),
        data.s("passwordAuthentication"), data.s("pubkeyAuthentication"), data.s("permitRootLogin"), data.s("useDNS"),
    )
}

suspend fun PanelApi.operateSsh(operation: String) {
    post("/api/v2/hosts/ssh/operate", buildJsonObject { put("operation", operation) })
}

suspend fun PanelApi.updateSshSetting(key: String, value: String) {
    post("/api/v2/hosts/ssh/update", buildJsonObject { put("key", key); put("newValue", value) })
}

suspend fun PanelApi.loadSshCerts(): List<SshCertItem> {
    val data = post("/api/v2/hosts/ssh/cert/search", buildJsonObject { put("page", 1); put("pageSize", 100) })
    return data.jsonObject.items().map {
        SshCertItem(
            it.i("id"), it.s("name"), it.s("encryptionMode"), it.s("description"), it.s("createdAt"),
            it.s("passPhrase"), it.s("privateKey"), it.s("publicKey"),
        )
    }
}

suspend fun PanelApi.createSshCert(
    name: String,
    mode: String,
    encryptionMode: String,
    passPhrase: String,
    privateKey: String = "",
    publicKey: String = "",
    description: String = "",
) {
    post("/api/v2/hosts/ssh/cert", buildJsonObject {
        put("name", name); put("mode", mode); put("encryptionMode", encryptionMode)
        put("passPhrase", if (passPhrase.isEmpty()) "" else b64(passPhrase))
        put("privateKey", if (privateKey.isEmpty()) "" else b64(privateKey))
        put("publicKey", if (publicKey.isEmpty()) "" else b64(publicKey))
        put("description", description)
    })
}

suspend fun PanelApi.updateSshCert(
    id: Int,
    name: String,
    passPhrase: String,
    privateKey: String,
    publicKey: String,
    description: String,
) {
    post("/api/v2/hosts/ssh/cert/update", buildJsonObject {
        put("id", id); put("name", name); put("mode", "input"); put("encryptionMode", "")
        put("passPhrase", if (passPhrase.isEmpty()) "" else b64(passPhrase))
        put("privateKey", if (privateKey.isEmpty()) "" else b64(privateKey))
        put("publicKey", if (publicKey.isEmpty()) "" else b64(publicKey))
        put("description", description)
    })
}

suspend fun PanelApi.exportSshLogs(status: String = "All", info: String = ""): String {
    return post("/api/v2/hosts/ssh/log/export", buildJsonObject {
        put("page", 1); put("pageSize", 1000); put("info", info); put("Status", status)
    }).jsonPrimitive.contentOrNull ?: ""
}

suspend fun PanelApi.deleteSshCert(id: Int) {
    post("/api/v2/hosts/ssh/cert/delete", buildJsonObject {
        put("ids", buildJsonArray { add(JsonPrimitive(id)) }); put("forceDelete", false)
    })
}

suspend fun PanelApi.loadSshLogs(status: String = "All", info: String = ""): List<SshLogItem> {
    val data = post("/api/v2/hosts/ssh/log", buildJsonObject {
        put("page", 1); put("pageSize", 100); put("info", info); put("Status", status)
    })
    return data.jsonObject.items().map {
        SshLogItem(
            it.s("dateStr").ifEmpty { it.s("date") }, it.s("area"), it.s("user"), it.s("authMode"),
            it.s("address"), it.s("port"), it.s("status"), it.s("message"),
        )
    }
}

suspend fun PanelApi.cleanSshLogs() {
    post("/api/v2/hosts/ssh/log/clean", buildJsonObject { })
}

// Account
suspend fun PanelApi.loadCurrentUser(): UserAccount {
    val data = get("/api/v2/core/auth/current").jsonObject
    return UserAccount(data.s("name"), data.s("role"), data.s("mfaStatus"))
}

suspend fun PanelApi.updateCurrentUser(name: String, newPassword: String = "", oldPassword: String = "") {
    post("/api/v2/core/auth/current/update", buildJsonObject {
        put("name", name)
        if (newPassword.isNotEmpty()) {
            put("password", b64(newPassword))
            put("oldPassword", b64(oldPassword))
        }
    })
}

suspend fun PanelApi.loadGroups(type: String): List<GroupItem> {
    val data = post("/api/v2/core/groups/search", buildJsonObject { put("type", type) })
    val arr = data as? JsonArray ?: return emptyList()
    return arr.mapNotNull { it as? JsonObject }.map {
        GroupItem(it.i("id"), it.s("name"), it.s("type"), it.b("isDefault"))
    }
}

suspend fun PanelApi.createGroup(name: String, type: String) {
    post("/api/v2/core/groups", buildJsonObject { put("name", name); put("type", type) })
}

suspend fun PanelApi.deleteGroup(id: Int) {
    post("/api/v2/core/groups/del", buildJsonObject { put("id", id) })
}

// App store
suspend fun PanelApi.loadApps(name: String = ""): List<AppStoreItem> {
    val data = post("/api/v2/apps/search", buildJsonObject {
        put("page", 1); put("pageSize", 100); put("name", name)
        put("tags", buildJsonArray { }); put("type", ""); put("recommend", false)
        put("resource", ""); put("showCurrentArch", true)
    })
    return data.jsonObject.items().map {
        AppStoreItem(it.i("id"), it.s("name"), it.s("key"), it.s("description"), it.s("type"), it.b("installed"), it.strList("tags"))
    }
}

suspend fun PanelApi.loadInstalledApps(name: String = ""): List<AppInstalledItem> {
    val data = post("/api/v2/apps/installed/search", buildJsonObject {
        put("page", 1); put("pageSize", 100); put("name", name); put("type", "")
        put("tags", buildJsonArray { }); put("update", false); put("unused", false)
        put("all", false); put("sync", false); put("checkUpdate", false); put("appStore", true)
    })
    return data.jsonObject.items().map {
        AppInstalledItem(
            id = it.i("id"),
            name = it.s("name"),
            appName = it.s("appName"),
            version = it.s("version"),
            status = it.s("status"),
            httpPort = it.i("httpPort"),
            canUpdate = it.b("canUpdate"),
            appKey = it.s("appKey").ifEmpty { it.o("app")?.s("key") ?: "" },
            icon = it.s("icon"),
        )
    }
}

suspend fun PanelApi.operateInstalledApp(installId: Int, operate: String) {
    post("/api/v2/apps/installed/op", buildJsonObject {
        put("installId", installId); put("operate", operate); put("forceDelete", false)
        put("deleteBackup", false); put("deleteDB", false); put("deleteImage", false)
        put("backup", false); put("pullImage", true); put("taskID", System.currentTimeMillis().toString())
    })
}

suspend fun PanelApi.loadAppByKey(key: String): JsonObject = get("/api/v2/apps/$key").jsonObject

suspend fun PanelApi.loadAppDetail(appId: Int, version: String, type: String): AppDetailData {
    val data = get("/api/v2/apps/detail/$appId/$version/$type").jsonObject
    val params = mutableMapOf<String, String>()
    val formFields = data.o("params")?.arr("formFields") ?: emptyList()
    for (field in formFields) {
        val envKey = field.s("envKey")
        if (envKey.isEmpty()) continue
        var value = field.s("default")
        if (value.isEmpty()) {
            when (field.s("type")) {
                "password" -> value = randomPassword(16)
                "select", "service" -> value = field.arr("values").firstOrNull()?.s("value") ?: ""
            }
        }
        if (value.isNotEmpty()) params[envKey] = value
    }
    return AppDetailData(data.i("id"), data.s("version"), data.s("image"), params)
}

suspend fun PanelApi.installApp(appDetailId: Int, name: String, params: Map<String, String>) {
    post("/api/v2/apps/install", buildJsonObject {
        put("appDetailId", appDetailId); put("name", name)
        put("params", buildJsonObject { params.forEach { (k, v) -> put(k, v) } })
        put("taskID", System.currentTimeMillis().toString())
    })
}


suspend fun PanelApi.loadSupervisorServiceConfig(): String {
    val data = post("/api/v2/hosts/tool/config/get", buildJsonObject { put("type", "supervisord") })
    return if (data is JsonObject) data.s("content") else data.jsonPrimitive.contentOrNull ?: ""
}

suspend fun PanelApi.updateSupervisorServiceConfig(content: String) {
    post("/api/v2/hosts/tool/config/set", buildJsonObject {
        put("type", "supervisord"); put("content", content)
    })
}

suspend fun PanelApi.loadSupervisorProcessConfig(name: String): String {
    val data = post("/api/v2/hosts/tool/supervisor/process/file/get", buildJsonObject {
        put("name", name); put("file", "config")
    })
    return if (data is JsonObject) data.s("content") else data.jsonPrimitive.contentOrNull ?: ""
}

suspend fun PanelApi.updateSupervisorProcessConfig(name: String, content: String) {
    post("/api/v2/hosts/tool/supervisor/process/file", buildJsonObject {
        put("name", name); put("operate", "update"); put("file", "config"); put("content", content)
    })
}
