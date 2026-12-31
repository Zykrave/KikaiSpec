package com.zykrave.kikaispec.feature.memory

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zykrave.kikaispec.core.common.Formatters
import com.zykrave.kikaispec.core.design.CreamInkSpacing
import com.zykrave.kikaispec.core.design.GaugeArc
import com.zykrave.kikaispec.core.design.KeyValueRow
import com.zykrave.kikaispec.core.design.LiveLineChart
import com.zykrave.kikaispec.core.design.LocalCreamInk
import com.zykrave.kikaispec.core.design.MetricProgressBar
import com.zykrave.kikaispec.core.design.MiniHeroStat
import com.zykrave.kikaispec.core.design.SectionHeader
import com.zykrave.kikaispec.core.design.SourceTag
import com.zykrave.kikaispec.core.design.SpecCard
import com.zykrave.kikaispec.core.design.StatusBadge
import com.zykrave.kikaispec.core.model.MetricSource
import com.zykrave.kikaispec.ui.LiveUiState

@Composable
fun MemoryScreen(
    state: LiveUiState,
    modifier: Modifier = Modifier
) {
    val palette = LocalCreamInk.current
    val mem = state.memory
    val history = state.history.map { it.ramPercent }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = CreamInkSpacing.screenHorizontal, vertical = CreamInkSpacing.md),
        verticalArrangement = Arrangement.spacedBy(CreamInkSpacing.sm)
    ) {
        if (mem == null) {
            item { Text("Loading memory metrics...", color = palette.textSecondary) }
            return@LazyColumn
        }

        item {
            SectionHeader(
                title = "Memory usage",
                subtitle = "System physical RAM via ActivityManager.MemoryInfo",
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
                        progress = mem.utilizationPercent / 100f,
                        label = "PHYSICAL RAM",
                        valueText = Formatters.formatPercent(mem.utilizationPercent),
                        color = if (mem.isLowMemory) palette.critical else palette.accent,
                        modifier = Modifier.size(112.dp),
                        strokeWidth = 7.dp
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusBadge(
                            text = if (mem.isLowMemory) "Low Memory Pressure" else "Normal Pressure",
                            color = if (mem.isLowMemory) palette.critical else palette.positive
                        )
                        MiniHeroStat("Used", Formatters.formatBytes(mem.usedRamBytes), accent = palette.textPrimary, modifier = Modifier.fillMaxWidth())
                        MiniHeroStat("Available", Formatters.formatBytes(mem.availableRamBytes), accent = palette.accent, modifier = Modifier.fillMaxWidth())
                    }
                }
                Spacer(Modifier.height(14.dp))
                LiveLineChart(values = history, lineColor = palette.accent, height = 128.dp)
                Spacer(Modifier.height(10.dp))
                SourceTag(MetricSource.ANDROID_FRAMEWORK)
            }
        }

        item {
            SpecCard {
                SectionHeader(title = "System physical RAM", icon = Icons.Outlined.Router)
                Spacer(Modifier.height(4.dp))
                KeyValueRow("Total Physical RAM", Formatters.formatBytes(mem.totalRamBytes))
                KeyValueRow("Used RAM", Formatters.formatBytes(mem.usedRamBytes))
                KeyValueRow("Available RAM", Formatters.formatBytes(mem.availableRamBytes))
                KeyValueRow("Low-Memory Threshold", Formatters.formatBytes(mem.thresholdBytes))
                KeyValueRow("Low Memory State", if (mem.isLowMemory) "Yes" else "No", showDivider = false)
            }
        }

        item {
            val heapRatio = if (mem.processMaxBytes > 0L) mem.processUsedBytes.toFloat() / mem.processMaxBytes.toFloat() else 0f
            SpecCard {
                SectionHeader(
                    title = "Process memory",
                    subtitle = "KikaiSpec JVM heap — separated from system RAM"
                )
                Spacer(Modifier.height(8.dp))
                MetricProgressBar(progress = heapRatio, color = palette.accent, height = 5.dp)
                Spacer(Modifier.height(10.dp))
                KeyValueRow("JVM Heap Used", Formatters.formatBytes(mem.processUsedBytes))
                KeyValueRow("JVM Heap Allocated", Formatters.formatBytes(mem.processTotalBytes))
                KeyValueRow("JVM Heap Limit", Formatters.formatBytes(mem.processMaxBytes))
                KeyValueRow("Native Heap Allocated", Formatters.formatBytes(mem.nativeHeapAllocatedBytes), showDivider = false)
            }
        }

        item { Spacer(Modifier.height(CreamInkSpacing.md)) }
    }
}
