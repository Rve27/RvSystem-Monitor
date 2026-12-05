package com.rve.systemmonitor.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.ScanResult
import android.net.wifi.WifiInfo
import com.rve.systemmonitor.data.di.ApplicationScope
import com.rve.systemmonitor.domain.model.WifiSpecs
import com.rve.systemmonitor.domain.repository.WifiRepository
import com.rve.systemmonitor.utils.FlowUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.shareIn

@Singleton
class WifiRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    @param:ApplicationScope private val externalScope: CoroutineScope,
) : WifiRepository {
    private val TAG = "WifiRepository"

    private val sharedWifiStream by lazy {
        FlowUtils.pollingFlow(TAG, POLL_INTERVAL_MS) { readWifiSpecs() }
            .distinctUntilChanged()
            .shareIn(
                scope = externalScope,
                started = SharingStarted.WhileSubscribed(5000),
                replay = 1,
            )
    }

    override fun getWifiSpecs(): Flow<WifiSpecs?> = sharedWifiStream

    private fun readWifiSpecs(): WifiSpecs? {
        val connectivityManager = context.getSystemService(ConnectivityManager::class.java) ?: return null
        val network = connectivityManager.activeNetwork ?: return null
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return null
        if (!capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return null

        val wifiInfo = capabilities.transportInfo as? WifiInfo ?: return null
        return WifiSpecs(
            rssiDbm = wifiInfo.rssi.takeIf { it in -126..0 },
            linkSpeedMbps = wifiInfo.linkSpeed.takeIf { it > 0 },
            frequencyMHz = wifiInfo.frequency.takeIf { it > 0 },
            standard = wifiInfo.wifiStandard.takeIf { it != ScanResult.WIFI_STANDARD_UNKNOWN },
        )
    }

    private companion object {
        const val POLL_INTERVAL_MS = 2_000L
    }
}
