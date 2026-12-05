package com.rve.systemmonitor.domain.repository

import com.rve.systemmonitor.domain.model.InternetProviderState
import kotlinx.coroutines.flow.Flow

interface InternetProviderRepository {
    fun getInternetProvider(): Flow<InternetProviderState>
}
