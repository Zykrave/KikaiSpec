package com.zykrave.kikaispec.core.common

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object Formatters {
    fun formatBytes(bytes: Long): String {
        if (bytes < 0L) return "N/A"
        val kb = 1024.0
        val mb = kb * 1024.0
        val gb = mb * 1024.0
        val tb = gb * 1024.0
        return when {
            bytes >= tb -> String.format(Locale.US, "%.2f TB", bytes / tb)
            bytes >= gb -> String.format(Locale.US, "%.2f GB", bytes / gb)
            bytes >= mb -> String.format(Locale.US, "%.1f MB", bytes / mb)
            bytes >= kb -> String.format(Locale.US, "%.1f KB", bytes / kb)
            else -> "$bytes B"
        }
    }

    fun formatSpeedBps(bytesPerSec: Long): String {
        val safe = bytesPerSec.coerceAtLeast(0L)
        return when {
            safe >= 1024L * 1024L -> String.format(Locale.US, "%.2f MB/s", safe / (1024.0 * 1024.0))
            safe >= 1024L -> String.format(Locale.US, "%.1f KB/s", safe / 1024.0)
            else -> "$safe B/s"
        }
    }

    fun formatFrequencyKhz(khz: Long?): String {
        if (khz == null || khz <= 0L) return "N/A"
        return if (khz >= 1_000_000L) {
            String.format(Locale.US, "%.2f GHz", khz / 1_000_000.0)
        } else {
            String.format(Locale.US, "%.0f MHz", khz / 1_000.0)
        }
    }

    fun formatPercent(value: Float?): String {
        if (value == null || value.isNaN()) return "N/A"
        return String.format(Locale.US, "%.1f%%", value.coerceIn(0f, 100f))
    }

    fun formatTempC(value: Float?): String {
        if (value == null || value.isNaN()) return "N/A"
        return String.format(Locale.US, "%.1f °C", value)
    }

    fun formatUptime(uptimeMs: Long): String {
        val totalSeconds = (uptimeMs / 1000L).coerceAtLeast(0L)
        val days = totalSeconds / 86400
        val hours = (totalSeconds % 86400) / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return when {
            days > 0 -> "${days}d ${hours}h ${minutes}m"
            hours > 0 -> "${hours}h ${minutes}m ${seconds}s"
            else -> "${minutes}m ${seconds}s"
        }
    }

    fun formatDateTime(timestampMs: Long): String {
        if (timestampMs <= 0L) return "Unknown"
        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        return formatter.format(Date(timestampMs))
    }

    fun formatTimeShort(timestampMs: Long): String {
        val formatter = SimpleDateFormat("HH:mm:ss", Locale.US)
        return formatter.format(Date(timestampMs))
    }

    fun formatCurrentMa(microAmps: Int?): String {
        if (microAmps == null) return "N/A"
        val ma = microAmps / 1000.0
        val sign = if (ma > 0) "+" else ""
        return String.format(Locale.US, "%s%.0f mA", sign, ma)
    }

    fun formatVoltageV(milliVolts: Int?): String {
        if (milliVolts == null || milliVolts <= 0) return "N/A"
        return String.format(Locale.US, "%.3f V", milliVolts / 1000.0)
    }

    fun formatWatts(watts: Float?): String {
        if (watts == null || watts.isNaN()) return "N/A"
        return String.format(Locale.US, "%.2f W", abs(watts))
    }

    fun escapeCsv(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        return if (needsQuotes) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }
}

/**
 * Pure calculation helper for /proc/stat CPU utilization deltas.
 * Handles counter resets, idle wraparound, and invalid lines safely.
 */
object CpuDeltaCalculator {
    data class StatSample(val total: Long, val idle: Long)

    fun parseStatLine(line: String): StatSample? {
        val tokens = line.trim().split(Regex("\\s+"))
        if (tokens.size < 5 || !tokens[0].startsWith("cpu")) return null
        val values = tokens.drop(1).mapNotNull { it.toLongOrNull() }
        if (values.size < 4) return null
        val user = values[0]
        val nice = values[1]
        val system = values[2]
        val idle = values[3]
        val iowait = values.getOrElse(4) { 0L }
        val irq = values.getOrElse(5) { 0L }
        val softirq = values.getOrElse(6) { 0L }
        val steal = values.getOrElse(7) { 0L }
        val idleTotal = idle + iowait
        val total = user + nice + system + idleTotal + irq + softirq + steal
        if (total < 0L || idleTotal < 0L) return null
        return StatSample(total = total, idle = idleTotal)
    }

    fun computeUtilizationPercent(previous: StatSample?, current: StatSample?): Float? {
        if (previous == null || current == null) return null
        val totalDelta = current.total - previous.total
        val idleDelta = current.idle - previous.idle
        if (totalDelta <= 0L || idleDelta < 0L || idleDelta > totalDelta) return null
        val active = totalDelta - idleDelta
        return ((active.toDouble() / totalDelta.toDouble()) * 100.0).toFloat().coerceIn(0f, 100f)
    }
}
