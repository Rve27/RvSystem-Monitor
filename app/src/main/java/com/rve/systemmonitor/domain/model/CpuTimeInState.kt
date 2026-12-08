package com.rve.systemmonitor.domain.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class CpuFreqTime(val freqKhz: Long, val durationMillis: Long)

@Immutable
data class CoreCpuTime(
    val coreId: Int,
    val freqTimes: ImmutableList<CpuFreqTime> = persistentListOf(),
    val deepSleepMillis: Long = 0L,
    val totalMillis: Long = 0L,
)
