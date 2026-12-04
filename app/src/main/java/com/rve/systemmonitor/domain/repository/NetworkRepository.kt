package com.rve.systemmonitor.domain.repository

import com.rve.systemmonitor.domain.model.NetworkData
import kotlinx.coroutines.flow.Flow

interface NetworkRepository {
    fun getNetworkData(): Flow<NetworkData>
}
