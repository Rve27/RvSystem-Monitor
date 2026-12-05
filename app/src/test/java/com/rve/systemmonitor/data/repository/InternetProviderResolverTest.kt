package com.rve.systemmonitor.data.repository

import com.rve.systemmonitor.data.remote.ProviderLookupResult
import com.rve.systemmonitor.domain.model.InternetProviderState
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InternetProviderResolverTest {
    private val network = ProviderConnection(1L)
    private val available = InternetProviderState.Available("Example Internet")

    @Test
    fun offlineDoesNotMakeRequests() = runBlocking {
        var calls = 0
        val resolver = InternetProviderResolver(
            lookup = {
                calls++
                ProviderLookupResult("Example Internet")
            },
            nowMillis = { 0L },
            isCurrentConnection = { true },
        )

        assertEquals(listOf(InternetProviderState.Unavailable), resolver.observe(flowOf(null)).toList())
        assertEquals(0, calls)
    }

    @Test
    fun unchangedConnectionDoesNotRepeatLookup() = runBlocking {
        var calls = 0
        val resolver = InternetProviderResolver(
            lookup = {
                calls++
                ProviderLookupResult("Example Internet")
            },
            nowMillis = { 0L },
            isCurrentConnection = { true },
        )

        assertEquals(
            listOf(InternetProviderState.Loading, available),
            resolver.observe(flowOf(network, network.copy(), network)).toList(),
        )
        assertEquals(1, calls)
    }

    @Test
    fun screenReentryReusesSuccessUntilTenMinuteExpiry() = runBlocking {
        var calls = 0
        var now = 0L
        val resolver = InternetProviderResolver(
            lookup = {
                calls++
                ProviderLookupResult("Example Internet")
            },
            nowMillis = { now },
            isCurrentConnection = { true },
        )

        assertEquals(listOf(InternetProviderState.Loading, available), resolver.observe(flowOf(network)).toList())
        now = 599_999L
        assertEquals(listOf(available), resolver.observe(flowOf(network)).toList())
        assertEquals(1, calls)
        now = 600_000L
        assertEquals(listOf(InternetProviderState.Loading, available), resolver.observe(flowOf(network)).toList())
        assertEquals(2, calls)
    }

    @Test
    fun offlineClearsPreviouslyCachedProvider() = runBlocking {
        var calls = 0
        val resolver = InternetProviderResolver(
            lookup = {
                calls++
                ProviderLookupResult("Example Internet")
            },
            nowMillis = { 0L },
            isCurrentConnection = { true },
        )

        resolver.observe(flowOf(network)).toList()
        assertEquals(listOf(InternetProviderState.Unavailable), resolver.observe(flowOf(null)).toList())
        assertEquals(listOf(InternetProviderState.Loading, available), resolver.observe(flowOf(network)).toList())
        assertEquals(2, calls)
    }

    @Test
    fun changingNetworkOrVpnInvalidatesCache() = runBlocking {
        var calls = 0
        val resolver = InternetProviderResolver(
            lookup = {
                calls++
                ProviderLookupResult("Provider $calls")
            },
            nowMillis = { 0L },
            isCurrentConnection = { true },
        )

        assertEquals(InternetProviderState.Available("Provider 1"), resolver.observe(flowOf(network)).toList().last())
        val otherNetwork = ProviderConnection(2L)
        assertEquals(InternetProviderState.Available("Provider 2"), resolver.observe(flowOf(otherNetwork)).toList().last())
        assertEquals(
            InternetProviderState.Available("Provider 3", viaVpn = true),
            resolver.observe(flowOf(otherNetwork.copy(viaVpn = true))).toList().last(),
        )
        assertEquals(3, calls)
    }

    @Test
    fun ordinaryFailureUsesShortCooldown() = runBlocking {
        var calls = 0
        var now = 0L
        val resolver = InternetProviderResolver(
            lookup = {
                calls++
                ProviderLookupResult()
            },
            nowMillis = { now },
            isCurrentConnection = { true },
        )

        assertEquals(
            listOf(InternetProviderState.Loading, InternetProviderState.Unavailable),
            resolver.observe(flowOf(network)).toList(),
        )
        now = 29_999L
        assertEquals(listOf(InternetProviderState.Unavailable), resolver.observe(flowOf(network)).toList())
        assertEquals(1, calls)
        now = 30_000L
        resolver.observe(flowOf(network)).toList()
        assertEquals(2, calls)
    }

    @Test
    fun rateLimitCooldownIsRespectedAcrossScreenReentry() = runBlocking {
        var calls = 0
        var now = 0L
        val resolver = InternetProviderResolver(
            lookup = {
                calls++
                ProviderLookupResult(retryAfterMillis = 86_400_000L)
            },
            nowMillis = { now },
            isCurrentConnection = { true },
        )

        resolver.observe(flowOf(network)).toList()
        now = 86_399_999L
        assertEquals(listOf(InternetProviderState.Unavailable), resolver.observe(flowOf(network)).toList())
        assertEquals(1, calls)
        now = 86_400_000L
        resolver.observe(flowOf(network)).toList()
        assertEquals(2, calls)
    }

    @Test
    fun outdatedSnapshotDoesNotLookUpOrReplayCachedProvider() = runBlocking {
        var calls = 0
        var isCurrent = true
        val resolver = InternetProviderResolver(
            lookup = {
                calls++
                ProviderLookupResult("Example Internet")
            },
            nowMillis = { 0L },
            isCurrentConnection = { isCurrent },
        )

        resolver.observe(flowOf(network)).toList()
        isCurrent = false
        assertEquals(listOf(InternetProviderState.Unavailable), resolver.observe(flowOf(network)).toList())
        assertEquals(1, calls)
        isCurrent = true
        resolver.observe(flowOf(network)).toList()
        assertEquals(2, calls)
    }

    @Test
    fun lateResponseIsRejectedBeforeNetworkCallbackArrives() = runBlocking {
        withTimeout(5_000) {
            val response = CompletableDeferred<ProviderLookupResult>()
            var isCurrent = true
            val resolver = InternetProviderResolver(
                lookup = { response.await() },
                nowMillis = { 0L },
                isCurrentConnection = { isCurrent },
            )
            val states = Channel<InternetProviderState>(Channel.UNLIMITED)
            val job = launch { resolver.observe(flowOf(network)).collect { states.send(it) } }
            try {
                assertEquals(InternetProviderState.Loading, states.receive())
                isCurrent = false
                response.complete(ProviderLookupResult("Old provider"))
                assertEquals(InternetProviderState.Unavailable, states.receive())
            } finally {
                job.cancelAndJoin()
            }
        }
    }

    @Test
    fun networkSwitchCancelsOldLookupAndDisplaysNewProvider() = runBlocking {
        withTimeout(5_000) {
            val started = CompletableDeferred<Unit>()
            val cancelled = CompletableDeferred<Unit>()
            var calls = 0
            val resolver = InternetProviderResolver(
                lookup = {
                    calls++
                    if (calls == 1) {
                        started.complete(Unit)
                        try {
                            awaitCancellation()
                        } finally {
                            cancelled.complete(Unit)
                        }
                    }
                    ProviderLookupResult("New provider")
                },
                nowMillis = { 0L },
                isCurrentConnection = { true },
            )
            val connections = Channel<ProviderConnection?>(Channel.UNLIMITED)
            val states = Channel<InternetProviderState>(Channel.UNLIMITED)
            val job = launch { resolver.observe(connections.receiveAsFlow()).collect { states.send(it) } }
            try {
                connections.send(network)
                assertEquals(InternetProviderState.Loading, states.receive())
                started.await()
                connections.send(ProviderConnection(2L))
                assertEquals(InternetProviderState.Loading, states.receive())
                assertEquals(InternetProviderState.Available("New provider"), states.receive())
                cancelled.await()
                assertEquals(2, calls)
            } finally {
                job.cancelAndJoin()
            }
        }
    }

    @Test
    fun unsubscribingCancelsLookupWithoutCachingAResult() = runBlocking {
        withTimeout(5_000) {
            val started = CompletableDeferred<Unit>()
            var cancelled = false
            var calls = 0
            val resolver = InternetProviderResolver(
                lookup = {
                    calls++
                    if (calls == 1) {
                        started.complete(Unit)
                        try {
                            awaitCancellation()
                        } finally {
                            cancelled = true
                        }
                    }
                    ProviderLookupResult("Example Internet")
                },
                nowMillis = { 0L },
                isCurrentConnection = { true },
            )
            val job = launch { resolver.observe(flowOf(network)).collect {} }
            started.await()
            job.cancelAndJoin()
            assertTrue(cancelled)
            assertEquals(listOf(InternetProviderState.Loading, available), resolver.observe(flowOf(network)).toList())
            assertEquals(2, calls)
        }
    }

    @Test
    fun propagatesIpAndLocationAndCachesThem() = runBlocking {
        var calls = 0
        var now = 0L
        val resolver = InternetProviderResolver(
            lookup = {
                calls++
                ProviderLookupResult("Example Internet", "192.0.2.1", "Kyiv, Ukraine")
            },
            nowMillis = { now },
            isCurrentConnection = { true },
        )
        val expected = InternetProviderState.Available("Example Internet", "192.0.2.1", "Kyiv, Ukraine")

        assertEquals(listOf(InternetProviderState.Loading, expected), resolver.observe(flowOf(network)).toList())
        now = 599_999L
        assertEquals(listOf(expected), resolver.observe(flowOf(network)).toList())
        assertEquals(1, calls)
    }

    @Test
    fun partialSuccessWithoutProviderUsesSuccessCooldown() = runBlocking {
        var calls = 0
        var now = 0L
        val resolver = InternetProviderResolver(
            lookup = {
                calls++
                ProviderLookupResult(ipAddress = "192.0.2.9")
            },
            nowMillis = { now },
            isCurrentConnection = { true },
        )
        val expected = InternetProviderState.Available(ipAddress = "192.0.2.9")

        assertEquals(listOf(InternetProviderState.Loading, expected), resolver.observe(flowOf(network)).toList())
        now = 599_999L
        assertEquals(listOf(expected), resolver.observe(flowOf(network)).toList())
        assertEquals(1, calls)
        now = 600_000L
        assertEquals(listOf(InternetProviderState.Loading, expected), resolver.observe(flowOf(network)).toList())
        assertEquals(2, calls)
    }

    @Test
    fun vpnFlagIsKeptWithIpAndLocation() = runBlocking {
        val resolver = InternetProviderResolver(
            lookup = { ProviderLookupResult("Exit ISP", "198.51.100.7", "Frankfurt, Hesse, Germany") },
            nowMillis = { 0L },
            isCurrentConnection = { true },
        )

        assertEquals(
            InternetProviderState.Available("Exit ISP", "198.51.100.7", "Frankfurt, Hesse, Germany", viaVpn = true),
            resolver.observe(flowOf(network.copy(viaVpn = true))).toList().last(),
        )
    }

    @Test
    fun networkChangeRefreshesIpAndLocation() = runBlocking {
        var calls = 0
        val resolver = InternetProviderResolver(
            lookup = {
                calls++
                ProviderLookupResult(ipAddress = "192.0.2.$calls")
            },
            nowMillis = { 0L },
            isCurrentConnection = { true },
        )

        assertEquals(
            InternetProviderState.Available(ipAddress = "192.0.2.1"),
            resolver.observe(flowOf(network)).toList().last(),
        )
        assertEquals(
            InternetProviderState.Available(ipAddress = "192.0.2.2"),
            resolver.observe(flowOf(ProviderConnection(2L))).toList().last(),
        )
        assertEquals(2, calls)
    }
}
