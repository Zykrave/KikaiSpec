package com.zykrave.kikaispec.data.export

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.zykrave.kikaispec.core.brand.AppBranding
import com.zykrave.kikaispec.core.common.Formatters
import com.zykrave.kikaispec.core.database.BenchmarkResultEntity
import com.zykrave.kikaispec.core.database.MetricSnapshotEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CsvExporter(private val context: Context) {

    fun buildTelemetryCsv(snapshots: List<MetricSnapshotEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("timestamp_iso,timestamp_ms,cpu_percent,ram_percent,ram_used_bytes,battery_percent,battery_temp_c,download_bps,upload_bps,session_id")
        snapshots.forEach { s ->
            val row = listOf(
                Formatters.escapeCsv(Formatters.formatDateTime(s.timestampMs)),
                s.timestampMs.toString(),
                s.cpuUtilizationPercent?.let { String.format(Locale.US, "%.2f", it) } ?: "",
                String.format(Locale.US, "%.2f", s.ramUtilizationPercent),
                s.ramUsedBytes.toString(),
                s.batteryPercent.toString(),
                s.batteryTempCelsius?.let { String.format(Locale.US, "%.2f", it) } ?: "",
                s.downloadBytesPerSec.toString(),
                s.uploadBytesPerSec.toString(),
                s.sessionId?.toString() ?: ""
            )
            sb.appendLine(row.joinToString(","))
        }
        return sb.toString()
    }

    fun buildBenchmarksCsv(results: List<BenchmarkResultEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("timestamp_iso,kind,primary_score,detail,duration_ms")
        results.forEach { r ->
            val row = listOf(
                Formatters.escapeCsv(Formatters.formatDateTime(r.timestampMs)),
                Formatters.escapeCsv(r.kind),
                Formatters.escapeCsv(r.primaryScore),
                Formatters.escapeCsv(r.detail),
                r.durationMs.toString()
            )
            sb.appendLine(row.joinToString(","))
        }
        return sb.toString()
    }

    suspend fun exportAndCreateShareIntent(
        snapshots: List<MetricSnapshotEntity>,
        benchmarks: List<BenchmarkResultEntity>
    ): Intent = withContext(Dispatchers.IO) {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val file = File(exportDir, "kikaispec_export_$stamp.csv")

        val content = buildString {
            appendLine("# ${AppBranding.APP_NAME} v${AppBranding.versionName} (${AppBranding.APPLICATION_ID}) Local Telemetry Export")
            appendLine("# Generated: ${Formatters.formatDateTime(System.currentTimeMillis())}")
            appendLine()
            appendLine("[TELEMETRY_HISTORY]")
            append(buildTelemetryCsv(snapshots))
            appendLine()
            appendLine("[BENCHMARK_RESULTS]")
            append(buildBenchmarksCsv(benchmarks))
        }
        file.writeText(content)

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "KikaiSpec Telemetry Export ($stamp)")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
