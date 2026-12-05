package com.rve.systemmonitor.domain.model

import androidx.compose.runtime.Immutable

@Immutable
sealed interface InternetProviderState {
    data object Loading : InternetProviderState

    data object Unavailable : InternetProviderState

    data class Available(
        val name: String? = null,
        val ipAddress: String? = null,
        val location: String? = null,
        val viaVpn: Boolean = false,
    ) : InternetProviderState
}
