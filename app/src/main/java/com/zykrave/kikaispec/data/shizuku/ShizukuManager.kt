package com.zykrave.kikaispec.data.shizuku

import android.content.Context
import android.content.pm.PackageManager
import com.zykrave.kikaispec.core.brand.AppBranding
import com.zykrave.kikaispec.core.model.ShizukuStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import rikka.shizuku.Shizuku

/**
 * Optional Shizuku integration layer.
 * Strictly read-only, never executes arbitrary shell commands, and always falls back cleanly
 * to standard Android framework APIs when Shizuku is absent, stopped, or unauthorized.
 */
class ShizukuManager(private val context: Context) {
    private val _status = MutableStateFlow(computeStatus())
    val status: StateFlow<ShizukuStatus> = _status.asStateFlow()

    private var listenersRegistered = false

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        refreshStatus()
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        refreshStatus()
    }

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, _ ->
        if (requestCode == SHIZUKU_REQUEST_CODE) {
            refreshStatus()
        }
    }

    fun registerListeners() {
        if (listenersRegistered) return
        try {
            Shizuku.addBinderReceivedListener(binderReceivedListener)
            Shizuku.addBinderDeadListener(binderDeadListener)
            Shizuku.addRequestPermissionResultListener(permissionListener)
            listenersRegistered = true
        } catch (_: Throwable) {
            // Safe fallback on devices without Shizuku binder
        }
        refreshStatus()
    }

    fun unregisterListeners() {
        if (!listenersRegistered) return
        try {
            Shizuku.removeBinderReceivedListener(binderReceivedListener)
            Shizuku.removeBinderDeadListener(binderDeadListener)
            Shizuku.removeRequestPermissionResultListener(permissionListener)
        } catch (_: Throwable) {
        }
        listenersRegistered = false
    }

    fun refreshStatus() {
        _status.value = computeStatus()
    }

    fun requestPermission(): Boolean {
        return try {
            if (!Shizuku.pingBinder()) {
                refreshStatus()
                return false
            }
            if (Shizuku.isPreV11()) return false
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                refreshStatus()
                return true
            }
            Shizuku.requestPermission(SHIZUKU_REQUEST_CODE)
            true
        } catch (_: Throwable) {
            refreshStatus()
            false
        }
    }

    private fun computeStatus(): ShizukuStatus {
        val installed = isShizukuInstalled()
        var binderAlive = false
        var permGranted = false
        var showRationale = false
        var serverUid: Int? = null
        var serverVersion: Int? = null

        try {
            binderAlive = Shizuku.pingBinder()
            if (binderAlive && !Shizuku.isPreV11()) {
                permGranted = Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
                showRationale = Shizuku.shouldShowRequestPermissionRationale()
                serverUid = runCatching { Shizuku.getUid() }.getOrNull()
                serverVersion = runCatching { Shizuku.getVersion() }.getOrNull()
            }
        } catch (_: Throwable) {
            binderAlive = false
        }

        val modeLabel = when {
            !installed -> "Standard API Mode (Shizuku not installed)"
            !binderAlive -> "Standard API Mode (Shizuku service stopped)"
            !permGranted -> "Shizuku Ready (Authorization required)"
            serverUid == 0 -> "Shizuku Authorized (Root UID 0)"
            serverUid == 2000 -> "Shizuku Authorized (ADB Shell UID 2000)"
            else -> "Shizuku Authorized"
        }

        val extraSummary = when {
            binderAlive && permGranted ->
                "Connected to Shizuku server v${serverVersion ?: "?"} (UID ${serverUid ?: "?"}). " +
                    "Read-only binder metadata verified. KikaiSpec never runs arbitrary shell commands."
            binderAlive ->
                "Shizuku binder is active. Grant permission to unlock verified server status metadata and future read-only diagnostics."
            installed ->
                "Shizuku app is installed, but its background service is not running. Start it via Wireless Debugging or ADB."
            else ->
                "All core hardware screens, graphs, and diagnostics work natively without Shizuku."
        }

        return ShizukuStatus(
            isInstalled = installed,
            isBinderAlive = binderAlive,
            isPermissionGranted = permGranted,
            shouldShowRationale = showRationale,
            serverUid = serverUid,
            serverVersion = serverVersion,
            modeLabel = modeLabel,
            extraDiagnosticSummary = extraSummary
        )
    }

    private fun isShizukuInstalled(): Boolean = try {
        context.packageManager.getPackageInfo(AppBranding.SHIZUKU_PACKAGE, 0)
        true
    } catch (_: Exception) {
        false
    }

    companion object {
        private const val SHIZUKU_REQUEST_CODE = 4201
    }
}
