package com.zykrave.kikaispec.feature.camera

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
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zykrave.kikaispec.core.design.AvailabilityNotice
import com.zykrave.kikaispec.core.design.CreamInkBorder
import com.zykrave.kikaispec.core.design.CreamInkRadius
import com.zykrave.kikaispec.core.design.CreamInkSpacing
import com.zykrave.kikaispec.core.design.EmptyStateView
import com.zykrave.kikaispec.core.design.KeyValueRow
import com.zykrave.kikaispec.core.design.LocalCreamInk
import com.zykrave.kikaispec.core.design.SectionHeader
import com.zykrave.kikaispec.core.design.SpecCard
import com.zykrave.kikaispec.core.design.StatusBadge
import com.zykrave.kikaispec.core.model.AvailabilityStatus
import com.zykrave.kikaispec.ui.LiveUiState
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CamerasScreen(
    state: LiveUiState,
    modifier: Modifier = Modifier
) {
    val palette = LocalCreamInk.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = CreamInkSpacing.screenHorizontal, vertical = CreamInkSpacing.md),
        verticalArrangement = Arrangement.spacedBy(CreamInkSpacing.sm)
    ) {
        item {
            SectionHeader(
                title = "Cameras",
                subtitle = "${state.cameras.size} logical/physical camera ID(s)",
                showSignatureStroke = true
            )
        }

        item {
            AvailabilityNotice(
                status = AvailabilityStatus.AVAILABLE,
                message = "Static specifications are read from CameraCharacteristics with zero camera permission requested."
            )
        }

        if (state.cameras.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Outlined.CameraAlt,
                    title = "No Cameras Exposed",
                    message = "CameraManager reported zero camera IDs on this device."
                )
            }
        } else {
            itemsIndexed(state.cameras, key = { _, c -> c.id }) { idx, cam ->
                SpecCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${String.format(Locale.US, "%02d", idx + 1)}  Camera ${cam.id} • ${cam.facing}",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Text(
                                text = cam.megapixels?.let { String.format(Locale.US, "%.1f MP • %s", it, cam.maxResolution ?: "") }
                                    ?: cam.maxResolution ?: "Resolution unavailable",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        StatusBadge(
                            text = cam.hardwareLevel,
                            color = if (cam.hardwareLevel == "FULL" || cam.hardwareLevel == "LEVEL 3") palette.accent else palette.textSecondary
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    KeyValueRow("Facing", cam.facing)
                    KeyValueRow("Autofocus", if (cam.hasAutoFocus) "Supported" else "Fixed / None")
                    KeyValueRow("Flash Unit", if (cam.hasFlash) "Available" else "None")
                    KeyValueRow("RAW Capture", if (cam.rawSupported) "Supported" else "Not reported")
                    KeyValueRow("Physical Sensor", cam.physicalSizeMm ?: "Unavailable")
                    KeyValueRow(
                        "Focal Lengths",
                        cam.focalLengthsMm.joinToString(", ") { String.format(Locale.US, "%.2f mm", it) }.ifBlank { "Unavailable" }
                    )
                    KeyValueRow(
                        "Apertures",
                        cam.apertures.joinToString(", ") { String.format(Locale.US, "f/%.1f", it) }.ifBlank { "Unavailable" },
                        showDivider = false
                    )
                    if (cam.supportedFpsRanges.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text("FPS ranges", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        Spacer(Modifier.height(4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            cam.supportedFpsRanges.forEach { fps ->
                                Surface(
                                    shape = CreamInkRadius.pill,
                                    color = palette.bgSecondary,
                                    border = BorderStroke(CreamInkBorder.hairline, palette.divider)
                                ) {
                                    Text(fps, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary, modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp))
                                }
                            }
                        }
                    }
                    if (cam.supportedJpegSizes.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text("Top JPEG resolutions", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        Spacer(Modifier.height(4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            cam.supportedJpegSizes.forEach { size ->
                                Surface(
                                    shape = CreamInkRadius.pill,
                                    color = palette.bgSecondary,
                                    border = BorderStroke(CreamInkBorder.hairline, palette.divider)
                                ) {
                                    Text(size, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary, modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(CreamInkSpacing.md)) }
    }
}
