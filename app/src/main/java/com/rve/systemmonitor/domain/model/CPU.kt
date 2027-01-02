package com.rve.systemmonitor.domain.model

import androidx.compose.runtime.Immutable
import java.util.Locale
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class CPU(
    val manufacturer: String = "unknown",
    val model: String = "unknown",
    val cores: Int = 0,
    val hardware: String = "unknown",
    val board: String = "unknown",
    val architecture: String = "unknown",
    val abi: String = "unknown",
    val temperature: Double = 0.0,
    val load: Double = 0.0,
    val isLoadAvailable: Boolean = false,
    val loadSource: CpuLoadSource = CpuLoadSource.UNAVAILABLE,
    val coreDetails: ImmutableList<CoreDetail> = persistentListOf(),
)

enum class CpuLoadSource {
    PROC_STAT,
    SYSFS_IDLE,
    UNAVAILABLE,
}

@Immutable
data class CoreDetail(
    val id: Int,
    val currentFreqKhz: Long = 0,
    val minFreqKhz: Long = 0,
    val maxFreqKhz: Long = 0,
    val governor: String = "unknown",
    val temperature: Double = 0.0,
    val load: Double = 0.0,
    val coreName: String = "",
) {
    // Computed once upon initialization to prevent allocations during Compose recomposition
    val currentFreq: String = formatFrequency(currentFreqKhz)
    val minFreq: String = formatFrequency(minFreqKhz)
    val maxFreq: String = formatFrequency(maxFreqKhz)

    private fun formatFrequency(freqKhz: Long): String {
        return if (freqKhz >= 1_000_000) {
            String.format(Locale.US, "%.2f GHz", freqKhz / 1_000_000.0)
        } else {
            "${freqKhz / 1000} MHz"
        }
    }
}

/** Static cpufreq bounds, read once per refresh rather than per poll. */
@Immutable
data class CoreFreqRange(val minKhz: Long = 0, val maxKhz: Long = 0)

/** One core's live reading. */
@Immutable
data class CoreSample(val freqKhz: Long = 0, val temperature: Double = 0.0)

/** Package temperature and one sample per core, gathered in a single sysfs pass. */
@Immutable
data class CpuDynamicData(val cpuTemperature: Double = 0.0, val samples: List<CoreSample> = emptyList())

/**
 * Percent load, with [perCore] indexed by core id. A sample whose counters have not been seen
 * twice yet reports -1.0 rather than 0.0, so the UI can hide it instead of showing an idle core.
 */
@Immutable
data class CpuLoads(val total: Double = 0.0, val perCore: List<Double> = emptyList())
