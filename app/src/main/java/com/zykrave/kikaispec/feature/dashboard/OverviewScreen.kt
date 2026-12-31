package com.zykrave.kikaispec.feature.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.DisplaySettings
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.NetworkCheck
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VideogameAsset
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zykrave.kikaispec.R
import com.zykrave.kikaispec.core.common.Formatters
import com.zykrave.kikaispec.core.design.BrushStrokeUnderline
import com.zykrave.kikaispec.core.design.CreamInkBorder
import com.zykrave.kikaispec.core.design.CreamInkNumeralStyle
import com.zykrave.kikaispec.core.design.CreamInkRadius
import com.zykrave.kikaispec.core.design.CreamInkSpacing
import com.zykrave.kikaispec.core.design.GaugeArc
import com.zykrave.kikaispec.core.design.KeyValueRow
import com.zykrave.kikaispec.core.design.LiveLineChart
import com.zykrave.kikaispec.core.design.LocalCreamInk
import com.zykrave.kikaispec.core.design.MetricProgressBar
import com.zykrave.kikaispec.core.design.MiniHeroStat
import com.zykrave.kikaispec.core.design.SectionHeader
import com.zykrave.kikaispec.core.design.SpecCard
import com.zykrave.kikaispec.core.design.StatusBadge
import com.zykrave.kikaispec.core.model.DashboardCardType
import com.zykrave.kikaispec.core.model.ShizukuStatus
import com.zykrave.kikaispec.ui.KikaiDestination
import com.zykrave.kikaispec.ui.LiveUiState

@Composable
fun OverviewScreen(
    state: LiveUiState,
    shizuku: ShizukuStatus,
    cardOrder: List<DashboardCardType>,
    visibleCards: List<DashboardCardType>,
    onNavigate: (KikaiDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCreamInk.current
    val orderedVisible = cardOrder.filter { it in visibleCards }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("overview_list"),
        contentPadding = PaddingValues(horizontal = CreamInkSpacing.screenHorizontal, vertical = CreamInkSpacing.md),
        verticalArrangement = Arrangement.spacedBy(CreamInkSpacing.sm)
    ) {
        // Cream Ink Editorial Greeting & Device Title
        item(key = "editorial_header") {
            Column(modifier = Modifier.padding(bottom = 2.dp)) {
                Text(
                    text = "Device telemetry",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textSecondary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = state.device?.let { "${it.manufacturer} ${it.model}" } ?: "Reading hardware...",
                    style = MaterialTheme.typography.displayMedium,
                    color = palette.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                BrushStrokeUnderline(color = palette.accent, width = 56.dp, height = 6.dp)
            }
        }

        // Cream Ink Hero Card
        item(key = "hero") {
            SpecCard(contentPadding = CreamInkSpacing.md) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = CreamInkRadius.sm,
                            border = BorderStroke(CreamInkBorder.hairline, palette.divider),
                            color = palette.bgSecondary
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_kikaispec_logo),
                                contentDescription = stringResource(R.string.cd_app_logo),
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CreamInkRadius.sm),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = state.device?.let { "Android ${it.androidVersion} • API ${it.apiLevel}" } ?: "",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Text(
                                text = state.device?.let { "${it.device} • ${it.socModel.takeIf { s -> s != "Unavailable" } ?: it.hardware}" } ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    StatusBadge(
                        text = if (shizuku.isPermissionGranted) "Shizuku" else "Standard",
                        color = if (shizuku.isPermissionGranted) palette.positive else palette.accent
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniHeroStat(
                        label = "Cores",
                        value = state.cpu?.let { "${it.coreCount}" } ?: "—",
                        accent = palette.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    MiniHeroStat(
                        label = "Display",
                        value = state.display?.let { "${it.refreshRateHz.toInt()} Hz" } ?: "—",
                        accent = palette.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    MiniHeroStat(
                        label = "Battery",
                        value = state.battery?.let { "${it.levelPercent}%" } ?: "—",
                        accent = palette.accent,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = { onNavigate(KikaiDestination.DIAGNOSTICS) },
                    shape = CreamInkRadius.pill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = palette.onAccent
                    ),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Text(
                        "Open Diagnostics Center",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }
        }

        // Advanced Access Row
        item(key = "shizuku_indicator") {
            SpecCard(
                onClick = { onNavigate(KikaiDestination.SHIZUKU) },
                contentPadding = 14.dp,
                elevated = true,
                modifier = Modifier.testTag("overview_shizuku_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Outlined.Security,
                            contentDescription = null,
                            tint = if (shizuku.isPermissionGranted) palette.positive else palette.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Advanced Access",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textPrimary
                            )
                            Text(
                                text = shizuku.modeLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                        contentDescription = "Open Advanced Access",
                        tint = palette.textSecondary
                    )
                }
            }
        }

        // Live Telemetry Cards
        item(key = "cards_header") {
            SectionHeader(
                title = "Live monitoring",
                subtitle = "Real-time readings from device interfaces",
                trailing = {
                    TextButton(
                        onClick = { onNavigate(KikaiDestination.SETTINGS) },
                        modifier = Modifier.testTag("customize_dashboard_button")
                    ) {
                        Icon(Icons.Outlined.Tune, null, tint = palette.accent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Customize", color = palette.accent, style = MaterialTheme.typography.labelLarge)
                    }
                }
            )
        }

        items(orderedVisible, key = { it.key }) { cardType ->
            when (cardType) {
                DashboardCardType.CPU -> CpuOverviewCard(state) { onNavigate(KikaiDestination.CPU) }
                DashboardCardType.RAM -> RamOverviewCard(state) { onNavigate(KikaiDestination.RAM) }
                DashboardCardType.BATTERY -> BatteryOverviewCard(state) { onNavigate(KikaiDestination.BATTERY) }
                DashboardCardType.STORAGE -> StorageOverviewCard(state) { onNavigate(KikaiDestination.STORAGE) }
                DashboardCardType.GPU -> GpuOverviewCard(state) { onNavigate(KikaiDestination.GPU) }
                DashboardCardType.NETWORK -> NetworkOverviewCard(state) { onNavigate(KikaiDestination.NETWORK) }
            }
        }

        // Compact Subsystems 2x2 Grid
        item(key = "subsystems_header") {
            SectionHeader(title = "Subsystems", subtitle = "Hardware specifications")
        }
        item(key = "subsystems_row1") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SubsystemTile(
                    title = "Display",
                    subtitle = state.display?.let { "${it.widthPx}×${it.heightPx}" } ?: "—",
                    icon = Icons.Outlined.DisplaySettings,
                    onClick = { onNavigate(KikaiDestination.DISPLAY) },
                    modifier = Modifier.weight(1f)
                )
                SubsystemTile(
                    title = "Sensors",
                    subtitle = "${state.sensors.size} detected",
                    icon = Icons.Outlined.Sensors,
                    onClick = { onNavigate(KikaiDestination.SENSORS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item(key = "subsystems_row2") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SubsystemTile(
                    title = "Cameras",
                    subtitle = "${state.cameras.size} lens ID(s)",
                    icon = Icons.Outlined.CameraAlt,
                    onClick = { onNavigate(KikaiDestination.CAMERAS) },
                    modifier = Modifier.weight(1f)
                )
                SubsystemTile(
                    title = "Applications",
                    subtitle = "Inspect packages",
                    icon = Icons.Outlined.Apps,
                    onClick = { onNavigate(KikaiDestination.APPS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Hardware Summary
        state.device?.let { dev ->
            item(key = "device_summary") {
                Spacer(Modifier.height(4.dp))
                SpecCard {
                    SectionHeader(title = "Hardware summary", subtitle = "Verified Android Build constants")
                    Spacer(Modifier.height(4.dp))
                    KeyValueRow("Manufacturer", dev.manufacturer)
                    KeyValueRow("Model", dev.model)
                    KeyValueRow("Codename", dev.codename)
                    KeyValueRow(
                        "Platform / SoC",
                        if (dev.socModel != "Unavailable") "${dev.socManufacturer} ${dev.socModel}" else dev.hardware
                    )
                    KeyValueRow("Android / API", "${dev.androidVersion} (API ${dev.apiLevel})")
                    KeyValueRow("Security Patch", dev.securityPatch)
                    KeyValueRow("Build ID", dev.buildId)
                    KeyValueRow("Uptime", Formatters.formatUptime(dev.uptimeMs), showDivider = false)
                }
            }
        }

        item { Spacer(Modifier.height(CreamInkSpacing.md)) }
    }
}

@Composable
private fun SubsystemTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCreamInk.current
    SpecCard(onClick = onClick, contentPadding = 14.dp, modifier = modifier) {
        Icon(icon, null, tint = palette.textPrimary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(8.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun CpuOverviewCard(state: LiveUiState, onClick: () -> Unit) {
    val palette = LocalCreamInk.current
    val cpu = state.cpu
    val utilSamples = state.history.map { it.cpuPercent }.filter { it >= 0f }
    SpecCard(onClick = onClick, modifier = Modifier.testTag("overview_cpu_card")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Outlined.Memory, null, tint = palette.textPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("CPU", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Text(
                        text = cpu?.hardwareName ?: "Detecting processor...",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = cpu?.overallUtilization?.value?.let { Formatters.formatPercent(it) } ?: "Restricted",
                style = CreamInkNumeralStyle.copy(
                    fontSize = 24.sp,
                    lineHeight = 28.sp,
                    color = if (cpu?.overallUtilization?.isAvailable == true) palette.accent else palette.textSecondary
                )
            )
        }
        Spacer(Modifier.height(10.dp))
        if (utilSamples.size >= 2) {
            LiveLineChart(values = utilSamples, lineColor = palette.accent, height = 74.dp)
        } else {
            Text(
                text = cpu?.let { "${it.onlineCoreCount}/${it.coreCount} cores online • ${it.primaryAbi}" } ?: "Initializing...",
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary
            )
            cpu?.utilizationSourceNote?.let {
                Spacer(Modifier.height(4.dp))
                Text(it, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            }
        }
    }
}

@Composable
private fun RamOverviewCard(state: LiveUiState, onClick: () -> Unit) {
    val palette = LocalCreamInk.current
    val mem = state.memory
    val ramSamples = state.history.map { it.ramPercent }
    SpecCard(onClick = onClick, modifier = Modifier.testTag("overview_ram_card")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                GaugeArc(
                    progress = (mem?.utilizationPercent ?: 0f) / 100f,
                    label = "USED",
                    valueText = mem?.let { "${it.utilizationPercent.toInt()}%" } ?: "—",
                    color = palette.accent,
                    modifier = Modifier.size(64.dp),
                    strokeWidth = 5.dp
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Router, null, tint = palette.textPrimary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("RAM", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = mem?.let {
                            "${Formatters.formatBytes(it.usedRamBytes)} / ${Formatters.formatBytes(it.totalRamBytes)}"
                        } ?: "Loading...",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = mem?.let { "${Formatters.formatBytes(it.availableRamBytes)} available" } ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }
            }
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = palette.textSecondary)
        }
        if (ramSamples.size >= 2) {
            Spacer(Modifier.height(10.dp))
            LiveLineChart(values = ramSamples, lineColor = palette.accent, height = 62.dp)
        }
    }
}

@Composable
private fun BatteryOverviewCard(state: LiveUiState, onClick: () -> Unit) {
    val palette = LocalCreamInk.current
    val bat = state.battery
    val color = if ((bat?.levelPercent ?: 100) <= 15) palette.critical else palette.accent
    SpecCard(onClick = onClick, modifier = Modifier.testTag("overview_battery_card")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.BatteryChargingFull, null, tint = palette.textPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("Battery", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Text(
                        text = bat?.let { "${it.statusLabel} • ${it.chargeSourceLabel}" } ?: "Reading...",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }
            }
            Text(
                text = bat?.let { "${it.levelPercent}%" } ?: "—",
                style = CreamInkNumeralStyle.copy(fontSize = 26.sp, lineHeight = 30.sp, color = color)
            )
        }
        Spacer(Modifier.height(10.dp))
        MetricProgressBar(progress = (bat?.levelPercent ?: 0) / 100f, color = color, height = 5.dp)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Temp ${Formatters.formatTempC(bat?.temperatureCelsius?.value)}",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary
            )
            Text(
                text = "Health ${bat?.healthLabel ?: "—"}",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary
            )
            Text(
                text = Formatters.formatVoltageV(bat?.voltageMv?.value),
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary
            )
        }
    }
}

@Composable
private fun StorageOverviewCard(state: LiveUiState, onClick: () -> Unit) {
    val palette = LocalCreamInk.current
    val st = state.storage
    SpecCard(onClick = onClick, modifier = Modifier.testTag("overview_storage_card")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Storage, null, tint = palette.textPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Storage", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            }
            Text(
                text = st?.let { Formatters.formatPercent(it.internalUtilizationPercent) } ?: "—",
                style = MaterialTheme.typography.labelMedium,
                color = palette.accent
            )
        }
        Spacer(Modifier.height(10.dp))
        MetricProgressBar(progress = (st?.internalUtilizationPercent ?: 0f) / 100f, color = palette.accent, height = 5.dp)
        Spacer(Modifier.height(6.dp))
        Text(
            text = st?.let {
                "${Formatters.formatBytes(it.internalUsedBytes)} used of ${Formatters.formatBytes(it.internalTotalBytes)} • ${Formatters.formatBytes(it.internalAvailableBytes)} free"
            } ?: "Calculating...",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary
        )
    }
}

@Composable
private fun GpuOverviewCard(state: LiveUiState, onClick: () -> Unit) {
    val palette = LocalCreamInk.current
    val gpu = state.gpu
    SpecCard(onClick = onClick, modifier = Modifier.testTag("overview_gpu_card")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Outlined.VideogameAsset, null, tint = palette.textPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("GPU", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Text(
                        text = gpu?.renderer?.value ?: gpu?.openGlEsVersion?.let { "OpenGL ES $it" } ?: "Querying EGL...",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            StatusBadge(
                text = if (gpu?.vulkanSupported == true) "Vulkan" else "GLES ${gpu?.openGlEsVersion ?: ""}",
                color = if (gpu?.vulkanSupported == true) palette.accent else palette.textSecondary
            )
        }
    }
}

@Composable
private fun NetworkOverviewCard(state: LiveUiState, onClick: () -> Unit) {
    val palette = LocalCreamInk.current
    val net = state.network
    SpecCard(onClick = onClick, modifier = Modifier.testTag("overview_network_card")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.NetworkCheck, null, tint = palette.textPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("Network", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Text(
                        text = net?.transportType ?: "Checking...",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "↓ ${Formatters.formatSpeedBps(net?.downloadBytesPerSec ?: 0L)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.accent
                )
                Text(
                    text = "↑ ${Formatters.formatSpeedBps(net?.uploadBytesPerSec ?: 0L)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
            }
        }
    }
}
