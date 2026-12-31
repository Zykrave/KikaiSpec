package com.zykrave.kikaispec.feature.storage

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
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zykrave.kikaispec.core.common.Formatters
import com.zykrave.kikaispec.core.design.AvailabilityNotice
import com.zykrave.kikaispec.core.design.CreamInkSpacing
import com.zykrave.kikaispec.core.design.GaugeArc
import com.zykrave.kikaispec.core.design.KeyValueRow
import com.zykrave.kikaispec.core.design.LocalCreamInk
import com.zykrave.kikaispec.core.design.MetricProgressBar
import com.zykrave.kikaispec.core.design.MiniHeroStat
import com.zykrave.kikaispec.core.design.SectionHeader
import com.zykrave.kikaispec.core.design.SpecCard
import com.zykrave.kikaispec.core.design.StatusBadge
import com.zykrave.kikaispec.core.model.AvailabilityStatus
import com.zykrave.kikaispec.ui.LiveUiState
import java.util.Locale

@Composable
fun StorageScreen(
    state: LiveUiState,
    modifier: Modifier = Modifier
) {
    val palette = LocalCreamInk.current
    val st = state.storage

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = CreamInkSpacing.screenHorizontal, vertical = CreamInkSpacing.md),
        verticalArrangement = Arrangement.spacedBy(CreamInkSpacing.sm)
    ) {
        if (st == null) {
            item { Text("Calculating storage statistics...", color = palette.textSecondary) }
            return@LazyColumn
        }

        item {
            SectionHeader(
                title = "Storage",
                subtitle = "${st.volumes.size} accessible volume(s)",
                showSignatureStroke = true
            )
        }

        item {
            SpecCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    GaugeArc(
                        progress = st.internalUtilizationPercent / 100f,
                        label = "INTERNAL",
                        valueText = Formatters.formatPercent(st.internalUtilizationPercent),
                        color = if (st.internalUtilizationPercent >= 90f) palette.critical else palette.accent,
                        modifier = Modifier.size(112.dp),
                        strokeWidth = 7.dp
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniHeroStat("Used", Formatters.formatBytes(st.internalUsedBytes), accent = palette.textPrimary, modifier = Modifier.fillMaxWidth())
                        MiniHeroStat("Available", Formatters.formatBytes(st.internalAvailableBytes), accent = palette.accent, modifier = Modifier.fillMaxWidth())
                    }
                }
                Spacer(Modifier.height(10.dp))
                KeyValueRow("Total Capacity", Formatters.formatBytes(st.internalTotalBytes), showDivider = false)
                Spacer(Modifier.height(8.dp))
                AvailabilityNotice(status = AvailabilityStatus.AVAILABLE, message = st.permissionNote)
            }
        }

        item {
            SectionHeader(title = "Volumes", icon = Icons.Outlined.Storage)
        }

        itemsIndexed(st.volumes, key = { _, v -> v.path }) { idx, vol ->
            SpecCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${String.format(Locale.US, "%02d", idx + 1)}  ${vol.name}",
                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    StatusBadge(
                        text = when {
                            vol.isRemovable -> "Removable"
                            vol.isPrimary -> "Primary"
                            else -> "Volume"
                        },
                        color = if (vol.isRemovable) palette.info else palette.accent
                    )
                }
                Spacer(Modifier.height(10.dp))
                MetricProgressBar(progress = vol.utilizationPercent / 100f, color = palette.accent, height = 5.dp)
                Spacer(Modifier.height(8.dp))
                KeyValueRow("Mount Path", vol.path)
                KeyValueRow("Used / Total", "${Formatters.formatBytes(vol.usedBytes)} / ${Formatters.formatBytes(vol.totalBytes)}")
                KeyValueRow("Available", Formatters.formatBytes(vol.availableBytes))
                KeyValueRow("Filesystem", vol.filesystemType ?: "Unavailable", showDivider = false)
            }
        }

        item { Spacer(Modifier.height(CreamInkSpacing.md)) }
    }
}
