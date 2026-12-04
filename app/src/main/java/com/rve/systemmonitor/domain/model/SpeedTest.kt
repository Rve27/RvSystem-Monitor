package com.rve.systemmonitor.domain.model

import androidx.compose.runtime.Immutable

enum class SpeedTestPhase { PING, DOWNLOAD, UPLOAD }

enum class SpeedTestFailureReason { NETWORK, AIRPLANE_MODE }

@Immutable
data class SpeedTestResult(val pingMs: Long, val jitterMs: Long, val downloadMBps: Double, val uploadMBps: Double)

@Immutable
sealed interface SpeedTestState {
    data object Idle : SpeedTestState

    data class Running(
        val phase: SpeedTestPhase,
        val progress: Float,
        val pingMs: Long? = null,
        val jitterMs: Long? = null,
        val downloadMBps: Double? = null,
        val currentSpeedMBps: Double? = null,
    ) : SpeedTestState

    data class Completed(val result: SpeedTestResult) : SpeedTestState

    data class Failed(val message: String = "", val reason: SpeedTestFailureReason = SpeedTestFailureReason.NETWORK) : SpeedTestState
}
