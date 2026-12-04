package com.rve.systemmonitor.ui.viewmodel

import androidx.compose.runtime.Immutable
import com.rve.systemmonitor.domain.model.NetworkData

@Immutable
data class NetworkUiState(val networkData: NetworkData = NetworkData())
