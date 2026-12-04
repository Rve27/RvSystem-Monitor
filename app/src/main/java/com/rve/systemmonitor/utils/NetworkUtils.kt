package com.rve.systemmonitor.utils

import android.app.usage.NetworkStatsManager
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.TrafficStats
import com.rve.systemmonitor.R
import com.rve.systemmonitor.domain.model.NetworkData
import com.rve.systemmonitor.domain.model.NetworkInterface

/**
 * Unprivileged network statistics. Android blocks apps from reading /proc/net/dev and
 * /sys/class/net on modern versions, so device totals come from [TrafficStats] and the
 * per-network-type breakdown from [NetworkStatsManager] (requires usage access) with a
 * TrafficStats mobile/wifi split as fallback.
 */
object NetworkUtils {

    fun getUnprivilegedNetworkData(context: Context): NetworkData {
        val totalRx = TrafficStats.getTotalRxBytes().takeIf { it >= 0 } ?: 0L
        val totalTx = TrafficStats.getTotalTxBytes().takeIf { it >= 0 } ?: 0L

        val activeTransports = getActiveTransports(context)
        val statsManager = context.getSystemService(NetworkStatsManager::class.java)
        val interfaces = mutableListOf<NetworkInterface>()

        fun queryType(networkType: Int): TypeStats? = runCatching {
            statsManager.querySummaryForDevice(networkType, null, 0L, System.currentTimeMillis())
        }.getOrNull()?.let { bucket ->
            TypeStats(
                rx = bucket.rxBytes.takeIf { it >= 0 } ?: 0L,
                tx = bucket.txBytes.takeIf { it >= 0 } ?: 0L,
            )
        }

        val wifi = queryType(ConnectivityManager.TYPE_WIFI)
        val mobile = queryType(ConnectivityManager.TYPE_MOBILE)
        val bluetooth = queryType(ConnectivityManager.TYPE_BLUETOOTH)
        val ethernet = queryType(ConnectivityManager.TYPE_ETHERNET)

        fun addInterface(stats: TypeStats?, label: String, transport: Int) {
            if (stats == null || !stats.hasTraffic) return
            interfaces += NetworkInterface(
                name = label,
                rxBytes = stats.rx,
                txBytes = stats.tx,
                isUp = transport in activeTransports,
            )
        }

        if (listOf(wifi, mobile, bluetooth, ethernet).any { it != null }) {
            addInterface(wifi, context.getString(R.string.network_iface_wifi), NetworkCapabilities.TRANSPORT_WIFI)
            addInterface(mobile, context.getString(R.string.network_iface_mobile), NetworkCapabilities.TRANSPORT_CELLULAR)
            addInterface(bluetooth, context.getString(R.string.network_iface_bluetooth), NetworkCapabilities.TRANSPORT_BLUETOOTH)
            addInterface(ethernet, context.getString(R.string.network_iface_ethernet), NetworkCapabilities.TRANSPORT_ETHERNET)
        } else {
            // Usage access not granted: approximate per-type data from TrafficStats.
            val mobileRx = TrafficStats.getMobileRxBytes().takeIf { it >= 0 } ?: 0L
            val mobileTx = TrafficStats.getMobileTxBytes().takeIf { it >= 0 } ?: 0L
            if (mobileRx > 0 || mobileTx > 0) {
                interfaces += NetworkInterface(
                    name = context.getString(R.string.network_iface_mobile),
                    rxBytes = mobileRx,
                    txBytes = mobileTx,
                    isUp = NetworkCapabilities.TRANSPORT_CELLULAR in activeTransports,
                )
            }

            val otherRx = (totalRx - mobileRx).coerceAtLeast(0L)
            val otherTx = (totalTx - mobileTx).coerceAtLeast(0L)
            if (otherRx > 0 || otherTx > 0) {
                interfaces += NetworkInterface(
                    name = context.getString(R.string.network_iface_wifi),
                    rxBytes = otherRx,
                    txBytes = otherTx,
                    isUp = NetworkCapabilities.TRANSPORT_WIFI in activeTransports ||
                        NetworkCapabilities.TRANSPORT_ETHERNET in activeTransports,
                )
            }
        }

        return NetworkData(
            total = NetworkInterface(rxBytes = totalRx, txBytes = totalTx, isUp = true),
            interfaces = interfaces,
        )
    }

    private fun getActiveTransports(context: Context): Set<Int> {
        val connectivityManager = context.getSystemService(ConnectivityManager::class.java)
        val network = runCatching { connectivityManager.activeNetwork }.getOrNull() ?: return emptySet()
        val capabilities = runCatching { connectivityManager.getNetworkCapabilities(network) }.getOrNull()
            ?: return emptySet()

        return intArrayOf(
            NetworkCapabilities.TRANSPORT_WIFI,
            NetworkCapabilities.TRANSPORT_CELLULAR,
            NetworkCapabilities.TRANSPORT_BLUETOOTH,
            NetworkCapabilities.TRANSPORT_ETHERNET,
        ).filter { capabilities.hasTransport(it) }.toSet()
    }

    private data class TypeStats(val rx: Long, val tx: Long) {
        val hasTraffic: Boolean get() = rx > 0 || tx > 0
    }
}
