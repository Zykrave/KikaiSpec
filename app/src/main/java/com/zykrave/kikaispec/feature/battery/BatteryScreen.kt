package com.zykrave.kikaispec.feature.battery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zykrave.kikaispec.core.common.Formatters
import com.zykrave.kikaispec.core.design.AvailabilityNotice
import com.zykrave.kikaispec.core.design.CreamInkSpacing
import com.zykrave.kikaispec.core.design.EditorialIndexRow
import com.zykrave.kikaispec.core.design.GaugeArc
import com.zykrave.kikaispec.core.design.KeyValueRow
import com.zykrave.kikaispec.core.design.LiveLineChart
import com.zykrave.kikaispec.core.design.LocalCreamInk
import com.zykrave.kikaispec.core.design.MiniHeroStat
import com.zykrave.kikaispec.core.design.SectionHeader
import com.zykrave.kikaispec.core.design.SourceTag
import com.zykrave.kikaispec.core.design.SpecCard
import com.zykrave.kikaispec.core.design.StatusBadge
import com.zykrave.kikaispec.core.model.AvailabilityStatus
import com.zykrave.kikaispec.ui.LiveUiState
import java.util.Locale

@Composable
fun BatteryScreen(
    state: LiveUiState,
    modifier: Modifier = Modifier
) {
    val palette = LocalCreamInk.current
    val bat = state.battery
    val thermal = state.thermal
    val tempHistory = state.history.map { it.batteryTempC }.filter { it > 0f }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = CreamInkSpacing.screenHorizontal, vertical = CreamInkSpacing.md),
        verticalArrangement = Arrangement.spacedBy(CreamInkSpacing.sm)
    ) {
        if (bat == null) {
            item { Text("Loading battery telemetry...", color = palette.textSecondary) }
            return@LazyColumn
        }

        val levelColor = if (bat.levelPercent <= 15) palette.critical else palette.accent

        item {
            SectionHeader(
                title = "Battery & thermal",
                subtitle = "${bat.statusLabel} • ${bat.chargeSourceLabel}",
                showSignatureStroke = true
            )
        }

        item {
            SpecCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GaugeArc(
                        progress = bat.levelPercent / 100f,
                        label = bat.statusLabel.uppercase(),
                        valueText = "${bat.levelPercent}%",
                        color = levelColor,
                        modifier = Modifier.size(112.dp),
                        strokeWidth = 7.dp
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusBadge(text = bat.healthLabel, color = if (bat.healthLabel == "Good") palette.positive else palette.warning)
                        MiniHeroStat(
                            label = "Battery Temp",
                            value = Formatters.formatTempC(bat.temperatureCelsius.value),
                            accent = palette.textPrimary,
                            modifier = Modifier.fillMaxWidth()
                        )
                        MiniHeroStat(
                            label = "Power Flow",
                            value = Formatters.formatWatts(bat.powerWatts.value),
                            accent = palette.accent,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        item {
            SpecCard {
                SectionHeader(title = "Battery details", icon = Icons.Outlined.BatteryChargingFull)
                Spacer(Modifier.height(4.dp))
                KeyValueRow("Health Status", bat.healthLabel)
                KeyValueRow("Technology", bat.technology)
                KeyValueRow("Voltage", Formatters.formatVoltageV(bat.voltageMv.value))
                KeyValueRow("Current Now", Formatters.formatCurrentMa(bat.currentMicroAmps.value))
                KeyValueRow("Power (V × I)", Formatters.formatWatts(bat.powerWatts.value))
                KeyValueRow(
                    "Charge Counter",
                    bat.chargeCounterMah.value?.let { "$it mAh (remaining)" } ?: bat.chargeCounterMah.status.label
                )
                KeyValueRow(
                    "Cycle Count",
                    bat.cycleCount.value?.toString() ?: bat.cycleCount.status.label
                )
                KeyValueRow(
                    "Energy Counter",
                    bat.energyCounterNwh.value?.let { "$it nWh" } ?: bat.energyCounterNwh.status.label,
                    showDivider = false
                )
                Spacer(Modifier.height(10.dp))
                AvailabilityNotice(status = AvailabilityStatus.UNSUPPORTED, message = bat.designCapacityNote)
            }
        }

        if (tempHistory.size >= 2) {
            item {
                SpecCard {
                    SectionHeader(
                        title = "Temperature trend",
                        subtitle = "Battery sensor only — distinct from CPU die temperature"
                    )
                    Spacer(Modifier.height(8.dp))
                    LiveLineChart(
                        values = tempHistory,
                        lineColor = palette.accent,
                        minValue = (tempHistory.minOrNull() ?: 20f) - 2f,
                        maxValue = (tempHistory.maxOrNull() ?: 45f) + 2f,
                        height = 110.dp
                    )
                }
            }
        }

        if (thermal != null) {
            item {
                SpecCard {
                    SectionHeader(
                        title = "Thermal status",
                        subtitle = "Android PowerManager & readable sysfs zones",
                        icon = Icons.Outlined.Thermostat
                    )
                    Spacer(Modifier.height(4.dp))
                    KeyValueRow("System Thermal Status", thermal.thermalStatusLabel)
                    KeyValueRow(
                        "Thermal Headroom (10s)",
                        thermal.thermalHeadroom.value?.let { String.format(Locale.US, "%.2f", it) }
                            ?: thermal.thermalHeadroom.status.label
                    )
                    KeyValueRow("CPU / SoC Temp", thermal.cpuTemp.value?.let { Formatters.formatTempC(it) } ?: thermal.cpuTemp.status.label)
                    KeyValueRow("GPU Temp", thermal.gpuTemp.value?.let { Formatters.formatTempC(it) } ?: thermal.gpuTemp.status.label)
                    KeyValueRow("Battery Temp", Formatters.formatTempC(thermal.batteryTemp.value), showDivider = false)
                    Spacer(Modifier.height(8.dp))
                    Text(thermal.note, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                }
            }

            if (thermal.zones.isNotEmpty()) {
                item {
                    SectionHeader(title = "Exposed thermal zones", subtitle = "${thermal.zones.size} readable zones")
                }
                itemsIndexed(thermal.zones, key = { _, z -> z.name }) { idx, zone ->
                    EditorialIndexRow(
                        indexText = String.format(Locale.US, "%02d", idx + 1),
                        title = zone.type,
                        subtitle = zone.name,
                        trailing = {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = Formatters.formatTempC(zone.temperatureCelsius),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (zone.temperatureCelsius >= 60f) palette.critical else palette.accent
                                )
                                SourceTag(zone.source)
                            }
                        }
                    )
                }
            }
        }

        item { Spacer(Modifier.height(CreamInkSpacing.md)) }
    }
}
