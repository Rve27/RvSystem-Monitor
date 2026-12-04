package com.rve.systemmonitor.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards the invariants that make the restored transitions follow the predictive-back gesture:
 *
 * - the gesture-driven animations must map the progress 1:1 (linear), otherwise dim/blur
 *   and the screen transform race ahead of or lag behind the finger,
 * - the non-gesture pop slide-out curve must stay non-linear (f³), so the regular back-button
 *   pop keeps the 0.9 slow-fast slide instead of moving at a constant rate,
 * - the shared parameters must stay in sync with the values the 0.9 transition layer used.
 *
 * Note: we deliberately do not assert on `TweenSpec.durationMillis` here — that property's
 * visibility has changed across Compose versions. The "specs are finite" invariant is enforced
 * by construction: every helper in [MotionTokens] delegates to `tween`.
 */
class MotionTokensTest {

    @Test
    fun predictiveBackEasing_isLinear() {
        val easing = MotionTokens.PredictiveBackEasing
        assertEquals(0f, easing.transform(0f), 0.001f)
        assertEquals(0.5f, easing.transform(0.5f), 0.001f)
        assertEquals(1f, easing.transform(1f), 0.001f)
    }

    @Test
    fun gestureFollowEasing_isNonLinear() {
        val easing = MotionTokens.GestureFollowEasing
        // f³: at 50% progress the value is only 12.5% — content barely moves early in the drag.
        assertEquals(0.125f, easing.transform(0.5f), 0.001f)
        assertEquals(0f, easing.transform(0f), 0.001f)
        assertEquals(1f, easing.transform(1f), 0.001f)
    }

    @Test
    fun emphasizedEasing_matchesMaterialSpec() {
        // cubic-bezier(0.2, 0, 0, 1) is non-linear and monotonic.
        val easing = MotionTokens.EmphasizedEasing
        assertTrue(easing.transform(0.25f) > 0.25f)
        assertTrue(easing.transform(0.75f) < 1f)
    }

    @Test
    fun sharedParameters_matchRestored0_9Values() {
        assertEquals(350, MotionTokens.DURATION_EMPHASIZED)
        assertEquals(450, MotionTokens.DURATION_SCREEN)
        assertEquals(0.92f, MotionTokens.SCALE_PUSH_ENTER)
        assertEquals(0.95f, MotionTokens.SCALE_POP_ENTER)
        assertEquals(0.8f, MotionTokens.SCALE_PREDICTIVE_EXIT)
        assertEquals(0.4f, MotionTokens.DEPTH_DIM_ALPHA)
        assertEquals(0.75f, MotionTokens.DEPTH_DIM_ALPHA_NO_BLUR)
        assertEquals(1f, MotionTokens.DEPTH_CORNER_GROWTH)
    }
}
