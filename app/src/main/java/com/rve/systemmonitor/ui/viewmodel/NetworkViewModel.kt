package com.rve.systemmonitor.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rve.systemmonitor.domain.repository.InternetProviderRepository
import com.rve.systemmonitor.domain.repository.NetworkRepository
import com.rve.systemmonitor.domain.repository.WifiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class NetworkViewModel @Inject constructor(
    networkRepository: NetworkRepository,
    wifiRepository: WifiRepository,
    internetProviderRepository: InternetProviderRepository,
) : ViewModel() {
    val uiState = combine(
        networkRepository.getNetworkData(),
        wifiRepository.getWifiSpecs(),
        internetProviderRepository.getInternetProvider(),
    ) { networkData, wifiSpecs, internetProvider ->
        NetworkUiState(
            networkData = networkData,
            wifiSpecs = wifiSpecs,
            internetProvider = internetProvider,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000, replayExpirationMillis = 0),
        initialValue = NetworkUiState(),
    )
}
