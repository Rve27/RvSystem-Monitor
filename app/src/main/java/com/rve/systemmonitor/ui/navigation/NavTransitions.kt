package com.rve.systemmonitor.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.graphics.TransformOrigin
import androidx.navigation3.scene.Scene
import androidx.navigationevent.NavigationEvent

/**
 * Navigation 3 transition specs that restore the hand-tuned 0.9-beta motion on top of the
 * `NavDisplay` API.
 *
 * `NavDisplay` drives predictive back with `SeekableTransitionState.seekTo(progress)`, so every
 * animation here must be a finite-duration [tween] — that is exactly what the 0.9 specs used.
 * The previous 1.0 implementation (`unveilIn() togetherWith scaleOut(.8f)`) plus the framework
 * default 700ms fade dropped the slide/scale choreography and the follow-the-finger `f³` curve.
 */
object NavTransitions {

    /** Push: enter from the right with slight scale-up; fade catches up late. */
    fun <T : Any> enterTransition(): AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform = {
        slideInHorizontally(
            animationSpec = MotionTokens.screenSpec(),
            initialOffsetX = { (it * MotionTokens.PARALLAX_PUSH_ENTER).toInt() },
        ) + scaleIn(
            animationSpec = MotionTokens.screenSpec(),
            initialScale = MotionTokens.SCALE_PUSH_ENTER,
        ) + fadeIn(
            animationSpec = MotionTokens.screenAccelerateSpec(),
        ) togetherWith slideOutHorizontally(
            animationSpec = MotionTokens.screenAccelerateSpec(),
            targetOffsetX = { -(it * MotionTokens.PARALLAX_PUSH_EXIT).toInt() },
        ) + fadeOut(
            animationSpec = tween(
                durationMillis = MotionTokens.DURATION_SCREEN / 2,
                easing = MotionTokens.EmphasizedAccelerateEasing,
            ),
        )
    }

    /** Pop: incoming screen reappears from the left, outgoing slides right. */
    fun <T : Any> popTransition(): AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform = {
        slideInHorizontally(
            animationSpec = MotionTokens.screenSpec(),
            initialOffsetX = { -(it * MotionTokens.PARALLAX_POP_ENTER).toInt() },
        ) + scaleIn(
            animationSpec = MotionTokens.screenSpec(),
            initialScale = MotionTokens.SCALE_POP_ENTER,
        ) + fadeIn(
            animationSpec = tween(
                durationMillis = MotionTokens.DURATION_SCREEN / 2,
                easing = MotionTokens.EmphasizedDecelerateEasing,
            ),
        ) togetherWith slideOutHorizontally(
            animationSpec = MotionTokens.gestureFollowSpec(),
            targetOffsetX = { (it * MotionTokens.PARALLAX_POP_EXIT).toInt() },
        ) + scaleOut(
            animationSpec = MotionTokens.screenAccelerateSpec(),
            targetScale = MotionTokens.SCALE_POP_EXIT,
        ) + fadeOut(
            animationSpec = MotionTokens.screenAccelerateSpec(),
        )
    }

    /**
     * Predictive pop: every animation maps the gesture progress 1:1 via [MotionTokens.predictiveBackSpec],
     * so the leaving screen, the revealed screen and the depth layer all follow the finger in
     * lockstep instead of each animating at its own rate. The leaving screen scales toward the
     * gesture edge while the incoming screen is revealed.
     *
     * The returned function matches `NavDisplay`'s `predictivePopTransitionSpec` signature,
     * including the `@NavigationEvent.SwipeEdge Int` parameter.
     */
    fun <T : Any> predictivePopTransition(): AnimatedContentTransitionScope<Scene<T>>.(Int) -> ContentTransform = { swipeEdge ->
        // +1: exits right, previous screen enters from the left (left-edge gesture); mirrored
        // for a right-edge gesture. EDGE_NONE falls back to the left-edge layout.
        val direction = if (swipeEdge == NavigationEvent.EDGE_RIGHT) -1 else 1
        val pivot = when (swipeEdge) {
            NavigationEvent.EDGE_LEFT ->
                TransformOrigin(1f - MotionTokens.PIVOT_FRACTION_OFFSET, 0.5f)

            NavigationEvent.EDGE_RIGHT ->
                TransformOrigin(MotionTokens.PIVOT_FRACTION_OFFSET, 0.5f)

            else -> TransformOrigin.Center
        }
        slideInHorizontally(
            animationSpec = MotionTokens.predictiveBackSpec(),
            initialOffsetX = { -(direction * it * MotionTokens.PARALLAX_POP_ENTER).toInt() },
        ) + scaleIn(
            animationSpec = MotionTokens.predictiveBackSpec(),
            initialScale = MotionTokens.SCALE_POP_ENTER,
        ) + fadeIn(
            animationSpec = MotionTokens.predictiveBackSpec(),
        ) togetherWith slideOutHorizontally(
            animationSpec = MotionTokens.predictiveBackSpec(),
            targetOffsetX = { (direction * it * MotionTokens.PARALLAX_POP_EXIT).toInt() },
        ) + scaleOut(
            animationSpec = MotionTokens.predictiveBackSpec(),
            targetScale = MotionTokens.SCALE_PREDICTIVE_EXIT,
            transformOrigin = pivot,
        ) + fadeOut(
            animationSpec = MotionTokens.predictiveBackSpec(),
        )
    }
}
