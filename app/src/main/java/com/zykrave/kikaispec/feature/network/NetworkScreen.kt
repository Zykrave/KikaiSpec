package com.zykrave.kikaispec.feature.network

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NetworkCheck
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zykrave.kikaispec.core.common.Formatters
import com.zykrave.kikaispec.core.design.AvailabilityNotice
import com.zykrave.kikaispec.core.design.CreamInkSpacing
import com.zykrave.kikaispec.core.design.DualLineChart
import com.zykrave.kikaispec.core.design.KeyValueRow
import com.zykrave.kikaispec.core.design.LocalCreamInk
import com.zykrave.kikaispec.core.design.MiniHeroStat
import com.zykrave.kikaispec.core.design.SectionHeader
import com.zykrave.kikaispec.core.design.SpecCard
import com.zykrave.kikaispec.core.design.StatusBadge
import com.zykrave.kikaispec.ui.LiveUiState

@Composable
fun NetworkScreen(
    state: LiveUiState,
    modifier: Modifier = Modifier
) {
    val palette = LocalCreamInk.current
    val net = state.network
    val dlHistory = state.history.map { it.downloadBps.toFloat() }
    val ulHistory = state.history.map { it.uploadBps.toFloat() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = CreamInkSpacing.screenHorizontal, vertical = CreamInkSpacing.md),
        verticalArrangement = Arrangement.spacedBy(CreamInkSpacing.sm)
    ) {
        if (net == null) {
            item { Text("Inspecting network interfaces...", color = palette.textSecondary) }
            return@LazyColumn
        }

        item {
            SectionHeader(
                title = net.transportType,
                subtitle = if (net.isValidated) "Validated connection" else if (net.isConnected) "Connected (unvalidated)" else "Offline",
                showSignatureStroke = true,
                trailing = {
                    StatusBadge(
                        text = if (net.isConnected) "Online" else "Offline",
                        color = if (net.isConnected) palette.accent else palette.textSecondary
                    )
                }
            )
        }

        item {
            SpecCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniHeroStat("Download", Formatters.formatSpeedBps(net.downloadBytesPerSec), accent = palette.accent, modifier = Modifier.weight(1f))
                    MiniHeroStat("Upload", Formatters.formatSpeedBps(net.uploadBytesPerSec), accent = palette.textPrimary, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                DualLineChart(
                    primaryValues = dlHistory,
                    secondaryValues = ulHistory,
                    primaryColor = palette.accent,
                    secondaryColor = palette.textSecondary,
                    height = 122.dp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Accent: Download • Muted: Upload (local TrafficStats counters; zero packets transmitted by KikaiSpec)",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
            }
        }

        item {
            SpecCard {
                SectionHeader(title = "Connection capabilities", icon = Icons.Outlined.NetworkCheck)
                Spacer(Modifier.height(4.dp))
                KeyValueRow("Transport Type", net.transportType)
                KeyValueRow("Metered Network", if (net.isMetered) "Yes" else "No")
                KeyValueRow("VPN Active", if (net.isVpn) "Yes" else "No")
                KeyValueRow("Downlink Cap", if (net.downstreamBandwidthKbps > 0) "${net.downstreamBandwidthKbps} kbps" else "Unknown")
                KeyValueRow("Uplink Cap", if (net.upstreamBandwidthKbps > 0) "${net.upstreamBandwidthKbps} kbps" else "Unknown")
                KeyValueRow("Total Rx (Boot)", Formatters.formatBytes(net.totalRxBytes))
                KeyValueRow("Total Tx (Boot)", Formatters.formatBytes(net.totalTxBytes), showDivider = false)
            }
        }

        item {
            SpecCard {
                SectionHeader(title = "Wi-Fi details", icon = Icons.Outlined.Wifi)
                Spacer(Modifier.height(4.dp))
                KeyValueRow("Wi-Fi Connected", if (net.wifiConnected) "Yes" else "No")
                KeyValueRow("SSID", net.wifiSsid.value ?: net.wifiSsid.status.label)
                KeyValueRow("Link Speed", net.wifiLinkSpeedMbps.value?.let { "$it Mbps" } ?: net.wifiLinkSpeedMbps.status.label)
                KeyValueRow("Frequency", net.wifiFrequencyMhz.value?.let { "$it MHz" } ?: net.wifiFrequencyMhz.status.label)
                KeyValueRow("Signal (RSSI)", net.wifiRssiDbm.value?.let { "$it dBm" } ?: net.wifiRssiDbm.status.label, showDivider = false)
                if (!net.wifiSsid.isAvailable && net.wifiSsid.note != null) {
                    Spacer(Modifier.height(8.dp))
                    AvailabilityNotice(status = net.wifiSsid.status, message = net.wifiSsid.note)
                }
            }
        }

        item {
            SpecCard {
                SectionHeader(title = "Interfaces & local IPs")
                Spacer(Modifier.height(4.dp))
                KeyValueRow("Active Interfaces", net.interfaceNames.joinToString(", ").ifBlank { "None" })
                KeyValueRow("IPv4 Addresses", net.ipAddresses.joinToString("\n").ifBlank { "None exposed" }, showDivider = false)
            }
        }

        item { Spacer(Modifier.height(CreamInkSpacing.md)) }
    }
}
