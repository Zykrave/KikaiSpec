package com.zykrave.kikaispec.data.standard

import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.opengl.GLES20
import android.os.Build
import android.util.DisplayMetrics
import android.view.Display
import android.view.Surface
import com.zykrave.kikaispec.core.model.AvailabilityStatus
import com.zykrave.kikaispec.core.model.DisplayModeInfo
import com.zykrave.kikaispec.core.model.DisplaySnapshot
import com.zykrave.kikaispec.core.model.GpuSnapshot
import com.zykrave.kikaispec.core.model.MetricSource
import com.zykrave.kikaispec.core.model.MetricValue
import javax.microedition.khronos.egl.EGL10
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.egl.EGLContext
import javax.microedition.khronos.egl.EGLDisplay
import javax.microedition.khronos.egl.EGLSurface
import kotlin.math.sqrt

class GpuDisplayProvider(private val context: Context) {
    private var cachedGpu: GpuSnapshot? = null

    fun getGpuSnapshot(): GpuSnapshot {
        cachedGpu?.let { return it }

        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val esVersion = am?.deviceConfigurationInfo?.glEsVersion ?: "Unknown"

        val pm = context.packageManager
        val hasVulkan = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            pm.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL)
        } else {
            false
        }
        val vulkanVersionStr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val info = pm.systemAvailableFeatures.firstOrNull {
                it.name == PackageManager.FEATURE_VULKAN_HARDWARE_VERSION
            }
            if (info != null) {
                val major = (info.version ushr 22) and 0x3FF
                val minor = (info.version ushr 12) and 0x3FF
                val patch = info.version and 0xFFF
                MetricValue("$major.$minor.$patch", source = MetricSource.PACKAGE_MANAGER, status = AvailabilityStatus.AVAILABLE)
            } else {
                MetricValue(null, source = MetricSource.PACKAGE_MANAGER, status = AvailabilityStatus.UNSUPPORTED)
            }
        } else {
            MetricValue(null, source = MetricSource.PACKAGE_MANAGER, status = AvailabilityStatus.UNSUPPORTED)
        }
        val vulkanLevel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val info = pm.systemAvailableFeatures.firstOrNull {
                it.name == PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL
            }
            if (info != null) {
                MetricValue(info.version, source = MetricSource.PACKAGE_MANAGER, status = AvailabilityStatus.AVAILABLE)
            } else {
                MetricValue(null, source = MetricSource.PACKAGE_MANAGER, status = AvailabilityStatus.UNSUPPORTED)
            }
        } else {
            MetricValue(null, source = MetricSource.PACKAGE_MANAGER, status = AvailabilityStatus.UNSUPPORTED)
        }

        val eglInfo = queryEglInfo()
        val snapshot = GpuSnapshot(
            renderer = if (eglInfo.renderer != null) {
                MetricValue(eglInfo.renderer, source = MetricSource.EGL_GLES, status = AvailabilityStatus.AVAILABLE)
            } else {
                MetricValue(null, source = MetricSource.EGL_GLES, status = AvailabilityStatus.TEMPORARILY_UNAVAILABLE, note = "Offscreen EGL context unavailable.")
            },
            vendor = if (eglInfo.vendor != null) {
                MetricValue(eglInfo.vendor, source = MetricSource.EGL_GLES, status = AvailabilityStatus.AVAILABLE)
            } else {
                MetricValue(null, source = MetricSource.EGL_GLES, status = AvailabilityStatus.TEMPORARILY_UNAVAILABLE)
            },
            openGlEsVersion = esVersion,
            openGlFullVersion = if (eglInfo.version != null) {
                MetricValue(eglInfo.version, source = MetricSource.EGL_GLES, status = AvailabilityStatus.AVAILABLE)
            } else {
                MetricValue(null, source = MetricSource.EGL_GLES, status = AvailabilityStatus.TEMPORARILY_UNAVAILABLE)
            },
            glslVersion = if (eglInfo.glslVersion != null) {
                MetricValue(eglInfo.glslVersion, source = MetricSource.EGL_GLES, status = AvailabilityStatus.AVAILABLE)
            } else {
                MetricValue(null, source = MetricSource.EGL_GLES, status = AvailabilityStatus.TEMPORARILY_UNAVAILABLE)
            },
            vulkanSupported = hasVulkan,
            vulkanVersion = vulkanVersionStr,
            vulkanComputeLevel = vulkanLevel,
            maxTextureSize = if (eglInfo.maxTextureSize > 0) {
                MetricValue(eglInfo.maxTextureSize, "px", MetricSource.EGL_GLES, status = AvailabilityStatus.AVAILABLE)
            } else {
                MetricValue(null, "px", MetricSource.EGL_GLES, status = AvailabilityStatus.TEMPORARILY_UNAVAILABLE)
            },
            extensionsCount = eglInfo.extensions.size,
            topExtensions = eglInfo.extensions,
            gpuUtilization = MetricValue(
                value = null,
                unit = "%",
                source = MetricSource.SYS_FS,
                status = AvailabilityStatus.RESTRICTED,
                note = "Android does not provide a universal public API for live GPU utilization; vendor sysfs paths are SELinux-restricted."
            ),
            gpuTemperature = MetricValue(
                value = null,
                unit = "°C",
                source = MetricSource.SYS_FS,
                status = AvailabilityStatus.RESTRICTED,
                note = "Check Battery & Thermal for any exposed GPU thermal zone."
            )
        )
        cachedGpu = snapshot
        return snapshot
    }

    private data class EglResult(
        val renderer: String? = null,
        val vendor: String? = null,
        val version: String? = null,
        val glslVersion: String? = null,
        val maxTextureSize: Int = 0,
        val extensions: List<String> = emptyList()
    )

    private fun queryEglInfo(): EglResult {
        var egl: EGL10? = null
        var display: EGLDisplay = EGL10.EGL_NO_DISPLAY
        var context: EGLContext = EGL10.EGL_NO_CONTEXT
        var surface: EGLSurface = EGL10.EGL_NO_SURFACE
        return try {
            egl = javax.microedition.khronos.egl.EGLContext.getEGL() as EGL10
            display = egl.eglGetDisplay(EGL10.EGL_DEFAULT_DISPLAY)
            if (display == EGL10.EGL_NO_DISPLAY) return EglResult()
            val versionArr = IntArray(2)
            if (!egl.eglInitialize(display, versionArr)) return EglResult()

            val configSpec = intArrayOf(
                EGL10.EGL_RENDERABLE_TYPE, 4, // EGL_OPENGL_ES2_BIT
                EGL10.EGL_RED_SIZE, 8,
                EGL10.EGL_GREEN_SIZE, 8,
                EGL10.EGL_BLUE_SIZE, 8,
                EGL10.EGL_ALPHA_SIZE, 8,
                EGL10.EGL_NONE
            )
            val configs = arrayOfNulls<EGLConfig>(1)
            val numConfigs = IntArray(1)
            if (!egl.eglChooseConfig(display, configSpec, configs, 1, numConfigs) || numConfigs[0] == 0) {
                return EglResult()
            }
            val config = configs[0] ?: return EglResult()

            val ctxAttrs = intArrayOf(0x3098, 2, EGL10.EGL_NONE) // EGL_CONTEXT_CLIENT_VERSION = 2
            context = egl.eglCreateContext(display, config, EGL10.EGL_NO_CONTEXT, ctxAttrs)
            if (context == EGL10.EGL_NO_CONTEXT) return EglResult()

            val surfAttrs = intArrayOf(EGL10.EGL_WIDTH, 1, EGL10.EGL_HEIGHT, 1, EGL10.EGL_NONE)
            surface = egl.eglCreatePbufferSurface(display, config, surfAttrs)
            if (surface == EGL10.EGL_NO_SURFACE) return EglResult()

            if (!egl.eglMakeCurrent(display, surface, surface, context)) return EglResult()

            val renderer = GLES20.glGetString(GLES20.GL_RENDERER)
            val vendor = GLES20.glGetString(GLES20.GL_VENDOR)
            val glVersion = GLES20.glGetString(GLES20.GL_VERSION)
            val glsl = GLES20.glGetString(GLES20.GL_SHADING_LANGUAGE_VERSION)
            val extRaw = GLES20.glGetString(GLES20.GL_EXTENSIONS).orEmpty()
            val maxTex = IntArray(1)
            GLES20.glGetIntegerv(GLES20.GL_MAX_TEXTURE_SIZE, maxTex, 0)

            EglResult(
                renderer = renderer,
                vendor = vendor,
                version = glVersion,
                glslVersion = glsl,
                maxTextureSize = maxTex[0],
                extensions = extRaw.split(" ").filter { it.isNotBlank() }.sorted()
            )
        } catch (_: Throwable) {
            EglResult()
        } finally {
            try {
                if (egl != null && display != EGL10.EGL_NO_DISPLAY) {
                    egl.eglMakeCurrent(display, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_CONTEXT)
                    if (surface != EGL10.EGL_NO_SURFACE) egl.eglDestroySurface(display, surface)
                    if (context != EGL10.EGL_NO_CONTEXT) egl.eglDestroyContext(display, context)
                    egl.eglTerminate(display)
                }
            } catch (_: Throwable) {
            }
        }
    }

    @Suppress("DEPRECATION")
    fun getDisplaySnapshot(): DisplaySnapshot {
        val dm = context.getSystemService(DisplayManager::class.java)
        val display = dm?.getDisplay(Display.DEFAULT_DISPLAY)
        val metrics = DisplayMetrics()
        display?.getRealMetrics(metrics)

        val width = metrics.widthPixels.coerceAtLeast(context.resources.displayMetrics.widthPixels)
        val height = metrics.heightPixels.coerceAtLeast(context.resources.displayMetrics.heightPixels)
        val xdpi = if (metrics.xdpi > 0f) metrics.xdpi else context.resources.displayMetrics.xdpi
        val ydpi = if (metrics.ydpi > 0f) metrics.ydpi else context.resources.displayMetrics.ydpi
        val diagonal = if (xdpi > 0f && ydpi > 0f) {
            val wIn = width / xdpi
            val hIn = height / ydpi
            sqrt(wIn * wIn + hIn * hIn)
        } else 0f

        val activeModeId = display?.mode?.modeId ?: -1
        val modes = display?.supportedModes?.map { m ->
            DisplayModeInfo(
                modeId = m.modeId,
                widthPx = m.physicalWidth,
                heightPx = m.physicalHeight,
                refreshRateHz = m.refreshRate,
                isActive = m.modeId == activeModeId
            )
        }?.sortedByDescending { it.refreshRateHz }.orEmpty()

        val hdrList = mutableListOf<String>()
        display?.hdrCapabilities?.supportedHdrTypes?.forEach { type ->
            when (type) {
                Display.HdrCapabilities.HDR_TYPE_DOLBY_VISION -> hdrList.add("Dolby Vision")
                Display.HdrCapabilities.HDR_TYPE_HDR10 -> hdrList.add("HDR10")
                Display.HdrCapabilities.HDR_TYPE_HLG -> hdrList.add("HLG")
                Display.HdrCapabilities.HDR_TYPE_HDR10_PLUS -> hdrList.add("HDR10+")
                else -> hdrList.add("HDR Type $type")
            }
        }

        val rotationDeg = when (display?.rotation ?: Surface.ROTATION_0) {
            Surface.ROTATION_90 -> 90
            Surface.ROTATION_180 -> 180
            Surface.ROTATION_270 -> 270
            else -> 0
        }

        return DisplaySnapshot(
            widthPx = width,
            heightPx = height,
            densityDpi = metrics.densityDpi,
            densityScale = metrics.density,
            xdpi = xdpi,
            ydpi = ydpi,
            diagonalInchesEstimate = diagonal,
            refreshRateHz = display?.refreshRate ?: 60f,
            supportedModes = modes,
            hdrCapabilities = hdrList,
            isWideColorGamut = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                display?.isWideColorGamut ?: false
            } else false,
            rotationDegrees = rotationDeg,
            fontScale = context.resources.configuration.fontScale
        )
    }
}
