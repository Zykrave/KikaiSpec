package com.zykrave.kikaispec.feature.applications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.zykrave.kikaispec.R
import com.zykrave.kikaispec.core.common.Formatters
import com.zykrave.kikaispec.core.design.AvailabilityNotice
import com.zykrave.kikaispec.core.design.CreamInkRadius
import com.zykrave.kikaispec.core.design.CreamInkSpacing
import com.zykrave.kikaispec.core.design.EmptyStateView
import com.zykrave.kikaispec.core.design.JetBrainsMonoFontFamily
import com.zykrave.kikaispec.core.design.LocalCreamInk
import com.zykrave.kikaispec.core.design.SectionHeader
import com.zykrave.kikaispec.core.design.SpecCard
import com.zykrave.kikaispec.core.design.StatusBadge
import com.zykrave.kikaispec.core.model.AvailabilityStatus
import com.zykrave.kikaispec.ui.LiveUiState

private enum class AppFilter(val label: String) {
    ALL("All"),
    USER("User"),
    SYSTEM("System")
}

@Composable
fun AppsScreen(
    state: LiveUiState,
    onRequestLoad: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCreamInk.current
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(AppFilter.ALL) }

    LaunchedEffect(Unit) { onRequestLoad() }

    val filtered = remember(state.installedApps, query, filter) {
        state.installedApps.filter { app ->
            val matchesFilter = when (filter) {
                AppFilter.ALL -> true
                AppFilter.USER -> !app.isSystemApp
                AppFilter.SYSTEM -> app.isSystemApp
            }
            val matchesQuery = query.isBlank() ||
                app.appName.contains(query, ignoreCase = true) ||
                app.packageName.contains(query, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = CreamInkSpacing.screenHorizontal, vertical = CreamInkSpacing.md),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader(
                title = "Applications",
                subtitle = "${filtered.size} shown of ${state.installedApps.size} visible packages",
                showSignatureStroke = true
            )
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("apps_search_input"),
                placeholder = { Text("Search name or package", color = palette.textSecondary) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = stringResource(R.string.cd_search), tint = palette.textSecondary) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Outlined.Clear, contentDescription = stringResource(R.string.cd_clear_search), tint = palette.textSecondary)
                        }
                    }
                },
                shape = CreamInkRadius.pill,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.surface,
                    unfocusedContainerColor = palette.surface,
                    focusedBorderColor = palette.accent,
                    unfocusedBorderColor = palette.divider,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary
                ),
                singleLine = true
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppFilter.entries.forEach { f ->
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text(f.label) },
                        shape = CreamInkRadius.pill,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.accent,
                            selectedLabelColor = palette.onAccent,
                            containerColor = palette.surface,
                            labelColor = palette.textPrimary
                        )
                    )
                }
            }
        }

        item {
            AvailabilityNotice(
                status = AvailabilityStatus.RESTRICTED,
                message = "Android 11+ restricts package visibility. KikaiSpec uses launcher <queries> instead of QUERY_ALL_PACKAGES and never uploads app lists."
            )
        }

        if (!state.appsLoaded) {
            item { Text("Loading visible packages...", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary) }
        } else if (filtered.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Outlined.Apps,
                    title = "No matching apps",
                    message = "Try clearing your search or switching filters."
                )
            }
        } else {
            items(filtered, key = { it.packageName }) { app ->
                SpecCard(contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(app.appName, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                            Text(
                                text = app.packageName,
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = palette.textSecondary
                            )
                        }
                        StatusBadge(
                            text = if (app.isSystemApp) "System" else "User",
                            color = if (app.isSystemApp) palette.textSecondary else palette.accent
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "v${app.versionName} (${app.versionCode})",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                        Text(
                            text = "Target API ${app.targetSdk}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                    }
                    Text(
                        text = "Installed ${Formatters.formatDateTime(app.firstInstallTimeMs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }
            }
        }

        item { Spacer(Modifier.height(CreamInkSpacing.md)) }
    }
}
