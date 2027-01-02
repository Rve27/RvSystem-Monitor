package com.rve.systemmonitor.utils

import android.util.Log
import com.rve.systemmonitor.domain.model.RAM
import com.rve.systemmonitor.domain.model.ZRAM
import java.io.File

object MemoryUtils {
    private const val TAG = "MemoryUtils"
    private const val PROC_MEMINFO = "/proc/meminfo"

    fun getMemoryInfo(): Pair<RAM, ZRAM> = readMeminfo().getOrElse {
        Log.e(TAG, "getMemoryInfo: ${it.message}", it)
        RAM() to ZRAM()
    }

    fun getRamData(): RAM = readMeminfo().fold({ it.first }, {
        Log.e(TAG, "getRamData: ${it.message}", it)
        RAM()
    })

    fun getZramData(): ZRAM = readMeminfo().fold({ it.second }, {
        Log.e(TAG, "getZramData: ${it.message}", it)
        ZRAM()
    })

    private fun readMeminfo(): Result<Pair<RAM, ZRAM>> = runCatching {
        MeminfoParser.parse(File(PROC_MEMINFO).takeIf { it.canRead() }?.readText().orEmpty())
    }
}
