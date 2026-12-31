package com.zykrave.kikaispec.feature.settings

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.zykrave.kikaispec.R
import com.zykrave.kikaispec.core.datastore.UserPreferences
import com.zykrave.kikaispec.core.design.CreamInkBorder
import com.zykrave.kikaispec.core.design.CreamInkRadius
import com.zykrave.kikaispec.core.design.CreamInkSpacing
import com.zykrave.kikaispec.core.design.KeyValueRow
import com.zykrave.kikaispec.core.design.LocalCreamInk
import com.zykrave.kikaispec.core.design.SectionHeader
import com.zykrave.kikaispec.core.design.SettingsToggleRow
import com.zykrave.kikaispec.core.design.SpecCard
import com.zykrave.kikaispec.core.design.StatusBadge
import com.zykrave.kikaispec.core.model.AccentPreset
import com.zykrave.kikaispec.core.model.DashboardCardType
import com.zykrave.kikaispec.core.model.ThemeMode
import com.zykrave.kikaispec.ui.KikaiDestination
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    bgServiceRunning: Boolean,
    storedSampleCount: Int,
    onSetTheme: (ThemeMode) -> Unit,
    onSetAccent: (AccentPreset) -> Unit,
    onSetDynamicAccent: (Boolean) -> Unit,
    onSetInterval: (Long) -> Unit,
    onSetHistoryWindow: (Int) -> Unit,
    onToggleCard: (DashboardCardType) -> Unit,
    onMoveCard: (DashboardCardType, Int) -> Unit,
    onSetBgRecordHistory: (Boolean) -> Unit,
    onSetBgInterval: (Long) -> Unit,
    onStartBgService: () -> Unit,
    onStopBgService: () -> Unit,
    onClearHistory: () -> Unit,
    onCreateExportIntent: suspend () -> Intent,
    onNavigate: (KikaiDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = LocalCreamInk.current

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showBgPermissionRationale by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = palette.bgSecondary,
        labelColor = palette.textSecondary,
        selectedContainerColor = palette.accentSoft,
        selectedLabelColor = palette.accent
    )
    val chipBorder = FilterChipDefaults.filterChipBorder(
        enabled = true,
        selected = false,
        borderColor = palette.divider,
        selectedBorderColor = palette.accent.copy(alpha = 0.45f),
        borderWidth = CreamInkBorder.hairline,
        selectedBorderWidth = CreamInkBorder.hairline
    )

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        onStartBgService()
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = palette.surface,
            shape = CreamInkRadius.lg,
            title = {
                Text(
                    "Delete Local History?",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary
                )
            },
            text = {
                Text(
                    "This permanently deletes all saved monitoring snapshots, sessions, and benchmark results on this device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearHistory()
                        showDeleteConfirm = false
                        statusMessage = "Local history cleared."
                    },
                    shape = CreamInkRadius.pill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.critical,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                ) { Text("Delete All") }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirm = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = palette.textSecondary)
                ) { Text("Cancel") }
            }
        )
    }

    if (showBgPermissionRationale) {
        AlertDialog(
            onDismissRequest = { showBgPermissionRationale = false },
            containerColor = palette.surface,
            shape = CreamInkRadius.lg,
            title = {
                Text(
                    "Enable Background Monitoring?",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary
                )
            },
            text = {
                Text(
                    "Android 13+ requires notification permission to display the persistent monitoring notification with a Stop button. KikaiSpec never restarts monitoring after reboot.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showBgPermissionRationale = false
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onStartBgService()
                        }
                    },
                    shape = CreamInkRadius.pill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = palette.onAccent
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                ) { Text("Continue & Start") }
            },
            dismissButton = {
                TextButton(
                    onClick = { showBgPermissionRationale = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = palette.textSecondary)
                ) { Text("Cancel") }
            }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = CreamInkSpacing.screenHorizontal,
            vertical = CreamInkSpacing.md
        ),
        verticalArrangement = Arrangement.spacedBy(CreamInkSpacing.sm)
    ) {
        item {
            SectionHeader(
                title = "Settings",
                subtitle = "Appearance, monitoring cadence & local data",
                showSignatureStroke = true
            )
        }

        // Appearance
        item {
            SpecCard {
                SectionHeader(title = "Appearance", icon = Icons.Outlined.Palette)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Theme Mode",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textPrimary
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = prefs.themeMode == mode
                        FilterChip(
                            selected = selected,
                            onClick = { onSetTheme(mode) },
                            label = { Text(mode.label, style = MaterialTheme.typography.labelLarge) },
                            shape = CreamInkRadius.pill,
                            colors = chipColors,
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = palette.divider,
                                selectedBorderColor = palette.accent.copy(alpha = 0.45f),
                                borderWidth = CreamInkBorder.hairline,
                                selectedBorderWidth = CreamInkBorder.hairline
                            )
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Accent Color",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.textPrimary
                    )
                    Text(
                        text = if (prefs.useDynamicAccent && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            "System Dynamic"
                        } else {
                            prefs.accentPreset.label
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AccentPreset.entries.forEach { preset ->
                        val selected = prefs.accentPreset == preset &&
                            !(prefs.useDynamicAccent && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                        val swatchColor = Color(preset.colorHex)
                        Box(
                            modifier = Modifier
                                .size(CreamInkSpacing.touchTarget)
                                .clip(CircleShape)
                                .clickable {
                                    if (prefs.useDynamicAccent) onSetDynamicAccent(false)
                                    onSetAccent(preset)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .then(
                                        if (selected) {
                                            Modifier.border(2.5.dp, palette.textPrimary, CircleShape)
                                        } else {
                                            Modifier.border(CreamInkBorder.hairline, palette.divider, CircleShape)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        Icons.Outlined.Check,
                                        contentDescription = preset.label,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(thickness = CreamInkBorder.hairline, color = palette.divider.copy(alpha = 0.72f))
                Spacer(Modifier.height(6.dp))
                SettingsToggleRow(
                    title = "Dynamic color (accent only)",
                    subtitle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        "Use wallpaper accent while keeping Cream Ink surfaces"
                    } else {
                        "Requires Android 12 or newer"
                    },
                    checked = prefs.useDynamicAccent,
                    onCheckedChange = onSetDynamicAccent
                )
            }
        }

        // Monitoring Interval & Window
        item {
            SpecCard {
                SectionHeader(title = "Live Monitoring", icon = Icons.Outlined.Timer)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Sampling Interval",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textPrimary
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(500L to "0.5s", 1000L to "1s", 1500L to "1.5s", 3000L to "3s", 5000L to "5s").forEach { (ms, label) ->
                        val selected = prefs.samplingIntervalMs == ms
                        FilterChip(
                            selected = selected,
                            onClick = { onSetInterval(ms) },
                            label = { Text(label, style = MaterialTheme.typography.labelLarge) },
                            shape = CreamInkRadius.pill,
                            colors = chipColors,
                            border = if (selected) FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = true,
                                borderColor = palette.divider,
                                selectedBorderColor = palette.accent.copy(alpha = 0.45f),
                                borderWidth = CreamInkBorder.hairline,
                                selectedBorderWidth = CreamInkBorder.hairline
                            ) else chipBorder
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "Graph History Window",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textPrimary
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(30 to "30s", 60 to "1m", 120 to "2m", 300 to "5m").forEach { (sec, label) ->
                        val selected = prefs.historyWindowSeconds == sec
                        FilterChip(
                            selected = selected,
                            onClick = { onSetHistoryWindow(sec) },
                            label = { Text(label, style = MaterialTheme.typography.labelLarge) },
                            shape = CreamInkRadius.pill,
                            colors = chipColors,
                            border = if (selected) FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = true,
                                borderColor = palette.divider,
                                selectedBorderColor = palette.accent.copy(alpha = 0.45f),
                                borderWidth = CreamInkBorder.hairline,
                                selectedBorderWidth = CreamInkBorder.hairline
                            ) else chipBorder
                        )
                    }
                }
            }
        }

        // Background Monitoring Service
        item {
            SpecCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeader(
                        title = "Background Monitoring",
                        subtitle = "Foreground service with persistent Stop action",
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    StatusBadge(
                        text = if (bgServiceRunning) "Running" else "Stopped",
                        color = if (bgServiceRunning) palette.positive else palette.textSecondary
                    )
                }
                Spacer(Modifier.height(8.dp))
                SettingsToggleRow(
                    title = "Save samples to local history",
                    checked = prefs.backgroundRecordHistory,
                    onCheckedChange = onSetBgRecordHistory
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Background Interval",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textPrimary
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(2000L to "2s", 5000L to "5s", 10000L to "10s", 30000L to "30s").forEach { (ms, label) ->
                        val selected = prefs.backgroundIntervalMs == ms
                        FilterChip(
                            selected = selected,
                            onClick = { onSetBgInterval(ms) },
                            label = { Text(label, style = MaterialTheme.typography.labelLarge) },
                            shape = CreamInkRadius.pill,
                            colors = chipColors,
                            border = if (selected) FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = true,
                                borderColor = palette.divider,
                                selectedBorderColor = palette.accent.copy(alpha = 0.45f),
                                borderWidth = CreamInkBorder.hairline,
                                selectedBorderWidth = CreamInkBorder.hairline
                            ) else chipBorder
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                if (bgServiceRunning) {
                    Button(
                        onClick = onStopBgService,
                        shape = CreamInkRadius.pill,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.critical,
                            contentColor = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = CreamInkSpacing.touchTarget)
                            .testTag("stop_bg_monitoring_button")
                    ) {
                        Icon(Icons.Outlined.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Stop Background Monitoring", style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                showBgPermissionRationale = true
                            } else {
                                onStartBgService()
                            }
                        },
                        shape = CreamInkRadius.pill,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = CreamInkSpacing.touchTarget)
                            .testTag("start_bg_monitoring_button")
                    ) {
                        Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Start Background Monitoring", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Dashboard Customization & Reordering
        item {
            SpecCard {
                SectionHeader(
                    title = "Dashboard Cards",
                    subtitle = "Toggle visibility and reorder Overview cards",
                    icon = Icons.Outlined.DashboardCustomize
                )
                Spacer(Modifier.height(4.dp))
                prefs.dashboardCardOrder.forEachIndexed { index, card ->
                    val isVisible = card in prefs.visibleDashboardCards
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Switch(
                                    checked = isVisible,
                                    onCheckedChange = { onToggleCard(card) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = palette.onAccent,
                                        checkedTrackColor = palette.accent,
                                        uncheckedThumbColor = palette.textSecondary,
                                        uncheckedTrackColor = palette.bgSecondary,
                                        uncheckedBorderColor = palette.divider
                                    )
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    card.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = palette.textPrimary
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = { onMoveCard(card, -1) },
                                    enabled = index > 0
                                ) {
                                    Icon(
                                        Icons.Outlined.ArrowUpward,
                                        contentDescription = stringResource(R.string.cd_move_up),
                                        tint = if (index > 0) palette.textPrimary else palette.textSecondary.copy(alpha = 0.35f)
                                    )
                                }
                                IconButton(
                                    onClick = { onMoveCard(card, 1) },
                                    enabled = index < prefs.dashboardCardOrder.lastIndex
                                ) {
                                    Icon(
                                        Icons.Outlined.ArrowDownward,
                                        contentDescription = stringResource(R.string.cd_move_down),
                                        tint = if (index < prefs.dashboardCardOrder.lastIndex) palette.textPrimary else palette.textSecondary.copy(alpha = 0.35f)
                                    )
                                }
                            }
                        }
                        if (index < prefs.dashboardCardOrder.lastIndex) {
                            HorizontalDivider(
                                thickness = CreamInkBorder.hairline,
                                color = palette.divider.copy(alpha = 0.65f)
                            )
                        }
                    }
                }
            }
        }

        // Local Data Management & CSV Export
        item {
            SpecCard {
                SectionHeader(
                    title = "History & CSV Export",
                    subtitle = "All data stays strictly on this device"
                )
                KeyValueRow("Stored Telemetry Samples", storedSampleCount.toString(), showDivider = false)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            scope.launch {
                                val intent = onCreateExportIntent()
                                runCatching {
                                    context.startActivity(Intent.createChooser(intent, "Export KikaiSpec CSV"))
                                    statusMessage = "CSV export ready to share/save."
                                }.onFailure {
                                    statusMessage = "No app available to handle CSV export."
                                }
                            }
                        },
                        shape = CreamInkRadius.pill,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = CreamInkSpacing.touchTarget)
                            .testTag("export_csv_button")
                    ) {
                        Icon(Icons.Outlined.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Export CSV", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = { showDeleteConfirm = true },
                        shape = CreamInkRadius.pill,
                        border = BorderStroke(CreamInkBorder.hairline, palette.divider),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.textPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = CreamInkSpacing.touchTarget)
                            .testTag("clear_history_button")
                    ) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Clear Data", style = MaterialTheme.typography.labelLarge)
                    }
                }
                statusMessage?.let { msg ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.positive
                    )
                }
            }
        }

        // Privacy & Links
        item {
            SpecCard {
                SectionHeader(title = "Privacy & Permissions", icon = Icons.Outlined.PrivacyTip)
                KeyValueRow("INTERNET Permission", "Update checks only (GitHub Releases)")
                KeyValueRow("Storage Permission", "NOT requested")
                KeyValueRow("Location Permission", "NOT requested")
                KeyValueRow("Camera Permission", "NOT requested")
                KeyValueRow("Telemetry / Analytics", "None (100% offline)", showDivider = false)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onNavigate(KikaiDestination.SHIZUKU) },
                        shape = CreamInkRadius.pill,
                        border = BorderStroke(CreamInkBorder.hairline, palette.divider),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.textPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = CreamInkSpacing.touchTarget)
                    ) {
                        Text("Advanced Access", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = { onNavigate(KikaiDestination.ABOUT) },
                        shape = CreamInkRadius.pill,
                        border = BorderStroke(CreamInkBorder.hairline, palette.divider),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.textPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = CreamInkSpacing.touchTarget)
                    ) {
                        Text("About", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(CreamInkSpacing.lg)) }
    }
}
