package com.zykrave.kikaispec.ui

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zykrave.kikaispec.AppContainer
import com.zykrave.kikaispec.core.brand.AppBranding
import com.zykrave.kikaispec.core.database.BenchmarkResultEntity
import com.zykrave.kikaispec.core.update.AppUpdateInfo
import com.zykrave.kikaispec.core.update.UpdateChecker
import com.zykrave.kikaispec.core.database.MetricSnapshotEntity
import com.zykrave.kikaispec.core.database.MonitoringSessionEntity
import com.zykrave.kikaispec.core.datastore.UserPreferences
import com.zykrave.kikaispec.core.model.AccentPreset
import com.zykrave.kikaispec.core.model.BatterySnapshot
import com.zykrave.kikaispec.core.model.BenchmarkKind
import com.zykrave.kikaispec.core.model.BenchmarkProgress
import com.zykrave.kikaispec.core.model.CameraInfoItem
import com.zykrave.kikaispec.core.model.CpuSnapshot
import com.zykrave.kikaispec.core.model.DashboardCardType
import com.zykrave.kikaispec.core.model.DeviceSummary
import com.zykrave.kikaispec.core.model.DisplaySnapshot
import com.zykrave.kikaispec.core.model.GpuSnapshot
import com.zykrave.kikaispec.core.model.InstalledAppItem
import com.zykrave.kikaispec.core.model.MemorySnapshot
import com.zykrave.kikaispec.core.model.NetworkSnapshot
import com.zykrave.kikaispec.core.model.SensorInfoItem
import com.zykrave.kikaispec.core.model.ShizukuStatus
import com.zykrave.kikaispec.core.model.StorageSnapshot
import com.zykrave.kikaispec.core.model.TelemetryPoint
import com.zykrave.kikaispec.core.model.ThemeMode
import com.zykrave.kikaispec.core.model.ThermalSnapshot
import com.zykrave.kikaispec.service.MonitoringService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class LiveUiState(
    val device: DeviceSummary? = null,
    val cpu: CpuSnapshot? = null,
    val memory: MemorySnapshot? = null,
    val battery: BatterySnapshot? = null,
    val thermal: ThermalSnapshot? = null,
    val storage: StorageSnapshot? = null,
    val gpu: GpuSnapshot? = null,
    val display: DisplaySnapshot? = null,
    val network: NetworkSnapshot? = null,
    val cameras: List<CameraInfoItem> = emptyList(),
    val sensors: List<SensorInfoItem> = emptyList(),
    val installedApps: List<InstalledAppItem> = emptyList(),
    val history: List<TelemetryPoint> = emptyList(),
    val isMonitoringActive: Boolean = false,
    val appsLoaded: Boolean = false
)

class KikaiViewModel(private val container: AppContainer) : ViewModel() {
    private val repo = container.monitoringRepository
    private val prefsManager = container.preferencesManager

    private val _initialPreferencesLoaded = MutableStateFlow(false)
    val initialPreferencesLoaded: StateFlow<Boolean> = _initialPreferencesLoaded.asStateFlow()

    val preferences: StateFlow<UserPreferences> = prefsManager.preferencesFlow
        .onEach { _initialPreferencesLoaded.value = true }
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

    val shizukuStatus: StateFlow<ShizukuStatus> = repo.shizukuManager.status
    val backgroundServiceRunning: StateFlow<Boolean> = MonitoringService.isRunning

    val storedSnapshotCount: StateFlow<Int> = repo.observeSnapshotCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val sessions: StateFlow<List<MonitoringSessionEntity>> = repo.observeSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val benchmarkResults: StateFlow<List<BenchmarkResultEntity>> = repo.observeBenchmarkResults()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentDbSnapshots: StateFlow<List<MetricSnapshotEntity>> = repo.observeRecentSnapshots(120)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _liveState = MutableStateFlow(LiveUiState())
    val liveState: StateFlow<LiveUiState> = _liveState.asStateFlow()

    private val _selectedSensor = MutableStateFlow<SensorInfoItem?>(null)
    val selectedSensor: StateFlow<SensorInfoItem?> = _selectedSensor.asStateFlow()

    private val _sensorValues = MutableStateFlow<List<Float>>(emptyList())
    val sensorValues: StateFlow<List<Float>> = _sensorValues.asStateFlow()

    private val _sensorHistory = MutableStateFlow<List<Float>>(emptyList())
    val sensorHistory: StateFlow<List<Float>> = _sensorHistory.asStateFlow()

    private val _benchmarkStates = MutableStateFlow<Map<BenchmarkKind, BenchmarkProgress>>(emptyMap())
    val benchmarkStates: StateFlow<Map<BenchmarkKind, BenchmarkProgress>> = _benchmarkStates.asStateFlow()

    private val _availableUpdate = MutableStateFlow<AppUpdateInfo?>(null)
    val availableUpdate: StateFlow<AppUpdateInfo?> = _availableUpdate.asStateFlow()

    private var updateCheckStarted = false
    private var pollingJob: Job? = null
    private var sensorJob: Job? = null
    private val benchmarkJobs = mutableMapOf<BenchmarkKind, Job>()

    init {
        loadStaticHardwareData()
        checkForUpdates()
    }

    fun checkForUpdates() {
        if (updateCheckStarted) return
        updateCheckStarted = true
        viewModelScope.launch {
            val update = UpdateChecker.checkLatestRelease(AppBranding.versionName)
            if (update != null) {
                _availableUpdate.value = update
            }
        }
    }

    fun dismissUpdateDialog() {
        _availableUpdate.value = null
    }

    private fun loadStaticHardwareData() {
        viewModelScope.launch(Dispatchers.IO) {
            val device = repo.readDeviceSummary()
            val storage = repo.readStorage()
            val gpu = repo.readGpu()
            val display = repo.readDisplay()
            val cameras = repo.readCameras()
            val sensors = repo.readSensors()
            _liveState.value = _liveState.value.copy(
                device = device,
                storage = storage,
                gpu = gpu,
                display = display,
                cameras = cameras,
                sensors = sensors
            )
            val tick = repo.readLiveTick()
            appendTick(tick)
        }
    }

    fun loadInstalledAppsIfNeeded(force: Boolean = false) {
        if (_liveState.value.appsLoaded && !force) return
        viewModelScope.launch(Dispatchers.IO) {
            val apps = repo.readInstalledApps()
            _liveState.value = _liveState.value.copy(
                installedApps = apps,
                appsLoaded = true
            )
        }
    }

    fun refreshStaticSnapshots() {
        viewModelScope.launch(Dispatchers.IO) {
            val storage = repo.readStorage()
            val display = repo.readDisplay()
            val device = repo.readDeviceSummary()
            _liveState.value = _liveState.value.copy(
                device = device,
                storage = storage,
                display = display
            )
            appendTick(repo.readLiveTick())
        }
    }

    fun startForegroundPolling() {
        if (pollingJob?.isActive == true) return
        _liveState.value = _liveState.value.copy(isMonitoringActive = true)
        pollingJob = viewModelScope.launch(Dispatchers.IO) {
            while (isActive) {
                val tick = repo.readLiveTick()
                appendTick(tick)
                val interval = preferences.value.samplingIntervalMs.coerceIn(500L, 10_000L)
                delay(interval)
            }
        }
    }

    fun stopForegroundPolling() {
        pollingJob?.cancel()
        pollingJob = null
        _liveState.value = _liveState.value.copy(isMonitoringActive = false)
    }

    private fun appendTick(tick: com.zykrave.kikaispec.data.repository.LiveHardwareTick) {
        val current = _liveState.value
        val windowSec = preferences.value.historyWindowSeconds
        val intervalSec = (preferences.value.samplingIntervalMs / 1000.0).coerceAtLeast(0.5)
        val maxPoints = (windowSec / intervalSec).toInt().coerceIn(20, 120)

        val point = TelemetryPoint(
            timestampMs = tick.timestampMs,
            cpuPercent = tick.cpu.overallUtilization.value ?: -1f,
            ramPercent = tick.memory.utilizationPercent,
            batteryPercent = tick.battery.levelPercent,
            batteryTempC = tick.battery.temperatureCelsius.value ?: 0f,
            downloadBps = tick.network.downloadBytesPerSec,
            uploadBps = tick.network.uploadBytesPerSec
        )
        val updatedHistory = (current.history + point).takeLast(maxPoints)

        _liveState.value = current.copy(
            cpu = tick.cpu,
            memory = tick.memory,
            battery = tick.battery,
            thermal = tick.thermal,
            network = tick.network,
            history = updatedHistory
        )
    }

    // Live sensor sampling (only started with explicit user selection/consent)
    fun startSensorSampling(sensor: SensorInfoItem) {
        stopSensorSampling()
        _selectedSensor.value = sensor
        _sensorValues.value = emptyList()
        _sensorHistory.value = emptyList()
        sensorJob = viewModelScope.launch(Dispatchers.Default) {
            repo.sensorProvider.observeSensor(sensor.type, sensor.name).collect { vals ->
                _sensorValues.value = vals
                val magnitude = vals.firstOrNull() ?: 0f
                _sensorHistory.value = (_sensorHistory.value + magnitude).takeLast(50)
            }
        }
    }

    fun stopSensorSampling() {
        sensorJob?.cancel()
        sensorJob = null
        _selectedSensor.value = null
        _sensorValues.value = emptyList()
        _sensorHistory.value = emptyList()
    }

    // Diagnostics runner
    fun runBenchmark(kind: BenchmarkKind) {
        benchmarkJobs[kind]?.cancel()
        val startedAt = System.currentTimeMillis()
        benchmarkJobs[kind] = viewModelScope.launch {
            container.diagnosticsRunner.runBenchmark(kind).collect { progress ->
                _benchmarkStates.value = _benchmarkStates.value + (kind to progress)
                if (progress.completed && progress.primaryScore.isNotBlank()) {
                    repo.saveBenchmarkResult(
                        BenchmarkResultEntity(
                            timestampMs = System.currentTimeMillis(),
                            kind = kind.label,
                            primaryScore = progress.primaryScore,
                            detail = progress.detailText,
                            durationMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(1L)
                        )
                    )
                }
            }
        }
    }

    fun cancelBenchmark(kind: BenchmarkKind) {
        benchmarkJobs[kind]?.cancel()
        benchmarkJobs.remove(kind)
        _benchmarkStates.value = _benchmarkStates.value + (
            kind to BenchmarkProgress(kind = kind, cancelled = true, statusText = "Cancelled")
        )
    }

    // Preferences actions
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsManager.setThemeMode(mode) }
    }

    fun setAccentPreset(preset: AccentPreset) {
        viewModelScope.launch { prefsManager.setAccentPreset(preset) }
    }

    fun setUseDynamicAccent(enabled: Boolean) {
        viewModelScope.launch { prefsManager.setUseDynamicAccent(enabled) }
    }

    fun setSamplingInterval(intervalMs: Long) {
        viewModelScope.launch { prefsManager.setSamplingIntervalMs(intervalMs) }
    }

    fun setHistoryWindow(seconds: Int) {
        viewModelScope.launch { prefsManager.setHistoryWindowSeconds(seconds) }
    }

    fun toggleDashboardCard(card: DashboardCardType) {
        viewModelScope.launch { prefsManager.toggleCardVisibility(card) }
    }

    fun moveDashboardCard(card: DashboardCardType, delta: Int) {
        viewModelScope.launch { prefsManager.moveCard(card, delta) }
    }

    fun setBackgroundRecordHistory(enabled: Boolean) {
        viewModelScope.launch { prefsManager.setBackgroundRecordHistory(enabled) }
    }

    fun setBackgroundInterval(intervalMs: Long) {
        viewModelScope.launch { prefsManager.setBackgroundIntervalMs(intervalMs) }
    }

    fun clearAllHistory() {
        viewModelScope.launch(Dispatchers.IO) { repo.clearAllHistory() }
    }

    // Shizuku actions
    fun refreshShizuku() {
        repo.shizukuManager.refreshStatus()
    }

    fun requestShizukuPermission() {
        viewModelScope.launch {
            prefsManager.setShizukuEnabled(true)
            repo.shizukuManager.requestPermission()
        }
    }

    // Background service control
    fun startBackgroundMonitoring(context: Context) {
        MonitoringService.start(context)
    }

    fun stopBackgroundMonitoring(context: Context) {
        MonitoringService.stop(context)
    }

    // CSV Export
    suspend fun createExportShareIntent(): Intent = withContext(Dispatchers.IO) {
        val snaps = container.database.telemetryDao().getAllSnapshots()
        val bench = container.database.benchmarkDao().getAllResults()
        container.csvExporter.exportAndCreateShareIntent(snaps, bench)
    }

    override fun onCleared() {
        stopForegroundPolling()
        stopSensorSampling()
        benchmarkJobs.values.forEach { it.cancel() }
        super.onCleared()
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return KikaiViewModel(container) as T
        }
    }
}
