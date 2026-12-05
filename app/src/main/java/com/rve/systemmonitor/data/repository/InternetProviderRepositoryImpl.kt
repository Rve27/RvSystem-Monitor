package com.rve.systemmonitor.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.SystemClock
import com.rve.systemmonitor.data.remote.InternetProviderService
import com.rve.systemmonitor.data.remote.ProviderLookupResult
import com.rve.systemmonitor.domain.model.InternetProviderState
import com.rve.systemmonitor.domain.repository.InternetProviderRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.transformLatest

@Singleton
class InternetProviderRepositoryImpl @Inject constructor(@ApplicationContext context: Context, service: InternetProviderService) :
    InternetProviderRepository {
    private val connectivityManager = context.getSystemService(ConnectivityManager::class.java)
    private val resolver = InternetProviderResolver(
        lookup = service::lookup,
        nowMillis = SystemClock::elapsedRealtime,
        isCurrentConnection = { it == currentConnection() },
    )

    override fun getInternetProvider(): Flow<InternetProviderState> = resolver.observe(observeConnections()).flowOn(Dispatchers.IO)

    private fun currentConnection(): ProviderConnection? {
        val network = connectivityManager.activeNetwork ?: return null
        return providerConnection(network, connectivityManager.getNetworkCapabilities(network))
    }

    private fun observeConnections(): Flow<ProviderConnection?> = callbackFlow {
        var currentNetwork = connectivityManager.activeNetwork
        trySend(currentNetwork?.let { providerConnection(it, connectivityManager.getNetworkCapabilities(it)) })
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                if (currentNetwork != network) {
                    currentNetwork = network
                    trySend(null)
                }
            }

            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                if (network == currentNetwork) trySend(providerConnection(network, capabilities))
            }

            override fun onLost(network: Network) {
                if (network == currentNetwork) {
                    currentNetwork = null
                    trySend(null)
                }
            }
        }
        connectivityManager.registerDefaultNetworkCallback(callback)
        awaitClose { connectivityManager.unregisterNetworkCallback(callback) }
    }

    private fun providerConnection(network: Network, capabilities: NetworkCapabilities?): ProviderConnection? {
        if (capabilities == null ||
            !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) ||
            !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        ) {
            return null
        }
        return ProviderConnection(network.networkHandle, capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN))
    }
}

internal data class ProviderConnection(val handle: Long, val viaVpn: Boolean = false)

internal class InternetProviderResolver(
    private val lookup: suspend () -> ProviderLookupResult,
    private val nowMillis: () -> Long,
    private val isCurrentConnection: (ProviderConnection) -> Boolean,
) {
    private var cache: CachedProvider? = null

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observe(connections: Flow<ProviderConnection?>): Flow<InternetProviderState> = connections
        .distinctUntilChanged()
        .transformLatest<ProviderConnection?, InternetProviderState> { connection ->
            if (connection == null || !isCurrentConnection(connection)) {
                cache = null
                emit(InternetProviderState.Unavailable)
                return@transformLatest
            }
            if (cache?.connection != connection) cache = null
            val cached = cache?.takeIf { nowMillis() - it.savedAtMillis < it.ttlMillis }
            if (cached != null) {
                emit(cached.state)
                return@transformLatest
            }
            emit(InternetProviderState.Loading)
            val result = lookup()
            currentCoroutineContext().ensureActive()
            if (!isCurrentConnection(connection)) {
                cache = null
                emit(InternetProviderState.Unavailable)
                return@transformLatest
            }
            val state = result.toState(connection) ?: InternetProviderState.Unavailable
            cache = CachedProvider(
                connection = connection,
                state = state,
                savedAtMillis = nowMillis(),
                ttlMillis = if (state is InternetProviderState.Available) 600_000L else result.retryAfterMillis ?: 30_000L,
            )
            emit(state)
        }
        .buffer(0)

    private fun ProviderLookupResult.toState(connection: ProviderConnection): InternetProviderState? {
        if (name == null && ipAddress == null && location == null) return null
        return InternetProviderState.Available(
            name = name,
            ipAddress = ipAddress,
            location = location,
            viaVpn = connection.viaVpn,
        )
    }

    private data class CachedProvider(
        val connection: ProviderConnection,
        val state: InternetProviderState,
        val savedAtMillis: Long,
        val ttlMillis: Long,
    )
}
