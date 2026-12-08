package com.rve.systemmonitor.domain.repository

import com.rve.systemmonitor.domain.model.CPU
import com.rve.systemmonitor.domain.model.CoreCpuTime
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.Flow

interface CpuRepository {
    fun getCpuInfo(): CPU
    fun getCpuStream(): Flow<CPU>
    fun getCpuTimeInStateStream(): Flow<ImmutableList<CoreCpuTime>>
}
