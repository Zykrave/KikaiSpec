package com.zykrave.kikaispec.feature.cpu

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zykrave.kikaispec.core.common.Formatters
import com.zykrave.kikaispec.core.design.AvailabilityNotice
import com.zykrave.kikaispec.core.design.CreamInkBorder
import com.zykrave.kikaispec.core.design.CreamInkNumeralStyle
import com.zykrave.kikaispec.core.design.CreamInkRadius
import com.zykrave.kikaispec.core.design.CreamInkSpacing
import com.zykrave.kikaispec.core.design.EditorialIndexRow
import com.zykrave.kikaispec.core.design.KeyValueRow
import com.zykrave.kikaispec.core.design.LiveLineChart
import com.zykrave.kikaispec.core.design.LocalCreamInk
import com.zykrave.kikaispec.core.design.MetricProgressBar
import com.zykrave.kikaispec.core.design.SectionHeader
import com.zykrave.kikaispec.core.design.SourceTag
import com.zykrave.kikaispec.core.design.SpecCard
import com.zykrave.kikaispec.core.design.StatusBadge
import com.zykrave.kikaispec.core.model.AvailabilityStatus
import com.zykrave.kikaispec.ui.LiveUiState
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CpuScreen(
    state: LiveUiState,
    modifier: Modifier = Modifier
) {
    val palette = LocalCreamInk.current
    val cpu = state.cpu
    val utilHistory = state.history.map { it.cpuPercent }.filter { it >= 0f }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = CreamInkSpacing.screenHorizontal, vertical = CreamInkSpacing.md),
        verticalArrangement = Arrangement.spacedBy(CreamInkSpacing.sm)
    ) {
        if (cpu == null) {
            item { Text("Loading CPU specifications...", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary) }
            return@LazyColumn
        }

        item {
            SectionHeader(
                title = cpu.hardwareName,
                subtitle = "${cpu.onlineCoreCount} of ${cpu.coreCount} cores online • ${cpu.primaryAbi}",
                showSignatureStroke = true
            )
        }

        item {
            SpecCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text("Overall utilization", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                        Text(
                            text = cpu.overallUtilization.value?.let { Formatters.formatPercent(it) } ?: "N/A",
                            style = CreamInkNumeralStyle.copy(fontSize = 40.sp, lineHeight = 44.sp, color = palette.accent)
                        )
                    }
                    SourceTag(cpu.overallUtilization.source)
                }
                Spacer(Modifier.height(12.dp))
                if (cpu.overallUtilization.isAvailable) {
                    LiveLineChart(
                        values = utilHistory,
                        lineColor = palette.accent,
                        height = 128.dp
                    )
                } else {
                    AvailabilityNotice(
                        status = cpu.overallUtilization.status,
                        message = cpu.overallUtilization.note ?: cpu.utilizationSourceNote,
                        source = cpu.overallUtilization.source
                    )
                }
            }
        }

        item {
            SpecCard {
                SectionHeader(title = "Processor specification", icon = Icons.Outlined.Memory)
                Spacer(Modifier.height(4.dp))
                KeyValueRow("Hardware / SoC", cpu.hardwareName)
                KeyValueRow("Architecture", cpu.architecture)
                KeyValueRow("Primary ABI", cpu.primaryAbi)
                KeyValueRow("Supported ABIs", cpu.supportedAbis.joinToString(", "))
                KeyValueRow("CPU Cores", "${cpu.coreCount} (Online: ${cpu.onlineCoreCount})")
                cpu.cpuImplementer?.let { KeyValueRow("Implementer", it) }
                KeyValueRow("Load Average", cpu.loadAverage.value ?: cpu.loadAverage.status.label, showDivider = false)
            }
        }

        item {
            SectionHeader(
                title = "Per-core telemetry",
                subtitle = if (cpu.sysfsReadable) "Live cpufreq readings from /sys" else "Per-core sysfs access restricted by SELinux"
            )
        }

        items(cpu.perCoreInfo, key = { it.index }) { core ->
            val ratio = if (core.currentFreqKhz != null && core.maxFreqKhz != null && core.maxFreqKhz > 0L) {
                (core.currentFreqKhz.toFloat() / core.maxFreqKhz.toFloat()).coerceIn(0f, 1f)
            } else {
                (core.utilizationPercent ?: 0f) / 100f
            }
            val freqLabel = when {
                core.currentFreqKhz != null -> Formatters.formatFrequencyKhz(core.currentFreqKhz)
                core.freqStatus == AvailabilityStatus.RESTRICTED -> "Restricted"
                else -> "Unavailable"
            }
            EditorialIndexRow(
                indexText = String.format(Locale.US, "%02d", core.index),
                title = "Core ${core.index}",
                subtitle = "Min ${Formatters.formatFrequencyKhz(core.minFreqKhz)} • Max ${Formatters.formatFrequencyKhz(core.maxFreqKhz)}" +
                    (core.utilizationPercent?.let { " • Load ${Formatters.formatPercent(it)}" } ?: ""),
                trailing = {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = freqLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (core.isOnline) palette.accent else palette.textSecondary
                        )
                        Spacer(Modifier.height(4.dp))
                        StatusBadge(
                            text = if (core.isOnline) "Online" else "Offline",
                            color = if (core.isOnline) palette.positive else palette.textSecondary
                        )
                    }
                },
                belowContent = {
                    MetricProgressBar(progress = ratio, color = palette.accent, height = 4.dp)
                }
            )
        }

        if (cpu.processorFeatures.isNotEmpty()) {
            item {
                SpecCard {
                    SectionHeader(
                        title = "Instruction sets & flags",
                        subtitle = "${cpu.processorFeatures.size} features reported by /proc/cpuinfo"
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        cpu.processorFeatures.forEach { flag ->
                            Surface(
                                shape = CreamInkRadius.pill,
                                color = palette.bgSecondary,
                                border = BorderStroke(CreamInkBorder.hairline, palette.divider)
                            ) {
                                Text(
                                    text = flag,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.textPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(CreamInkSpacing.md)) }
    }
}
