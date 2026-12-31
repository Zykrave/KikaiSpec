package com.zykrave.kikaispec.feature.gpu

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VideogameAsset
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
import com.zykrave.kikaispec.core.design.KeyValueRow
import com.zykrave.kikaispec.core.design.LocalCreamInk
import com.zykrave.kikaispec.core.design.SectionHeader
import com.zykrave.kikaispec.core.design.SourceTag
import com.zykrave.kikaispec.core.design.SpecCard
import com.zykrave.kikaispec.core.design.StatusBadge
import com.zykrave.kikaispec.core.model.MetricSource
import com.zykrave.kikaispec.ui.LiveUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GpuScreen(
    state: LiveUiState,
    modifier: Modifier = Modifier
) {
    val palette = LocalCreamInk.current
    val gpu = state.gpu

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = CreamInkSpacing.screenHorizontal, vertical = CreamInkSpacing.md),
        verticalArrangement = Arrangement.spacedBy(CreamInkSpacing.sm)
    ) {
        if (gpu == null) {
            item { Text("Querying OpenGL ES & Vulkan capabilities...", color = palette.textSecondary) }
            return@LazyColumn
        }

        item {
            SectionHeader(
                title = gpu.renderer.value ?: "Graphics processor",
                subtitle = gpu.vendor.value ?: "OpenGL ES ${gpu.openGlEsVersion}",
                showSignatureStroke = true
            )
        }

        item {
            SpecCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SourceTag(MetricSource.EGL_GLES)
                    StatusBadge(
                        text = if (gpu.vulkanSupported) "Vulkan Ready" else "GLES Only",
                        color = if (gpu.vulkanSupported) palette.accent else palette.textSecondary
                    )
                }
                Spacer(Modifier.height(10.dp))
                SectionHeader(title = "Capabilities", icon = Icons.Outlined.VideogameAsset)
                Spacer(Modifier.height(4.dp))
                KeyValueRow("OpenGL ES Version", gpu.openGlEsVersion)
                KeyValueRow("Full GL Version", gpu.openGlFullVersion.value ?: gpu.openGlFullVersion.status.label)
                KeyValueRow("GLSL Version", gpu.glslVersion.value ?: gpu.glslVersion.status.label)
                KeyValueRow("Max Texture Size", gpu.maxTextureSize.value?.let { "$it × $it px" } ?: "Unavailable")
                KeyValueRow("Vulkan Supported", if (gpu.vulkanSupported) "Yes" else "No")
                KeyValueRow("Vulkan Version", gpu.vulkanVersion.value ?: gpu.vulkanVersion.status.label)
                KeyValueRow(
                    "Vulkan Feature Level",
                    gpu.vulkanComputeLevel.value?.toString() ?: gpu.vulkanComputeLevel.status.label,
                    showDivider = false
                )
            }
        }

        item {
            SpecCard {
                SectionHeader(title = "Live GPU telemetry", subtitle = "Honest availability reporting")
                Spacer(Modifier.height(8.dp))
                AvailabilityNotice(
                    status = gpu.gpuUtilization.status,
                    message = gpu.gpuUtilization.note ?: "Unavailable",
                    source = gpu.gpuUtilization.source
                )
                Spacer(Modifier.height(8.dp))
                AvailabilityNotice(
                    status = gpu.gpuTemperature.status,
                    message = gpu.gpuTemperature.note ?: "Unavailable",
                    source = gpu.gpuTemperature.source
                )
            }
        }

        if (gpu.topExtensions.isNotEmpty()) {
            item {
                SpecCard {
                    SectionHeader(
                        title = "OpenGL ES extensions",
                        subtitle = "${gpu.extensionsCount} driver extensions"
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        gpu.topExtensions.forEach { ext ->
                            Surface(
                                shape = CreamInkRadius.pill,
                                color = palette.bgSecondary,
                                border = BorderStroke(CreamInkBorder.hairline, palette.divider)
                            ) {
                                Text(
                                    text = ext,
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
