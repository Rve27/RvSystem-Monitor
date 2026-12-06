package com.rve.systemmonitor.ui.navigation

import androidx.annotation.OptIn
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rve.systemmonitor.R
import com.rve.systemmonitor.ui.components.haptic.hapticClickable
import com.rve.systemmonitor.ui.theme.LocalNavBarBlurEffectEnabled
import com.rve.systemmonitor.ui.theme.LocalNavBarIsFloating
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import top.ltfan.m3x.backdrop.BackdropBlur
import top.ltfan.m3x.backdrop.BackdropFill
import top.ltfan.m3x.backdrop.BackdropLayerHandle
import top.ltfan.m3x.backdrop.BackdropLens
import top.ltfan.m3x.backdrop.BackdropStyle
import top.ltfan.m3x.backdrop.drawBackdrop
import top.ltfan.m3x.backdrop.highlight.Highlight
import top.ltfan.m3x.backdrop.highlight.HighlightDirection
import top.ltfan.m3x.backdrop.highlight.HighlightResponse
import top.ltfan.m3x.backdrop.highlight.highlight
import top.ltfan.m3x.backdrop.styledSurface

object BottomNavBar {
    data class NavItem(val label: String, val iconUnselected: Int, val iconSelected: Int)

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    fun BottomNavigationBar(
        pagerState: PagerState,
        coroutineScope: CoroutineScope,
        backdrop: BackdropLayerHandle,
        modifier: Modifier = Modifier,
    ) {
        val solidBackgroundColor = MaterialTheme.colorScheme.surfaceContainer
        val surfaceTint = if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) {
            Color(0xFFFAFAFA).copy(alpha = 0.4f)
        } else {
            Color(0xFF121212).copy(alpha = 0.4f)
        }
        val glassStyle = remember(surfaceTint) {
            BackdropStyle {
                blur = { BackdropBlur.Uniform(8.dp) }
                vibrancy = { 1.5f }
                lens = {
                    BackdropLens(
                        refractionHeight = 24.dp,
                        refractionAmount = 24.dp,
                        depthEffect = true,
                        chromaticAberration = true,
                    )
                }
                fill = { BackdropFill(surfaceTint) }
                highlight = { Highlight.None }
            }
        }
        val navBarBlurEffectEnabled = LocalNavBarBlurEffectEnabled.current
        val indicatorColor = if (navBarBlurEffectEnabled) {
            if (MaterialTheme.colorScheme.surface.luminance() > 0.5f) {
                Color.White.copy(alpha = 0.5f)
            } else {
                Color.White.copy(alpha = 0.14f)
            }
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        }
        val context = LocalContext.current

        val items = remember(context) {
            listOf(
                NavItem(
                    label = context.getString(R.string.nav_label_home),
                    iconUnselected = R.drawable.home,
                    iconSelected = R.drawable.home_filled,
                ),
                NavItem(
                    label = context.getString(R.string.nav_label_cpu),
                    iconUnselected = R.drawable.memory,
                    iconSelected = R.drawable.memory_filled,
                ),
                NavItem(
                    label = context.getString(R.string.nav_label_memory),
                    iconUnselected = R.drawable.memory_alt,
                    iconSelected = R.drawable.memory_alt_filled,
                ),
                NavItem(
                    label = context.getString(R.string.nav_label_battery),
                    iconUnselected = R.drawable.battery_android_0,
                    iconSelected = R.drawable.battery_android_full,
                ),
            )
        }

        val navBarIsFloating = LocalNavBarIsFloating.current

        if (!navBarIsFloating) {
            androidx.compose.material3.ShortNavigationBar(modifier = modifier) {
                items.forEachIndexed { index, item ->
                    val isSelected = pagerState.currentPage == index
                    androidx.compose.material3.ShortNavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        },
                        icon = {
                            Icon(
                                painter = painterResource(if (isSelected) item.iconSelected else item.iconUnselected),
                                contentDescription = item.label,
                            )
                        },
                        label = {
                            Text(text = item.label)
                        },
                    )
                }
            }
            return
        }

        val barShape = CircleShape

        Box(
            modifier = modifier
                .clip(barShape)
                .then(
                    if (navBarBlurEffectEnabled) {
                        Modifier.drawBackdrop(
                            backdrop = backdrop.backdrop,
                            shape = { barShape },
                            render = {
                                styledSurface(glassStyle)
                                // Fixed-color rim; avoids the expensive environment reflection path.
                                highlight(
                                    Highlight.Contour(
                                        width = 1.360.dp,
                                        colorGain = .494f,
                                        direction = HighlightDirection.Incidence(
                                            angle = 45f,
                                            mode = HighlightDirection.Mode.Double,
                                            strength = HighlightResponse(0f, 1f),
                                            widthScale = HighlightResponse(1f, 1f),
                                        ),
                                    ),
                                    blendMode = BlendMode.Plus,
                                )
                            },
                        )
                    } else {
                        Modifier.background(solidBackgroundColor)
                    },
                ),
        ) {
            Box(
                modifier = Modifier.padding(4.dp),
            ) {
                Box(modifier = Modifier.matchParentSize()) {
                    val spacing = 6.dp

                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .layout { measurable, constraints ->
                                val spacingPx = spacing.toPx()
                                val itemWidthPx = ((constraints.maxWidth - spacingPx * (items.size - 1)) / items.size)
                                    .roundToInt()
                                    .coerceAtLeast(0)
                                val placeable = measurable.measure(
                                    constraints.copy(
                                        minWidth = itemWidthPx,
                                        maxWidth = itemWidthPx,
                                    ),
                                )
                                layout(placeable.width, placeable.height) {
                                    placeable.placeRelative(0, 0)
                                }
                            }
                            .graphicsLayer {
                                val spacingPx = spacing.toPx()
                                val offset = pagerState.currentPage + pagerState.currentPageOffsetFraction
                                translationX = offset * (size.width + spacingPx)
                            }
                            .clip(CircleShape)
                            .background(indicatorColor),
                    )
                }

                var lastTargetIndex by remember { mutableIntStateOf(pagerState.currentPage) }

                SideEffect(pagerState.currentPage) {
                    if (!pagerState.isScrollInProgress) {
                        lastTargetIndex = pagerState.currentPage
                    }
                }

                Row(
                    modifier = Modifier.pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragEnd = { lastTargetIndex = pagerState.currentPage },
                            onDragCancel = { lastTargetIndex = pagerState.currentPage },
                            onHorizontalDrag = { change, _ ->
                                val x = change.position.x
                                val targetIndex = (x / (size.width.toFloat() / items.size)).toInt().coerceIn(0, items.size - 1)
                                if (targetIndex != lastTargetIndex) {
                                    lastTargetIndex = targetIndex
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(targetIndex)
                                    }
                                }
                            },
                        )
                    },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items.forEachIndexed { index, item ->
                        val isSelected = pagerState.currentPage == index

                        BottomNavItem(
                            item = item,
                            isSelected = isSelected,
                            onClick = {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(index)
                                }
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun BottomNavItem(item: NavItem, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
        val navBarBlurEffectEnabled = LocalNavBarBlurEffectEnabled.current

        val contentColor by animateColorAsState(
            targetValue = if (isSelected) {
                if (navBarBlurEffectEnabled) {
                    if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) Color.White else Color.Black
                } else {
                    MaterialTheme.colorScheme.onSecondaryContainer
                }
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            label = "ContentColorAnimation",
            animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        )

        Box(
            modifier = modifier.hapticClickable(onClick = onClick, ripple = false),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 6.5.dp),
            ) {
                Crossfade(
                    targetState = isSelected,
                    animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
                    label = "Icon Crossfade Animation",
                ) {
                    Icon(
                        painter = painterResource(if (it) item.iconSelected else item.iconUnselected),
                        contentDescription = item.label,
                        tint = contentColor,
                        modifier = Modifier.size(28.dp),
                    )
                }

                Spacer(Modifier.height(1.dp))

                Text(
                    text = item.label,
                    color = contentColor,
                    maxLines = 1,
                    softWrap = false,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.5.sp),
                )
            }
        }
    }
}
