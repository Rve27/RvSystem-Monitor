package com.rve.systemmonitor.domain.repository

import com.rve.systemmonitor.domain.model.WifiSpecs
import kotlinx.coroutines.flow.Flow

interface WifiRepository {
    fun getWifiSpecs(): Flow<WifiSpecs?>
}
