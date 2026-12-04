package com.rve.systemmonitor.data.repository

import android.os.SystemClock
import com.rve.systemmonitor.domain.model.SpeedTestPhase
import com.rve.systemmonitor.domain.model.SpeedTestResult
import com.rve.systemmonitor.domain.model.SpeedTestState
import com.rve.systemmonitor.domain.repository.SpeedTestRepository
import java.io.IOException
import java.util.Random
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.ProducerScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.Response
import okio.Buffer
import okio.BufferedSink
import okio.ForwardingSink
import okio.buffer

@Singleton
class SpeedTestRepositoryImpl @Inject constructor(okHttpClient: OkHttpClient) : SpeedTestRepository {

    private val client = okHttpClient.newBuilder()
        .cache(null)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(120, TimeUnit.SECONDS)
        .build()

    override fun runSpeedTest(): Flow<SpeedTestState> = channelFlow {
        send(SpeedTestState.Running(phase = SpeedTestPhase.PING, progress = 0f))
        val (pingMs, jitterMs) = measurePing()
        send(SpeedTestState.Running(phase = SpeedTestPhase.DOWNLOAD, progress = 0f, pingMs = pingMs, jitterMs = jitterMs))
        val downloadMBps = measureDownload(pingMs, jitterMs)
        send(
            SpeedTestState.Running(
                phase = SpeedTestPhase.UPLOAD,
                progress = 0f,
                pingMs = pingMs,
                jitterMs = jitterMs,
                downloadMBps = downloadMBps,
            ),
        )
        val uploadMBps = measureUpload(pingMs, jitterMs, downloadMBps)
        send(SpeedTestState.Completed(SpeedTestResult(pingMs, jitterMs, downloadMBps, uploadMBps)))
    }.flowOn(Dispatchers.IO)

    private suspend fun ProducerScope<SpeedTestState>.measurePing(): Pair<Long, Long> {
        val samples = mutableListOf<Long>()
        repeat(PING_SAMPLES) { index ->
            val request = Request.Builder().url("$BASE_URL/__down?bytes=0").build()
            val start = SystemClock.elapsedRealtime()
            val response = client.newCall(request).await()
            response.use { resp ->
                if (!resp.isSuccessful) throw IOException("HTTP ${resp.code}")
                resp.body.close()
            }
            samples += SystemClock.elapsedRealtime() - start
            send(SpeedTestState.Running(phase = SpeedTestPhase.PING, progress = (index + 1f) / PING_SAMPLES))
        }
        val pingMs = samples.average().roundToLong()
        val jitterMs = samples.zipWithNext { a, b -> abs(a - b) }.average().roundToLong()
        return pingMs to jitterMs
    }

    private suspend fun ProducerScope<SpeedTestState>.measureDownload(pingMs: Long, jitterMs: Long): Double {
        var totalBytes = 0L
        val start = SystemClock.elapsedRealtime()
        var lastEmit = 0L
        while (true) {
            val request = Request.Builder().url("$BASE_URL/__down?bytes=$DOWNLOAD_CHUNK_BYTES").build()
            val response = client.newCall(request).await()
            response.use { resp ->
                if (!resp.isSuccessful) throw IOException("HTTP ${resp.code}")
                val source = resp.body.source()
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val read = source.read(buffer)
                    if (read == -1) break
                    totalBytes += read
                    val elapsedMs = SystemClock.elapsedRealtime() - start
                    val now = SystemClock.elapsedRealtime()
                    if (now - lastEmit >= PROGRESS_EMIT_INTERVAL_MS) {
                        lastEmit = now
                        send(
                            SpeedTestState.Running(
                                phase = SpeedTestPhase.DOWNLOAD,
                                progress = (elapsedMs.toFloat() / DOWNLOAD_TARGET_MS).coerceIn(0f, 1f),
                                pingMs = pingMs,
                                jitterMs = jitterMs,
                                currentSpeedMBps = mbPerSec(totalBytes, elapsedMs),
                            ),
                        )
                    }
                    if (elapsedMs >= DOWNLOAD_TARGET_MS || totalBytes >= DOWNLOAD_MAX_BYTES) break
                }
            }
            val elapsedMs = SystemClock.elapsedRealtime() - start
            if (elapsedMs >= DOWNLOAD_TARGET_MS || totalBytes >= DOWNLOAD_MAX_BYTES) break
        }
        return mbPerSec(totalBytes, SystemClock.elapsedRealtime() - start)
    }

    private suspend fun ProducerScope<SpeedTestState>.measureUpload(pingMs: Long, jitterMs: Long, downloadMBps: Double): Double {
        val uploadedBytes = AtomicLong(0)
        val body = object : RequestBody() {
            override fun contentType() = "application/octet-stream".toMediaType()

            override fun contentLength() = UPLOAD_BYTES

            override fun writeTo(sink: BufferedSink) {
                val countingSink = object : ForwardingSink(sink) {
                    var written = 0L

                    override fun write(source: Buffer, byteCount: Long) {
                        super.write(source, byteCount)
                        written += byteCount
                        uploadedBytes.set(written)
                    }
                }
                val buffered = countingSink.buffer()
                var remaining = UPLOAD_BYTES
                while (remaining > 0) {
                    val toWrite = minOf(remaining, uploadChunk.size.toLong()).toInt()
                    buffered.write(uploadChunk, 0, toWrite)
                    remaining -= toWrite
                }
                buffered.flush()
            }
        }
        val request = Request.Builder().url("$BASE_URL/__up").post(body).build()
        val start = SystemClock.elapsedRealtime()
        val emitter = launch {
            while (isActive) {
                val bytes = uploadedBytes.get()
                val elapsedMs = SystemClock.elapsedRealtime() - start
                send(
                    SpeedTestState.Running(
                        phase = SpeedTestPhase.UPLOAD,
                        progress = (bytes.toFloat() / UPLOAD_BYTES).coerceIn(0f, 1f),
                        pingMs = pingMs,
                        jitterMs = jitterMs,
                        downloadMBps = downloadMBps,
                        currentSpeedMBps = mbPerSec(bytes, elapsedMs),
                    ),
                )
                delay(PROGRESS_EMIT_INTERVAL_MS)
            }
        }
        try {
            val response = client.newCall(request).await()
            response.use { resp ->
                if (!resp.isSuccessful) throw IOException("HTTP ${resp.code}")
                resp.body.close()
            }
        } finally {
            emitter.cancelAndJoin()
        }
        return mbPerSec(UPLOAD_BYTES, SystemClock.elapsedRealtime() - start)
    }

    private suspend fun Call.await(): Response = suspendCancellableCoroutine { continuation ->
        enqueue(
            object : Callback {
                override fun onResponse(call: Call, response: Response) {
                    if (continuation.isActive) continuation.resume(response) else response.close()
                }

                override fun onFailure(call: Call, e: IOException) {
                    if (continuation.isActive) continuation.resumeWithException(e)
                }
            },
        )
        continuation.invokeOnCancellation { cancel() }
    }

    private fun mbPerSec(bytes: Long, elapsedMs: Long): Double {
        if (elapsedMs <= 0) return 0.0
        return bytes / (elapsedMs / 1000.0) / 1_000_000.0
    }

    private companion object {
        const val BASE_URL = "https://speed.cloudflare.com"
        const val PING_SAMPLES = 8
        const val DOWNLOAD_TARGET_MS = 6_000L
        const val DOWNLOAD_CHUNK_BYTES = 25_000_000L
        const val DOWNLOAD_MAX_BYTES = 100_000_000L
        const val UPLOAD_BYTES = 10_000_000L
        const val PROGRESS_EMIT_INTERVAL_MS = 150L

        val uploadChunk = ByteArray(64 * 1024).also { Random(0).nextBytes(it) }
    }
}
