package com.rve.systemmonitor.utils

import android.os.Build
import android.os.SystemClock
import android.util.Log
import java.util.Locale

object CpuUtils {
    private const val TAG = "CpuUtils"
    private var lastIdleMicros: LongArray? = null
    private var lastIdleSampleNanos = 0L

    init {
        NativeLoader.load()
    }

    @JvmStatic
    private external fun getAllCoreFrequenciesNative(): LongArray

    fun getAllCoreFrequenciesKhz(): LongArray = runCatching {
        getAllCoreFrequenciesNative()
    }.getOrElse {
        Log.e(TAG, "getAllCoreFrequenciesKhz: ${it.message}", it)
        LongArray(0)
    }

    fun getAllCoreFrequencies(): Array<String> = runCatching {
        val frequencies = getAllCoreFrequenciesKhz()
        frequencies.map { formatFrequency(it) }.toTypedArray()
    }.getOrElse {
        Log.e(TAG, "getAllCoreFrequencies: ${it.message}", it)
        emptyArray()
    }

    @JvmStatic
    private external fun getStaticCoreInfoNative(): LongArray

    @JvmStatic
    private external fun getAllCoreGovernorsNative(): Array<String>

    @JvmStatic
    private external fun getCoreCountNative(): Int

    @JvmStatic
    private external fun getCoreFrequencyNative(coreId: Int, type: String): Long

    @JvmStatic
    private external fun getCoreGovernorNative(core_id: Int): String

    @JvmStatic
    private external fun getCpuTemperatureNative(): Double

    @JvmStatic
    private external fun getAllCoreTemperaturesNative(): DoubleArray

    @JvmStatic
    private external fun getCpuDynamicDataNative(): DoubleArray

    @JvmStatic
    private external fun calculateCpuLoadNative(procStat: String): DoubleArray

    fun getCpuTemperature(): Double = runCatching {
        getCpuTemperatureNative()
    }.getOrElse { 0.0 }

    fun getAllCoreTemperatures(): DoubleArray = runCatching {
        getAllCoreTemperaturesNative()
    }.getOrElse { DoubleArray(0) }

    fun getCpuDynamicData(): DoubleArray = runCatching {
        getCpuDynamicDataNative()
    }.getOrElse { DoubleArray(0) }

    fun calculateCpuLoad(procStat: String): DoubleArray = runCatching {
        calculateCpuLoadNative(procStat)
    }.getOrElse { DoubleArray(0) }

    /** Estimates CPU load from readable cpuidle residency counters when /proc/stat is restricted. */
    @Synchronized
    fun calculateCpuLoadFromIdleCounters(): DoubleArray = runCatching {
        val cores = getCoreCount()
        if (cores <= 0) return@runCatching DoubleArray(0)

        val idleMicros = LongArray(cores)
        for (core in 0 until cores) {
            val idleDirectory = java.io.File("/sys/devices/system/cpu/cpu$core/cpuidle")
            val stateFiles = idleDirectory.listFiles()
                ?.filter { it.name.matches(Regex("state\\d+")) }
                ?.map { java.io.File(it, "time") }
                .orEmpty()
            if (stateFiles.isEmpty() || stateFiles.any { !it.canRead() }) return@runCatching DoubleArray(0)

            idleMicros[core] = stateFiles.sumOf { file ->
                file.readText().trim().toLongOrNull() ?: return@runCatching DoubleArray(0)
            }
        }

        val nowNanos = SystemClock.elapsedRealtimeNanos()
        val previous = lastIdleMicros
        val elapsedNanos = nowNanos - lastIdleSampleNanos
        lastIdleMicros = idleMicros
        lastIdleSampleNanos = nowNanos
        if (previous == null || previous.size != cores || elapsedNanos <= 0L) {
            return@runCatching DoubleArray(cores + 1) { -1.0 }
        }

        val elapsedMicros = elapsedNanos / 1_000.0
        val loads = DoubleArray(cores + 1)
        var totalLoad = 0.0
        for (core in 0 until cores) {
            val idleDelta = (idleMicros[core] - previous[core]).coerceAtLeast(0L)
            val load = (100.0 - idleDelta * 100.0 / elapsedMicros).coerceIn(0.0, 100.0)
            loads[core + 1] = load
            totalLoad += load
        }
        loads[0] = totalLoad / cores
        loads
    }.getOrElse {
        Log.d(TAG, "CPU idle counters unavailable: ${it.message}")
        DoubleArray(0)
    }

    fun formatFrequency(freqKhz: Long): String {

        return if (freqKhz >= 1_000_000) {
            String.format(Locale.US, "%.2f GHz", freqKhz / 1_000_000.0)
        } else {
            "${freqKhz / 1000} MHz"
        }
    }

    fun getSocManufacturer(): String = runCatching {
        val manufacturer = Build.SOC_MANUFACTURER
        if (manufacturer != Build.UNKNOWN) {
            manufacturer.replaceFirstChar { it.uppercase() }
        } else {
            "Unknown"
        }
    }.getOrElse {
        Log.e(TAG, "getSocManufacturer: ${it.message}", it)
        "Unknown"
    }

    fun getSocModel(): String = runCatching {
        val model = Build.SOC_MODEL
        if (model != Build.UNKNOWN) {
            model.uppercase()
        } else {
            "Unknown"
        }
    }.getOrElse {
        Log.e(TAG, "getSocModel: ${it.message}", it)
        "Unknown"
    }

    fun getHardware(): String = runCatching { Build.HARDWARE }.getOrElse { "Unknown" }

    fun getBoard(): String = runCatching { Build.BOARD }.getOrElse { "Unknown" }

    fun getArchitecture(): String = runCatching {
        val cpuInfoFile = java.io.File("/proc/cpuinfo")
        if (cpuInfoFile.exists() && cpuInfoFile.canRead()) {
            val cpuInfo = cpuInfoFile.readText()
            val featuresLine = cpuInfo.lines().find { it.startsWith("Features") }

            // Check for ARMv9 specific features (SVE/SVE2 are mandatory in ARMv9-A)
            if (featuresLine != null && (featuresLine.contains("sve ") || featuresLine.contains("sve2 "))) {
                return "ARMv9-A"
            }

            // Fallback to CPU part number mapping for known cores
            val cpuPartLine = cpuInfo.lines().findLast { it.startsWith("CPU part") }
            if (cpuPartLine != null) {
                val part = cpuPartLine.split(":").lastOrNull()?.trim()?.lowercase()
                val cpuPartToArch = mapOf(
                    "0xd03" to "ARMv8-A", "0xd04" to "ARMv8-A", "0xd05" to "ARMv8.2-A",
                    "0xd07" to "ARMv8-A", "0xd08" to "ARMv8-A", "0xd09" to "ARMv8-A",
                    "0xd0a" to "ARMv8.2-A", "0xd0b" to "ARMv8.2-A", "0xd0c" to "ARMv8.2-A",
                    "0xd0d" to "ARMv8.2-A", "0xd41" to "ARMv8.2-A", "0xd42" to "ARMv8.2-A",
                    "0xd44" to "ARMv8.2-A", "0xd46" to "ARMv9-A", "0xd47" to "ARMv9-A",
                    "0xd48" to "ARMv9-A", "0xd49" to "ARMv9-A", "0xd4d" to "ARMv9-A",
                    "0xd4e" to "ARMv9-A", "0xd80" to "ARMv9-A", "0xd81" to "ARMv9-A",
                    "0xd82" to "ARMv9-A", "0xd92" to "ARMv9-A", "0xd93" to "ARMv9-A",
                    "0x804" to "ARMv8.2-A", "0x805" to "ARMv8.2-A",
                )
                if (part != null && cpuPartToArch.containsKey(part)) {
                    return cpuPartToArch[part]!!
                }
            }

            // Fallback to CPU architecture line
            val archLine = cpuInfo.lines().findLast { it.startsWith("CPU architecture") }
            if (archLine != null) {
                val archStr = archLine.split(":").lastOrNull()?.trim()
                if (archStr == "8" || archStr == "AArch64") {
                    return "ARMv8-A"
                } else if (archStr == "7" || archStr == "7I") {
                    return "ARMv7-A"
                }
            }
        }
        "Unknown"
    }.getOrElse { "Unknown" }

    /** Cortex core marketing names (e.g. "Cortex-A720") per core from /proc/cpuinfo part numbers. */
    fun getAllCoreNames(): Array<String> = runCatching {
        val cores = getCoreCount()
        if (cores <= 0) return@runCatching emptyArray()

        val cpuInfoFile = java.io.File("/proc/cpuinfo")
        if (!cpuInfoFile.exists() || !cpuInfoFile.canRead()) return@runCatching emptyArray()

        val namesByCore = HashMap<Int, String>()
        var currentCore: Int? = null
        var implementer: String? = null
        var part: String? = null

        fun flushCore() {
            val core = currentCore
            val corePart = part
            if (core != null && corePart != null) {
                namesByCore[core] = cpuCoreName(implementer, corePart)
            }
        }

        for (line in cpuInfoFile.readText().lines()) {
            when {
                line.startsWith("processor") -> {
                    flushCore()
                    currentCore = line.substringAfter(":").trim().toIntOrNull()
                    implementer = null
                    part = null
                }

                line.startsWith("CPU implementer") -> implementer = line.substringAfter(":").trim()

                line.startsWith("CPU part") -> part = line.substringAfter(":").trim()
            }
        }
        flushCore()

        Array(cores) { namesByCore[it].orEmpty() }
    }.getOrElse {
        Log.e(TAG, "getAllCoreNames: ${it.message}", it)
        emptyArray()
    }

    private fun cpuCoreName(implementer: String?, part: String): String {
        // Only ARM-designed cores (implementer 0x41) are mapped; others return blank.
        if (!implementer.equals("0x41", ignoreCase = true)) return ""

        return when (part.lowercase()) {
            "0xd03" -> "Cortex-A53"
            "0xd05" -> "Cortex-A55"
            "0xd07" -> "Cortex-A57"
            "0xd08" -> "Cortex-A72"
            "0xd09" -> "Cortex-A73"
            "0xd0a" -> "Cortex-A75"
            "0xd0b" -> "Cortex-A76"
            "0xd0c" -> "Neoverse N1"
            "0xd0d" -> "Cortex-A77"
            "0xd40" -> "Neoverse V1"
            "0xd41" -> "Cortex-A78"
            "0xd42" -> "Cortex-A78C"
            "0xd44" -> "Cortex-X1"
            "0xd46" -> "Cortex-A510"
            "0xd47" -> "Cortex-A710"
            "0xd48" -> "Cortex-X2"
            "0xd4d" -> "Cortex-A715"
            "0xd4e" -> "Cortex-X3"
            "0xd80" -> "Cortex-A520"
            "0xd81" -> "Cortex-A720"
            "0xd82" -> "Cortex-X4"
            else -> ""
        }
    }

    fun getAbi(): String = runCatching {
        val abi = Build.SUPPORTED_ABIS.firstOrNull() ?: "Unknown"
        val bitness = if (abi.contains("64")) "64-bit" else "32-bit"
        "$abi ($bitness)"
    }.getOrElse { "Unknown" }

    fun getCoreCount(): Int = runCatching {
        getCoreCountNative()
    }.getOrElse {
        Log.e(TAG, "getCoreCount: ${it.message}", it)
        0
    }

    fun getStaticCoreInfo(): LongArray = runCatching {
        getStaticCoreInfoNative()
    }.getOrElse { LongArray(0) }

    fun getAllCoreGovernors(): Array<String> = runCatching {
        getAllCoreGovernorsNative()
    }.getOrElse { emptyArray() }

    fun getCoreFrequencyKhz(coreId: Int, type: String): Long = runCatching {
        getCoreFrequencyNative(coreId, type)
    }.getOrElse { 0L }

    fun getCoreFrequency(coreId: Int, type: String): String = runCatching {
        formatFrequency(getCoreFrequencyKhz(coreId, type))
    }.getOrElse { "N/A" }

    fun getCoreGovernor(coreId: Int): String = runCatching {
        getCoreGovernorNative(coreId)
    }.getOrElse { "N/A" }
}
