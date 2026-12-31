package com.zykrave.kikaispec

import android.app.Application
import com.zykrave.kikaispec.core.database.KikaiDatabase
import com.zykrave.kikaispec.core.datastore.PreferencesManager
import com.zykrave.kikaispec.data.export.CsvExporter
import com.zykrave.kikaispec.data.repository.MonitoringRepository
import com.zykrave.kikaispec.data.shizuku.ShizukuManager
import com.zykrave.kikaispec.feature.diagnostics.DiagnosticsRunner

class AppContainer(application: Application) {
    val database: KikaiDatabase = KikaiDatabase.getInstance(application)
    val preferencesManager: PreferencesManager = PreferencesManager(application)
    val shizukuManager: ShizukuManager = ShizukuManager(application)
    val csvExporter: CsvExporter = CsvExporter(application)
    val monitoringRepository: MonitoringRepository = MonitoringRepository(
        context = application,
        database = database,
        shizukuManager = shizukuManager,
        csvExporter = csvExporter
    )
    val diagnosticsRunner: DiagnosticsRunner = DiagnosticsRunner(
        context = application,
        gpuDisplayProvider = monitoringRepository.gpuDisplayProvider,
        sensorProvider = monitoringRepository.sensorProvider,
        cameraProvider = monitoringRepository.cameraProvider,
        networkProvider = monitoringRepository.networkProvider
    )
}

class KikaiSpecApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.shizukuManager.registerListeners()
    }

    override fun onTerminate() {
        container.shizukuManager.unregisterListeners()
        super.onTerminate()
    }
}
