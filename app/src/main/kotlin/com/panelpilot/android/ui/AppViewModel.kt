package com.panelpilot.android.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.panelpilot.android.data.ConfigRepository
import com.panelpilot.android.data.ContainerItem
import com.panelpilot.android.data.DashboardData
import com.panelpilot.android.data.PanelApi
import com.panelpilot.android.data.PanelApiException
import com.panelpilot.android.data.PanelConfig
import com.panelpilot.android.data.PanelProfile
import com.panelpilot.android.data.UpdateInfo
import com.panelpilot.android.data.UpdateManager
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SetupUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val success: String? = null,
)

data class DashboardUiState(
    val data: DashboardData? = null,
    val loading: Boolean = false,
    val error: String? = null,
)

data class ContainersUiState(
    val items: List<ContainerItem> = emptyList(),
    val loading: Boolean = false,
    val operating: Boolean = false,
    val error: String? = null,
)

data class UpdateUiState(
    val checking: Boolean = false,
    val info: UpdateInfo? = null,
    val downloading: Boolean = false,
    val progress: Int = 0,
    val downloadedFile: File? = null,
    val error: String? = null,
    val message: String? = null,
)

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ConfigRepository(application)
    private val updateManager = UpdateManager(application)

    private val _config = MutableStateFlow<PanelConfig?>(null)
    val config: StateFlow<PanelConfig?> = _config.asStateFlow()

    private val _profiles = MutableStateFlow<List<PanelProfile>>(emptyList())
    val profiles: StateFlow<List<PanelProfile>> = _profiles.asStateFlow()

    private val _activeProfileId = MutableStateFlow<String?>(null)
    val activeProfileId: StateFlow<String?> = _activeProfileId.asStateFlow()

    private val _configLoaded = MutableStateFlow(false)
    val configLoaded: StateFlow<Boolean> = _configLoaded.asStateFlow()

    private val _setupState = MutableStateFlow(SetupUiState())
    val setupState: StateFlow<SetupUiState> = _setupState.asStateFlow()

    private val _dashboard = MutableStateFlow(DashboardUiState())
    val dashboard: StateFlow<DashboardUiState> = _dashboard.asStateFlow()

    private val _containers = MutableStateFlow(ContainersUiState())
    val containers: StateFlow<ContainersUiState> = _containers.asStateFlow()

    private val _updateState = MutableStateFlow(UpdateUiState())
    val updateState: StateFlow<UpdateUiState> = _updateState.asStateFlow()

    private var api: PanelApi? = null
    private var apiGeneration = 0
    private var setupGeneration = 0
    private var dashboardRequest = 0
    private var containersRequest = 0

    val apiOrNull: PanelApi? get() = api

    init {
        checkUpdate(silent = true)
        viewModelScope.launch {
            repository.stateFlow.collect { state ->
                val active = state.profiles.firstOrNull { it.id == state.activeId }
                val newConfig = active?.let { PanelConfig(it.baseUrl, it.apiKey) }
                val changed = newConfig?.baseUrl != _config.value?.baseUrl ||
                    newConfig?.apiKey != _config.value?.apiKey
                _profiles.value = state.profiles
                _activeProfileId.value = state.activeId
                _config.value = newConfig
                api = newConfig?.let { PanelApi(it) }
                _configLoaded.value = true
                if (changed || newConfig == null) apiGeneration++
                if (newConfig != null && changed) {
                    _dashboard.value = DashboardUiState()
                    _containers.value = ContainersUiState()
                    loadDashboard()
                    loadContainers()
                }
            }
        }
    }

    fun saveAndTest(
        baseUrl: String,
        apiKey: String,
        name: String = "",
        profileId: String? = null,
    ) {
        val normalized = PanelConfig.normalizeUrl(baseUrl)
        val key = apiKey.trim()
        if (normalized.isEmpty() || key.isEmpty()) {
            _setupState.value = SetupUiState(error = "请输入面板地址和 API Key")
            return
        }
        _setupState.value = SetupUiState(loading = true)
        val generation = ++setupGeneration
        viewModelScope.launch {
            try {
                val tempConfig = PanelConfig(normalized, key)
                val data = PanelApi(tempConfig).loadDashboard()
                // The user may have cancelled or started another attempt while we were testing.
                if (generation != setupGeneration) return@launch
                repository.saveProfile(profileId, name, normalized, key)
                if (generation != setupGeneration) return@launch
                _setupState.value = SetupUiState(
                    success = "连接成功：${data.hostname.ifEmpty { "面板" }}",
                )
            } catch (e: Exception) {
                if (generation != setupGeneration) return@launch
                _setupState.value = SetupUiState(
                    error = (e as? PanelApiException)?.message ?: e.message ?: "连接失败",
                )
            }
        }
    }

    fun switchProfile(id: String) {
        setupGeneration++
        viewModelScope.launch {
            _setupState.value = SetupUiState()
            repository.switchProfile(id)
        }
    }

    fun deleteProfile(id: String) {
        viewModelScope.launch {
            repository.deleteProfile(id)
        }
    }

    fun clearSetupMessage() {
        setupGeneration++
        _setupState.value = SetupUiState()
    }

    fun loadDashboard(silent: Boolean = false) {
        val client = api ?: return
        val generation = apiGeneration
        val request = ++dashboardRequest
        if (!silent) {
            _dashboard.value = _dashboard.value.copy(loading = true, error = null)
        }
        viewModelScope.launch {
            try {
                val data = client.loadDashboard()
                // Drop responses for an older panel or an older refresh already superseded.
                if (generation != apiGeneration || request != dashboardRequest) return@launch
                _dashboard.value = DashboardUiState(data = data, loading = false, error = null)
            } catch (e: Exception) {
                if (generation != apiGeneration || request != dashboardRequest) return@launch
                val message = (e as? PanelApiException)?.message ?: e.message ?: "加载失败"
                if (silent && _dashboard.value.data != null) {
                    _dashboard.value = _dashboard.value.copy(error = message)
                } else {
                    _dashboard.value = DashboardUiState(
                        data = _dashboard.value.data,
                        loading = false,
                        error = message,
                    )
                }
            }
        }
    }

    fun loadContainers(state: String = "all") {
        val client = api ?: return
        val generation = apiGeneration
        val request = ++containersRequest
        _containers.value = _containers.value.copy(loading = true, error = null)
        viewModelScope.launch {
            try {
                val items = client.loadContainers(state = state)
                if (generation != apiGeneration || request != containersRequest) return@launch
                _containers.value = _containers.value.copy(
                    items = items,
                    loading = false,
                    error = null,
                )
            } catch (e: Exception) {
                if (generation != apiGeneration || request != containersRequest) return@launch
                val message = (e as? PanelApiException)?.message ?: e.message ?: "加载失败"
                _containers.value = _containers.value.copy(
                    loading = false,
                    error = message,
                )
            }
        }
    }

    fun operateContainer(name: String, operation: String) {
        val client = api ?: return
        if (_containers.value.operating) return
        val generation = apiGeneration
        _containers.value = _containers.value.copy(operating = true)
        viewModelScope.launch {
            try {
                client.operateContainer(listOf(name), operation)
                if (generation != apiGeneration) return@launch
                _containers.value = _containers.value.copy(operating = false)
                loadContainers()
            } catch (e: Exception) {
                if (generation != apiGeneration) return@launch
                val message = (e as? PanelApiException)?.message ?: e.message ?: "操作失败"
                _containers.value = _containers.value.copy(
                    operating = false,
                    error = message,
                )
            }
        }
    }

    fun clearContainersError() {
        _containers.value = _containers.value.copy(error = null)
    }

    fun logout() {
        setupGeneration++
        viewModelScope.launch {
            repository.clear()
            _dashboard.value = DashboardUiState()
            _containers.value = ContainersUiState()
            _setupState.value = SetupUiState()
        }
    }

    fun appVersionName(): String = updateManager.installedVersionName()

    fun checkUpdate(silent: Boolean = false) {
        val current = _updateState.value
        if (current.checking || current.downloading) return
        _updateState.value = current.copy(
            checking = true,
            error = null,
            message = null,
            info = if (silent) current.info else null,
        )
        viewModelScope.launch {
            try {
                val info = updateManager.checkForUpdate()
                val latest = _updateState.value
                // Keep the downloaded APK only if it is still the same release; a newer
                // release must be downloaded fresh instead of installing a stale package.
                val previousInfo = latest.info
                val sameRelease = info != null && previousInfo != null &&
                    previousInfo.versionCode == info.versionCode &&
                    previousInfo.apkUrl == info.apkUrl
                _updateState.value = latest.copy(
                    checking = false,
                    info = info,
                    error = null,
                    downloadedFile = if (sameRelease) latest.downloadedFile else null,
                    progress = if (sameRelease) latest.progress else 0,
                    message = if (info == null && !silent) "当前已是最新版本" else null,
                )
            } catch (e: Exception) {
                val message = (e as? PanelApiException)?.message ?: e.message ?: "检查更新失败"
                _updateState.value = _updateState.value.copy(
                    checking = false,
                    error = if (silent) null else message,
                )
            }
        }
    }

    fun downloadUpdate() {
        val info = _updateState.value.info ?: return
        if (_updateState.value.downloading) return
        _updateState.value = _updateState.value.copy(
            downloading = true,
            progress = 0,
            downloadedFile = null,
            error = null,
            message = null,
        )
        viewModelScope.launch {
            try {
                val file = updateManager.downloadApk(info) { progress ->
                    _updateState.value = _updateState.value.copy(progress = progress)
                }
                _updateState.value = _updateState.value.copy(
                    downloading = false,
                    progress = 100,
                    downloadedFile = file,
                )
            } catch (e: Exception) {
                val message = (e as? PanelApiException)?.message ?: e.message ?: "下载失败"
                _updateState.value = _updateState.value.copy(
                    downloading = false,
                    error = message,
                )
            }
        }
    }

    fun installDownloadedUpdate(): Boolean {
        val file = _updateState.value.downloadedFile ?: return false
        if (!file.exists()) {
            _updateState.value = _updateState.value.copy(
                downloadedFile = null,
                progress = 0,
                error = "安装包已失效，请重新下载",
            )
            return false
        }
        return try {
            val started = updateManager.installApk(file)
            _updateState.value = if (started) {
                _updateState.value.copy(error = null, message = null)
            } else {
                _updateState.value.copy(
                    error = null,
                    message = "请先在系统设置中允许「安装未知应用」，返回后再点一次安装",
                )
            }
            started
        } catch (e: Exception) {
            _updateState.value = _updateState.value.copy(error = e.message ?: "无法启动安装")
            false
        }
    }

    fun clearUpdateError() {
        _updateState.value = _updateState.value.copy(error = null)
    }
}
