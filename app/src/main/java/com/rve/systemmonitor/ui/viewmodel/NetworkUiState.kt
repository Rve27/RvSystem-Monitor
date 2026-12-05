package com.rve.systemmonitor.ui.viewmodel

import androidx.compose.runtime.Immutable
import com.rve.systemmonitor.domain.model.InternetProviderState
import com.rve.systemmonitor.domain.model.NetworkData
import com.rve.systemmonitor.domain.model.WifiSpecs

@Immutable
data class NetworkUiState(
    val networkData: NetworkData = NetworkData(),
    val wifiSpecs: WifiSpecs? = null,
    val internetProvider: InternetProviderState = InternetProviderState.Loading,
)
