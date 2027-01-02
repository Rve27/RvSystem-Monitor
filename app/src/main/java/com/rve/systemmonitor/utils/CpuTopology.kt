package com.rve.systemmonitor.utils

import com.rve.systemmonitor.domain.model.CoreFreqRange
import java.util.concurrent.ConcurrentHashMap

/**
 * CPU topology read from sysfs. Candidate paths are resolved once and cached, because kernels
 * disagree about whether a core lives under `cpu<N>/cpufreq` or `cpufreq/policy<N>`; the cached
 * value is the chosen path, never its content, so each poll still reads fresh numbers.
 */
internal object CpuTopology {

    enum class Frequency { CURRENT, MIN, MAX }

    val coreCount: Int by lazy { readCoreCount() }

    // The CPU stream and the overlay poll concurrently, so resolution is shared through concurrent maps.
    private val frequencyPaths = ConcurrentHashMap<Pair<Int, Frequency>, String>()
    private val governorPaths = ConcurrentHashMap<Int, String>()

    fun frequency(core: Int, frequency: Frequency): Long {
        val resolved = frequencyPaths[core to frequency]
            ?: Sysfs.firstReadable(frequencyCandidates(core, frequency))?.also { frequencyPaths[core to frequency] = it }

        if (resolved != null) return Sysfs.long(resolved) ?: 0L
        return probeFrequency(core, frequency)
    }

    fun governor(core: Int): String? {
        val resolved = governorPaths[core] ?: Sysfs.firstReadable(governorCandidates(core))?.also { governorPaths[core] = it }
        return resolved?.let { Sysfs.trimmedText(it) } ?: probeGovernor(core)
    }

    fun frequencyRanges(): List<CoreFreqRange> = (0 until coreCount).map {
        CoreFreqRange(minKhz = frequency(it, Frequency.MIN), maxKhz = frequency(it, Frequency.MAX))
    }

    fun governors(): List<String> = (0 until coreCount).map { governor(it) ?: UNKNOWN }

    private fun readCoreCount(): Int {
        val present = Sysfs.trimmedText("$ROOT/present")
        if (present != null) {
            val range = present.split('-')
            if (range.size == 2) {
                val first = range[0].toIntOrNull() ?: 0
                val last = range[1].toIntOrNull() ?: 0
                return last - first + 1
            }
            return present.split(',').size
        }
        // The kernel node is missing on some ROMs; the JVM thread count is the only remaining hint.
        return Runtime.getRuntime().availableProcessors()
    }

    private fun frequencyCandidates(core: Int, frequency: Frequency): List<String> = when (frequency) {
        Frequency.CURRENT -> perCore(core, "scaling_cur_freq", "policy/scaling_cur_freq", "cpuinfo_cur_freq")

        Frequency.MAX -> perCore(
            core, "cpuinfo_max_freq", "policy/cpuinfo_max_freq", "scaling_max_freq", "policy/scaling_max_freq",
        )

        Frequency.MIN -> perCore(
            core, "cpuinfo_min_freq", "policy/cpuinfo_min_freq", "scaling_min_freq", "policy/scaling_min_freq",
        )
    }

    private fun governorCandidates(core: Int): List<String> = perCore(core, "scaling_governor", "policy/scaling_governor")

    /** Interleaves the `cpu<N>` and `cpufreq/policy<N>` location for each name, keeping the kernel's own order. */
    private fun perCore(core: Int, vararg names: String): List<String> = names.flatMap { name ->
        if (name.startsWith("policy/")) {
            listOf("$ROOT/cpufreq/policy$core/${name.removePrefix("policy/")}")
        } else {
            listOf("$ROOT/cpu$core/cpufreq/$name")
        }
    }

    private fun probeFrequency(core: Int, frequency: Frequency): Long {
        val names = when (frequency) {
            Frequency.CURRENT -> listOf("scaling_cur_freq", "cpuinfo_cur_freq")
            Frequency.MAX -> listOf("cpuinfo_max_freq", "scaling_max_freq")
            Frequency.MIN -> listOf("cpuinfo_min_freq", "scaling_min_freq")
        }

        for (name in names) {
            val value = Sysfs.long("$ROOT/cpu$core/cpufreq/$name") ?: Sysfs.long("$ROOT/cpufreq/policy$core/$name")
            if (value != null) return value
        }

        if (frequency == Frequency.CURRENT) return 0L
        val available = listOf(
            "$ROOT/cpu$core/cpufreq/scaling_available_frequencies",
            "$ROOT/cpufreq/policy$core/scaling_available_frequencies",
        ).firstNotNullOfOrNull { Sysfs.minMax(it) } ?: return 0L

        return if (frequency == Frequency.MAX) available.second else available.first
    }

    private fun probeGovernor(core: Int): String? =
        Sysfs.trimmedText("$ROOT/cpu$core/cpufreq/scaling_governor") ?: Sysfs.trimmedText("$ROOT/cpufreq/policy$core/scaling_governor")

    private const val ROOT = "/sys/devices/system/cpu"
    private const val UNKNOWN = "N/A"
}
