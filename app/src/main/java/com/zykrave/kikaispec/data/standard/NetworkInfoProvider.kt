package com.zykrave.kikaispec.data.standard

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.NetworkCapabilities
import android.net.TrafficStats
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.os.SystemClock
import com.zykrave.kikaispec.core.model.AvailabilityStatus
import com.zykrave.kikaispec.core.model.MetricSource
import com.zykrave.kikaispec.core.model.MetricValue
import com.zykrave.kikaispec.core.model.NetworkSnapshot
import java.net.Inet4Address

class NetworkInfoProvider(private val context: Context) {
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    private val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager

    private var prevRxBytes: Long = -1L
    private var prevTxBytes: Long = -1L
    private var prevSampleTimeMs: Long = -1L

    @Suppress("DEPRECATION")
    fun readSnapshot(): NetworkSnapshot {
        val activeNet = connectivityManager?.activeNetwork
        val caps = activeNet?.let { connectivityManager?.getNetworkCapabilities(it) }
        val linkProps = activeNet?.let { connectivityManager?.getLinkProperties(it) }

        val isConnected = caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val isValidated = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
        val isMetered = connectivityManager?.isActiveNetworkMetered == true
        val isVpn = caps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true

        val transport = when {
            caps == null -> "Disconnected"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) -> "Bluetooth"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
            else -> "Other"
        }

        val wifiActive = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val wifiInfo: WifiInfo? = if (wifiActive) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                caps?.transportInfo as? WifiInfo
            } else {
                try { wifiManager?.connectionInfo } catch (_: SecurityException) { null }
            }
        } else null

        val ssidValue = wifiInfo?.ssid?.trim('"')
        val ssidMetric = when {
            !wifiActive -> MetricValue(null, source = MetricSource.ANDROID_FRAMEWORK, status = AvailabilityStatus.TEMPORARILY_UNAVAILABLE, note = "Wi-Fi not connected.")
            ssidValue.isNullOrBlank() || ssidValue == "<unknown ssid>" -> MetricValue(
                value = null,
                source = MetricSource.ANDROID_FRAMEWORK,
                status = AvailabilityStatus.PERMISSION_REQUIRED,
                note = "Android hides the Wi-Fi SSID unless Location permission is granted. KikaiSpec skips requesting Location for privacy."
            )
            else -> MetricValue(ssidValue, source = MetricSource.ANDROID_FRAMEWORK, status = AvailabilityStatus.AVAILABLE)
        }

        val linkSpeed = wifiInfo?.linkSpeed?.takeIf { it > 0 }
        val linkSpeedMetric = if (linkSpeed != null) {
            MetricValue(linkSpeed, "Mbps", MetricSource.ANDROID_FRAMEWORK, status = AvailabilityStatus.AVAILABLE)
        } else {
            MetricValue(null, "Mbps", MetricSource.ANDROID_FRAMEWORK, status = if (wifiActive) AvailabilityStatus.UNSUPPORTED else AvailabilityStatus.TEMPORARILY_UNAVAILABLE)
        }

        val freqMhz = wifiInfo?.frequency?.takeIf { it > 0 }
        val freqMetric = if (freqMhz != null) {
            MetricValue(freqMhz, "MHz", MetricSource.ANDROID_FRAMEWORK, status = AvailabilityStatus.AVAILABLE)
        } else {
            MetricValue(null, "MHz", MetricSource.ANDROID_FRAMEWORK, status = if (wifiActive) AvailabilityStatus.UNSUPPORTED else AvailabilityStatus.TEMPORARILY_UNAVAILABLE)
        }

        val rssi = wifiInfo?.rssi?.takeIf { it != -127 && it != 0 }
        val rssiMetric = if (rssi != null) {
            MetricValue(rssi, "dBm", MetricSource.ANDROID_FRAMEWORK, status = AvailabilityStatus.AVAILABLE)
        } else {
            MetricValue(null, "dBm", MetricSource.ANDROID_FRAMEWORK, status = if (wifiActive) AvailabilityStatus.UNSUPPORTED else AvailabilityStatus.TEMPORARILY_UNAVAILABLE)
        }

        // TrafficStats delta for live download/upload speeds
        val nowMs = SystemClock.elapsedRealtime()
        val rxTotal = TrafficStats.getTotalRxBytes().let { if (it == TrafficStats.UNSUPPORTED.toLong()) 0L else it }
        val txTotal = TrafficStats.getTotalTxBytes().let { if (it == TrafficStats.UNSUPPORTED.toLong()) 0L else it }

        var dlSpeed = 0L
        var ulSpeed = 0L
        if (prevSampleTimeMs > 0L && nowMs > prevSampleTimeMs) {
            val dtSec = (nowMs - prevSampleTimeMs) / 1000.0
            if (dtSec > 0.05) {
                val dRx = (rxTotal - prevRxBytes).coerceAtLeast(0L)
                val dTx = (txTotal - prevTxBytes).coerceAtLeast(0L)
                dlSpeed = (dRx / dtSec).toLong()
                ulSpeed = (dTx / dtSec).toLong()
            }
        }
        prevRxBytes = rxTotal
        prevTxBytes = txTotal
        prevSampleTimeMs = nowMs

        val (ips, ifaces) = readFromLinkProperties(linkProps)

        return NetworkSnapshot(
            isConnected = isConnected,
            transportType = transport,
            isMetered = isMetered,
            isValidated = isValidated,
            isVpn = isVpn,
            downstreamBandwidthKbps = caps?.linkDownstreamBandwidthKbps ?: 0,
            upstreamBandwidthKbps = caps?.linkUpstreamBandwidthKbps ?: 0,
            wifiConnected = wifiActive,
            wifiSsid = ssidMetric,
            wifiLinkSpeedMbps = linkSpeedMetric,
            wifiFrequencyMhz = freqMetric,
            wifiRssiDbm = rssiMetric,
            ipAddresses = ips,
            interfaceNames = ifaces,
            downloadBytesPerSec = dlSpeed,
            uploadBytesPerSec = ulSpeed,
            totalRxBytes = rxTotal,
            totalTxBytes = txTotal
        )
    }

    /**
     * Uses ConnectivityManager.LinkProperties instead of NetworkInterface.getNetworkInterfaces()
     * so KikaiSpec never triggers libc ifaddrs() socket calls (which require INTERNET permission).
     */
    private fun readFromLinkProperties(linkProps: LinkProperties?): Pair<List<String>, List<String>> {
        if (linkProps == null) return emptyList<String>() to emptyList()
        val ifaceName = linkProps.interfaceName
        val names = if (!ifaceName.isNullOrBlank()) listOf(ifaceName) else emptyList()
        val ips = linkProps.linkAddresses
            .mapNotNull { la ->
                val addr = la.address
                if (!addr.isLoopbackAddress && addr is Inet4Address) {
                    addr.hostAddress?.let { ip ->
                        if (!ifaceName.isNullOrBlank()) "$ifaceName: $ip" else ip
                    }
                } else null
            }
        return ips to names
    }
}
