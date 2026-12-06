@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.rve.systemmonitor.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.rve.systemmonitor.R
import com.rve.systemmonitor.ui.components.haptic.rememberHapticOnClick
import com.rve.systemmonitor.ui.theme.LocalBlurEffectMode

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
                            Text(stringResource(R.string.cd_settings))
                        }
                    },
                    state = rememberTooltipState(),
                ) {
                    IconButton(
                        onClick = rememberHapticOnClick(onNavigateToSettings),
                    ) {
                        Icon(
                            painterResource(R.drawable.settings_filled),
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
 * A Medium Top App Bar that adjusts its title padding and navigation icon style based on scroll.
 *
 * @param title The title to display in the app bar.
 * @param onNavigateBack Callback invoked when the navigation (back) icon is clicked.
 * @param scrollBehavior The [TopAppBarScrollBehavior] that dictates how the app bar responds to scrolling.
 */
@Composable
fun ExitUntilCollapsedMediumTopAppBar(title: String, onNavigateBack: () -> Unit, scrollBehavior: TopAppBarScrollBehavior) {
    val isCollapsed by remember(scrollBehavior) {
        computedStateOf { scrollBehavior.state.collapsedFraction > 0.5f }
    }

    MediumTopAppBar(
        title = {
            val titleStartPadding = animateDpAsState(
                targetValue = if (isCollapsed) 6.dp else 0.dp,
                animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                label = "titleStartPadding",
            )
            Text(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.layout { measurable, constraints ->
                    val startPx = titleStartPadding.value.coerceAtLeast(0.dp).roundToPx()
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
                Crossfade(
                    targetState = isCollapsed,
                    animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                ) { scrolled ->
                    if (scrolled) {
                        FilledIconButton(
                            onClick = rememberHapticOnClick(onNavigateBack),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.arrow_back_ios_new),
                                contentDescription = stringResource(R.string.cd_back),
                            )
                        }
                    } else {
                        FilledTonalIconButton(
                            onClick = rememberHapticOnClick(onNavigateBack),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.arrow_back_ios_new),
                                contentDescription = stringResource(R.string.cd_back),
                            )
                        }
                    }
                }
            }
        },
        scrollBehavior = scrollBehavior,
    )
}
