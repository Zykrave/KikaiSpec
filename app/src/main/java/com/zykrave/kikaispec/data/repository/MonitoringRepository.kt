package com.zykrave.kikaispec.data.repository

import android.content.Context
import com.zykrave.kikaispec.core.database.BenchmarkResultEntity
import com.zykrave.kikaispec.core.database.KikaiDatabase
import com.zykrave.kikaispec.core.database.MetricSnapshotEntity
import com.zykrave.kikaispec.core.database.MonitoringSessionEntity
import com.zykrave.kikaispec.core.model.BatterySnapshot
import com.zykrave.kikaispec.core.model.CameraInfoItem
import com.zykrave.kikaispec.core.model.CpuSnapshot
import com.zykrave.kikaispec.core.model.DeviceSummary
import com.zykrave.kikaispec.core.model.DisplaySnapshot
import com.zykrave.kikaispec.core.model.GpuSnapshot
import com.zykrave.kikaispec.core.model.InstalledAppItem
import com.zykrave.kikaispec.core.model.MemorySnapshot
import com.zykrave.kikaispec.core.model.NetworkSnapshot
import com.zykrave.kikaispec.core.model.SensorInfoItem
import com.zykrave.kikaispec.core.model.StorageSnapshot
import com.zykrave.kikaispec.core.model.ThermalSnapshot
import com.zykrave.kikaispec.data.export.CsvExporter
import com.zykrave.kikaispec.data.shizuku.ShizukuManager
import com.zykrave.kikaispec.data.standard.BatteryThermalProvider
import com.zykrave.kikaispec.data.standard.CameraInfoProvider
import com.zykrave.kikaispec.data.standard.CpuInfoProvider
import com.zykrave.kikaispec.data.standard.DeviceInfoProvider
import com.zykrave.kikaispec.data.standard.GpuDisplayProvider
import com.zykrave.kikaispec.data.standard.InstalledAppsProvider
import com.zykrave.kikaispec.data.standard.MemoryInfoProvider
import com.zykrave.kikaispec.data.standard.NetworkInfoProvider
import com.zykrave.kikaispec.data.standard.SensorInfoProvider
import com.zykrave.kikaispec.data.standard.StorageInfoProvider
import kotlinx.coroutines.flow.Flow

data class LiveHardwareTick(
    val cpu: CpuSnapshot,
    val memory: MemorySnapshot,
    val battery: BatterySnapshot,
    val thermal: ThermalSnapshot,
    val network: NetworkSnapshot,
    val timestampMs: Long = System.currentTimeMillis()
)

class MonitoringRepository(
    context: Context,
    val database: KikaiDatabase,
    val shizukuManager: ShizukuManager,
    val csvExporter: CsvExporter
) {
    val deviceProvider = DeviceInfoProvider()
    val cpuProvider = CpuInfoProvider()
    val memoryProvider = MemoryInfoProvider(context)
    val batteryThermalProvider = BatteryThermalProvider(context)
    val storageProvider = StorageInfoProvider(context)
    val gpuDisplayProvider = GpuDisplayProvider(context)
    val networkProvider = NetworkInfoProvider(context)
    val cameraProvider = CameraInfoProvider(context)
    val sensorProvider = SensorInfoProvider(context)
    val appsProvider = InstalledAppsProvider(context)

    fun readDeviceSummary(): DeviceSummary = deviceProvider.getDeviceSummary()

    fun readLiveTick(): LiveHardwareTick {
        val cpu = cpuProvider.readSnapshot()
        val memory = memoryProvider.getMemorySnapshot()
        val battery = batteryThermalProvider.getBatterySnapshot()
        val thermal = batteryThermalProvider.getThermalSnapshot(battery.temperatureCelsius)
        val network = networkProvider.readSnapshot()
        return LiveHardwareTick(cpu, memory, battery, thermal, network)
    }

    fun readStorage(): StorageSnapshot = storageProvider.getStorageSnapshot()
    fun readGpu(): GpuSnapshot = gpuDisplayProvider.getGpuSnapshot()
    fun readDisplay(): DisplaySnapshot = gpuDisplayProvider.getDisplaySnapshot()
    fun readCameras(): List<CameraInfoItem> = cameraProvider.getCameras()
    fun readSensors(): List<SensorInfoItem> = sensorProvider.getAvailableSensors()
    fun readInstalledApps(): List<InstalledAppItem> = appsProvider.getVisibleApplications()

    fun observeRecentSnapshots(limit: Int = 200): Flow<List<MetricSnapshotEntity>> =
        database.telemetryDao().observeRecentSnapshots(limit)

    fun observeSnapshotCount(): Flow<Int> = database.telemetryDao().observeSnapshotCount()
    fun observeSessions(): Flow<List<MonitoringSessionEntity>> = database.sessionDao().observeSessions()
    fun observeBenchmarkResults(): Flow<List<BenchmarkResultEntity>> = database.benchmarkDao().observeResults()

    suspend fun saveBenchmarkResult(entity: BenchmarkResultEntity) {
        database.benchmarkDao().insertResult(entity)
    }

    suspend fun clearAllHistory() {
        database.telemetryDao().clearAllSnapshots()
        database.sessionDao().clearAllSessions()
        database.benchmarkDao().clearAllResults()
    }
}
