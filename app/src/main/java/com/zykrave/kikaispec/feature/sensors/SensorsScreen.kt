package com.zykrave.kikaispec.feature.sensors

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zykrave.kikaispec.core.design.CreamInkRadius
import com.zykrave.kikaispec.core.design.CreamInkSpacing
import com.zykrave.kikaispec.core.design.EditorialIndexRow
import com.zykrave.kikaispec.core.design.EmptyStateView
import com.zykrave.kikaispec.core.design.KeyValueRow
import com.zykrave.kikaispec.core.design.LiveLineChart
import com.zykrave.kikaispec.core.design.LocalCreamInk
import com.zykrave.kikaispec.core.design.SectionHeader
import com.zykrave.kikaispec.core.design.SpecCard
import com.zykrave.kikaispec.core.design.StatusBadge
import com.zykrave.kikaispec.core.model.SensorInfoItem
import com.zykrave.kikaispec.ui.LiveUiState
import java.util.Locale

@Composable
fun SensorsScreen(
    state: LiveUiState,
    selectedSensor: SensorInfoItem?,
    sensorValues: List<Float>,
    sensorHistory: List<Float>,
    onStartSampling: (SensorInfoItem) -> Unit,
    onStopSampling: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCreamInk.current
    var pendingSensor by remember { mutableStateOf<SensorInfoItem?>(null) }

    pendingSensor?.let { sensor ->
        AlertDialog(
            onDismissRequest = { pendingSensor = null },
            containerColor = palette.surface,
            titleContentColor = palette.textPrimary,
            textContentColor = palette.textSecondary,
            shape = CreamInkRadius.lg,
            title = { Text("Enable live sensor sampling?") },
            text = {
                Text(
                    "KikaiSpec will subscribe to \"${sensor.name}\" at UI polling rate while this screen stays open. Sampling stops automatically when you leave or tap Stop."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onStartSampling(sensor)
                        pendingSensor = null
                    },
                    shape = CreamInkRadius.pill,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent)
                ) { Text("Start") }
            },
            dismissButton = {
                TextButton(onClick = { pendingSensor = null }) { Text("Cancel", color = palette.textSecondary) }
            }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = CreamInkSpacing.screenHorizontal, vertical = CreamInkSpacing.md),
        verticalArrangement = Arrangement.spacedBy(CreamInkSpacing.sm)
    ) {
        item {
            SectionHeader(
                title = "Sensors",
                subtitle = "${state.sensors.size} hardware & virtual sensors • Tap to sample",
                showSignatureStroke = true
            )
        }

        if (selectedSensor != null) {
            item(key = "live_sensor") {
                SpecCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            StatusBadge(text = "Live Sampling", color = palette.accent)
                            Spacer(Modifier.height(6.dp))
                            Text(selectedSensor.name, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        }
                        OutlinedButton(onClick = onStopSampling, shape = CreamInkRadius.pill) {
                            Text("Stop", color = palette.textPrimary)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    if (sensorValues.isEmpty()) {
                        Text("Waiting for sensor events...", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    } else {
                        sensorValues.forEachIndexed { idx, v ->
                            KeyValueRow(
                                label = "Channel $idx",
                                value = String.format(Locale.US, "%.4f", v),
                                showDivider = idx != sensorValues.lastIndex
                            )
                        }
                    }
                    if (sensorHistory.size >= 2) {
                        Spacer(Modifier.height(10.dp))
                        val minV = sensorHistory.minOrNull() ?: 0f
                        val maxV = sensorHistory.maxOrNull() ?: 1f
                        LiveLineChart(
                            values = sensorHistory,
                            lineColor = palette.accent,
                            minValue = minV - 0.5f,
                            maxValue = maxV + 0.5f,
                            height = 100.dp
                        )
                    }
                }
            }
        }

        if (state.sensors.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Outlined.Sensors,
                    title = "No Sensors Reported",
                    message = "Android SensorManager returned an empty list on this device."
                )
            }
        } else {
            itemsIndexed(state.sensors, key = { _, it -> "${it.type}_${it.name}_${it.vendor}" }) { idx, sensor ->
                val isActive = selectedSensor?.name == sensor.name && selectedSensor.type == sensor.type
                EditorialIndexRow(
                    indexText = String.format(Locale.US, "%02d", idx + 1),
                    title = sensor.name,
                    subtitle = "${sensor.vendor} • ${sensor.typeName} • Range ${String.format(Locale.US, "%.1f", sensor.maxRange)} • ${String.format(Locale.US, "%.2f", sensor.powerMa)} mA",
                    onClick = { if (isActive) onStopSampling() else pendingSensor = sensor },
                    trailing = {
                        StatusBadge(
                            text = if (isActive) "Active" else "Sample",
                            color = if (isActive) palette.accent else palette.textSecondary,
                            dot = isActive
                        )
                    }
                )
            }
        }

        item { Spacer(Modifier.height(CreamInkSpacing.md)) }
    }
}
