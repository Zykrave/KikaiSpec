package com.zykrave.kikaispec.data.standard

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import android.os.storage.StorageManager
import com.zykrave.kikaispec.core.model.DeviceSummary
import com.zykrave.kikaispec.core.model.MemorySnapshot
import com.zykrave.kikaispec.core.model.StorageSnapshot
import com.zykrave.kikaispec.core.model.StorageVolumeInfo
import java.io.File

class DeviceInfoProvider {
    fun getDeviceSummary(): DeviceSummary {
        val socMan = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Build.SOC_MANUFACTURER.takeIf { it.isNotBlank() && it != Build.UNKNOWN } ?: "Unavailable"
        } else {
            "API 31+ required"
        }
        val socModel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Build.SOC_MODEL.takeIf { it.isNotBlank() && it != Build.UNKNOWN } ?: "Unavailable"
        } else {
            Build.HARDWARE
        }
        val securityPatch = Build.VERSION.SECURITY_PATCH.ifBlank { "Unavailable" }
        val kernel = readKernelVersion()
        val abis = Build.SUPPORTED_ABIS?.toList().orEmpty()
        return DeviceSummary(
            manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() },
            brand = Build.BRAND.replaceFirstChar { it.uppercase() },
            model = Build.MODEL,
            device = Build.DEVICE,
            codename = Build.VERSION.CODENAME.ifBlank { "REL" },
            board = Build.BOARD,
            hardware = Build.HARDWARE,
            socManufacturer = socMan,
            socModel = socModel,
            product = Build.PRODUCT,
            androidVersion = Build.VERSION.RELEASE,
            apiLevel = Build.VERSION.SDK_INT,
            securityPatch = securityPatch,
            buildId = Build.ID,
            buildDisplay = Build.DISPLAY,
            buildType = Build.TYPE,
            fingerprint = Build.FINGERPRINT,
            kernelVersion = kernel,
            bootloader = Build.BOOTLOADER,
            abiList = abis,
            is64Bit = Build.SUPPORTED_64_BIT_ABIS.isNotEmpty(),
            uptimeMs = SystemClock.elapsedRealtime()
        )
    }

    private fun readKernelVersion(): String {
        val osVersion = System.getProperty("os.version")
        return try {
            val proc = File("/proc/version").takeIf { it.canRead() }?.readText()?.trim()
            if (!proc.isNullOrBlank()) proc.lineSequence().first().take(120)
            else osVersion ?: "Unavailable"
        } catch (_: Exception) {
            osVersion ?: "Unavailable"
        }
    }
}

class MemoryInfoProvider(private val context: Context) {
    private val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager

    fun getMemorySnapshot(): MemorySnapshot {
        val info = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(info)
        val total = info.totalMem.coerceAtLeast(0L)
        val avail = info.availMem.coerceAtLeast(0L)
        val used = (total - avail).coerceAtLeast(0L)
        val percent = if (total > 0L) (used.toDouble() / total.toDouble() * 100.0).toFloat() else 0f

        val rt = Runtime.getRuntime()
        val procTotal = rt.totalMemory()
        val procFree = rt.freeMemory()
        val procUsed = (procTotal - procFree).coerceAtLeast(0L)
        val procMax = rt.maxMemory()
        val nativeAllocated = android.os.Debug.getNativeHeapAllocatedSize()

        return MemorySnapshot(
            totalRamBytes = total,
            availableRamBytes = avail,
            usedRamBytes = used,
            utilizationPercent = percent.coerceIn(0f, 100f),
            thresholdBytes = info.threshold,
            isLowMemory = info.lowMemory,
            processUsedBytes = procUsed,
            processTotalBytes = procTotal,
            processMaxBytes = procMax,
            nativeHeapAllocatedBytes = nativeAllocated
        )
    }
}

class StorageInfoProvider(private val context: Context) {
    fun getStorageSnapshot(): StorageSnapshot {
        val dataDir = Environment.getDataDirectory()
        val internalStat = safeStatFs(dataDir.absolutePath)
        val total = internalStat?.totalBytes ?: 0L
        val available = internalStat?.availableBytes ?: 0L
        val used = (total - available).coerceAtLeast(0L)
        val pct = if (total > 0L) (used.toDouble() / total.toDouble() * 100.0).toFloat() else 0f

        val mountFsMap = readMountFilesystems()
        val volumes = mutableListOf<StorageVolumeInfo>()

        val storageManager = context.getSystemService(Context.STORAGE_SERVICE) as? StorageManager
        if (storageManager != null) {
            storageManager.storageVolumes.forEach { vol ->
                val volPath = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    vol.directory?.absolutePath
                } else {
                    if (vol.isPrimary) Environment.getExternalStorageDirectory().absolutePath else null
                }
                if (volPath != null) {
                    val stat = safeStatFs(volPath)
                    if (stat != null && stat.totalBytes > 0L) {
                        val vTotal = stat.totalBytes
                        val vAvail = stat.availableBytes
                        val vUsed = (vTotal - vAvail).coerceAtLeast(0L)
                        val vPct = (vUsed.toDouble() / vTotal.toDouble() * 100.0).toFloat()
                        val fs = findFilesystemType(volPath, mountFsMap)
                        volumes.add(
                            StorageVolumeInfo(
                                name = vol.getDescription(context) ?: if (vol.isPrimary) "Internal Shared" else "External Volume",
                                path = volPath,
                                isPrimary = vol.isPrimary,
                                isRemovable = vol.isRemovable,
                                isEmulated = vol.isEmulated,
                                totalBytes = vTotal,
                                availableBytes = vAvail,
                                usedBytes = vUsed,
                                utilizationPercent = vPct.coerceIn(0f, 100f),
                                filesystemType = fs
                            )
                        )
                    }
                }
            }
        }

        if (volumes.isEmpty() && total > 0L) {
            volumes.add(
                StorageVolumeInfo(
                    name = "Internal Data Partition",
                    path = dataDir.absolutePath,
                    isPrimary = true,
                    isRemovable = false,
                    isEmulated = false,
                    totalBytes = total,
                    availableBytes = available,
                    usedBytes = used,
                    utilizationPercent = pct.coerceIn(0f, 100f),
                    filesystemType = findFilesystemType(dataDir.absolutePath, mountFsMap)
                )
            )
        }

        return StorageSnapshot(
            internalTotalBytes = total,
            internalAvailableBytes = available,
            internalUsedBytes = used,
            internalUtilizationPercent = pct.coerceIn(0f, 100f),
            volumes = volumes,
            permissionNote = "Computed via Android StatFs & StorageManager with zero storage permissions required."
        )
    }

    private fun safeStatFs(path: String): StatFs? = try {
        StatFs(path)
    } catch (_: Exception) {
        null
    }

    private fun readMountFilesystems(): Map<String, String> = try {
        val file = File("/proc/mounts")
        if (!file.canRead()) return emptyMap()
        file.readLines().mapNotNull { line ->
            val parts = line.split(" ")
            if (parts.size >= 3) parts[1] to parts[2] else null
        }.toMap()
    } catch (_: Exception) {
        emptyMap()
    }

    private fun findFilesystemType(path: String, mounts: Map<String, String>): String? {
        if (mounts.isEmpty()) return null
        return mounts[path]
            ?: mounts.entries
                .filter { path.startsWith(it.key) && it.key != "/" }
                .maxByOrNull { it.key.length }
                ?.value
    }
}
