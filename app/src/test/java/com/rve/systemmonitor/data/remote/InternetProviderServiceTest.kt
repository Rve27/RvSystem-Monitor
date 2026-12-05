package com.rve.systemmonitor.data.remote

import java.io.IOException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InternetProviderServiceTest {
    @Test
    fun parsesIspWithoutKeepingOtherResponseFields() {
        assertEquals(
            "Example Internet",
            parseInternetProviderResponse(
                """{"success":true,"ip":"192.0.2.1","connection":{"isp":" Example Internet ","org":"Parent Company","asn":123}}""",
            ),
        )
    }

    @Test
    fun fallsBackToOrganizationWhenIspIsBlankOrMissing() {
        listOf("\"\"", "\"   \"", "null").forEach { isp ->
            assertEquals(
                "Parent Company",
                parseInternetProviderResponse("""{"success":true,"connection":{"isp":$isp,"org":" Parent Company "}}"""),
            )
        }
        assertEquals("Parent Company", parseInternetProviderResponse("""{"success":true,"connection":{"org":"Parent Company"}}"""))
    }

    @Test
    fun supportsUnicodeProviderNames() {
        assertEquals("中国电信", parseInternetProviderResponse("""{"success":true,"connection":{"isp":"中国电信"}}"""))
    }

    @Test
    fun unsuccessfulMissingAndMalformedResponsesAreUnavailable() {
        listOf(
            "",
            "not JSON",
            "{}",
            "null",
            "[]",
            """{"success":false,"connection":{"isp":"Ignored"}}""",
            """{"connection":{"isp":"Ignored"}}""",
            """{"success":true}""",
            """{"success":true,"connection":null}""",
            """{"success":true,"connection":{"isp":" ","org":""}}""",
            """{"success":true,"connection":{"isp":123}}""",
        ).forEach { assertNull(it, parseInternetProviderResponse(it)) }
    }

    @Test
    fun retryAfterUsesDocumentedFallbackAndCannotOverflow() {
        assertEquals(120_000L, providerRetryAfterMillis("120"))
        assertEquals(120_000L, providerRetryAfterMillis(" 120 "))
        listOf(null, "", "invalid", "-1", "0").forEach {
            assertEquals(86_400_000L, providerRetryAfterMillis(it))
        }
        assertEquals(Long.MAX_VALUE, providerRetryAfterMillis(Long.MAX_VALUE.toString()))
    }

    @Test
    fun lookupRequestsOnlyProviderFieldsOverHttps() = runBlocking {
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            val request = chain.request()
            assertEquals("https", request.url.scheme)
            assertEquals("ipwho.is", request.url.host)
            assertEquals("/", request.url.encodedPath)
            assertEquals(setOf("fields"), request.url.queryParameterNames)
            assertEquals("success,connection.isp,connection.org", request.url.queryParameter("fields"))
            assertEquals("no-store", request.header("Cache-Control"))
            Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .body("""{"success":true,"connection":{"isp":"Example Internet"}}""".toResponseBody())
                .build()
        }.build()

        assertEquals(ProviderLookupResult("Example Internet"), InternetProviderService(client).lookup())
    }

    @Test
    fun rateLimitReturnsServerCooldown() = runBlocking {
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            Response.Builder()
                .request(chain.request())
                .protocol(Protocol.HTTP_1_1)
                .code(429)
                .message("Too Many Requests")
                .header("Retry-After", "120")
                .body("{}".toResponseBody())
                .build()
        }.build()

        assertEquals(ProviderLookupResult(retryAfterMillis = 120_000L), InternetProviderService(client).lookup())
    }

    @Test
    fun redirectsAreNotFollowed() = runBlocking {
        var calls = 0
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            calls++
            Response.Builder()
                .request(chain.request())
                .protocol(Protocol.HTTP_1_1)
                .code(302)
                .message("Found")
                .header("Location", "https://example.com/other-provider")
                .body("".toResponseBody())
                .build()
        }.build()

        assertEquals(ProviderLookupResult(), InternetProviderService(client).lookup())
        assertEquals(1, calls)
    }

    @Test
    fun networkFailureIsUnavailableWithoutRetrying() = runBlocking {
        var calls = 0
        val client = OkHttpClient.Builder().addInterceptor {
            calls++
            throw IOException("Network unavailable")
        }.build()

        assertEquals(ProviderLookupResult(), InternetProviderService(client).lookup())
        assertEquals(1, calls)
    }

    @Test
    fun cancellingLookupCancelsTheHttpCall() = runBlocking {
        withTimeout(5_000) {
            val started = CompletableDeferred<Call>()
            val release = CountDownLatch(1)
            val client = OkHttpClient.Builder().addInterceptor { chain ->
                started.complete(chain.call())
                release.await(5, TimeUnit.SECONDS)
                throw IOException("Request ended")
            }.build()
            val lookup = async { InternetProviderService(client).lookup() }
            try {
                val call = started.await()
                lookup.cancelAndJoin()
                assertTrue(call.isCanceled())
            } finally {
                release.countDown()
                lookup.cancelAndJoin()
            }
        }
    }
}
