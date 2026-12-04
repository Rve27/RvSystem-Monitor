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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.rve.systemmonitor.ui.theme.LocalBlurEffectEnabled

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
 * like 0.9. The state gate (`PostExit`/`PreEnter`) and the dim/blur/corner values are lifted
 * verbatim from the old `ScreenWrapper`.
 *
 * Root screens ([Route.Main], [Route.Setup]) are exempt so top-level tab switches keep the flat
 * cross-fade and skip the offscreen layer, matching 0.9's `shouldRunDepthEffects` gate. Since
 * `NavEntry.key` is not public, the entry providers mark root entries via [DEPTH_ROOT_METADATA_KEY]
 * in the entry metadata instead.
 */
fun depthLayerNavEntryDecorator(): NavEntryDecorator<NavKey> = NavEntryDecorator { entry ->
    val blurEnabled = LocalBlurEffectEnabled.current
    val scope = LocalNavAnimatedContentScope.current
    val transition = scope.transition

    val isRoot = entry.metadata[DEPTH_ROOT_METADATA_KEY] == true
    val isDepthState: (EnterExitState) -> Boolean = { state ->
        !isRoot && (state == EnterExitState.PostExit || state == EnterExitState.PreEnter)
    }

    val cornerRadius by transition.animateFloat(
        transitionSpec = { MotionTokens.depthCornerSpec() },
        label = "depthCornerRadius",
    ) { state -> if (isDepthState(state)) MotionTokens.DEPTH_CORNER_RADIUS.value else 0f }

    val dimAlpha by transition.animateFloat(
        transitionSpec = { MotionTokens.depthSpec() },
        label = "depthDimAlpha",
    ) { state ->
        if (isDepthState(state)) {
            if (blurEnabled) MotionTokens.DEPTH_DIM_ALPHA else MotionTokens.DEPTH_DIM_ALPHA_NO_BLUR
        } else {
            0f
        }
    }

    val blurRadius by transition.animateDp(
        transitionSpec = { MotionTokens.depthSpec() },
        label = "depthBlurRadius",
    ) { state -> if (isDepthState(state) && blurEnabled) MotionTokens.DEPTH_BLUR_RADIUS else 0.dp }

    // Keep the compositing strategy stable across the whole lifecycle; flipping it mid-transition
    // causes the one-frame flash that 0.9 had explicitly fixed.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                compositingStrategy = CompositingStrategy.Offscreen
                if (cornerRadius > 0.5f) {
                    shape = RoundedCornerShape(cornerRadius.dp)
                    clip = true
                } else {
                    clip = false
                }
            }
            .blur(radius = blurRadius)
            .background(MaterialTheme.colorScheme.background),
    ) {
        entry.Content()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = dimAlpha }
                .background(Color.Black),
        )
    }
}
