package com.zykrave.kikaispec.feature.diagnostics

import android.content.Context
import android.os.Build
import android.os.PowerManager
import com.zykrave.kikaispec.core.common.Formatters
import com.zykrave.kikaispec.core.model.BenchmarkKind
import com.zykrave.kikaispec.core.model.BenchmarkProgress
import com.zykrave.kikaispec.data.standard.CameraInfoProvider
import com.zykrave.kikaispec.data.standard.GpuDisplayProvider
import com.zykrave.kikaispec.data.standard.NetworkInfoProvider
import com.zykrave.kikaispec.data.standard.SensorInfoProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.sqrt

/**
 * Real, cancellable, thermally-safe hardware benchmarks and diagnostic checks.
 * Never fabricates scores; respects workload bounds and cleans up temporary test files.
 */
class DiagnosticsRunner(
    private val context: Context,
    private val gpuDisplayProvider: GpuDisplayProvider,
    private val sensorProvider: SensorInfoProvider,
    private val cameraProvider: CameraInfoProvider,
    private val networkProvider: NetworkInfoProvider
) {
    private val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager

    fun isThermallySafe(): Pair<Boolean, String> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && powerManager != null) {
            val status = powerManager.currentThermalStatus
            if (status >= PowerManager.THERMAL_STATUS_SEVERE) {
                return false to "Device thermal status is SEVERE or higher. Let the device cool before running heavy benchmarks."
            }
        }
        return true to "Thermal conditions nominal"
    }

    fun runBenchmark(kind: BenchmarkKind): Flow<BenchmarkProgress> = when (kind) {
        BenchmarkKind.CPU -> runCpuBenchmark()
        BenchmarkKind.RAM -> runRamBenchmark()
        BenchmarkKind.STORAGE -> runStorageBenchmark()
        BenchmarkKind.SENSOR -> runSensorCheck()
        BenchmarkKind.DISPLAY -> runDisplayCheck()
        BenchmarkKind.CAMERA -> runCameraCheck()
        BenchmarkKind.NETWORK -> runNetworkCheck()
    }

    private fun runCpuBenchmark(): Flow<BenchmarkProgress> = flow {
        val (safe, msg) = isThermallySafe()
        if (!safe) {
            emit(BenchmarkProgress(BenchmarkKind.CPU, error = msg))
            return@flow
        }

        val cores = Runtime.getRuntime().availableProcessors().coerceIn(1, 16)
        emit(BenchmarkProgress(BenchmarkKind.CPU, isRunning = true, progress = 0.05f, statusText = "Running controlled prime sieve across $cores threads..."))

        val startMs = System.currentTimeMillis()
        val rounds = 4
        var totalPrimesFound = 0L

        try {
            val ctx = currentCoroutineContext()
            for (r in 1..rounds) {
                ctx.ensureActive()
                val (thermalOk, thermalMsg) = isThermallySafe()
                if (!thermalOk) {
                    emit(BenchmarkProgress(BenchmarkKind.CPU, error = "Stopped early: $thermalMsg"))
                    return@flow
                }
                val workers = kotlinx.coroutines.coroutineScope {
                    (0 until cores).map { workerIdx ->
                        async(Dispatchers.Default) {
                            val startN = 2 + workerIdx * 20_000
                            val endN = startN + 20_000
                            var count = 0L
                            for (n in startN until endN) {
                                if (isPrime(n)) count++
                            }
                            count
                        }
                    }
                }
                totalPrimesFound += workers.awaitAll().sum()
                val prog = r.toFloat() / rounds.toFloat()
                emit(
                    BenchmarkProgress(
                        BenchmarkKind.CPU,
                        isRunning = true,
                        progress = prog,
                        statusText = "Completed round $r of $rounds ($totalPrimesFound primes verified)..."
                    )
                )
            }
            val elapsedMs = (System.currentTimeMillis() - startMs).coerceAtLeast(1L)
            val primesPerSec = (totalPrimesFound * 1000.0 / elapsedMs).toLong()
            emit(
                BenchmarkProgress(
                    kind = BenchmarkKind.CPU,
                    isRunning = false,
                    progress = 1f,
                    statusText = "Finished in ${elapsedMs} ms",
                    primaryScore = "$primesPerSec primes/s",
                    detailText = "$cores threads • $totalPrimesFound primes found • Duration: ${elapsedMs} ms (real JVM compute, no synthetic scaling).",
                    completed = true
                )
            )
        } catch (ce: CancellationException) {
            emit(BenchmarkProgress(BenchmarkKind.CPU, cancelled = true, statusText = "Cancelled by user"))
            throw ce
        }
    }.flowOn(Dispatchers.Default)

    private fun runRamBenchmark(): Flow<BenchmarkProgress> = flow {
        val maxSafeBytes = 32 * 1024 * 1024 // 32 MB bounded buffer
        val availableHeap = Runtime.getRuntime().maxMemory() - (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory())
        val bufferSize = minOf(maxSafeBytes.toLong(), availableHeap / 4L).coerceAtLeast(4 * 1024 * 1024L).toInt()
        val iterations = 12

        emit(BenchmarkProgress(BenchmarkKind.RAM, isRunning = true, progress = 0.05f, statusText = "Allocating ${Formatters.formatBytes(bufferSize.toLong())} test buffer..."))

        try {
            val source = ByteArray(bufferSize)
            val dest = ByteArray(bufferSize)
            var totalBytesProcessed = 0L
            val startNs = System.nanoTime()

            for (i in 1..iterations) {
                currentCoroutineContext().ensureActive()
                val fill = (i * 31).toByte()
                source.fill(fill)
                System.arraycopy(source, 0, dest, 0, bufferSize)
                var checksum = 0L
                var idx = 0
                while (idx < bufferSize) {
                    checksum += dest[idx]
                    idx += 64
                }
                if (checksum == Long.MIN_VALUE) emit(BenchmarkProgress(BenchmarkKind.RAM, statusText = "")) // prevent dead-code elimination
                totalBytesProcessed += bufferSize * 2L
                emit(
                    BenchmarkProgress(
                        BenchmarkKind.RAM,
                        isRunning = true,
                        progress = i.toFloat() / iterations.toFloat(),
                        statusText = "Write + copy pass $i / $iterations..."
                    )
                )
            }

            val elapsedSec = ((System.nanoTime() - startNs) / 1_000_000_000.0).coerceAtLeast(0.001)
            val throughputMbS = (totalBytesProcessed / (1024.0 * 1024.0)) / elapsedSec
            val score = String.format(Locale.US, "%.0f MB/s", throughputMbS)
            emit(
                BenchmarkProgress(
                    kind = BenchmarkKind.RAM,
                    progress = 1f,
                    statusText = "Buffer released",
                    primaryScore = score,
                    detailText = "Sequential write + copy using safe ${Formatters.formatBytes(bufferSize.toLong())} heap buffer × $iterations passes. JVM GC may influence peak speed.",
                    completed = true
                )
            )
        } catch (ce: CancellationException) {
            emit(BenchmarkProgress(BenchmarkKind.RAM, cancelled = true, statusText = "Cancelled by user"))
            throw ce
        } catch (oom: OutOfMemoryError) {
            emit(BenchmarkProgress(BenchmarkKind.RAM, error = "Stopped safely: insufficient JVM heap for test buffer."))
        }
    }.flowOn(Dispatchers.Default)

    private fun runStorageBenchmark(): Flow<BenchmarkProgress> = flow {
        val testSizeBytes = 16 * 1024 * 1024 // 16 MB non-destructive sequential test
        val chunkSize = 256 * 1024
        val tempFile = File(context.cacheDir, "kikaispec_io_test.tmp")

        emit(BenchmarkProgress(BenchmarkKind.STORAGE, isRunning = true, progress = 0.05f, statusText = "Preparing 16 MB temporary file in app cache..."))

        try {
            val chunk = ByteArray(chunkSize) { (it % 251).toByte() }
            val totalChunks = testSizeBytes / chunkSize

            val writeStartNs = System.nanoTime()
            FileOutputStream(tempFile).use { fos ->
                for (i in 1..totalChunks) {
                    currentCoroutineContext().ensureActive()
                    fos.write(chunk)
                    if (i % 8 == 0) {
                        emit(
                            BenchmarkProgress(
                                BenchmarkKind.STORAGE,
                                isRunning = true,
                                progress = (i.toFloat() / totalChunks) * 0.5f,
                                statusText = "Sequential write ${Formatters.formatBytes((i * chunkSize).toLong())} / 16 MB..."
                            )
                        )
                    }
                }
                fos.fd.sync()
            }
            val writeSec = ((System.nanoTime() - writeStartNs) / 1_000_000_000.0).coerceAtLeast(0.001)
            val writeMbS = (testSizeBytes / (1024.0 * 1024.0)) / writeSec

            val readStartNs = System.nanoTime()
            val readBuf = ByteArray(chunkSize)
            var bytesRead = 0L
            FileInputStream(tempFile).use { fis ->
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val r = fis.read(readBuf)
                    if (r <= 0) break
                    bytesRead += r
                    emit(
                        BenchmarkProgress(
                            BenchmarkKind.STORAGE,
                            isRunning = true,
                            progress = 0.5f + ((bytesRead.toFloat() / testSizeBytes) * 0.45f),
                            statusText = "Sequential read ${Formatters.formatBytes(bytesRead)} / 16 MB..."
                        )
                    )
                }
            }
            val readSec = ((System.nanoTime() - readStartNs) / 1_000_000_000.0).coerceAtLeast(0.001)
            val readMbS = (bytesRead / (1024.0 * 1024.0)) / readSec

            val score = String.format(Locale.US, "W: %.0f | R: %.0f MB/s", writeMbS, readMbS)
            emit(
                BenchmarkProgress(
                    kind = BenchmarkKind.STORAGE,
                    progress = 1f,
                    statusText = "Temporary file deleted automatically",
                    primaryScore = score,
                    detailText = "Non-destructive 16 MB cache file with fsync(). OS page cache may elevate sequential read speed.",
                    completed = true
                )
            )
        } catch (ce: CancellationException) {
            emit(BenchmarkProgress(BenchmarkKind.STORAGE, cancelled = true, statusText = "Cancelled; temporary file cleaned up"))
            throw ce
        } catch (e: Exception) {
            emit(BenchmarkProgress(BenchmarkKind.STORAGE, error = "Storage test failed: ${e.message ?: "Unknown I/O error"}"))
        } finally {
            if (tempFile.exists()) tempFile.delete()
        }
    }.flowOn(Dispatchers.IO)

    private fun runSensorCheck(): Flow<BenchmarkProgress> = flow {
        emit(BenchmarkProgress(BenchmarkKind.SENSOR, isRunning = true, progress = 0.4f, statusText = "Enumerating hardware & virtual sensors..."))
        val sensors = sensorProvider.getAvailableSensors()
        val wakeUp = sensors.count { it.isWakeUpSensor }
        emit(
            BenchmarkProgress(
                kind = BenchmarkKind.SENSOR,
                progress = 1f,
                statusText = "Completed",
                primaryScore = "${sensors.size} sensors",
                detailText = "$wakeUp wake-up sensors detected. Open the Sensors screen to test individual live sensor sampling.",
                completed = true
            )
        )
    }.flowOn(Dispatchers.Default)

    private fun runDisplayCheck(): Flow<BenchmarkProgress> = flow {
        emit(BenchmarkProgress(BenchmarkKind.DISPLAY, isRunning = true, progress = 0.5f, statusText = "Inspecting DisplayManager modes & HDR capabilities..."))
        val display = gpuDisplayProvider.getDisplaySnapshot()
        emit(
            BenchmarkProgress(
                kind = BenchmarkKind.DISPLAY,
                progress = 1f,
                statusText = "Verified",
                primaryScore = "${display.widthPx}×${display.heightPx} @ ${display.refreshRateHz.toInt()} Hz",
                detailText = "${display.supportedModes.size} supported mode(s) • HDR: ${if (display.hdrCapabilities.isEmpty()) "None reported" else display.hdrCapabilities.joinToString()} • Density: ${display.densityDpi} dpi",
                completed = true
            )
        )
    }.flowOn(Dispatchers.Default)

    private fun runCameraCheck(): Flow<BenchmarkProgress> = flow {
        emit(BenchmarkProgress(BenchmarkKind.CAMERA, isRunning = true, progress = 0.5f, statusText = "Querying CameraCharacteristics (no permission needed)..."))
        val cameras = cameraProvider.getCameras()
        val rear = cameras.count { it.facing == "Rear" }
        val front = cameras.count { it.facing == "Front" }
        val raw = cameras.count { it.rawSupported }
        emit(
            BenchmarkProgress(
                kind = BenchmarkKind.CAMERA,
                progress = 1f,
                statusText = "Verified",
                primaryScore = "${cameras.size} camera IDs",
                detailText = "Rear: $rear • Front: $front • RAW capable: $raw. Open Cameras screen for full lens specs.",
                completed = true
            )
        )
    }.flowOn(Dispatchers.Default)

    private fun runNetworkCheck(): Flow<BenchmarkProgress> = flow {
        emit(BenchmarkProgress(BenchmarkKind.NETWORK, isRunning = true, progress = 0.5f, statusText = "Checking ConnectivityManager state & local interfaces..."))
        val net = networkProvider.readSnapshot()
        val score = if (net.isConnected) "${net.transportType} Connected" else "Offline"
        emit(
            BenchmarkProgress(
                kind = BenchmarkKind.NETWORK,
                progress = 1f,
                statusText = "Local inspection only (no internet traffic sent)",
                primaryScore = score,
                detailText = "Validated: ${net.isValidated} • Metered: ${net.isMetered} • VPN: ${net.isVpn} • Interfaces: ${net.interfaceNames.joinToString().ifBlank { "None" }}",
                completed = true
            )
        )
    }.flowOn(Dispatchers.Default)

    private fun isPrime(n: Int): Boolean {
        if (n < 2) return false
        if (n == 2 || n == 3) return true
        if (n % 2 == 0 || n % 3 == 0) return false
        val limit = sqrt(n.toDouble()).toInt()
        var i = 5
        while (i <= limit) {
            if (n % i == 0 || n % (i + 2) == 0) return false
            i += 6
        }
        return true
    }
}
