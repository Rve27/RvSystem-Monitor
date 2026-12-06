package com.rve.systemmonitor.ui.navigation

import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.rve.systemmonitor.ui.theme.LocalBlurEffectMode

/** Entry metadata key that marks root entries ([Route.Main], [Route.Setup]) exempt from the depth layer. */
internal const val DEPTH_ROOT_METADATA_KEY = "depthRoot"

/** Metadata for entry providers that marks an entry as a root screen. */
fun depthRootMetadata(): Map<String, Any> = mapOf(DEPTH_ROOT_METADATA_KEY to true)

/**
 * Restores the 0.9-beta predictive-back depth layer on Navigation 3.
 *
 * In 0.9, `ScreenWrapper` gave the screen behind a transition a rounded, dimmed and blurred
 * card treatment. It was deleted during the Navigation 3 migration and never restored — this is
 * the main reason predictive back feels flat in 1.0. This decorator reapplies that treatment to
 * every entry uniformly, without touching individual screens.
 *
 * The animation is driven by the [EnterExitState] of the [LocalNavAnimatedContentScope]
 * transition. `NavDisplay` seeks that transition with the gesture progress via
 * `SeekableTransitionState`, so the depth layer follows the finger and resets on cancel, exactly
 * like 0.9. The dim/blur/corner values are lifted verbatim from the old `ScreenWrapper`.
 *
 * The depth layer only ever applies to the screen behind the top one: on a push that is the
 * screen being covered (`PostExit`), on a pop or predictive-back gesture it is the screen being
 * revealed (`PreEnter`). The top screen itself stays sharp in both directions. [isPop] reports
 * the transition direction (including an in-progress predictive back) and is latched per
 * transition segment, so a cancelled gesture cannot flip the gate mid-animation.
 *
 * The card treatment (rounded corners + dim) still applies to both screens in transition, so the
 * dragged top screen keeps the 0.9 rounded-card look during predictive back; only the blur is
 * reserved for the screen behind the top one.
 *
 * During a predictive-back gesture the dim and blur swap their specs for
 * [MotionTokens.predictiveBackSpec], which maps the gesture progress 1:1 onto the value, so they
 * follow the finger exactly. The card corners instead jump to their full radius as soon as the
 * gesture starts and keep growing past it as the swipe travels, so the dragged screen is rounded
 * from the first pixel and its corners round further the deeper the swipe goes. Regular push/pop
 * transitions keep the 0.9 depth easings. [isGestureBack] reports an in-progress predictive back
 * and is latched per transition segment like [isPop], so the spec choice and the corner override
 * cannot flip mid-gesture.
 *
 * Root screens ([Route.Main], [Route.Setup]) are exempt so top-level tab switches keep the flat
 * cross-fade and skip the offscreen layer, matching 0.9's `shouldRunDepthEffects` gate. Since
 * `NavEntry.key` is not public, the entry providers mark root entries via [DEPTH_ROOT_METADATA_KEY]
 * in the entry metadata instead.
 */
fun depthLayerNavEntryDecorator(isPop: () -> Boolean, isGestureBack: () -> Boolean): NavEntryDecorator<NavKey> =
    NavEntryDecorator { entry ->
        val radiusScale = LocalBlurEffectMode.current.radiusScale
        val scope = LocalNavAnimatedContentScope.current
        val transition = scope.transition

        val (isPopLatched, isGestureLatched) = remember(transition.segment) { isPop() to isGestureBack() }

        val isRoot = entry.metadata[DEPTH_ROOT_METADATA_KEY] == true
        val isCardState: (EnterExitState) -> Boolean = { state ->
            !isRoot && (state == EnterExitState.PostExit || state == EnterExitState.PreEnter)
        }
        val isBlurState: (EnterExitState) -> Boolean = { state ->
            isCardState(state) &&
                (if (isPopLatched) state == EnterExitState.PreEnter else state == EnterExitState.PostExit)
        }

        val cornerRadiusState = transition.animateFloat(
            transitionSpec = { MotionTokens.depthCornerSpec() },
            label = "depthCornerRadius",
        ) { state -> if (isCardState(state)) MotionTokens.DEPTH_CORNER_RADIUS.value else 0f }

        val dimAlphaState = transition.animateFloat(
            transitionSpec = {
                if (isGestureLatched) MotionTokens.predictiveBackSpec() else MotionTokens.depthSpec()
            },
            label = "depthDimAlpha",
        ) { state ->
            if (isCardState(state)) {
                if (radiusScale > 0f) MotionTokens.DEPTH_DIM_ALPHA else MotionTokens.DEPTH_DIM_ALPHA_NO_BLUR
            } else {
                0f
            }
        }

        val blurRadiusState = transition.animateDp(
            transitionSpec = {
                if (isGestureLatched) MotionTokens.predictiveBackSpec() else MotionTokens.depthSpec()
            },
            label = "depthBlurRadius",
        ) { state -> if (isBlurState(state)) MotionTokens.DEPTH_BLUR_RADIUS * radiusScale else 0.dp }

        // Raw fraction of the current transition segment, 1:1 with the gesture. It only feeds
        // the corner override below, which ignores it outside gesture-driven segments.
        val gestureProgressState = transition.animateFloat(
            transitionSpec = { MotionTokens.predictiveBackSpec() },
            label = "depthGestureProgress",
        ) { state -> if (state == EnterExitState.PostExit) 1f else 0f }

        // Keep the compositing strategy stable across the whole lifecycle; flipping it mid-transition
        // causes the one-frame flash that 0.9 had explicitly fixed.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.Offscreen
                    val effectiveCornerRadius = when {
                        isGestureLatched &&
                            transition.targetState == EnterExitState.PostExit &&
                            isCardState(transition.targetState) ->
                            MotionTokens.DEPTH_CORNER_RADIUS.value * (1f + MotionTokens.DEPTH_CORNER_GROWTH * gestureProgressState.value)

                        isGestureLatched &&
                            (isCardState(transition.targetState) || isCardState(transition.currentState)) ->
                            MotionTokens.DEPTH_CORNER_RADIUS.value

                        else -> cornerRadiusState.value
                    }
                    val blurPx = blurRadiusState.value.toPx()
                    renderEffect = if (blurPx > 0f) {
                        BlurEffect(blurPx, blurPx, TileMode.Clamp)
                    } else {
                        null
                    }
                    if (effectiveCornerRadius > 0.5f) {
                        shape = RoundedCornerShape(effectiveCornerRadius.dp)
                        clip = true
                    } else if (blurPx > 0f) {
                        shape = RectangleShape
                        clip = true
                    } else {
                        clip = false
                    }
                }
                .background(MaterialTheme.colorScheme.background),
        ) {
            entry.Content()

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = dimAlphaState.value }
                    .background(Color.Black),
            )
        }
    }
