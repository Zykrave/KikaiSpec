package com.zykrave.kikaispec.feature.about

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Feedback
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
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
                        onClick = { openUrl(context, AppBranding.GITHUB_URL) },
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
                SectionHeader(title = "Community")
                LinkRow(
                    title = "Pixel Purity",
                    subtitle = "Telegram Wallpaper Channel",
                    icon = Icons.Outlined.Wallpaper,
                    onClick = { openUrl(context, AppBranding.TELEGRAM_WALLPAPER_URL) }
                )
                LinkRow(
                    title = "Discord Community",
                    subtitle = "Join the Zykrave server",
                    icon = Icons.Outlined.Forum,
                    onClick = { openUrl(context, AppBranding.DISCORD_COMMUNITY_URL) }
                )
                LinkRow(
                    title = "Zykrave Omniverse",
                    subtitle = "Telegram Community",
                    icon = Icons.Outlined.Groups,
                    onClick = { openUrl(context, AppBranding.TELEGRAM_COMMUNITY_URL) }
                )
                LinkRow(
                    title = "GitHub Profile (Zykrave)",
                    subtitle = "github.com/Zykrave",
                    icon = Icons.Outlined.Code,
                    onClick = { openUrl(context, AppBranding.GITHUB_PROFILE_URL) },
                    showDivider = false
                )
            }
        }

        item {
            SpecCard {
                SectionHeader(title = "Support & Feedback")
                LinkRow(
                    title = "Support on Patreon",
                    subtitle = "Membership & donations",
                    icon = Icons.Outlined.FavoriteBorder,
                    onClick = { openUrl(context, AppBranding.PATREON_URL) }
                )
                LinkRow(
                    title = "Feedback Form",
                    subtitle = "Share bugs, ideas, or suggestions",
                    icon = Icons.Outlined.Feedback,
                    onClick = { openUrl(context, AppBranding.FEEDBACK_FORM_URL) },
                    showDivider = false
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

private fun openUrl(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    runCatching { context.startActivity(intent) }
}

@Composable
private fun LinkRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    showDivider: Boolean = true
) {
    val palette = LocalCreamInk.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CreamInkRadius.sm)
                .clickable(onClick = onClick)
                .heightIn(min = CreamInkSpacing.touchTarget)
                .padding(vertical = 8.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.textPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                contentDescription = null,
                tint = palette.textSecondary,
                modifier = Modifier.size(16.dp)
            )
        }
        if (showDivider) {
            HorizontalDivider(
                thickness = CreamInkBorder.hairline,
                color = palette.divider
            )
        }
    }
}
