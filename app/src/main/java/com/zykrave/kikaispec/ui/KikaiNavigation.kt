package com.zykrave.kikaispec.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.VideogameAsset
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.DisplaySettings
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.NetworkCheck
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.VideogameAsset
import androidx.compose.ui.graphics.vector.ImageVector

enum class KikaiDestination(
    val route: String,
    val title: String,
    val group: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    OVERVIEW("overview", "Overview", "Core", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    CPU("cpu", "CPU", "Hardware", Icons.Filled.Memory, Icons.Outlined.Memory),
    RAM("ram", "RAM", "Hardware", Icons.Filled.Router, Icons.Outlined.Router),
    BATTERY("battery", "Battery", "Hardware", Icons.Filled.BatteryChargingFull, Icons.Outlined.BatteryChargingFull),
    STORAGE("storage", "Storage", "Hardware", Icons.Filled.Storage, Icons.Outlined.Storage),
    GPU("gpu", "GPU", "Hardware", Icons.Filled.VideogameAsset, Icons.Outlined.VideogameAsset),
    NETWORK("network", "Network", "Connectivity", Icons.Filled.NetworkCheck, Icons.Outlined.NetworkCheck),
    DISPLAY("display", "Display", "Hardware", Icons.Filled.DisplaySettings, Icons.Outlined.DisplaySettings),
    SENSORS("sensors", "Sensors", "Hardware", Icons.Filled.Sensors, Icons.Outlined.Sensors),
    CAMERAS("cameras", "Cameras", "Hardware", Icons.Filled.CameraAlt, Icons.Outlined.CameraAlt),
    APPS("apps", "Applications", "System", Icons.Filled.Apps, Icons.Outlined.Apps),
    DIAGNOSTICS("diagnostics", "Diagnostics", "Tools", Icons.Filled.Speed, Icons.Outlined.Speed),
    SHIZUKU("shizuku", "Advanced Access", "System", Icons.Filled.Security, Icons.Outlined.Security),
    SETTINGS("settings", "Settings", "System", Icons.Filled.Settings, Icons.Outlined.Settings),
    ABOUT("about", "About KikaiSpec", "System", Icons.Filled.Info, Icons.Outlined.Info);

    companion object {
        val primaryTabs = listOf(OVERVIEW, CPU, BATTERY, DIAGNOSTICS, SETTINGS)
    }
}
