package com.zykrave.kikaispec.data.standard

import android.os.Build
import com.zykrave.kikaispec.core.common.CpuDeltaCalculator
import com.zykrave.kikaispec.core.model.AvailabilityStatus
import com.zykrave.kikaispec.core.model.CoreInfo
import com.zykrave.kikaispec.core.model.CpuSnapshot
import com.zykrave.kikaispec.core.model.MetricSource
import com.zykrave.kikaispec.core.model.MetricValue
import java.io.File

class CpuInfoProvider {
    private var previousTotalStat: CpuDeltaCalculator.StatSample? = null
    private val previousCoreStats = mutableMapOf<Int, CpuDeltaCalculator.StatSample>()
    private var cachedStaticInfo: StaticCpuInfo? = null

    private data class StaticCpuInfo(
        val hardwareName: String,
        val implementer: String?,
        val features: List<String>,
        val coreCount: Int
    )

    fun readSnapshot(): CpuSnapshot {
        val staticInfo = cachedStaticInfo ?: loadStaticInfo().also { cachedStaticInfo = it }
        val coreCount = staticInfo.coreCount.coerceAtLeast(1)

        var procStatReadable = false
        var overallPct: Float? = null
        val coreUtilMap = mutableMapOf<Int, Float>()

        try {
            val statFile = File("/proc/stat")
            if (statFile.exists() && statFile.canRead()) {
                val lines = statFile.readLines()
                procStatReadable = lines.isNotEmpty()
                lines.forEach { line ->
                    when {
                        line.startsWith("cpu ") -> {
                            val current = CpuDeltaCalculator.parseStatLine(line)
                            if (current != null) {
                                overallPct = CpuDeltaCalculator.computeUtilizationPercent(previousTotalStat, current)
                                previousTotalStat = current
                            }
                        }
                        line.startsWith("cpu") -> {
                            val label = line.substringBefore(' ')
                            val coreIdx = label.removePrefix("cpu").toIntOrNull()
                            if (coreIdx != null) {
                                val current = CpuDeltaCalculator.parseStatLine(line)
                                if (current != null) {
                                    CpuDeltaCalculator.computeUtilizationPercent(previousCoreStats[coreIdx], current)?.let {
                                        coreUtilMap[coreIdx] = it
                                    }
                                    previousCoreStats[coreIdx] = current
                                }
                            }
                        }
                    }
                }
            }
        } catch (_: Exception) {
            procStatReadable = false
        }

        val perCore = mutableListOf<CoreInfo>()
        var anySysfsReadable = false
        var onlineCount = 0

        for (i in 0 until coreCount) {
            val online = readLongFile("/sys/devices/system/cpu/cpu$i/online")?.let { it == 1L } ?: true
            if (online) onlineCount++
            val curFreq = readLongFile("/sys/devices/system/cpu/cpu$i/cpufreq/scaling_cur_freq")
                ?: readLongFile("/sys/devices/system/cpu/cpu$i/cpufreq/cpuinfo_cur_freq")
            val minFreq = readLongFile("/sys/devices/system/cpu/cpu$i/cpufreq/cpuinfo_min_freq")
                ?: readLongFile("/sys/devices/system/cpu/cpu$i/cpufreq/scaling_min_freq")
            val maxFreq = readLongFile("/sys/devices/system/cpu/cpu$i/cpufreq/cpuinfo_max_freq")
                ?: readLongFile("/sys/devices/system/cpu/cpu$i/cpufreq/scaling_max_freq")
            if (curFreq != null || minFreq != null || maxFreq != null) {
                anySysfsReadable = true
            }
            val freqStatus = when {
                !online -> AvailabilityStatus.TEMPORARILY_UNAVAILABLE
                curFreq != null || maxFreq != null -> AvailabilityStatus.AVAILABLE
                else -> AvailabilityStatus.RESTRICTED
            }
            perCore.add(
                CoreInfo(
                    index = i,
                    currentFreqKhz = curFreq,
                    minFreqKhz = minFreq,
                    maxFreqKhz = maxFreq,
                    utilizationPercent = coreUtilMap[i],
                    isOnline = online,
                    freqStatus = freqStatus
                )
            )
        }

        val overallMetric = when {
            overallPct != null -> MetricValue(
                value = overallPct,
                unit = "%",
                source = MetricSource.PROC_FS,
                status = AvailabilityStatus.AVAILABLE,
                note = "Delta calculated from /proc/stat jiffies counters."
            )
            procStatReadable -> MetricValue(
                value = null,
                unit = "%",
                source = MetricSource.PROC_FS,
                status = AvailabilityStatus.TEMPORARILY_UNAVAILABLE,
                note = "Baseline sample captured; waiting for next interval delta."
            )
            else -> MetricValue(
                value = null,
                unit = "%",
                source = MetricSource.PROC_FS,
                status = AvailabilityStatus.RESTRICTED,
                note = "SELinux on Android 8+ blocks unprivileged apps from reading /proc/stat."
            )
        }

        val loadAvg = readLoadAverage()
        val note = when {
            procStatReadable -> "Live utilization from /proc/stat."
            anySysfsReadable -> "/proc/stat is restricted by Android SELinux; showing real per-core frequencies from sysfs."
            else -> "Both /proc/stat and cpufreq sysfs are restricted by SELinux on this device/ROM. Static specs remain accurate."
        }

        return CpuSnapshot(
            hardwareName = staticInfo.hardwareName,
            architecture = System.getProperty("os.arch") ?: "Unknown",
            primaryAbi = Build.SUPPORTED_ABIS.firstOrNull() ?: "Unknown",
            supportedAbis = Build.SUPPORTED_ABIS.toList(),
            coreCount = coreCount,
            onlineCoreCount = onlineCount.coerceAtLeast(1),
            cpuImplementer = staticInfo.implementer,
            processorFeatures = staticInfo.features,
            overallUtilization = overallMetric,
            perCoreInfo = perCore,
            utilizationSourceNote = note,
            loadAverage = loadAvg,
            sysfsReadable = anySysfsReadable
        )
    }

    private fun readLoadAverage(): MetricValue<String> {
        return try {
            val file = File("/proc/loadavg")
            if (file.canRead()) {
                val tokens = file.readText().trim().split(Regex("\\s+"))
                if (tokens.size >= 3) {
                    MetricValue(
                        value = "${tokens[0]} / ${tokens[1]} / ${tokens[2]}",
                        unit = "1m/5m/15m",
                        source = MetricSource.PROC_FS,
                        status = AvailabilityStatus.AVAILABLE
                    )
                } else {
                    MetricValue(null, source = MetricSource.PROC_FS, status = AvailabilityStatus.TEMPORARILY_UNAVAILABLE)
                }
            } else {
                MetricValue(
                    value = null,
                    source = MetricSource.PROC_FS,
                    status = AvailabilityStatus.RESTRICTED,
                    note = "/proc/loadavg is restricted on this Android build."
                )
            }
        } catch (_: Exception) {
            MetricValue(null, source = MetricSource.PROC_FS, status = AvailabilityStatus.RESTRICTED)
        }
    }

    private fun loadStaticInfo(): StaticCpuInfo {
        var hardware: String? = null
        var implementer: String? = null
        val features = mutableSetOf<String>()
        var processorEntries = 0

        try {
            val file = File("/proc/cpuinfo")
            if (file.canRead()) {
                file.forEachLine { line ->
                    val idx = line.indexOf(':')
                    if (idx > 0) {
                        val key = line.substring(0, idx).trim().lowercase()
                        val value = line.substring(idx + 1).trim()
                        when (key) {
                            "processor" -> processorEntries++
                            "hardware", "model name" -> if (hardware == null && value.isNotBlank()) hardware = value
                            "cpu implementer" -> if (implementer == null && value.isNotBlank()) implementer = decodeImplementer(value)
                            "features", "flags" -> features.addAll(value.split(Regex("\\s+")).filter { it.isNotBlank() })
                        }
                    }
                }
            }
        } catch (_: Exception) {
            // Gracefully fallback to Build/Runtime APIs
        }

        val resolvedHardware = hardware
            ?: if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && Build.SOC_MODEL != Build.UNKNOWN) {
                "${Build.SOC_MANUFACTURER} ${Build.SOC_MODEL}".trim()
            } else {
                Build.HARDWARE
            }

        val detectedCores = maxOf(
            Runtime.getRuntime().availableProcessors(),
            processorEntries,
            countSysfsCpuDirs()
        )

        return StaticCpuInfo(
            hardwareName = resolvedHardware,
            implementer = implementer,
            features = features.toList().sorted(),
            coreCount = detectedCores
        )
    }

    private fun countSysfsCpuDirs(): Int = try {
        val dir = File("/sys/devices/system/cpu")
        dir.listFiles { f -> f.isDirectory && f.name.matches(Regex("cpu\\d+")) }?.size ?: 0
    } catch (_: Exception) {
        0
    }

    private fun readLongFile(path: String): Long? = try {
        val file = File(path)
        if (file.exists() && file.canRead()) {
            file.readText().trim().toLongOrNull()
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }

    private fun decodeImplementer(hex: String): String = when (hex.lowercase()) {
        "0x41" -> "ARM (0x41)"
        "0x42" -> "Broadcom (0x42)"
        "0x43" -> "Cavium (0x43)"
        "0x4e" -> "NVIDIA (0x4e)"
        "0x51" -> "Qualcomm (0x51)"
        "0x53" -> "Samsung (0x53)"
        "0x61" -> "Apple (0x61)"
        "0x69" -> "Intel (0x69)"
        else -> hex
    }
}
