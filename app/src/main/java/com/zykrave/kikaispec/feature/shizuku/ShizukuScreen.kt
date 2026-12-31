package com.zykrave.kikaispec.feature.shizuku

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zykrave.kikaispec.core.brand.AppBranding
import com.zykrave.kikaispec.core.design.CreamInkBorder
import com.zykrave.kikaispec.core.design.CreamInkNumeralStyle
import com.zykrave.kikaispec.core.design.CreamInkRadius
import com.zykrave.kikaispec.core.design.CreamInkSpacing
import com.zykrave.kikaispec.core.design.KeyValueRow
import com.zykrave.kikaispec.core.design.LocalCreamInk
import com.zykrave.kikaispec.core.design.SectionHeader
import com.zykrave.kikaispec.core.design.SourceTag
import com.zykrave.kikaispec.core.design.SpecCard
import com.zykrave.kikaispec.core.design.StatusBadge
import com.zykrave.kikaispec.core.model.MetricSource
import com.zykrave.kikaispec.core.model.ShizukuStatus

@Composable
fun ShizukuScreen(
    status: ShizukuStatus,
    onRefresh: () -> Unit,
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalCreamInk.current
    val badgeColor = when {
        status.isPermissionGranted -> palette.positive
        status.isBinderAlive -> palette.warning
        else -> palette.textSecondary
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = CreamInkSpacing.screenHorizontal,
            vertical = CreamInkSpacing.md
        ),
        verticalArrangement = Arrangement.spacedBy(CreamInkSpacing.sm)
    ) {
        item {
            SectionHeader(
                title = "Advanced Access",
                subtitle = "Optional Shizuku binder integration",
                icon = Icons.Outlined.Security,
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Optional Shizuku Access",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary
                        )
                        Spacer(Modifier.height(6.dp))
                        StatusBadge(text = status.modeLabel, color = badgeColor)
                    }
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = onRefresh,
                        shape = CreamInkRadius.pill,
                        border = BorderStroke(CreamInkBorder.hairline, palette.divider),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.textPrimary),
                        modifier = Modifier
                            .heightIn(min = CreamInkSpacing.touchTarget)
                            .testTag("shizuku_refresh_button")
                    ) {
                        Icon(
                            Icons.Outlined.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Check", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = status.extraDiagnosticSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (status.isBinderAlive && !status.isPermissionGranted) {
                        Button(
                            onClick = onRequestPermission,
                            shape = CreamInkRadius.pill,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = palette.onAccent
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                            modifier = Modifier
                                .heightIn(min = CreamInkSpacing.touchTarget)
                                .testTag("shizuku_authorize_button")
                        ) {
                            Text("Authorize KikaiSpec", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    if (!status.isInstalled) {
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(AppBranding.SHIZUKU_GITHUB_URL))
                                runCatching { context.startActivity(intent) }
                            },
                            shape = CreamInkRadius.pill,
                            border = BorderStroke(CreamInkBorder.hairline, palette.divider),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.textPrimary),
                            modifier = Modifier.heightIn(min = CreamInkSpacing.touchTarget)
                        ) {
                            Text("View Shizuku on GitHub", style = MaterialTheme.typography.labelLarge)
                        }
                    } else if (!status.isBinderAlive) {
                        OutlinedButton(
                            onClick = {
                                val launch = context.packageManager.getLaunchIntentForPackage(AppBranding.SHIZUKU_PACKAGE)
                                if (launch != null) runCatching { context.startActivity(launch) }
                            },
                            shape = CreamInkRadius.pill,
                            border = BorderStroke(CreamInkBorder.hairline, palette.divider),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.textPrimary),
                            modifier = Modifier.heightIn(min = CreamInkSpacing.touchTarget)
                        ) {
                            Text("Open Shizuku App", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        item {
            SpecCard {
                SectionHeader(title = "Connection Telemetry")
                KeyValueRow("Shizuku Installed", if (status.isInstalled) "Yes" else "No")
                KeyValueRow("Binder Service Alive", if (status.isBinderAlive) "Connected" else "Stopped")
                KeyValueRow("Permission Granted", if (status.isPermissionGranted) "Authorized" else "Not Granted")
                KeyValueRow("Server Version", status.serverVersion?.toString() ?: "N/A")
                KeyValueRow("Server UID", status.serverUid?.toString() ?: "N/A", showDivider = false)
                Spacer(Modifier.height(10.dp))
                SourceTag(if (status.isPermissionGranted) MetricSource.SHIZUKU else MetricSource.ANDROID_FRAMEWORK)
            }
        }

        item {
            SpecCard {
                SectionHeader(title = "Why Shizuku Is Optional")
                Spacer(Modifier.height(4.dp))
                val points = listOf(
                    "KikaiSpec works completely without root or Shizuku.",
                    "Modern Android restricts direct reads of certain kernel files (/proc/stat, thermal zones) for normal apps.",
                    "Shizuku uses official Android binder IPC started via Wireless Debugging or ADB.",
                    "Security commitment: KikaiSpec NEVER executes arbitrary shell commands and never bypasses Android privacy protections."
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    points.forEach { point ->
                        Row(verticalAlignment = Alignment.Top) {
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.accent,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(
                                text = point,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textPrimary
                            )
                        }
                    }
                }
            }
        }

        item {
            SpecCard {
                SectionHeader(title = "How to Enable or Revoke")
                Spacer(Modifier.height(4.dp))
                val steps = listOf(
                    "Install the official Shizuku app from GitHub.",
                    "Start the Shizuku service using Wireless Debugging (Android 11+) or ADB.",
                    "Return here and tap \"Check\", then \"Authorize KikaiSpec\".",
                    "To disconnect or revoke access at any time, open Shizuku → Authorized Applications → disable KikaiSpec."
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    steps.forEachIndexed { idx, step ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = (idx + 1).toString().padStart(2, '0'),
                                style = CreamInkNumeralStyle.copy(
                                    fontSize = 18.sp,
                                    lineHeight = 20.sp,
                                    color = palette.textSecondary.copy(alpha = 0.72f)
                                ),
                                modifier = Modifier.width(32.dp)
                            )
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(CreamInkSpacing.lg)) }
    }
}
