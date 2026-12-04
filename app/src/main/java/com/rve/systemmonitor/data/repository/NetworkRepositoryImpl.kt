package com.rve.systemmonitor.data.repository

import android.content.Context
import android.os.SystemClock
import com.rve.systemmonitor.data.di.ApplicationScope
import com.rve.systemmonitor.domain.model.NetworkData
import com.rve.systemmonitor.domain.repository.NetworkRepository
import com.rve.systemmonitor.domain.repository.SettingsRepository
import com.rve.systemmonitor.privileged.PrivilegedAccess
import com.rve.systemmonitor.utils.FlowUtils
import com.rve.systemmonitor.utils.NetworkDataParser
import com.rve.systemmonitor.utils.NetworkUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.shareIn

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class NetworkRepositoryImpl @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val privilegedAccess: PrivilegedAccess,
    @param:ApplicationContext private val context: Context,
    @param:ApplicationScope private val externalScope: CoroutineScope,
) : NetworkRepository {
    private val TAG = "NetworkRepository"

    private val sharedNetworkStream by lazy {
        combine(
            settingsRepository.networkRefreshDelay,
            privilegedAccess.isReady,
        ) { delayMillis, ready -> delayMillis to ready }.flatMapLatest { (delayMillis, privilegedReady) ->
            FlowUtils.pollingFlow(TAG, delayMillis) {
                val raw = if (privilegedReady) {
                    fetchPrivilegedData() ?: NetworkUtils.getUnprivilegedNetworkData(context)
                } else {
                    NetworkUtils.getUnprivilegedNetworkData(context)
                }
                computeRates(raw)
            }
        }.shareIn(
            scope = externalScope,
            started = SharingStarted.WhileSubscribed(5000),
            replay = 1,
        )
    }

    override fun getNetworkData(): Flow<NetworkData> = sharedNetworkStream

    private suspend fun fetchPrivilegedData(): NetworkData? {
        val procNetDev = privilegedAccess.executeCommand("cat /proc/net/dev")
        if (procNetDev.isBlank() || procNetDev.startsWith("Error")) return null

        val linkStates = privilegedAccess.executeCommand("ip link")
        return NetworkDataParser.parseProcNetDev(procNetDev, linkStates)
    }

    private fun computeRates(raw: NetworkData): NetworkData {
        val now = SystemClock.elapsedRealtime()
        val dtMillis = (now - prevSample.elapsedMillis).coerceAtLeast(1)
        val dtSeconds = dtMillis / 1000.0

        fun rate(current: Long, previous: Long?): Long {
            if (previous == null || current < previous) return 0L
            return ((current - previous) / dtSeconds).toLong()
        }

        val total = raw.total
        val newTotal = total.copy(
            rxRateBps = rate(total.rxBytes, prevSample.totalRxBytes),
            txRateBps = rate(total.txBytes, prevSample.totalTxBytes),
        )

        val newInterfaces = raw.interfaces.map { iface ->
            val prev = prevSample.perInterface[iface.name]
            iface.copy(
                rxRateBps = rate(iface.rxBytes, prev?.first),
                txRateBps = rate(iface.txBytes, prev?.second),
            )
        }

        prevSample = PrevSample(
            elapsedMillis = now,
            totalRxBytes = total.rxBytes,
            totalTxBytes = total.txBytes,
            perInterface = newInterfaces.associate { it.name to (it.rxBytes to it.txBytes) },
        )

        return NetworkData(total = newTotal, interfaces = newInterfaces)
    }

    private data class PrevSample(
        val elapsedMillis: Long = 0L,
        val totalRxBytes: Long? = null,
        val totalTxBytes: Long? = null,
        val perInterface: Map<String, Pair<Long, Long>> = emptyMap(),
    )

    private var prevSample: PrevSample = PrevSample()
}
