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
    fun parsesIpLocationAndProvider() {
        assertEquals(
            ProviderLookupResult(
                name = "Example Internet",
                ipAddress = "192.0.2.1",
                location = "San Jose, California, United States",
            ),
            parseInternetProviderResponse(
                """{"success":true,"ip":"192.0.2.1","city":"San Jose","region":"California","country":"United States","connection":{"isp":" Example Internet ","org":"Parent Company","asn":123}}""",
            ),
        )
    }

    @Test
    fun supportsIpv6AndTrimsFields() {
        assertEquals(
            ProviderLookupResult(
                ipAddress = "2001:db8::1",
                location = "Kyiv, Ukraine",
            ),
            parseInternetProviderResponse(
                """{"success":true,"ip":" 2001:db8::1 ","city":" Kyiv ","region":"","country":" Ukraine "}""",
            ),
        )
    }

    @Test
    fun locationDeduplicatesPartsIgnoringCaseAndPreservesOrder() {
        assertEquals(
            ProviderLookupResult(location = "Kyiv, Ukraine"),
            parseInternetProviderResponse("""{"success":true,"city":"Kyiv","region":"KYIV","country":"Ukraine"}"""),
        )
        assertEquals(
            ProviderLookupResult(location = "Ukraine"),
            parseInternetProviderResponse("""{"success":true,"city":"  ","region":null,"country":"Ukraine"}"""),
        )
    }

    @Test
    fun partialResponsesKeepIpOrLocationWithoutProvider() {
        assertEquals(
            ProviderLookupResult(ipAddress = "192.0.2.9"),
            parseInternetProviderResponse("""{"success":true,"ip":"192.0.2.9"}"""),
        )
        assertEquals(
            ProviderLookupResult(location = "Berlin, Germany"),
            parseInternetProviderResponse("""{"success":true,"city":"Berlin","country":"Germany"}"""),
        )
    }

    @Test
    fun fallsBackToOrganizationWhenIspIsBlankOrMissing() {
        listOf("\"\"", "\"   \"", "null").forEach { isp ->
            assertEquals(
                "Parent Company",
                parseInternetProviderResponse("""{"success":true,"connection":{"isp":$isp,"org":" Parent Company "}}""")?.name,
            )
        }
        assertEquals("Parent Company", parseInternetProviderResponse("""{"success":true,"connection":{"org":"Parent Company"}}""")?.name)
    }

    @Test
    fun supportsUnicodeProviderNames() {
        assertEquals("中国电信", parseInternetProviderResponse("""{"success":true,"connection":{"isp":"中国电信"}}""")?.name)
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
            """{"success":true,"ip":123}""",
            """{"success":true,"ip":"  ","city":"","region":null,"country":" "}""",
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
    fun lookupRequestsProviderIpAndLocationFieldsOverHttps() = runBlocking {
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            val request = chain.request()
            assertEquals("https", request.url.scheme)
            assertEquals("ipwho.is", request.url.host)
            assertEquals("/", request.url.encodedPath)
            assertEquals(setOf("fields"), request.url.queryParameterNames)
            assertEquals("success,connection.isp,connection.org,ip,city,region,country", request.url.queryParameter("fields"))
            assertEquals("no-store", request.header("Cache-Control"))
            Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .body(
                    """{"success":true,"ip":"192.0.2.1","city":"San Jose","region":"California","country":"United States","connection":{"isp":"Example Internet"}}"""
                        .toResponseBody(),
                )
                .build()
        }.build()

        assertEquals(
            ProviderLookupResult("Example Internet", "192.0.2.1", "San Jose, California, United States"),
            InternetProviderService(client).lookup(),
        )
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
