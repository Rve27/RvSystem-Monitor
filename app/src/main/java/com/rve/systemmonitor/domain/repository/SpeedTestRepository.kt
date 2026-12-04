package com.rve.systemmonitor.domain.repository

import com.rve.systemmonitor.domain.model.SpeedTestState
import kotlinx.coroutines.flow.Flow

interface SpeedTestRepository {
    fun runSpeedTest(): Flow<SpeedTestState>
}
