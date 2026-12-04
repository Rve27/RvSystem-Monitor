package com.rve.systemmonitor.ui.navigation

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Single source of truth for navigation motion.
 *
 * Before 1.0 these values lived in `Transitions.kt` / `ScreenWrapper.kt` and were hand-tuned
 * together with the predictive-back depth layer. The Navigation 3 migration dropped both files,
 * leaving `NavDisplay` on the framework defaults (700ms fade) while in-page animations moved to
 * `MaterialTheme.motionScheme`. As a result the app mixed three different motion vocabularies.
 *
 * All specs here are finite [tween]s on purpose: Navigation 3 drives predictive back through
 * `SeekableTransitionState.seekTo(progress)`, which can only seek finite-duration animations.
 * A `spring` here would snap instead of following the finger.
 */
object MotionTokens {

    /** Shared-axis durations (ms). */
    const val DURATION_EMPHASIZED: Int = 350
    const val DURATION_SCREEN: Int = 300
    const val DURATION_DEPTH: Int = 250

    /** Material 3 emphasized easing: cubic-bezier(0.2, 0, 0, 1). */
    val EmphasizedEasing: Easing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)

    /** Decelerate for elements entering the screen. */
    val EmphasizedDecelerateEasing: Easing = CubicBezierEasing(0.2f, 0.85f, 0.7f, 1.0f)

    /** Accelerate for elements leaving the screen. */
    val EmphasizedAccelerateEasing: Easing = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)

    /**
     * Follow-the-finger curve restored from 0.9's `popExitTransition`:
     * `Easing { f -> f * f * f }`. The content barely moves early in the drag and slides away
     * quickly at the end, so the transition matches the gesture instead of fighting it.
     */
    val GestureFollowEasing: Easing = Easing { f -> f * f * f }

    /**
     * Identity curve for gesture-driven animations: maps the predictive-back progress 1:1 onto
     * the animated value, so dim/blur/scale/fade all follow the finger exactly instead of racing
     * ahead of or lagging behind it. The card corners are exempt — they start at their full
     * radius and grow past it with the swipe (see [depthLayerNavEntryDecorator]).
     */
    val PredictiveBackEasing: Easing = LinearEasing

    /** Depth-layer easing for dim/blur, restored from 0.9's ScreenWrapper. */
    val DepthEasing: Easing = CubicBezierEasing(0.5f, 0.0f, 0.8f, 0.2f)

    /** Generic depth easing used for the corner ramp on regular push/pop transitions. */
    val DepthCornerEasing: Easing = FastOutSlowInEasing

    /** Scale tokens shared by push/pop/predictive transitions. */
    const val SCALE_PUSH_ENTER: Float = 0.92f
    const val SCALE_POP_ENTER: Float = 0.95f
    const val SCALE_POP_EXIT: Float = 0.92f
    const val SCALE_PREDICTIVE_EXIT: Float = 0.8f

    /** Parallax fractions (fraction of screen width). */
    const val PARALLAX_PUSH_ENTER: Float = 0.5f
    const val PARALLAX_PUSH_EXIT: Float = 0.25f
    const val PARALLAX_POP_ENTER: Float = 0.25f
    const val PARALLAX_POP_EXIT: Float = 0.5f

    /** Transform-origin offset from the gesture edge (fraction of screen width). */
    const val PIVOT_FRACTION_OFFSET: Float = 0.2f

    /** Background depth layer tokens, restored from 0.9's ScreenWrapper. */
    val DEPTH_CORNER_RADIUS: Dp = 32.dp
    val DEPTH_BLUR_RADIUS: Dp = 24.dp
    const val DEPTH_DIM_ALPHA: Float = 0.4f
    const val DEPTH_DIM_ALPHA_NO_BLUR: Float = 0.75f

    /**
     * How much the card corner radius grows over a full predictive-back swipe, as a multiple of
     * [DEPTH_CORNER_RADIUS]. The radius starts at the base value when the gesture begins and
     * grows past it the further the finger travels — there is no cap.
     */
    const val DEPTH_CORNER_GROWTH: Float = 1f

    /** Finite tween helpers, re-used everywhere a spec is required. */
    fun <T> emphasizedSpec() = tween<T>(durationMillis = DURATION_EMPHASIZED, easing = EmphasizedEasing)

    fun <T> screenSpec() = tween<T>(durationMillis = DURATION_SCREEN, easing = EmphasizedDecelerateEasing)

    fun <T> screenAccelerateSpec() = tween<T>(durationMillis = DURATION_SCREEN, easing = EmphasizedAccelerateEasing)

    fun <T> gestureFollowSpec() = tween<T>(durationMillis = DURATION_SCREEN, easing = GestureFollowEasing)

    fun <T> predictiveBackSpec() = tween<T>(durationMillis = DURATION_SCREEN, easing = PredictiveBackEasing)

    fun <T> depthSpec() = tween<T>(durationMillis = DURATION_DEPTH, easing = DepthEasing)

    fun <T> depthCornerSpec() = tween<T>(durationMillis = DURATION_DEPTH, easing = DepthCornerEasing)
}
