package com.rve.systemmonitor.data.repository

import android.os.SystemClock
import com.rve.systemmonitor.data.di.ApplicationScope
import com.rve.systemmonitor.domain.model.CPU
import com.rve.systemmonitor.domain.model.CoreCpuTime
import com.rve.systemmonitor.domain.model.CoreDetail
import com.rve.systemmonitor.domain.model.CpuFreqTime
import com.rve.systemmonitor.domain.model.CpuLoadSource
import com.rve.systemmonitor.domain.repository.CpuRepository
import com.rve.systemmonitor.domain.repository.SettingsRepository
import com.rve.systemmonitor.privileged.PrivilegedAccess
import com.rve.systemmonitor.utils.CpuUtils
import com.rve.systemmonitor.utils.FlowUtils
import com.rve.systemmonitor.utils.ThermalUtils
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.shareIn

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class CpuRepositoryImpl @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val privilegedAccess: PrivilegedAccess,
    @param:ApplicationScope private val externalScope: CoroutineScope,
) : CpuRepository {
    private val TAG = "CpuRepository"

    private val sharedCpuStream by lazy {
        kotlinx.coroutines.flow.combine(
            settingsRepository.cpuRefreshDelay,
            privilegedAccess.isReady,
        ) { delayMillis, ready ->
            delayMillis to ready
        }.flatMapLatest { (delayMillis, privilegedReady) ->
            val manufacturer = CpuUtils.getSocManufacturer()
            val model = CpuUtils.getSocModel()
            val cores = CpuUtils.getCoreCount()
            val hardware = CpuUtils.getHardware()
            val board = CpuUtils.getBoard()
            val architecture = CpuUtils.getArchitecture()
            val abi = CpuUtils.getAbi()

            val staticInfo = CpuUtils.getStaticCoreInfo()
            val governors = CpuUtils.getAllCoreGovernors()
            val coreNames = CpuUtils.getAllCoreNames()

            val staticCoreInfo = (0 until cores).map { i ->
                CoreStaticInfo(
                    minFreqKhz = staticInfo.getOrElse(i * 2) { 0L },
                    maxFreqKhz = staticInfo.getOrElse(i * 2 + 1) { 0L },
                    governor = governors.getOrElse(i) { "N/A" },
                    coreName = coreNames.getOrElse(i) { "" },
                )
            }

            FlowUtils.pollingFlow(TAG, delayMillis) {
                val dynamicData = CpuUtils.getCpuDynamicData()
                val nativeTemp = dynamicData.getOrElse(0) { 0.0 }
                val fallbackTemp = if (nativeTemp <= 0.0 && privilegedReady) {
                    ThermalUtils.getCpuTemperature(privilegedAccess)
                } else {
                    0.0
                }
                val cpuTemperature = if (nativeTemp > 0.0) nativeTemp else fallbackTemp
                val coreDetails = ArrayList<CoreDetail>(cores)

                // /proc/stat exposes aggregate CPU tick counters on Android without elevated access
                // on supported devices. Prefer it so CPU load works without root/Shizuku, and retain
                // the privileged command as a fallback for devices that restrict direct reads.
                val directProcStat = runCatching {
                    java.io.File("/proc/stat").takeIf { it.canRead() }?.readText().orEmpty()
                }.getOrDefault("")
                val procStat = if (directProcStat.isNotBlank()) {
                    directProcStat
                } else if (privilegedReady) {
                    privilegedAccess.executeCommand("cat /proc/stat")
                        .takeUnless { it.startsWith("ERROR:") }.orEmpty()
                } else {
                    ""
                }
                val procStatLoads = CpuUtils.calculateCpuLoad(procStat)
                val cpuLoads = if (procStatLoads.isNotEmpty()) {
                    procStatLoads
                } else {
                    CpuUtils.calculateCpuLoadFromIdleCounters()
                }
                val isCpuLoadAvailable = cpuLoads.isNotEmpty()
                val cpuLoadSource = when {
                    procStatLoads.isNotEmpty() -> CpuLoadSource.PROC_STAT
                    cpuLoads.isNotEmpty() -> CpuLoadSource.SYSFS_IDLE
                    else -> CpuLoadSource.UNAVAILABLE
                }

                val totalLoad = cpuLoads.getOrElse(0) { 0.0 }

                for (i in 0 until cores) {
                    val currentKhz = dynamicData.getOrElse(1 + i * 2) { 0.0 }.toLong()
                    val nativeCoreTemp = dynamicData.getOrElse(2 + i * 2) { 0.0 }
                    val currentTemp = nativeCoreTemp
                    val currentLoad = cpuLoads.getOrElse(1 + i) { 0.0 }
                    val static = staticCoreInfo[i]
                    coreDetails.add(
                        CoreDetail(
                            id = i,
                            currentFreqKhz = currentKhz,
                            minFreqKhz = static.minFreqKhz,
                            maxFreqKhz = static.maxFreqKhz,
                            governor = static.governor,
                            temperature = currentTemp,
                            load = currentLoad,
                            coreName = static.coreName,
                        ),
                    )
                }

                CPU(
                    manufacturer = manufacturer,
                    model = model,
                    cores = cores,
                    hardware = hardware,
                    board = board,
                    architecture = architecture,
                    abi = abi,
                    temperature = cpuTemperature,
                    load = totalLoad,
                    isLoadAvailable = isCpuLoadAvailable,
                    loadSource = cpuLoadSource,
                    coreDetails = coreDetails.toImmutableList(),
                )
            }
        }.shareIn(
            scope = externalScope,
            started = SharingStarted.WhileSubscribed(5000),
            replay = 1,
        )
    }

    override fun getCpuInfo(): CPU {
        return CPU(
            manufacturer = CpuUtils.getSocManufacturer(),
            model = CpuUtils.getSocModel(),
            cores = CpuUtils.getCoreCount(),
            hardware = CpuUtils.getHardware(),
            board = CpuUtils.getBoard(),
            architecture = CpuUtils.getArchitecture(),
            abi = CpuUtils.getAbi(),
            temperature = CpuUtils.getCpuTemperature(),
        )
    }

    override fun getCpuStream(): Flow<CPU> = sharedCpuStream

    private val sharedCpuTimeInStateStream by lazy {
        kotlinx.coroutines.flow.combine(
            settingsRepository.cpuRefreshDelay,
            privilegedAccess.isReady,
        ) { delayMillis, ready ->
            delayMillis to ready
        }.flatMapLatest { (delayMillis, privilegedReady) ->
            FlowUtils.pollingFlow(TAG, delayMillis) {
                readCpuTimeInState(privilegedReady)
            }
        }.shareIn(
            scope = externalScope,
            started = SharingStarted.WhileSubscribed(5000),
            replay = 1,
        )
    }

    override fun getCpuTimeInStateStream(): Flow<ImmutableList<CoreCpuTime>> = sharedCpuTimeInStateStream

    private suspend fun readCpuTimeInState(privilegedReady: Boolean): ImmutableList<CoreCpuTime> {
        val cores = CpuUtils.getCoreCount()
        if (cores <= 0) return emptyList<CoreCpuTime>().toImmutableList()

        val elapsedMillis = SystemClock.elapsedRealtime()
        val result = ArrayList<CoreCpuTime>(cores)

        for (core in 0 until cores) {
            val path = "/sys/devices/system/cpu/cpu$core/cpufreq/stats/time_in_state"
            val directContent = runCatching {
                java.io.File(path).takeIf { it.canRead() }?.readText().orEmpty()
            }.getOrDefault("")
            val content = if (directContent.isNotBlank()) {
                directContent
            } else if (privilegedReady) {
                privilegedAccess.executeCommand("cat $path")
                    .takeUnless { it.startsWith("ERROR:") }.orEmpty()
            } else {
                ""
            }
            if (content.isBlank()) continue

            // time_in_state reports cumulative ticks per frequency in USER_HZ (100) units.
            val freqTimes = content.lines().mapNotNull { line ->
                val parts = line.trim().split(Regex("\\s+"))
                val freqKhz = parts.getOrNull(0)?.toLongOrNull() ?: return@mapNotNull null
                val ticks = parts.getOrNull(1)?.toLongOrNull() ?: return@mapNotNull null
                val durationMillis = ticks * 10L
                if (durationMillis > 0L) CpuFreqTime(freqKhz, durationMillis) else null
            }.sortedByDescending { it.freqKhz }

            if (freqTimes.isEmpty()) continue

            val freqTotalMillis = freqTimes.sumOf { it.durationMillis }
            val deepSleepMillis = (elapsedMillis - freqTotalMillis).coerceAtLeast(0L)
            result.add(
                CoreCpuTime(
                    coreId = core,
                    freqTimes = freqTimes.toImmutableList(),
                    deepSleepMillis = deepSleepMillis,
                    totalMillis = freqTotalMillis + deepSleepMillis,
                ),
            )
        }

        return result.toImmutableList()
    }

    private data class CoreStaticInfo(val minFreqKhz: Long, val maxFreqKhz: Long, val governor: String, val coreName: String)
}
