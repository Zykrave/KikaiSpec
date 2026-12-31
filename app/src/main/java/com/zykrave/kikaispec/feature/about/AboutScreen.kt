package com.zykrave.kikaispec.feature.about

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zykrave.kikaispec.R
import com.zykrave.kikaispec.core.brand.AppBranding
import com.zykrave.kikaispec.core.design.BrushStrokeUnderline
import com.zykrave.kikaispec.core.design.CreamInkBorder
import com.zykrave.kikaispec.core.design.CreamInkRadius
import com.zykrave.kikaispec.core.design.CreamInkSpacing
import com.zykrave.kikaispec.core.design.KeyValueRow
import com.zykrave.kikaispec.core.design.LocalCreamInk
import com.zykrave.kikaispec.core.design.SectionHeader
import com.zykrave.kikaispec.core.design.SpecCard
import com.zykrave.kikaispec.core.design.StatusBadge

@Composable
fun AboutScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val palette = LocalCreamInk.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = CreamInkSpacing.screenHorizontal,
            vertical = CreamInkSpacing.md
        ),
        verticalArrangement = Arrangement.spacedBy(CreamInkSpacing.sm)
    ) {
        item {
            SpecCard(contentPadding = CreamInkSpacing.lg) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_kikaispec_logo),
                        contentDescription = stringResource(R.string.cd_app_logo),
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CreamInkRadius.lg)
                            .border(
                                BorderStroke(CreamInkBorder.hairline, palette.divider),
                                CreamInkRadius.lg
                            ),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.height(CreamInkSpacing.md))
                    Text(
                        text = AppBranding.APP_NAME,
                        style = MaterialTheme.typography.displayMedium,
                        color = palette.textPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    BrushStrokeUnderline(width = 52.dp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Hardware Information, Telemetry & Diagnostics",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    StatusBadge(
                        text = "v${AppBranding.versionName} (${AppBranding.versionCode})",
                        color = palette.accent
                    )
                    Spacer(Modifier.height(CreamInkSpacing.md))
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(AppBranding.GITHUB_URL))
                            runCatching { context.startActivity(intent) }
                        },
                        shape = CreamInkRadius.pill,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                        modifier = Modifier.heightIn(min = CreamInkSpacing.touchTarget)
                    ) {
                        Text("GitHub Repository", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        item {
            SpecCard {
                SectionHeader(title = "Application Identity")
                KeyValueRow("Developer / Brand", AppBranding.DEVELOPER)
                KeyValueRow("Application ID", AppBranding.APPLICATION_ID)
                KeyValueRow("Version", "${AppBranding.versionName} (build ${AppBranding.versionCode})")
                KeyValueRow("License", AppBranding.LICENSE_NAME)
                KeyValueRow("Distribution", "GitHub Open-Source Releases")
                KeyValueRow("Source URL", AppBranding.GITHUB_URL, showDivider = false)
            }
        }

        item {
            SpecCard {
                SectionHeader(title = "Privacy Commitment")
                Spacer(Modifier.height(4.dp))
                StatusBadge(text = "100% Offline-First", color = palette.positive)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "KikaiSpec has no login, no ads, no analytics, and no telemetry. INTERNET permission is used only to check GitHub Releases for app updates; all monitoring history and benchmark results remain exclusively on your device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
        }

        item {
            SpecCard {
                SectionHeader(title = "Open-Source Dependencies")
                KeyValueRow("Jetpack Compose & M3", "Apache License 2.0")
                KeyValueRow("Room / DataStore / Lifecycle", "Apache License 2.0")
                KeyValueRow("Kotlin Coroutines", "Apache License 2.0")
                KeyValueRow("Shizuku API", "Apache License 2.0")
                KeyValueRow(
                    "Manrope / JetBrains Mono",
                    "SIL Open Font License 1.1",
                    showDivider = false
                )
            }
        }

        item { Spacer(Modifier.height(CreamInkSpacing.lg)) }
    }
}
