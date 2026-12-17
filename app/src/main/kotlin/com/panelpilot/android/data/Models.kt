package com.panelpilot.android.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PanelProfile(
    val id: String,
    val name: String = "",
    val baseUrl: String,
    val apiKey: String,
)

@Serializable
data class PanelConfig(
    val baseUrl: String,
    val apiKey: String,
) {
    val wsBaseUrl: String
        get() = if (baseUrl.startsWith("https://")) {
            baseUrl.replaceFirst("https://", "wss://")
        } else {
            baseUrl.replaceFirst("http://", "ws://")
        }

    companion object {
        fun normalizeUrl(input: String): String {
            var value = input.trim()
            if (value.isEmpty()) return value
            if (!value.startsWith("http://") && !value.startsWith("https://")) {
                value = "http://$value"
            }
            while (value.endsWith("/")) {
                value = value.dropLast(1)
            }
            return value
        }
    }
}

@Serializable
data class DashboardData(
    val hostname: String = "",
    val os: String = "",
    val platform: String = "",
    val prettyDistro: String = "",
    val kernelVersion: String = "",
    val kernelArch: String = "",
    val cpuCores: Int = 0,
    val cpuModelName: String = "",
    val websiteNumber: Int = 0,
    val databaseNumber: Int = 0,
    val cronjobNumber: Int = 0,
    val appInstalledNumber: Int = 0,
    val ipV4Addr: String = "",
    val currentInfo: DashboardCurrent = DashboardCurrent(),
)

@Serializable
data class DashboardCurrent(
    val cpuUsedPercent: Double = 0.0,
    val cpuTotal: Int = 0,
    val load1: Double = 0.0,
    val load5: Double = 0.0,
    val load15: Double = 0.0,
    val loadUsagePercent: Double = 0.0,
    val procs: Int = 0,
    val memoryTotal: Long = 0,
    val memoryUsed: Long = 0,
    val memoryUsedPercent: Double = 0.0,
    val swapMemoryTotal: Long = 0,
    val swapMemoryUsed: Long = 0,
    val swapMemoryUsedPercent: Double = 0.0,
    val netBytesSent: Long = 0,
    val netBytesRecv: Long = 0,
    val ioReadBytes: Long = 0,
    val ioWriteBytes: Long = 0,
    val uptime: Long = 0,
    val timeSinceUptime: String = "",
    val diskData: List<DiskData> = emptyList(),
)

@Serializable
data class DiskData(
    val path: String = "",
    val type: String = "",
    val total: Long = 0,
    val used: Long = 0,
    val free: Long = 0,
    val usedPercent: Double = 0.0,
)

@Serializable
data class ContainerItem(
    val name: String = "",
    @SerialName("containerID")
    val containerID: String = "",
    val imageName: String = "",
    val state: String = "",
    val createTime: String = "",
    val runTime: String = "",
    val ports: List<String> = emptyList(),
    val network: List<String> = emptyList(),
    val isFromApp: Boolean = false,
    val isFromCompose: Boolean = false,
) {
    val isRunning: Boolean get() = state.equals("running", ignoreCase = true)
}

@Serializable
data class PageResult<T>(
    val items: List<T> = emptyList(),
    val total: Int = 0,
)

class PanelApiException(
    override val message: String,
    val code: Int? = null,
) : Exception(message)

data class WebsiteItem(
    val id: Int,
    val primaryDomain: String,
    val alias: String,
    val type: String,
    val protocol: String,
    val status: String,
    val remark: String,
    val sitePath: String,
    val appName: String,
    val runtimeName: String,
    val sslStatus: String,
    val createdAt: String,
    val expireDate: String = "",
) {
    val isRunning: Boolean get() = status.equals("running", ignoreCase = true)
    val typeLabel: String
        get() = when (type) {
            "static" -> "静态"
            "proxy" -> "反向代理"
            "runtime" -> "运行环境"
            "stream" -> "TCP/UDP"
            else -> type
        }
}

data class WebsiteLogResult(
    val enable: Boolean,
    val content: String,
    val end: Boolean,
    val path: String,
)

data class FileEntry(
    val name: String,
    val path: String,
    val isDir: Boolean,
    val size: Long,
    val extension: String,
    val mode: String,
)

data class FileListing(
    val path: String,
    val total: Int,
    val items: List<FileEntry>,
)

data class FileContent(
    val path: String,
    val content: String,
    val size: Long,
)

data class RecycleBinItem(
    val name: String,
    val size: Long,
    val deleteTime: String,
    val rName: String,
    val sourcePath: String,
    val isDir: Boolean,
    val from: String,
)

data class ImageItem(
    val id: String,
    val tags: List<String>,
    val size: Long,
    val createdAt: String,
    val isUsed: Boolean,
) {
    val shortId: String
        get() {
            val raw = id.removePrefix("sha256:")
            return if (raw.length > 12) raw.substring(0, 12) else raw
        }
    val displayName: String get() = if (tags.isEmpty()) shortId else tags.joinToString(", ")
}

data class RuntimeItem(
    val id: Int,
    val name: String,
    val type: String,
    val version: String,
    val status: String,
    val image: String,
    val codeDir: String,
    val port: String,
    val remark: String,
    val container: String,
) {
    val isRunning: Boolean get() = status.equals("Running", ignoreCase = true)
    val typeLabel: String
        get() = when (type) {
            "php" -> "PHP"
            "node" -> "Node.js"
            "java" -> "Java"
            "go" -> "Go"
            "python" -> "Python"
            "dotnet" -> ".NET"
            else -> type
        }
}

data class NodeModuleItem(val name: String, val version: String, val description: String)

data class PhpSupportExtension(
    val name: String,
    val description: String,
    val installed: Boolean,
)

data class PhpExtensionsData(
    val extensions: List<String>,
    val supportExtensions: List<PhpSupportExtension>,
)

data class CronjobItem(
    val id: Int,
    val name: String,
    val type: String,
    val spec: String,
    val status: String,
    val script: String,
    val lastRecordStatus: String,
    val lastRecordTime: String,
    val raw: String = "",
) {
    val isEnabled: Boolean get() = status.equals("Enable", ignoreCase = true)
    val typeLabel: String
        get() = when (type) {
            "shell" -> "Shell 脚本"
            "website" -> "备份网站"
            "database" -> "备份数据库"
            "app" -> "备份应用"
            "url" -> "访问 URL"
            "cutWebsiteLog" -> "切割日志"
            else -> type
        }
}

data class CronjobRecord(
    val id: Int,
    val startTime: String,
    val status: String,
    val records: String,
    val message: String,
)

data class DbConnection(
    val id: Int,
    val database: String,
    val type: String,
    val from: String,
)

data class DatabaseEntry(
    val id: Int,
    val name: String,
    val from: String,
    val username: String,
    val password: String,
    val format: String,
    val description: String,
)

data class MonitorPoint(
    val timeMillis: Long,
    val cpu: Double,
    val memory: Double,
    val load1: Double,
    val load5: Double,
    val load15: Double,
    val netUp: Double,
    val netDown: Double,
    val ioRead: Double,
    val ioWrite: Double,
)

data class FirewallBaseData(
    val backend: String,
    val isActive: Boolean,
)

data class FirewallRule(
    val protocol: String,
    val sourceAddress: String,
    val destinationPort: String,
    val action: String,
    val description: String,
    val protected: Boolean,
    val isWhitelist: Boolean,
    val instanceKey: String,
    val rawScope: String,
    val rawObserved: String,
) {
    val isAllow: Boolean get() = action.equals("accept", ignoreCase = true)
    val canDelete: Boolean get() = !protected && !isWhitelist && instanceKey.isNotEmpty()
}

data class BackupAccountItem(
    val id: Int,
    val name: String,
    val type: String,
    val bucket: String,
    val backupPath: String,
    val isPublic: Boolean,
)

data class BackupRecordItem(
    val id: Int,
    val createdAt: String,
    val accountName: String,
    val downloadAccountID: Int,
    val fileDir: String,
    val fileName: String,
    val status: String,
    val message: String,
    val description: String,
)

data class HostItem(
    val id: Int,
    val name: String,
    val addr: String,
    val port: Int,
    val user: String,
    val authMode: String,
    val password: String,
    val privateKey: String,
    val passPhrase: String,
    val description: String,
)

data class SupervisorStatus(
    val status: String,
    val version: String,
    val isExist: Boolean,
    val configPath: String,
) {
    val isRunning: Boolean get() = status.equals("running", ignoreCase = true)
}

data class SupervisorProcessItem(
    val name: String,
    val command: String,
    val user: String,
    val dir: String,
    val numprocs: String,
    val autoRestart: String,
    val autoStart: String,
    val environment: String,
    val msg: String,
    val statuses: List<Pair<String, String>>,
) {
    val isRunning: Boolean get() = statuses.isNotEmpty() && statuses.all { it.second.equals("RUNNING", ignoreCase = true) }
}

data class SshInfo(
    val isActive: Boolean,
    val autoStart: Boolean,
    val message: String,
    val port: String,
    val listenAddress: String,
    val passwordAuthentication: String,
    val pubkeyAuthentication: String,
    val permitRootLogin: String,
    val useDNS: String,
)

data class SshCertItem(
    val id: Int,
    val name: String,
    val encryptionMode: String,
    val description: String,
    val createdAt: String,
    val passPhrase: String = "",
    val privateKey: String = "",
    val publicKey: String = "",
)

data class SshLogItem(
    val date: String,
    val area: String,
    val user: String,
    val authMode: String,
    val address: String,
    val port: String,
    val status: String,
    val message: String,
)

data class UserAccount(
    val name: String,
    val role: String,
    val mfaStatus: String,
)

data class GroupItem(
    val id: Int,
    val name: String,
    val type: String,
    val isDefault: Boolean,
)

data class AppStoreItem(
    val id: Int,
    val name: String,
    val key: String,
    val description: String,
    val type: String,
    val installed: Boolean,
    val tags: List<String>,
)

data class AppInstalledItem(
    val id: Int,
    val name: String,
    val appName: String,
    val version: String,
    val status: String,
    val httpPort: Int,
    val canUpdate: Boolean,
    val appKey: String = "",
    val icon: String = "",
) {
    val isRunning: Boolean get() = status.equals("running", ignoreCase = true)
}

data class AppDetailData(
    val id: Int,
    val version: String,
    val image: String,
    val defaultParams: Map<String, String>,
)
