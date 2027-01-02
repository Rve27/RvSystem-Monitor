@file:OptIn(ExperimentalMaterial3Api::class)

package com.rve.systemmonitor.ui.components

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.blur.BlurRadiusSpec
import androidx.compose.ui.graphics.blur.BlurStop
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import androidx.compose.ui.util.lerp
import androidx.core.net.toUri
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur as backdropBlur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.rve.systemmonitor.R
import com.rve.systemmonitor.ui.components.haptic.hapticClickable
import com.rve.systemmonitor.ui.components.haptic.rememberHapticOnClick
import com.rve.systemmonitor.ui.icons.ArrowBackiOSRounded
import com.rve.systemmonitor.ui.icons.GithubFilled
import com.rve.systemmonitor.ui.icons.SettingsFilled
import com.rve.systemmonitor.ui.navigation.InteractiveHighlight
import com.rve.systemmonitor.ui.theme.LocalBlurEffectMode
import com.rve.systemmonitor.utils.BlurEffectMode

/** The public source repository, opened from the main app bar. */
private const val SOURCE_CODE_URL = "https://github.com/Rve27/RvSystem-Monitor"

/**
 * A collection of Top App Bars used in the application.
 */
object AppBars {
    /**
     * A simple Top App Bar with a title, subtitle, and actions.
     *
     * @param title The main title to display in the app bar.
     * @param subtitle The subtitle to display below the main title.
     * @param onNavigateToSettings Callback invoked when the settings icon is clicked.
     */
    @Composable
    fun SimpleTopAppBar(title: String, subtitle: String, onNavigateToSettings: () -> Unit) {
        val spatialSpec = MaterialTheme.motionScheme.slowSpatialSpec<IntOffset>()
        val scaleSpec = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
        val motionBlurRadius = 8f * LocalBlurEffectMode.current.radiusScale
        val context = LocalContext.current

        TopAppBar(
            title = {
                Text(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            subtitle = {
                AnimatedContent(
                    targetState = subtitle,
                    transitionSpec = {
                        (
                            slideInHorizontally(animationSpec = spatialSpec) +
                                scaleIn(animationSpec = scaleSpec)
                            ).togetherWith(
                            slideOutHorizontally(animationSpec = spatialSpec) +
                                scaleOut(animationSpec = scaleSpec),
                        )
                    },
                    label = "SubtitleAnimation",
                ) { targetSubtitle ->
                    val blurRadiusState = transition.animateFloat(
                        transitionSpec = { scaleSpec },
                        label = "SubtitleMotionBlur",
                    ) { state ->
                        when (state) {
                            EnterExitState.PreEnter -> motionBlurRadius
                            EnterExitState.Visible -> 0f
                            EnterExitState.PostExit -> motionBlurRadius
                        }
                    }

                    Text(
                        text = targetSubtitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.graphicsLayer {
                            val r = blurRadiusState.value
                            val rx = r.dp.toPx()
                            val ry = (r * 0.25f).dp.toPx()
                            renderEffect = if (rx > 0f && ry > 0f) {
                                BlurEffect(rx, ry, TileMode.Decal)
                            } else {
                                null
                            }
                        },
                    )
                }
            },
            actions = {
                TooltipBox(
                    positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                        TooltipAnchorPosition.Left,
                    ),
                    tooltip = {
                        PlainTooltip {
                            Text(stringResource(R.string.cd_source_code))
                        }
                    },
                    state = rememberTooltipState(),
                ) {
                    IconButton(
                        onClick = rememberHapticOnClick {
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, SOURCE_CODE_URL.toUri()))
                            } catch (e: ActivityNotFoundException) {
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.error_no_browser),
                                    Toast.LENGTH_SHORT,
                                ).show()
                            }
                        },
                    ) {
                        Icon(
                            imageVector = GithubFilled,
                            contentDescription = stringResource(R.string.cd_source_code),
                        )
                    }
                }
                TooltipBox(
                    positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                        TooltipAnchorPosition.Left,
                    ),
                    tooltip = {
                        PlainTooltip {
                            Text(stringResource(R.string.cd_settings))
                        }
                    },
                    state = rememberTooltipState(),
                ) {
                    IconButton(
                        onClick = rememberHapticOnClick(onNavigateToSettings),
                    ) {
                        Icon(
                            imageVector = SettingsFilled,
                            contentDescription = stringResource(R.string.cd_settings),
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
            ),
        )
    }
}

/**
 * Expanded height of [ExitUntilCollapsedMediumTopAppBar], excluding window insets.
 * Matches the Material3 MediumTopAppBar expanded height.
 */
private val ExitUntilCollapsedMediumTopAppBarExpandedHeight = 112.dp

/** Collapsed height of [ExitUntilCollapsedMediumTopAppBar], excluding window insets. */
private val ExitUntilCollapsedMediumTopAppBarCollapsedHeight = 64.dp

/** Smoothstep easing with zero derivative at both ends, for seamless fade falloff. */
private fun smoothstep(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    return x * x * (3f - 2f * x)
}

/**
 * Height over which the dark fade scrim and the progressive top blur both dissolve:
 * from the top of the screen to just below the collapsed app bar's bottom edge, so
 * the scrim and the blur end at exactly the same point.
 */
@Composable
private fun ExitUntilCollapsedMediumTopAppBarFadeHeight(): Dp =
    WindowInsets.systemBars.asPaddingValues().calculateTopPadding() + ExitUntilCollapsedMediumTopAppBarCollapsedHeight + 24.dp

/**
 * Top padding a full-screen scrolling content should reserve so its first item rests
 * below the expanded [ExitUntilCollapsedMediumTopAppBar] while later items scroll
 * underneath it.
 */
@Composable
fun ExitUntilCollapsedMediumTopAppBarTopPadding(): Dp =
    WindowInsets.systemBars.asPaddingValues().calculateTopPadding() + ExitUntilCollapsedMediumTopAppBarExpandedHeight

/**
 * Applies a progressive blur to scrolling content: strongest at the top of the layer and
 * dissolving to sharp at the bottom of the dark fade scrim, so content passing underneath
 * the transparent app bar emerges from blur into focus exactly where the fade ends.
 * The amount follows `LocalBlurEffectMode`.
 */
@Composable
fun Modifier.topProgressiveBlur(): Modifier {
    val blurRadiusScale = LocalBlurEffectMode.current.radiusScale
    if (blurRadiusScale == 0f) return this
    val fadeEnd = ExitUntilCollapsedMediumTopAppBarFadeHeight()
    return this.blur {
        val endFraction = if (size.height > 0.dp) (fadeEnd / size.height).coerceIn(0f, 1f) else 1f
        val maxRadius = 24.dp * blurRadiusScale
        // Sampled smoothstep stops: the blur radius eases out with zero slope where it
        // reaches zero, so there is no visible kink or line where the blur ends.
        blurRadiusSpec = BlurRadiusSpec.verticalGradient(
            stops = buildList {
                add(BlurStop(fraction = 0f, radius = maxRadius))
                for (i in 1..8) {
                    val t = i / 8f
                    add(
                        BlurStop(
                            fraction = endFraction * t,
                            radius = maxRadius * (1f - smoothstep(t)),
                        ),
                    )
                }
                add(BlurStop(fraction = 1f, radius = 0.dp))
            },
        )
    }
}

/**
 * A Medium Top App Bar that adjusts its title padding and navigation icon style based on scroll.
 *
 * The app bar itself is transparent with a dark fade gradient behind it, over scrolling
 * content carrying a progressive top blur (see [topProgressiveBlur]). When blur is
 * disabled (`BlurEffectMode.DISABLED`), the bar falls back to its default solid colors
 * with no scrim, exactly as a plain MediumTopAppBar.
 *
 * @param title The title to display in the app bar.
 * @param onNavigateBack Callback invoked when the navigation (back) icon is clicked.
 * @param scrollBehavior The [TopAppBarScrollBehavior] that dictates how the app bar responds to scrolling.
 * @param backdrop The backdrop recorded from the scrolling content behind the back button,
 * sampled by its liquid glass rendering when blur is enabled.
 */
@Composable
fun ExitUntilCollapsedMediumTopAppBar(
    title: String,
    onNavigateBack: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
    backdrop: Backdrop,
) {
    val collapsedFraction by remember(scrollBehavior) {
        computedStateOf { scrollBehavior.state.collapsedFraction.coerceIn(0f, 1f) }
    }
    val blurEnabled = LocalBlurEffectMode.current != BlurEffectMode.DISABLED
    val fadeColor = MaterialTheme.colorScheme.background
    // Sampled smoothstep alpha: the fade eases out with zero slope where it reaches
    // transparency, so there is no visible kink or line where the scrim ends.
    val fadeBrush = remember(fadeColor) {
        Brush.verticalGradient(
            colorStops = Array(9) { i ->
                val t = i / 8f
                t to fadeColor.copy(alpha = 0.9f * (1f - smoothstep(t)))
            },
        )
    }

    Box {
        if (blurEnabled) {
            // Dark fade behind the transparent app bar, over the progressively blurred
            // scrolling content. The scrim has exactly the same height as the blur's fade
            // zone, so both dissolve to nothing at the same point below the bar. The color
            // tracks the theme background (dark in dark theme, light in light theme) so it
            // stays seamless with the Scaffold container color behind the bar.
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(ExitUntilCollapsedMediumTopAppBarFadeHeight())
                    .background(fadeBrush),
            )
        }

        MediumTopAppBar(
            title = {
                Text(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.layout { measurable, constraints ->
                        val startPx = (6.dp * collapsedFraction).roundToPx()
                        val placeable = measurable.measure(constraints.offset(horizontal = -startPx))
                        layout(
                            width = constraints.constrainWidth(placeable.width + startPx),
                            height = placeable.height,
                        ) {
                            placeable.placeRelative(startPx, 0)
                        }
                    },
                )
            },
            navigationIcon = {
                TooltipBox(
                    positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                        TooltipAnchorPosition.Right,
                    ),
                    tooltip = {
                        PlainTooltip {
                            Text(stringResource(R.string.cd_back))
                        }
                    },
                    state = rememberTooltipState(),
                ) {
                    if (blurEnabled) {
                        LiquidGlassBackButton(
                            onNavigateBack = onNavigateBack,
                            backdrop = backdrop,
                            collapsedFraction = collapsedFraction,
                        )
                    } else {
                        FilledTonalIconButton(
                            onClick = rememberHapticOnClick(onNavigateBack),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = androidx.compose.ui.graphics.lerp(
                                    MaterialTheme.colorScheme.secondaryContainer,
                                    MaterialTheme.colorScheme.primary,
                                    collapsedFraction,
                                ),
                                contentColor = androidx.compose.ui.graphics.lerp(
                                    MaterialTheme.colorScheme.onSecondaryContainer,
                                    MaterialTheme.colorScheme.onPrimary,
                                    collapsedFraction,
                                ),
                            ),
                        ) {
                            Icon(
                                imageVector = ArrowBackiOSRounded,
                                contentDescription = stringResource(R.string.cd_back),
                            )
                        }
                    }
                }
            },
            colors = if (blurEnabled) {
                TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                )
            } else {
                TopAppBarDefaults.topAppBarColors()
            },
            scrollBehavior = scrollBehavior,
        )
    }
}

/**
 * Circular liquid glass back button sampling [backdrop], mirroring `LiquidButton`'s
 * vibrancy/blur/lens effects with an interactive press scale. Used when blur is enabled;
 * the solid filled buttons are the fallback when blur is disabled.
 */
@Composable
private fun LiquidGlassBackButton(
    onNavigateBack: () -> Unit,
    backdrop: Backdrop,
    collapsedFraction: Float,
) {
    val blurRadiusScale = LocalBlurEffectMode.current.radiusScale
    val animationScope = rememberCoroutineScope()
    val collapsedFractionState = rememberUpdatedState(collapsedFraction)
    val interactiveHighlight = remember(animationScope) {
        InteractiveHighlight(
            animationScope = animationScope,
            stateProgress = { collapsedFractionState.value },
        )
    }

    Box(
        Modifier
            .size(40.dp)
            .then(interactiveHighlight.modifier)
            .then(interactiveHighlight.gestureModifier)
            .hapticClickable(
                ripple = false,
                role = Role.Button,
                onClick = onNavigateBack,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .matchParentSize()
                .graphicsLayer {
                    alpha = lerp(0f, 1f, collapsedFraction)
                    val press = interactiveHighlight.pressProgress
                    val scale = lerp(1f, 1f + 4.dp.toPx() / size.height, press)
                    scaleX = scale
                    scaleY = scale
                }
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { CircleShape },
                    effects = {
                        vibrancy()
                        backdropBlur(2.dp.toPx() * blurRadiusScale)
                        lens(
                            refractionHeight = 12.dp.toPx() * blurRadiusScale * collapsedFraction,
                            refractionAmount = 24.dp.toPx() * blurRadiusScale * collapsedFraction,
                            chromaticAberration = true,
                        )
                    },
                    // No drop shadow under the glass button; the edge highlight stays.
                    shadow = { null },
                ),
        )
        Icon(
            imageVector = ArrowBackiOSRounded,
            contentDescription = stringResource(R.string.cd_back),
            tint = MaterialTheme.colorScheme.onSurface,
        )
    }
}
