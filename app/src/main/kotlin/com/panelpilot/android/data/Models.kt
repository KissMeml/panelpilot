package com.panelpilot.android.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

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
    val isRunning: Boolean get() = state == "running"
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
