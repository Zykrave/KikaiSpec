package com.zykrave.kikaispec.service

import android.app.ForegroundServiceStartNotAllowedException
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.zykrave.kikaispec.KikaiSpecApplication
import com.zykrave.kikaispec.MainActivity
import com.zykrave.kikaispec.R
import com.zykrave.kikaispec.core.common.Formatters
import com.zykrave.kikaispec.core.database.MetricSnapshotEntity
import com.zykrave.kikaispec.core.database.MonitoringSessionEntity
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * User-initiated foreground hardware monitoring service.
 * Never restarts silently on boot; provides explicit Stop notification action.
 */
class MonitoringService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var monitorJob: Job? = null
    private var finishSessionJob: Job? = null

    @Volatile
    private var sessionId: Long? = null
    private val samplesRecorded = AtomicInteger(0)

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopMonitoring()
            return START_NOT_STICKY
        }

        val initialNotif = buildNotification("Initializing live telemetry...")
        if (!tryStartForeground(initialNotif)) {
            _isRunning.value = false
            stopSelf()
            return START_NOT_STICKY
        }

        startMonitoringLoop()
        return START_NOT_STICKY
    }

    private fun tryStartForeground(notification: Notification): Boolean = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        true
    } catch (_: SecurityException) {
        false
    } catch (e: Exception) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            e is ForegroundServiceStartNotAllowedException
        ) {
            false
        } else {
            false
        }
    }

    private fun startMonitoringLoop() {
        if (monitorJob?.isActive == true) return
        _isRunning.value = true
        samplesRecorded.set(0)

        val app = application as KikaiSpecApplication
        val repo = app.container.monitoringRepository
        val prefsManager = app.container.preferencesManager
        val db = app.container.database

        monitorJob = serviceScope.launch {
            try {
                val initialPrefs = prefsManager.preferencesFlow.first()
                sessionId = db.sessionDao().insertSession(
                    MonitoringSessionEntity(
                        startedAtMs = System.currentTimeMillis(),
                        intervalMs = initialPrefs.backgroundIntervalMs,
                        sourceMode = if (app.container.shizukuManager.status.value.isPermissionGranted) {
                            "Shizuku-Verified"
                        } else {
                            "Standard"
                        }
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                sessionId = null
            }

            while (isActive) {
                var intervalMs = DEFAULT_RETRY_INTERVAL_MS
                try {
                    val prefs = prefsManager.preferencesFlow.first()
                    intervalMs = prefs.backgroundIntervalMs
                    val cpu = repo.cpuProvider.readSnapshot()
                    val ram = repo.memoryProvider.getMemorySnapshot()
                    val bat = repo.batteryThermalProvider.getBatterySnapshot()
                    val net = repo.networkProvider.readSnapshot()

                    if (prefs.backgroundRecordHistory) {
                        db.telemetryDao().insertSnapshot(
                            MetricSnapshotEntity(
                                timestampMs = System.currentTimeMillis(),
                                cpuUtilizationPercent = cpu.overallUtilization.value,
                                ramUtilizationPercent = ram.utilizationPercent,
                                ramUsedBytes = ram.usedRamBytes,
                                batteryPercent = bat.levelPercent,
                                batteryTempCelsius = bat.temperatureCelsius.value,
                                downloadBytesPerSec = net.downloadBytesPerSec,
                                uploadBytesPerSec = net.uploadBytesPerSec,
                                sessionId = sessionId
                            )
                        )
                        samplesRecorded.incrementAndGet()
                    }

                    val summary = buildString {
                        cpu.overallUtilization.value?.let { append("CPU ${Formatters.formatPercent(it)} • ") }
                        append("RAM ${Formatters.formatPercent(ram.utilizationPercent)} • ")
                        append("BAT ${bat.levelPercent}%")
                        bat.temperatureCelsius.value?.let { append(" (${Formatters.formatTempC(it)})") }
                    }
                    val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    nm.notify(NOTIFICATION_ID, buildNotification(summary))
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // Keep the monitoring loop alive across transient hardware, DB, or notification errors.
                }

                delay(intervalMs)
            }
        }
    }

    private fun stopMonitoring() {
        monitorJob?.cancel()
        monitorJob = null
        _isRunning.value = false

        flushSessionIfOpen(cancelScopeAfter = false)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun flushSessionIfOpen(cancelScopeAfter: Boolean) {
        val idToClose = sessionId
        val count = samplesRecorded.get()
        sessionId = null

        if (idToClose == null) {
            if (cancelScopeAfter) {
                val activeFlush = finishSessionJob
                if (activeFlush?.isActive == true) {
                    activeFlush.invokeOnCompletion { serviceScope.cancel() }
                } else {
                    serviceScope.cancel()
                }
            }
            return
        }

        val db = (application as KikaiSpecApplication).container.database
        val job = serviceScope.launch {
            try {
                withContext(NonCancellable) {
                    runCatching {
                        db.sessionDao().finishSession(idToClose, System.currentTimeMillis(), count)
                    }
                }
            } finally {
                if (cancelScopeAfter) {
                    serviceScope.cancel()
                }
            }
        }
        finishSessionJob = job
    }

    override fun onDestroy() {
        monitorJob?.cancel()
        monitorJob = null
        _isRunning.value = false
        flushSessionIfOpen(cancelScopeAfter = true)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.monitoring_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.monitoring_channel_desc)
            setShowBadge(false)
        }
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(channel)
    }

    private fun buildNotification(contentText: String): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openPending = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, MonitoringService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPending = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentTitle(getString(R.string.monitoring_notif_title))
            .setContentText(contentText)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openPending)
            .addAction(
                android.R.drawable.ic_media_pause,
                getString(R.string.monitoring_action_stop),
                stopPending
            )
            .build()
    }

    companion object {
        const val CHANNEL_ID = "kikaispec_monitoring_channel"
        const val NOTIFICATION_ID = 7001
        const val ACTION_START = "com.zykrave.app.action.START_MONITORING"
        const val ACTION_STOP = "com.zykrave.app.action.STOP_MONITORING"
        private const val DEFAULT_RETRY_INTERVAL_MS = 5000L

        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

        fun start(context: Context) {
            val intent = Intent(context, MonitoringService::class.java).apply {
                action = ACTION_START
            }
            runCatching { context.startForegroundService(intent) }
        }

        fun stop(context: Context) {
            runCatching {
                context.stopService(Intent(context, MonitoringService::class.java))
            }
        }
    }
}
