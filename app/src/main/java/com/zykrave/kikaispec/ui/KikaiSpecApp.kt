package com.zykrave.kikaispec.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.zykrave.kikaispec.R
import com.zykrave.kikaispec.core.brand.AppBranding
import com.zykrave.kikaispec.core.design.CreamInkBorder
import com.zykrave.kikaispec.core.design.CreamInkMotion
import com.zykrave.kikaispec.core.design.CreamInkRadius
import com.zykrave.kikaispec.core.design.LocalCreamInk
import com.zykrave.kikaispec.feature.about.AboutScreen
import com.zykrave.kikaispec.feature.applications.AppsScreen
import com.zykrave.kikaispec.feature.battery.BatteryScreen
import com.zykrave.kikaispec.feature.camera.CamerasScreen
import com.zykrave.kikaispec.feature.cpu.CpuScreen
import com.zykrave.kikaispec.feature.dashboard.OverviewScreen
import com.zykrave.kikaispec.feature.diagnostics.DiagnosticsScreen
import com.zykrave.kikaispec.feature.display.DisplayScreen
import com.zykrave.kikaispec.feature.gpu.GpuScreen
import com.zykrave.kikaispec.feature.memory.MemoryScreen
import com.zykrave.kikaispec.feature.network.NetworkScreen
import com.zykrave.kikaispec.feature.sensors.SensorsScreen
import com.zykrave.kikaispec.feature.settings.SettingsScreen
import com.zykrave.kikaispec.feature.shizuku.ShizukuScreen
import com.zykrave.kikaispec.feature.storage.StorageScreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KikaiSpecApp(viewModel: KikaiViewModel) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val palette = LocalCreamInk.current

    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val liveState by viewModel.liveState.collectAsStateWithLifecycle()
    val shizukuStatus by viewModel.shizukuStatus.collectAsStateWithLifecycle()
    val bgRunning by viewModel.backgroundServiceRunning.collectAsStateWithLifecycle()
    val storedCount by viewModel.storedSnapshotCount.collectAsStateWithLifecycle()
    val benchmarkStates by viewModel.benchmarkStates.collectAsStateWithLifecycle()
    val benchmarkResults by viewModel.benchmarkResults.collectAsStateWithLifecycle()
    val selectedSensor by viewModel.selectedSensor.collectAsStateWithLifecycle()
    val sensorValues by viewModel.sensorValues.collectAsStateWithLifecycle()
    val sensorHistory by viewModel.sensorHistory.collectAsStateWithLifecycle()
    val availableUpdate by viewModel.availableUpdate.collectAsStateWithLifecycle()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: KikaiDestination.OVERVIEW.route
    val currentDest = KikaiDestination.entries.firstOrNull { it.route == currentRoute } ?: KikaiDestination.OVERVIEW

    // Lifecycle-aware foreground monitoring
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    viewModel.startForegroundPolling()
                    viewModel.refreshShizuku()
                }
                Lifecycle.Event.ON_PAUSE -> {
                    viewModel.stopForegroundPolling()
                    viewModel.stopSensorSampling()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.stopForegroundPolling()
        }
    }

    val navigateTo: (KikaiDestination) -> Unit = { dest ->
        if (dest != currentDest) {
            navController.navigate(dest.route) {
                popUpTo(KikaiDestination.OVERVIEW.route) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
        scope.launch { drawerState.close() }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bgPrimary)
    ) {
        val useRail = maxWidth >= 840.dp

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    modifier = Modifier.width(296.dp),
                    drawerContainerColor = palette.bgSecondary,
                    drawerContentColor = palette.textPrimary
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CreamInkRadius.sm,
                                border = BorderStroke(CreamInkBorder.hairline, palette.divider),
                                color = palette.surface
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_kikaispec_logo),
                                    contentDescription = stringResource(R.string.cd_app_logo),
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CreamInkRadius.sm),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    AppBranding.APP_NAME,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = palette.textPrimary
                                )
                                Text(
                                    "by ${AppBranding.DEVELOPER} • v${AppBranding.versionName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary
                                )
                            }
                        }
                        HorizontalDivider(
                            thickness = CreamInkBorder.hairline,
                            color = palette.divider,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )

                        val groups = KikaiDestination.entries.groupBy { it.group }
                        groups.forEach { (groupName, destinations) ->
                            Text(
                                text = groupName.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.textSecondary,
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp)
                            )
                            destinations.forEach { dest ->
                                val selected = dest == currentDest
                                NavigationDrawerItem(
                                    label = {
                                        Text(
                                            dest.title,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                            )
                                        )
                                    },
                                    selected = selected,
                                    onClick = { navigateTo(dest) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    },
                                    colors = NavigationDrawerItemDefaults.colors(
                                        selectedContainerColor = palette.accentSoft,
                                        selectedIconColor = palette.accent,
                                        selectedTextColor = palette.textPrimary,
                                        unselectedContainerColor = palette.bgSecondary,
                                        unselectedIconColor = palette.textSecondary,
                                        unselectedTextColor = palette.textPrimary
                                    ),
                                    shape = CreamInkRadius.sm,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                        }
                    }
                }
            }
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail) {
                    NavigationRail(
                        containerColor = palette.bgSecondary,
                        contentColor = palette.textPrimary,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.height(12.dp))
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Outlined.Menu, contentDescription = stringResource(R.string.cd_open_drawer), tint = palette.textPrimary)
                        }
                        Spacer(Modifier.height(16.dp))
                        KikaiDestination.primaryTabs.forEach { dest ->
                            val selected = dest == currentDest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.title,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                label = { Text(dest.title, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = palette.accent,
                                    selectedTextColor = palette.accent,
                                    indicatorColor = palette.accentSoft,
                                    unselectedIconColor = palette.textSecondary,
                                    unselectedTextColor = palette.textSecondary
                                )
                            )
                        }
                    }
                    VerticalDivider(thickness = CreamInkBorder.hairline, color = palette.divider)
                }

                Scaffold(
                    containerColor = palette.bgPrimary,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    topBar = {
                        Column(modifier = Modifier.background(palette.bgPrimary)) {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = if (currentDest == KikaiDestination.OVERVIEW) AppBranding.APP_NAME else currentDest.title,
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = palette.textPrimary
                                    )
                                },
                                navigationIcon = {
                                    if (currentDest != KikaiDestination.OVERVIEW && currentDest !in KikaiDestination.primaryTabs) {
                                        IconButton(onClick = { navController.popBackStack() }) {
                                            Icon(
                                                Icons.AutoMirrored.Outlined.ArrowBack,
                                                contentDescription = stringResource(R.string.cd_navigate_back),
                                                tint = palette.textPrimary
                                            )
                                        }
                                    } else {
                                        IconButton(
                                            onClick = { scope.launch { drawerState.open() } },
                                            modifier = Modifier.testTag("open_drawer_button")
                                        ) {
                                            Icon(
                                                Icons.Outlined.Menu,
                                                contentDescription = stringResource(R.string.cd_open_drawer),
                                                tint = palette.textPrimary
                                            )
                                        }
                                    }
                                },
                                actions = {
                                    IconButton(
                                        onClick = { viewModel.refreshStaticSnapshots() },
                                        modifier = Modifier.testTag("refresh_button")
                                    ) {
                                        Icon(
                                            Icons.Outlined.Refresh,
                                            contentDescription = stringResource(R.string.cd_refresh),
                                            tint = palette.textPrimary
                                        )
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = palette.bgPrimary,
                                    scrolledContainerColor = palette.bgSecondary
                                )
                            )
                            HorizontalDivider(
                                thickness = CreamInkBorder.hairline,
                                color = palette.divider.copy(alpha = 0.7f)
                            )
                        }
                    },
                    bottomBar = {
                        if (!useRail) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(palette.bgSecondary)
                                    .navigationBarsPadding()
                            ) {
                                HorizontalDivider(thickness = CreamInkBorder.hairline, color = palette.divider)
                                NavigationBar(
                                    containerColor = palette.bgSecondary,
                                    tonalElevation = 0.dp,
                                    modifier = Modifier.height(68.dp)
                                ) {
                                    KikaiDestination.primaryTabs.forEach { dest ->
                                        val selected = dest == currentDest
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateTo(dest) },
                                            icon = {
                                                Box(contentAlignment = Alignment.TopEnd) {
                                                    Icon(
                                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                        contentDescription = dest.title,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            },
                                            label = {
                                                Text(
                                                    dest.title,
                                                    maxLines = 1,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                                    )
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = palette.accent,
                                                selectedTextColor = palette.accent,
                                                indicatorColor = palette.accentSoft,
                                                unselectedIconColor = palette.textSecondary,
                                                unselectedTextColor = palette.textSecondary
                                            ),
                                            modifier = Modifier.testTag("nav_tab_${dest.route}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = KikaiDestination.OVERVIEW.route,
                        enterTransition = { fadeIn(tween(CreamInkMotion.transitionMs)) },
                        exitTransition = { fadeOut(tween(CreamInkMotion.transitionMs)) },
                        popEnterTransition = { fadeIn(tween(CreamInkMotion.transitionMs)) },
                        popExitTransition = { fadeOut(tween(CreamInkMotion.transitionMs)) },
                        modifier = Modifier
                            .fillMaxSize()
                            .background(palette.bgPrimary)
                            .padding(innerPadding)
                    ) {
                        composable(KikaiDestination.OVERVIEW.route) {
                            OverviewScreen(
                                state = liveState,
                                shizuku = shizukuStatus,
                                cardOrder = prefs.dashboardCardOrder,
                                visibleCards = prefs.visibleDashboardCards,
                                onNavigate = navigateTo
                            )
                        }
                        composable(KikaiDestination.CPU.route) { CpuScreen(liveState) }
                        composable(KikaiDestination.RAM.route) { MemoryScreen(liveState) }
                        composable(KikaiDestination.BATTERY.route) { BatteryScreen(liveState) }
                        composable(KikaiDestination.STORAGE.route) { StorageScreen(liveState) }
                        composable(KikaiDestination.GPU.route) { GpuScreen(liveState) }
                        composable(KikaiDestination.NETWORK.route) { NetworkScreen(liveState) }
                        composable(KikaiDestination.DISPLAY.route) { DisplayScreen(liveState) }
                        composable(KikaiDestination.SENSORS.route) {
                            SensorsScreen(
                                state = liveState,
                                selectedSensor = selectedSensor,
                                sensorValues = sensorValues,
                                sensorHistory = sensorHistory,
                                onStartSampling = viewModel::startSensorSampling,
                                onStopSampling = viewModel::stopSensorSampling
                            )
                        }
                        composable(KikaiDestination.CAMERAS.route) { CamerasScreen(liveState) }
                        composable(KikaiDestination.APPS.route) {
                            AppsScreen(
                                state = liveState,
                                onRequestLoad = { viewModel.loadInstalledAppsIfNeeded() }
                            )
                        }
                        composable(KikaiDestination.DIAGNOSTICS.route) {
                            DiagnosticsScreen(
                                benchmarkStates = benchmarkStates,
                                savedResults = benchmarkResults,
                                onRunBenchmark = viewModel::runBenchmark,
                                onCancelBenchmark = viewModel::cancelBenchmark
                            )
                        }
                        composable(KikaiDestination.SHIZUKU.route) {
                            ShizukuScreen(
                                status = shizukuStatus,
                                onRefresh = viewModel::refreshShizuku,
                                onRequestPermission = viewModel::requestShizukuPermission
                            )
                        }
                        composable(KikaiDestination.SETTINGS.route) {
                            SettingsScreen(
                                prefs = prefs,
                                bgServiceRunning = bgRunning,
                                storedSampleCount = storedCount,
                                onSetTheme = viewModel::setThemeMode,
                                onSetAccent = viewModel::setAccentPreset,
                                onSetDynamicAccent = viewModel::setUseDynamicAccent,
                                onSetInterval = viewModel::setSamplingInterval,
                                onSetHistoryWindow = viewModel::setHistoryWindow,
                                onToggleCard = viewModel::toggleDashboardCard,
                                onMoveCard = viewModel::moveDashboardCard,
                                onSetBgRecordHistory = viewModel::setBackgroundRecordHistory,
                                onSetBgInterval = viewModel::setBackgroundInterval,
                                onStartBgService = { viewModel.startBackgroundMonitoring(context) },
                                onStopBgService = { viewModel.stopBackgroundMonitoring(context) },
                                onClearHistory = viewModel::clearAllHistory,
                                onCreateExportIntent = viewModel::createExportShareIntent,
                                onNavigate = navigateTo
                            )
                        }
                        composable(KikaiDestination.ABOUT.route) { AboutScreen() }
                    }
                }
            }
        }
    }

    availableUpdate?.let { update ->
        AlertDialog(
            onDismissRequest = viewModel::dismissUpdateDialog,
            shape = CreamInkRadius.lg,
            containerColor = palette.surface,
            titleContentColor = palette.textPrimary,
            textContentColor = palette.textSecondary,
            tonalElevation = 0.dp,
            title = {
                Text(
                    text = "Update Available (v${update.latestVersion})",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "Current: v${AppBranding.versionName}  •  Latest: v${update.latestVersion}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textPrimary
                    )
                    if (update.releaseNotes.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = update.releaseNotes,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissUpdateDialog) {
                    Text(
                        text = "Later",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.textSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(update.downloadUrl))
                            context.startActivity(intent)
                        }
                        viewModel.dismissUpdateDialog()
                    },
                    shape = CreamInkRadius.pill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = palette.onAccent
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                ) {
                    Text("Download", style = MaterialTheme.typography.labelLarge)
                }
            }
        )
    }
}
