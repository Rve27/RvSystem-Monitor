package com.rve.systemmonitor.ui.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.StateFlow

/**
 * Whether the pager page being composed is the settled, visible one. Off-screen pages stay composed
 * so anything that animates forever (wavy progress indicators) has to read this and idle itself.
 */
val LocalPageIsActive = compositionLocalOf { true }

/**
 * A generic composable function to encapsulate the logic of conditionally collecting a [StateFlow]
 * based on whether the screen is active.
 *
 * @param isActive Whether the screen is currently active and should receive updates.
 * @param stateFlow The StateFlow to collect from when active.
 */
@Composable
fun <T> rememberLifecycleAwareState(isActive: Boolean, stateFlow: StateFlow<T>): State<T> {
    return if (isActive) {
        stateFlow.collectAsStateWithLifecycle()
    } else {
        rememberUpdatedState(stateFlow.value)
    }
}
