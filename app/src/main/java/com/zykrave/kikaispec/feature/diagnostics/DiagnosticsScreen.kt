package com.zykrave.kikaispec.feature.diagnostics

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zykrave.kikaispec.core.common.Formatters
import com.zykrave.kikaispec.core.database.BenchmarkResultEntity
import com.zykrave.kikaispec.core.design.AvailabilityNotice
import com.zykrave.kikaispec.core.design.CreamInkBorder
import com.zykrave.kikaispec.core.design.CreamInkRadius
import com.zykrave.kikaispec.core.design.CreamInkSpacing
import com.zykrave.kikaispec.core.design.EditorialIndexRow
import com.zykrave.kikaispec.core.design.JetBrainsMonoFontFamily
import com.zykrave.kikaispec.core.design.LocalCreamInk
import com.zykrave.kikaispec.core.design.SectionHeader
import com.zykrave.kikaispec.core.design.SpecCard
import com.zykrave.kikaispec.core.design.StatusBadge
import com.zykrave.kikaispec.core.model.AvailabilityStatus
import com.zykrave.kikaispec.core.model.BenchmarkKind
import com.zykrave.kikaispec.core.model.BenchmarkProgress

@Composable
fun DiagnosticsScreen(
    benchmarkStates: Map<BenchmarkKind, BenchmarkProgress>,
    savedResults: List<BenchmarkResultEntity>,
    onRunBenchmark: (BenchmarkKind) -> Unit,
    onCancelBenchmark: (BenchmarkKind) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCreamInk.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("diagnostics_list"),
        contentPadding = PaddingValues(
            horizontal = CreamInkSpacing.screenHorizontal,
            vertical = CreamInkSpacing.md
        ),
        verticalArrangement = Arrangement.spacedBy(CreamInkSpacing.sm)
    ) {
        item {
            SectionHeader(
                title = "Diagnostics & Benchmarks",
                subtitle = "Run individual hardware tests on demand",
                icon = Icons.Outlined.Speed,
                showSignatureStroke = true
            )
        }

        item {
            AvailabilityNotice(
                status = AvailabilityStatus.AVAILABLE,
                message = "All benchmarks execute real workloads with thermal safeguards, safe heap/storage bounds, automatic cleanup, and instant cancellation. Scores are never fabricated."
            )
        }

        itemsIndexed(BenchmarkKind.entries, key = { _, kind -> kind.name }) { index, kind ->
            val st = benchmarkStates[kind] ?: BenchmarkProgress(kind = kind)
            val subtitle = when (kind) {
                BenchmarkKind.CPU -> "Multi-threaded prime sieve across active cores"
                BenchmarkKind.RAM -> "Bounded sequential write + copy throughput"
                BenchmarkKind.STORAGE -> "Non-destructive 16 MB cache file write/read + auto-delete"
                BenchmarkKind.SENSOR -> "Verify hardware & virtual sensor inventory"
                BenchmarkKind.DISPLAY -> "Check resolution, refresh modes, and HDR flags"
                BenchmarkKind.CAMERA -> "Inspect CameraCharacteristics without camera permission"
                BenchmarkKind.NETWORK -> "Local connectivity & interface state (zero traffic sent)"
            }
            val indexLabel = index.toString().padStart(2, '0')
            val hasBelow = st.isRunning || (st.completed && st.primaryScore.isNotBlank()) || st.cancelled || st.error != null

            EditorialIndexRow(
                indexText = indexLabel,
                title = kind.label,
                subtitle = subtitle,
                trailing = {
                    if (st.isRunning) {
                        OutlinedButton(
                            onClick = { onCancelBenchmark(kind) },
                            shape = CreamInkRadius.pill,
                            border = BorderStroke(CreamInkBorder.hairline, palette.divider),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.textPrimary),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = CreamInkSpacing.touchTarget)
                                .testTag("cancel_bench_${kind.name.lowercase()}")
                        ) {
                            Text("Cancel", style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        Button(
                            onClick = { onRunBenchmark(kind) },
                            shape = CreamInkRadius.pill,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = palette.onAccent
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = CreamInkSpacing.touchTarget)
                                .testTag("run_bench_${kind.name.lowercase()}")
                        ) {
                            Text("Run", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                },
                belowContent = if (hasBelow) {
                    {
                        when {
                            st.isRunning -> {
                                LinearProgressIndicator(
                                    progress = { st.progress.coerceIn(0f, 1f) },
                                    color = palette.accent,
                                    trackColor = palette.divider.copy(alpha = 0.72f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(CreamInkRadius.pill)
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = st.statusText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary
                                )
                            }
                            st.completed && st.primaryScore.isNotBlank() -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    StatusBadge(text = "Result", color = palette.positive)
                                    Text(
                                        text = st.primaryScore,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = palette.positive
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = st.detailText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary
                                )
                            }
                            st.cancelled -> {
                                StatusBadge(text = "Cancelled", color = palette.warning)
                            }
                            st.error != null -> {
                                Text(
                                    text = st.error,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.critical
                                )
                            }
                        }
                    }
                } else null
            )
        }

        if (savedResults.isNotEmpty()) {
            item {
                Spacer(Modifier.height(CreamInkSpacing.xs))
                SectionHeader(
                    title = "Saved Test History",
                    subtitle = "${savedResults.size} recorded result(s) stored locally",
                    icon = Icons.Outlined.History
                )
            }
            items(savedResults.take(20), key = { it.id }) { res ->
                SpecCard(contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = res.kind,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textPrimary
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = Formatters.formatDateTime(res.timestampMs),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        StatusBadge(
                            text = res.primaryScore,
                            color = palette.accent,
                            dot = false
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(CreamInkSpacing.lg)) }
    }
}
