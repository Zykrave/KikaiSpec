package com.zykrave.kikaispec.feature.display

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DisplaySettings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zykrave.kikaispec.core.design.CreamInkBorder
import com.zykrave.kikaispec.core.design.CreamInkRadius
import com.zykrave.kikaispec.core.design.CreamInkSpacing
import com.zykrave.kikaispec.core.design.EditorialIndexRow
import com.zykrave.kikaispec.core.design.KeyValueRow
import com.zykrave.kikaispec.core.design.LocalCreamInk
import com.zykrave.kikaispec.core.design.MiniHeroStat
import com.zykrave.kikaispec.core.design.SectionHeader
import com.zykrave.kikaispec.core.design.SpecCard
import com.zykrave.kikaispec.core.design.StatusBadge
import com.zykrave.kikaispec.ui.LiveUiState
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DisplayScreen(
    state: LiveUiState,
    modifier: Modifier = Modifier
) {
    val palette = LocalCreamInk.current
    val d = state.display

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = CreamInkSpacing.screenHorizontal, vertical = CreamInkSpacing.md),
        verticalArrangement = Arrangement.spacedBy(CreamInkSpacing.sm)
    ) {
        if (d == null) {
            item { Text("Querying DisplayManager...", color = palette.textSecondary) }
            return@LazyColumn
        }

        item {
            SectionHeader(
                title = "Display",
                subtitle = "${d.widthPx} × ${d.heightPx} • ${String.format(Locale.US, "%.1f Hz", d.refreshRateHz)}",
                showSignatureStroke = true
            )
        }

        item {
            SpecCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniHeroStat("Resolution", "${d.widthPx}×${d.heightPx}", accent = palette.textPrimary, modifier = Modifier.weight(1f))
                    MiniHeroStat("Refresh Rate", String.format(Locale.US, "%.1f Hz", d.refreshRateHz), accent = palette.accent, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                SectionHeader(title = "Panel characteristics", icon = Icons.Outlined.DisplaySettings)
                Spacer(Modifier.height(4.dp))
                KeyValueRow("Density DPI", "${d.densityDpi} dpi (${String.format(Locale.US, "%.2f", d.densityScale)}×)")
                KeyValueRow("Physical DPI (X / Y)", "${String.format(Locale.US, "%.1f", d.xdpi)} / ${String.format(Locale.US, "%.1f", d.ydpi)}")
                KeyValueRow("Diagonal Estimate", String.format(Locale.US, "%.2f in", d.diagonalInchesEstimate))
                KeyValueRow("Wide Color Gamut", if (d.isWideColorGamut) "Supported" else "Standard sRGB")
                KeyValueRow("Rotation", "${d.rotationDegrees}°")
                KeyValueRow("System Font Scale", String.format(Locale.US, "%.2f×", d.fontScale), showDivider = false)
            }
        }

        item {
            SpecCard {
                SectionHeader(title = "HDR capabilities")
                Spacer(Modifier.height(6.dp))
                if (d.hdrCapabilities.isEmpty()) {
                    Text(
                        "No HDR display types reported by the panel.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                } else {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        d.hdrCapabilities.forEach { hdr ->
                            StatusBadge(text = hdr, color = palette.accent)
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(title = "Supported display modes", subtitle = "${d.supportedModes.size} hardware mode(s)")
        }

        itemsIndexed(d.supportedModes, key = { _, m -> m.modeId }) { idx, mode ->
            EditorialIndexRow(
                indexText = String.format(Locale.US, "%02d", idx + 1),
                title = "${mode.widthPx} × ${mode.heightPx}",
                subtitle = "Mode ID ${mode.modeId}",
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = CreamInkRadius.pill,
                            color = palette.bgSecondary,
                            border = BorderStroke(CreamInkBorder.hairline, palette.divider)
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.1f Hz", mode.refreshRateHz),
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textPrimary,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                        if (mode.isActive) {
                            StatusBadge(text = "Active", color = palette.accent)
                        }
                    }
                }
            )
        }

        item { Spacer(Modifier.height(CreamInkSpacing.md)) }
    }
}
