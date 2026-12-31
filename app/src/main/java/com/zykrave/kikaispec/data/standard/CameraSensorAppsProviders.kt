package com.zykrave.kikaispec.data.standard

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.ImageFormat
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import com.zykrave.kikaispec.core.model.CameraInfoItem
import com.zykrave.kikaispec.core.model.InstalledAppItem
import com.zykrave.kikaispec.core.model.SensorInfoItem
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.util.Locale

class CameraInfoProvider(private val context: Context) {
    /**
     * Reads static camera hardware specs via CameraManager.
     * Requires ZERO camera runtime permission.
     */
    fun getCameras(): List<CameraInfoItem> {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return emptyList()
        return try {
            cm.cameraIdList.mapNotNull { id ->
                try {
                    val chars = cm.getCameraCharacteristics(id)
                    val facing = when (chars.get(CameraCharacteristics.LENS_FACING)) {
                        CameraCharacteristics.LENS_FACING_FRONT -> "Front"
                        CameraCharacteristics.LENS_FACING_BACK -> "Rear"
                        CameraCharacteristics.LENS_FACING_EXTERNAL -> "External"
                        else -> "Unknown"
                    }
                    val streamMap = chars.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
                    val jpegSizes = streamMap?.getOutputSizes(ImageFormat.JPEG)
                        ?.sortedByDescending { it.width.toLong() * it.height.toLong() }
                        .orEmpty()
                    val maxSize = jpegSizes.firstOrNull()
                    val mp = maxSize?.let { ((it.width.toLong() * it.height.toLong()) / 1_000_000f) }

                    val fpsRanges = chars.get(CameraCharacteristics.CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES)
                        ?.map { "${it.lower}–${it.upper} fps" }
                        ?.distinct()
                        .orEmpty()

                    val afModes = chars.get(CameraCharacteristics.CONTROL_AF_AVAILABLE_MODES) ?: IntArray(0)
                    val hasAf = afModes.any { it != CameraCharacteristics.CONTROL_AF_MODE_OFF }

                    val hwLevel = when (chars.get(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL)) {
                        CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_LIMITED -> "LIMITED"
                        CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_FULL -> "FULL"
                        CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_LEGACY -> "LEGACY"
                        CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_3 -> "LEVEL 3"
                        CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_EXTERNAL -> "EXTERNAL"
                        else -> "UNKNOWN"
                    }

                    val phys = chars.get(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE)
                    val physText = phys?.let {
                        String.format(Locale.US, "%.2f × %.2f mm", it.width, it.height)
                    }

                    val caps = chars.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES) ?: IntArray(0)
                    val rawSupported = caps.contains(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_RAW)

                    CameraInfoItem(
                        id = id,
                        facing = facing,
                        megapixels = mp,
                        maxResolution = maxSize?.let { "${it.width} × ${it.height}" },
                        supportedJpegSizes = jpegSizes.take(8).map { "${it.width} × ${it.height}" },
                        supportedFpsRanges = fpsRanges,
                        hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true,
                        hasAutoFocus = hasAf,
                        hardwareLevel = hwLevel,
                        physicalSizeMm = physText,
                        focalLengthsMm = chars.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)?.toList().orEmpty(),
                        apertures = chars.get(CameraCharacteristics.LENS_INFO_AVAILABLE_APERTURES)?.toList().orEmpty(),
                        rawSupported = rawSupported
                    )
                } catch (_: Exception) {
                    null
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}

class SensorInfoProvider(private val context: Context) {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager

    fun getAvailableSensors(): List<SensorInfoItem> {
        val list = sensorManager?.getSensorList(Sensor.TYPE_ALL).orEmpty()
        return list.map { s ->
            SensorInfoItem(
                name = s.name,
                vendor = s.vendor,
                type = s.type,
                typeName = s.stringType.substringAfterLast('.').replace('_', ' ').replaceFirstChar { it.uppercase() },
                version = s.version,
                maxRange = s.maximumRange,
                resolution = s.resolution,
                powerMa = s.power,
                isWakeUpSensor = s.isWakeUpSensor
            )
        }.sortedBy { it.name.lowercase() }
    }

    fun observeSensor(sensorType: Int, sensorName: String): Flow<List<Float>> = callbackFlow {
        val sm = sensorManager
        val target = sm?.getSensorList(sensorType)?.firstOrNull { it.name == sensorName }
            ?: sm?.getDefaultSensor(sensorType)
        if (sm == null || target == null) {
            close()
            return@callbackFlow
        }
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event?.values != null) {
                    trySend(event.values.toList())
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sm.registerListener(listener, target, SensorManager.SENSOR_DELAY_UI)
        awaitClose {
            sm.unregisterListener(listener)
        }
    }
}

class InstalledAppsProvider(private val context: Context) {
    /**
     * Reads installed packages exposed legitimately under Android 11+ package visibility rules.
     * Uses <queries> for LAUNCHER intents instead of privileged QUERY_ALL_PACKAGES.
     */
    @Suppress("DEPRECATION")
    fun getVisibleApplications(): List<InstalledAppItem> {
        val pm = context.packageManager
        val packages = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(0L))
            } else {
                pm.getInstalledPackages(0)
            }
        } catch (_: Exception) {
            emptyList()
        }

        return packages.mapNotNull { pkg ->
            val appInfo = pkg.applicationInfo ?: return@mapNotNull null
            val label = try {
                pm.getApplicationLabel(appInfo).toString()
            } catch (_: Exception) {
                pkg.packageName
            }
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val vCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkg.longVersionCode
            } else {
                pkg.versionCode.toLong()
            }
            InstalledAppItem(
                appName = label,
                packageName = pkg.packageName,
                versionName = pkg.versionName ?: "N/A",
                versionCode = vCode,
                targetSdk = appInfo.targetSdkVersion,
                minSdk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) appInfo.minSdkVersion else null,
                isSystemApp = isSystem,
                firstInstallTimeMs = pkg.firstInstallTime,
                lastUpdateTimeMs = pkg.lastUpdateTime,
                enabled = appInfo.enabled
            )
        }.sortedBy { it.appName.lowercase() }
    }
}
