package com.rve.systemmonitor.data.remote

import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.Callback
import okhttp3.ConnectionPool
import okhttp3.Dns
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response

class InternetProviderService @Inject constructor(private val okHttpClient: OkHttpClient) {
    internal suspend fun lookup(): ProviderLookupResult = suspendCancellableCoroutine { continuation ->
        val client = okHttpClient.newBuilder()
            .cache(null)
            .connectionPool(ConnectionPool())
            .dns(Dns.SYSTEM)
            .callTimeout(8, TimeUnit.SECONDS)
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .followRedirects(false)
            .followSslRedirects(false)
            .retryOnConnectionFailure(false)
            .build()
        val request = Request.Builder()
            .url("https://ipwho.is/?fields=success,connection.isp,connection.org,ip,city,region,country")
            .header("Cache-Control", "no-store")
            .build()
        val call = client.newCall(request)
        continuation.invokeOnCancellation { call.cancel() }
        call.enqueue(
            object : Callback {
                override fun onResponse(call: Call, response: Response) {
                    val result = try {
                        response.use {
                            if (!continuation.isActive) return
                            when {
                                it.code == 429 -> ProviderLookupResult(
                                    retryAfterMillis = providerRetryAfterMillis(it.header("Retry-After")),
                                )

                                !it.isSuccessful -> ProviderLookupResult()

                                else -> parseInternetProviderResponse(it.body.string()) ?: ProviderLookupResult()
                            }
                        }
                    } catch (_: IOException) {
                        ProviderLookupResult()
                    } finally {
                        client.connectionPool.evictAll()
                    }
                    if (continuation.isActive) continuation.resume(result)
                }

                override fun onFailure(call: Call, e: IOException) {
                    client.connectionPool.evictAll()
                    if (continuation.isActive) continuation.resume(ProviderLookupResult())
                }
            },
        )
    }
}

internal data class ProviderLookupResult(
    val name: String? = null,
    val ipAddress: String? = null,
    val location: String? = null,
    val retryAfterMillis: Long? = null,
)

private val providerJson = Json { ignoreUnknownKeys = true }

internal fun parseInternetProviderResponse(body: String): ProviderLookupResult? = try {
    val response = providerJson.decodeFromString<ProviderResponse>(body)
    if (!response.success) return null
    val name = response.connection?.isp?.trim()?.takeIf { it.isNotEmpty() }
        ?: response.connection?.org?.trim()?.takeIf { it.isNotEmpty() }
    val locationParts = listOfNotNull(
        response.city?.trim()?.takeIf { it.isNotEmpty() },
        response.region?.trim()?.takeIf { it.isNotEmpty() },
        response.country?.trim()?.takeIf { it.isNotEmpty() },
    )
    val distinctParts = mutableListOf<String>()
    locationParts.forEach { part -> if (distinctParts.none { it.equals(part, ignoreCase = true) }) distinctParts.add(part) }
    val ip = response.ip?.trim()?.takeIf { it.isNotEmpty() }
    val location = distinctParts.joinToString(", ").takeIf { it.isNotEmpty() }
    if (name == null && ip == null && location == null) return null
    ProviderLookupResult(name = name, ipAddress = ip, location = location)
} catch (_: SerializationException) {
    null
}

internal fun providerRetryAfterMillis(value: String?): Long =
    TimeUnit.SECONDS.toMillis(value?.trim()?.toLongOrNull()?.takeIf { it > 0 } ?: 86_400L)

@Serializable
private data class ProviderResponse(
    val success: Boolean = false,
    val ip: String? = null,
    val city: String? = null,
    val region: String? = null,
    val country: String? = null,
    val connection: ProviderConnectionResponse? = null,
)

@Serializable
private data class ProviderConnectionResponse(val isp: String? = null, val org: String? = null)
