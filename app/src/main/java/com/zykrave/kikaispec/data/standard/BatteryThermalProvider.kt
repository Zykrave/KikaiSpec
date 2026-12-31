package com.zykrave.kikaispec.data.standard

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import com.zykrave.kikaispec.core.model.AvailabilityStatus
import com.zykrave.kikaispec.core.model.BatterySnapshot
import com.zykrave.kikaispec.core.model.MetricSource
import com.zykrave.kikaispec.core.model.MetricValue
import com.zykrave.kikaispec.core.model.ThermalSnapshot
import com.zykrave.kikaispec.core.model.ThermalZoneReading
import java.io.File

class BatteryThermalProvider(private val context: Context) {
    private val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
    private val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager

    fun getBatterySnapshot(): BatterySnapshot {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))

        val levelRaw = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scaleRaw = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val levelPct = if (levelRaw >= 0 && scaleRaw > 0) {
            ((levelRaw.toFloat() / scaleRaw.toFloat()) * 100f).toInt().coerceIn(0, 100)
        } else {
            batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.coerceIn(0, 100) ?: 0
        }

        val statusInt = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
            ?: BatteryManager.BATTERY_STATUS_UNKNOWN
        val statusLabel = when (statusInt) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not Charging"
            else -> "Unknown"
        }
        val isCharging = statusInt == BatteryManager.BATTERY_STATUS_CHARGING ||
            statusInt == BatteryManager.BATTERY_STATUS_FULL

        val plugged = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val sourceLabel = when {
            plugged and BatteryManager.BATTERY_PLUGGED_AC != 0 -> "AC Wall Adapter"
            plugged and BatteryManager.BATTERY_PLUGGED_USB != 0 -> "USB"
            plugged and BatteryManager.BATTERY_PLUGGED_WIRELESS != 0 -> "Wireless Qi"
            plugged and BatteryManager.BATTERY_PLUGGED_DOCK != 0 -> "Dock"
            else -> "Battery (Unplugged)"
        }

        val healthInt = intent?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)
            ?: BatteryManager.BATTERY_HEALTH_UNKNOWN
        val healthLabel = when (healthInt) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
            BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> "Failure"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            else -> "Unknown"
        }

        val tech = intent?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)?.ifBlank { "Unavailable" } ?: "Unavailable"

        val tempRaw = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE) ?: Int.MIN_VALUE
        val tempMetric = if (tempRaw != Int.MIN_VALUE && tempRaw > -500 && tempRaw < 1500) {
            MetricValue(
                value = tempRaw / 10f,
                unit = "°C",
                source = MetricSource.ANDROID_FRAMEWORK,
                status = AvailabilityStatus.AVAILABLE,
                note = "Battery sensor only — distinct from CPU/SoC die temperature."
            )
        } else {
            MetricValue(null, "°C", MetricSource.ANDROID_FRAMEWORK, status = AvailabilityStatus.UNSUPPORTED)
        }

        val voltRaw = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1) ?: -1
        val voltMetric = if (voltRaw > 0) {
            MetricValue(voltRaw, "mV", MetricSource.ANDROID_FRAMEWORK, status = AvailabilityStatus.AVAILABLE)
        } else {
            MetricValue(null, "mV", MetricSource.ANDROID_FRAMEWORK, status = AvailabilityStatus.UNSUPPORTED)
        }

        val currentNow = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
            ?.takeIf { it != Int.MIN_VALUE && it != 0 }
        val currentMetric = if (currentNow != null) {
            MetricValue(
                value = currentNow,
                unit = "µA",
                source = MetricSource.ANDROID_FRAMEWORK,
                status = AvailabilityStatus.AVAILABLE,
                note = "Reported via BATTERY_PROPERTY_CURRENT_NOW. Polarity varies by OEM."
            )
        } else {
            MetricValue(
                value = null,
                unit = "µA",
                source = MetricSource.ANDROID_FRAMEWORK,
                status = AvailabilityStatus.UNSUPPORTED,
                note = "Device fuel gauge does not report instantaneous current."
            )
        }

        val powerMetric = if (voltMetric.value != null && currentNow != null) {
            val watts = (voltMetric.value / 1000f) * (currentNow / 1_000_000f)
            MetricValue(
                value = watts,
                unit = "W",
                source = MetricSource.CALCULATED,
                status = AvailabilityStatus.AVAILABLE,
                note = "Calculated as Voltage × Current."
            )
        } else {
            MetricValue(null, "W", MetricSource.CALCULATED, status = AvailabilityStatus.UNSUPPORTED)
        }

        val chargeCounterUah = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)
            ?.takeIf { it > 0 && it != Int.MIN_VALUE }
        val chargeCounterMetric = if (chargeCounterUah != null) {
            MetricValue(
                value = chargeCounterUah / 1000,
                unit = "mAh",
                source = MetricSource.ANDROID_FRAMEWORK,
                status = AvailabilityStatus.AVAILABLE,
                note = "Remaining charge counter, not total design capacity."
            )
        } else {
            MetricValue(null, "mAh", MetricSource.ANDROID_FRAMEWORK, status = AvailabilityStatus.UNSUPPORTED)
        }

        val energyNwh = batteryManager?.getLongProperty(BatteryManager.BATTERY_PROPERTY_ENERGY_COUNTER)
            ?.takeIf { it > 0L && it != Long.MIN_VALUE }
        val energyMetric = if (energyNwh != null) {
            MetricValue(energyNwh, "nWh", MetricSource.ANDROID_FRAMEWORK, status = AvailabilityStatus.AVAILABLE)
        } else {
            MetricValue(null, "nWh", MetricSource.ANDROID_FRAMEWORK, status = AvailabilityStatus.UNSUPPORTED)
        }

        val cycleCountMetric = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val cycles = intent?.getIntExtra(BatteryManager.EXTRA_CYCLE_COUNT, -1) ?: -1
            if (cycles >= 0) {
                MetricValue(
                    value = cycles,
                    unit = "cycles",
                    source = MetricSource.ANDROID_FRAMEWORK,
                    status = AvailabilityStatus.AVAILABLE
                )
            } else {
                MetricValue(
                    value = null,
                    unit = "cycles",
                    source = MetricSource.ANDROID_FRAMEWORK,
                    status = AvailabilityStatus.RESTRICTED,
                    note = "Android 14+ returned no cycle count for this battery driver."
                )
            }
        } else {
            MetricValue(
                value = null,
                unit = "cycles",
                source = MetricSource.ANDROID_FRAMEWORK,
                status = AvailabilityStatus.UNSUPPORTED,
                note = "Official cycle count API requires Android 14 (API 34+)."
            )
        }

        return BatterySnapshot(
            levelPercent = levelPct,
            isCharging = isCharging,
            statusLabel = statusLabel,
            chargeSourceLabel = sourceLabel,
            healthLabel = healthLabel,
            technology = tech,
            temperatureCelsius = tempMetric,
            voltageMv = voltMetric,
            currentMicroAmps = currentMetric,
            powerWatts = powerMetric,
            chargeCounterMah = chargeCounterMetric,
            designCapacityNote = "Android does not expose a guaranteed public API for rated design capacity; KikaiSpec avoids hidden reflection guesses.",
            cycleCount = cycleCountMetric,
            energyCounterNwh = energyMetric
        )
    }

    fun getThermalSnapshot(batteryTempMetric: MetricValue<Float>): ThermalSnapshot {
        val statusCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && powerManager != null) {
            powerManager.currentThermalStatus
        } else {
            -1
        }
        val statusLabel = when (statusCode) {
            PowerManager.THERMAL_STATUS_NONE -> "None (Nominal)"
            PowerManager.THERMAL_STATUS_LIGHT -> "Light Throttling"
            PowerManager.THERMAL_STATUS_MODERATE -> "Moderate Throttling"
            PowerManager.THERMAL_STATUS_SEVERE -> "Severe Throttling"
            PowerManager.THERMAL_STATUS_CRITICAL -> "Critical"
            PowerManager.THERMAL_STATUS_EMERGENCY -> "Emergency"
            PowerManager.THERMAL_STATUS_SHUTDOWN -> "Shutdown Imminent"
            else -> "Unavailable (API 29+)"
        }

        val headroomMetric = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && powerManager != null) {
            val valFloat = try {
                powerManager.getThermalHeadroom(10)
            } catch (_: Exception) {
                Float.NaN
            }
            if (!valFloat.isNaN() && valFloat >= 0f) {
                MetricValue(
                    value = valFloat,
                    unit = "ratio (1.0 = severe)",
                    source = MetricSource.ANDROID_FRAMEWORK,
                    status = AvailabilityStatus.AVAILABLE,
                    note = "10-second forecast relative to severe throttling threshold."
                )
            } else {
                MetricValue(
                    value = null,
                    unit = "ratio",
                    source = MetricSource.ANDROID_FRAMEWORK,
                    status = AvailabilityStatus.TEMPORARILY_UNAVAILABLE,
                    note = "Device thermal HAL did not report a forecast headroom value."
                )
            }
        } else {
            MetricValue(
                value = null,
                unit = "ratio",
                source = MetricSource.ANDROID_FRAMEWORK,
                status = AvailabilityStatus.UNSUPPORTED,
                note = "Thermal headroom forecast requires Android 11 (API 30+)."
            )
        }

        val zones = readThermalZones()
        val cpuZone = zones.firstOrNull {
            it.type.contains("cpu", ignoreCase = true) || it.type.contains("soc", ignoreCase = true)
        }
        val gpuZone = zones.firstOrNull { it.type.contains("gpu", ignoreCase = true) }

        val cpuTemp = if (cpuZone != null) {
            MetricValue(cpuZone.temperatureCelsius, "°C", MetricSource.SYS_FS, status = AvailabilityStatus.AVAILABLE, note = "Zone: ${cpuZone.type}")
        } else {
            MetricValue(null, "°C", MetricSource.SYS_FS, status = AvailabilityStatus.RESTRICTED, note = "CPU die temperature is not exposed to apps on this device.")
        }

        val gpuTemp = if (gpuZone != null) {
            MetricValue(gpuZone.temperatureCelsius, "°C", MetricSource.SYS_FS, status = AvailabilityStatus.AVAILABLE, note = "Zone: ${gpuZone.type}")
        } else {
            MetricValue(null, "°C", MetricSource.SYS_FS, status = AvailabilityStatus.RESTRICTED, note = "GPU temperature is not exposed to apps on this device.")
        }

        return ThermalSnapshot(
            thermalStatusLabel = statusLabel,
            thermalStatusCode = statusCode,
            thermalHeadroom = headroomMetric,
            zones = zones,
            cpuTemp = cpuTemp,
            gpuTemp = gpuTemp,
            batteryTemp = batteryTempMetric,
            note = "Battery temperature comes from BatteryManager. CPU/GPU temperatures are shown only when a trustworthy thermal zone is readable."
        )
    }

    private fun readThermalZones(): List<ThermalZoneReading> {
        val result = mutableListOf<ThermalZoneReading>()
        try {
            val base = File("/sys/class/thermal")
            if (!base.exists() || !base.canRead()) return emptyList()
            val dirs = base.listFiles { f -> f.isDirectory && f.name.startsWith("thermal_zone") }
                ?.sortedBy { it.name }
                ?: return emptyList()

            for (dir in dirs.take(24)) {
                val typeFile = File(dir, "type")
                val tempFile = File(dir, "temp")
                if (!typeFile.canRead() || !tempFile.canRead()) continue
                val type = typeFile.readText().trim().ifBlank { dir.name }
                val raw = tempFile.readText().trim().toFloatOrNull() ?: continue
                val celsius = if (raw > 200f || raw < -200f) raw / 1000f else raw
                if (celsius in -30f..135f) {
                    result.add(
                        ThermalZoneReading(
                            name = dir.name,
                            type = type,
                            temperatureCelsius = celsius,
                            source = MetricSource.SYS_FS
                        )
                    )
                }
            }
        } catch (_: Exception) {
            // Restricted by SELinux
        }
        return result
    }
}
