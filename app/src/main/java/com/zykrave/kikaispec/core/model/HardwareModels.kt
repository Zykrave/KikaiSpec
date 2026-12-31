package com.zykrave.kikaispec.core.model

import androidx.compose.runtime.Immutable

/**
 * Unified availability classification for every hardware reading in KikaiSpec.
 * Guarantees no fabricated or placeholder values are presented as real measurements.
 */
enum class AvailabilityStatus(val label: String) {
    AVAILABLE("Available"),
    RESTRICTED("Restricted"),
    UNSUPPORTED("Unsupported"),
    PERMISSION_REQUIRED("Permission Required"),
    TEMPORARILY_UNAVAILABLE("Unavailable")
}

/**
 * Data source origin for transparency and Shizuku separation.
 */
enum class MetricSource(val label: String) {
    ANDROID_FRAMEWORK("Android Framework"),
    PROC_FS("/proc filesystem"),
    SYS_FS("/sys filesystem"),
    EGL_GLES("OpenGL ES / EGL"),
    PACKAGE_MANAGER("PackageManager"),
    SHIZUKU("Shizuku (Read-Only)"),
    CALCULATED("Calculated from real counters")
}

@Immutable
data class MetricValue<out T>(
    val value: T?,
    val unit: String = "",
    val source: MetricSource = MetricSource.ANDROID_FRAMEWORK,
    val timestampMs: Long = System.currentTimeMillis(),
    val status: AvailabilityStatus = if (value != null) AvailabilityStatus.AVAILABLE else AvailabilityStatus.UNSUPPORTED,
    val note: String? = null
) {
    val isAvailable: Boolean
        get() = status == AvailabilityStatus.AVAILABLE && value != null
}

@Immutable
data class DeviceSummary(
    val manufacturer: String,
    val brand: String,
    val model: String,
    val device: String,
    val codename: String,
    val board: String,
    val hardware: String,
    val socManufacturer: String,
    val socModel: String,
    val product: String,
    val androidVersion: String,
    val apiLevel: Int,
    val securityPatch: String,
    val buildId: String,
    val buildDisplay: String,
    val buildType: String,
    val fingerprint: String,
    val kernelVersion: String,
    val bootloader: String,
    val abiList: List<String>,
    val is64Bit: Boolean,
    val uptimeMs: Long
)

@Immutable
data class CoreInfo(
    val index: Int,
    val currentFreqKhz: Long?,
    val minFreqKhz: Long?,
    val maxFreqKhz: Long?,
    val utilizationPercent: Float?,
    val isOnline: Boolean,
    val freqStatus: AvailabilityStatus
)

@Immutable
data class CpuSnapshot(
    val hardwareName: String,
    val architecture: String,
    val primaryAbi: String,
    val supportedAbis: List<String>,
    val coreCount: Int,
    val onlineCoreCount: Int,
    val cpuImplementer: String?,
    val processorFeatures: List<String>,
    val overallUtilization: MetricValue<Float>,
    val perCoreInfo: List<CoreInfo>,
    val utilizationSourceNote: String,
    val loadAverage: MetricValue<String>,
    val sysfsReadable: Boolean
)

@Immutable
data class MemorySnapshot(
    val totalRamBytes: Long,
    val availableRamBytes: Long,
    val usedRamBytes: Long,
    val utilizationPercent: Float,
    val thresholdBytes: Long,
    val isLowMemory: Boolean,
    val processUsedBytes: Long,
    val processTotalBytes: Long,
    val processMaxBytes: Long,
    val nativeHeapAllocatedBytes: Long,
    val timestampMs: Long = System.currentTimeMillis()
)

@Immutable
data class BatterySnapshot(
    val levelPercent: Int,
    val isCharging: Boolean,
    val statusLabel: String,
    val chargeSourceLabel: String,
    val healthLabel: String,
    val technology: String,
    val temperatureCelsius: MetricValue<Float>,
    val voltageMv: MetricValue<Int>,
    val currentMicroAmps: MetricValue<Int>,
    val powerWatts: MetricValue<Float>,
    val chargeCounterMah: MetricValue<Int>,
    val designCapacityNote: String,
    val cycleCount: MetricValue<Int>,
    val energyCounterNwh: MetricValue<Long>,
    val timestampMs: Long = System.currentTimeMillis()
)

@Immutable
data class ThermalZoneReading(
    val name: String,
    val type: String,
    val temperatureCelsius: Float,
    val source: MetricSource
)

@Immutable
data class ThermalSnapshot(
    val thermalStatusLabel: String,
    val thermalStatusCode: Int,
    val thermalHeadroom: MetricValue<Float>,
    val zones: List<ThermalZoneReading>,
    val cpuTemp: MetricValue<Float>,
    val gpuTemp: MetricValue<Float>,
    val batteryTemp: MetricValue<Float>,
    val note: String
)

@Immutable
data class StorageVolumeInfo(
    val name: String,
    val path: String,
    val isPrimary: Boolean,
    val isRemovable: Boolean,
    val isEmulated: Boolean,
    val totalBytes: Long,
    val availableBytes: Long,
    val usedBytes: Long,
    val utilizationPercent: Float,
    val filesystemType: String?
)

@Immutable
data class StorageSnapshot(
    val internalTotalBytes: Long,
    val internalAvailableBytes: Long,
    val internalUsedBytes: Long,
    val internalUtilizationPercent: Float,
    val volumes: List<StorageVolumeInfo>,
    val permissionNote: String
)

@Immutable
data class GpuSnapshot(
    val renderer: MetricValue<String>,
    val vendor: MetricValue<String>,
    val openGlEsVersion: String,
    val openGlFullVersion: MetricValue<String>,
    val glslVersion: MetricValue<String>,
    val vulkanSupported: Boolean,
    val vulkanVersion: MetricValue<String>,
    val vulkanComputeLevel: MetricValue<Int>,
    val maxTextureSize: MetricValue<Int>,
    val extensionsCount: Int,
    val topExtensions: List<String>,
    val gpuUtilization: MetricValue<Float>,
    val gpuTemperature: MetricValue<Float>
)

@Immutable
data class DisplayModeInfo(
    val modeId: Int,
    val widthPx: Int,
    val heightPx: Int,
    val refreshRateHz: Float,
    val isActive: Boolean
)

@Immutable
data class DisplaySnapshot(
    val widthPx: Int,
    val heightPx: Int,
    val densityDpi: Int,
    val densityScale: Float,
    val xdpi: Float,
    val ydpi: Float,
    val diagonalInchesEstimate: Float,
    val refreshRateHz: Float,
    val supportedModes: List<DisplayModeInfo>,
    val hdrCapabilities: List<String>,
    val isWideColorGamut: Boolean,
    val rotationDegrees: Int,
    val fontScale: Float
)

@Immutable
data class NetworkSnapshot(
    val isConnected: Boolean,
    val transportType: String,
    val isMetered: Boolean,
    val isValidated: Boolean,
    val isVpn: Boolean,
    val downstreamBandwidthKbps: Int,
    val upstreamBandwidthKbps: Int,
    val wifiConnected: Boolean,
    val wifiSsid: MetricValue<String>,
    val wifiLinkSpeedMbps: MetricValue<Int>,
    val wifiFrequencyMhz: MetricValue<Int>,
    val wifiRssiDbm: MetricValue<Int>,
    val ipAddresses: List<String>,
    val interfaceNames: List<String>,
    val downloadBytesPerSec: Long,
    val uploadBytesPerSec: Long,
    val totalRxBytes: Long,
    val totalTxBytes: Long,
    val timestampMs: Long = System.currentTimeMillis()
)

@Immutable
data class CameraInfoItem(
    val id: String,
    val facing: String,
    val megapixels: Float?,
    val maxResolution: String?,
    val supportedJpegSizes: List<String>,
    val supportedFpsRanges: List<String>,
    val hasFlash: Boolean,
    val hasAutoFocus: Boolean,
    val hardwareLevel: String,
    val physicalSizeMm: String?,
    val focalLengthsMm: List<Float>,
    val apertures: List<Float>,
    val rawSupported: Boolean
)

@Immutable
data class SensorInfoItem(
    val name: String,
    val vendor: String,
    val type: Int,
    val typeName: String,
    val version: Int,
    val maxRange: Float,
    val resolution: Float,
    val powerMa: Float,
    val isWakeUpSensor: Boolean
)

@Immutable
data class InstalledAppItem(
    val appName: String,
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val targetSdk: Int,
    val minSdk: Int?,
    val isSystemApp: Boolean,
    val firstInstallTimeMs: Long,
    val lastUpdateTimeMs: Long,
    val enabled: Boolean
)

@Immutable
data class ShizukuStatus(
    val isInstalled: Boolean,
    val isBinderAlive: Boolean,
    val isPermissionGranted: Boolean,
    val shouldShowRationale: Boolean,
    val serverUid: Int?,
    val serverVersion: Int?,
    val modeLabel: String,
    val extraDiagnosticSummary: String
)

enum class DashboardCardType(val key: String, val title: String) {
    CPU("cpu", "CPU"),
    RAM("ram", "RAM"),
    BATTERY("battery", "Battery"),
    STORAGE("storage", "Storage"),
    GPU("gpu", "GPU"),
    NETWORK("network", "Network")
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
    DARK_AMOLED("AMOLED")
}

enum class AccentPreset(val key: String, val label: String, val colorHex: Long) {
    RED("red", "Red", 0xFFD1243B),
    INDIGO("indigo", "Indigo", 0xFF5B3DF5),
    TEAL("teal", "Teal", 0xFF0E9F8E),
    BLUE("blue", "Blue", 0xFF2563EB),
    GREEN("green", "Green", 0xFF16A34A),
    AMBER("amber", "Amber", 0xFFD97706)
}

@Immutable
data class TelemetryPoint(
    val timestampMs: Long,
    val cpuPercent: Float,
    val ramPercent: Float,
    val batteryPercent: Int,
    val batteryTempC: Float,
    val downloadBps: Long,
    val uploadBps: Long
)

enum class BenchmarkKind(val label: String) {
    CPU("CPU Compute"),
    RAM("Memory Throughput"),
    STORAGE("Storage Sequential I/O"),
    SENSOR("Sensor Response"),
    DISPLAY("Display Capabilities"),
    CAMERA("Camera Capabilities"),
    NETWORK("Network State")
}

@Immutable
data class BenchmarkProgress(
    val kind: BenchmarkKind,
    val isRunning: Boolean = false,
    val progress: Float = 0f,
    val statusText: String = "",
    val primaryScore: String = "",
    val detailText: String = "",
    val completed: Boolean = false,
    val cancelled: Boolean = false,
    val error: String? = null
)
