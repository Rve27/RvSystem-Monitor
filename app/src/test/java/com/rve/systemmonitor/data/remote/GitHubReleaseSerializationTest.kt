package com.rve.systemmonitor.data.remote

import com.rve.systemmonitor.domain.model.GitHubRelease
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class GitHubReleaseSerializationTest {
    // Mirrors the Json configuration used by the Retrofit converter in NetworkModule.
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    @Test
    fun assetsDecodeFromPlainJsonArray() {
        val payload = """
            {
              "tag_name": "v1.2",
              "name": "1.2",
              "body": "### Added\n- something new",
              "prerelease": false,
              "assets": [
                {
                  "name": "RvSystem-Monitor-1.2-github-release.apk",
                  "browser_download_url": "https://github.com/Rve27/RvSystem-Monitor/releases/download/1.2/RvSystem-Monitor-1.2-github-release.apk",
                  "size": 8449547,
                  "content_type": "application/vnd.android.package-archive"
                }
              ]
            }
        """.trimIndent()

        val release = json.decodeFromString(GitHubRelease.serializer(), payload)

        assertEquals("v1.2", release.tagName)
        assertEquals("RvSystem-Monitor-1.2-github-release.apk", release.assets.single().name)
        assertEquals(8449547L, release.assets.single().size)
    }

    @Test
    fun assetsDecodeWhenReleaseHasNoAssets() {
        val payload = """
            {
              "tag_name": "v1.2",
              "name": "1.2",
              "body": "",
              "assets": []
            }
        """.trimIndent()

        val release = json.decodeFromString(GitHubRelease.serializer(), payload)

        assertEquals(0, release.assets.size)
    }

    @Test(expected = SerializationException::class)
    fun missingAssetsFieldIsRejected() {
        json.decodeFromString(GitHubRelease.serializer(), """{"tag_name":"v1.2","name":"1.2","body":""}""")
    }
}
