package com.rve.systemmonitor.ui.navigation

import androidx.annotation.OptIn
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.kyant.shapes.Capsule
import com.rve.systemmonitor.R
import com.rve.systemmonitor.ui.components.haptic.hapticClickable
import com.rve.systemmonitor.ui.icons.BatteryAndroid0Rounded
import com.rve.systemmonitor.ui.icons.BatteryAndroidFullRounded
import com.rve.systemmonitor.ui.icons.HomeFilled
import com.rve.systemmonitor.ui.icons.HomeRounded
import com.rve.systemmonitor.ui.icons.MemoryAltFilled
import com.rve.systemmonitor.ui.icons.MemoryAltRounded
import com.rve.systemmonitor.ui.icons.MemoryFilled
import com.rve.systemmonitor.ui.icons.MemoryRounded
import com.rve.systemmonitor.ui.theme.LocalNavBarBlurEffectEnabled
import com.rve.systemmonitor.ui.theme.LocalNavBarIsFloating
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.math.PI
import kotlin.math.sin

// Ported from Kyant0/AndroidLiquidGlass (kmp branch), catalog/components/LiquidBottomTabs.kt
internal val LocalLiquidBottomTabScale =
    staticCompositionLocalOf { { 1f } }

private fun tabShrinkWidth(progress: Float, tabsCount: Int): Float {
    val shrink = abs(sin(progress * PI.toFloat()))
    return lerp(1f / tabsCount, 0.55f / tabsCount, shrink)
}

@Composable
fun RowScope.LiquidBottomTab(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val scale = LocalLiquidBottomTabScale.current
    Column(
        modifier
            .clip(Capsule())
            .hapticClickable(
                ripple = false,
                role = Role.Tab,
                onClick = onClick,
            )
            .fillMaxHeight()
            .weight(1f)
            .graphicsLayer {
                val scale = scale()
                scaleX = scale
                scaleY = scale
            },
        verticalArrangement = Arrangement.spacedBy(2f.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content,
    )
}

@Composable
fun LiquidBottomTabs(
    selectedTabIndex: () -> Int,
    pagerProgress: () -> Float,
    onTabSelected: (index: Int) -> Unit,
    backdrop: Backdrop,
    tabsCount: Int,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val isLightTheme = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val accentColor = MaterialTheme.colorScheme.primary
    val containerColor =
        if (isLightTheme) Color(0xFFFAFAFA).copy(0.4f)
        else Color(0xFF121212).copy(0.4f)

    val tabsBackdrop = rememberLayerBackdrop()

    BoxWithConstraints(
        modifier,
        contentAlignment = Alignment.CenterStart,
    ) {
        val density = LocalDensity.current
        val tabWidth = with(density) {
            (constraints.maxWidth.toFloat() - 8f.dp.toPx()) / tabsCount
        }

        val offsetAnimation = remember { Animatable(0f) }
        val panelOffset by remember(density) {
            derivedStateOf {
                val fraction = (offsetAnimation.value / constraints.maxWidth).fastCoerceIn(-1f, 1f)
                with(density) {
                    4f.dp.toPx() * fraction.sign * EaseOut.transform(abs(fraction))
                }
            }
        }

        val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
        val animationScope = rememberCoroutineScope()
        var isPillDragging by remember { mutableStateOf(false) }
        var currentIndex by remember(selectedTabIndex) {
            mutableIntStateOf(selectedTabIndex())
        }
        val dampedDragAnimation = remember(animationScope) {
            DampedDragAnimation(
                animationScope = animationScope,
                initialValue = selectedTabIndex().toFloat(),
                valueRange = 0f..(tabsCount - 1).toFloat(),
                visibilityThreshold = 0.001f,
                initialScale = 1f,
                pressedScale = 78f / 56f,
                onDragStarted = {
                    isPillDragging = true
                },
                onDragStopped = {
                    isPillDragging = false
                    val targetIndex = targetValue.fastRoundToInt().fastCoerceIn(0, tabsCount - 1)
                    currentIndex = targetIndex
                    animateToValue(targetIndex.toFloat())
                    animationScope.launch {
                        offsetAnimation.animateTo(
                            0f,
                            spring(1f, 300f, 0.5f),
                        )
                    }
                },
                onDrag = { _, dragAmount ->
                    updateValue(
                        (targetValue + dragAmount.x / tabWidth * if (isLtr) 1f else -1f)
                            .fastCoerceIn(0f, (tabsCount - 1).toFloat()),
                    )
                    animationScope.launch {
                        offsetAnimation.snapTo(offsetAnimation.value + dragAmount.x)
                    }
                },
            )
        }
        val indicatorProgress: () -> Float = {
            if (isPillDragging) dampedDragAnimation.value else pagerProgress()
        }
        LaunchedEffect(selectedTabIndex) {
            snapshotFlow { selectedTabIndex() }
                .collectLatest { index ->
                    currentIndex = index
                }
        }
        LaunchedEffect(dampedDragAnimation) {
            snapshotFlow { currentIndex }
                .drop(1)
                .collectLatest { index ->
                    dampedDragAnimation.animateToValue(index.toFloat())
                    onTabSelected(index)
                }
        }

        val interactiveHighlight = remember(animationScope) {
            InteractiveHighlight(
                animationScope = animationScope,
                progress = {
                    val progress = indicatorProgress()
                    abs(sin(progress * PI.toFloat()))
                },
                position = { size, _ ->
                    val progress = indicatorProgress()
                    Offset(
                        if (isLtr) (progress + 0.5f) * tabWidth + panelOffset
                        else size.width - (progress + 0.5f) * tabWidth + panelOffset,
                        size.height / 2f,
                    )
                },
            )
        }

        Row(
            Modifier
                .graphicsLayer {
                    translationX = panelOffset
                }
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { Capsule() },
                    effects = {
                        colorControls(saturation = 1.5f)
                        blur(8f.dp.toPx())
                        lens(
                            refractionHeight = 24f.dp.toPx(),
                            refractionAmount = 24f.dp.toPx(),
                            depthEffect = true,
                            chromaticAberration = true,
                        )
                    },
                    layerBlock = {
                        val progress = dampedDragAnimation.pressProgress
                        val scale = lerp(1f, 1f + 16f.dp.toPx() / size.width, progress)
                        scaleX = scale
                        scaleY = scale
                    },
                    onDrawSurface = { drawRect(containerColor) },
                )
                .then(interactiveHighlight.modifier)
                .height(64f.dp)
                .fillMaxWidth()
                .padding(4f.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )

        CompositionLocalProvider(
            LocalLiquidBottomTabScale provides {
                lerp(1f, 1.2f, dampedDragAnimation.pressProgress)
            },
        ) {
            Box(
                Modifier
                    .clearAndSetSemantics {}
                    .alpha(0f)
                    .layerBackdrop(tabsBackdrop)
                    .graphicsLayer {
                        translationX = panelOffset
                    }
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { Capsule() },
                        effects = {
                            val progress = dampedDragAnimation.pressProgress
                            colorControls(saturation = 1.5f)
                            blur(8f.dp.toPx())
                            lens(
                                refractionHeight = 24f.dp.toPx() * progress,
                                refractionAmount = 24f.dp.toPx() * progress,
                                depthEffect = true,
                                chromaticAberration = true,
                            )
                        },
                        highlight = {
                            val progress = dampedDragAnimation.pressProgress
                            Highlight.Default.copy(alpha = progress)
                        },
                        onDrawSurface = { drawRect(containerColor) },
                    )
                    .then(interactiveHighlight.modifier)
                    .height(56f.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 4f.dp),
            ) {
                Row(
                    Modifier.matchParentSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    content = content,
                )
                Row(
                    Modifier
                        .matchParentSize()
                        .graphicsLayer {
                            alpha = dampedDragAnimation.pressProgress
                        }
                        .graphicsLayer(colorFilter = ColorFilter.tint(accentColor)),
                    verticalAlignment = Alignment.CenterVertically,
                    content = content,
                )
            }
        }

        Box(
            Modifier
                .padding(horizontal = 4f.dp)
                .graphicsLayer {
                    val progress = indicatorProgress()
                    translationX =
                        if (isLtr) progress * tabWidth + panelOffset
                        else size.width - (progress + 1f) * tabWidth + panelOffset
                }
                .then(interactiveHighlight.gestureModifier)
                .then(dampedDragAnimation.modifier)
                .drawBackdrop(
                    backdrop = rememberCombinedBackdrop(backdrop, tabsBackdrop),
                    shape = { Capsule() },
                    effects = {
                        val progress = dampedDragAnimation.pressProgress
                        lens(
                            10f.dp.toPx() * progress,
                            14f.dp.toPx() * progress,
                            chromaticAberration = true,
                        )
                    },
                    highlight = {
                        val progress = dampedDragAnimation.pressProgress
                        Highlight.Default.copy(alpha = progress)
                    },
                    shadow = {
                        val progress = dampedDragAnimation.pressProgress
                        Shadow(alpha = progress)
                    },
                    innerShadow = {
                        val progress = dampedDragAnimation.pressProgress
                        InnerShadow(
                            radius = 8f.dp * progress,
                            alpha = progress,
                        )
                    },
                    layerBlock = {
                        scaleX = dampedDragAnimation.scaleX
                        scaleY = dampedDragAnimation.scaleY
                        val velocity = dampedDragAnimation.velocity / 10f
                        scaleX /= 1f - (velocity * 0.75f).fastCoerceIn(-0.2f, 0.2f)
                        scaleY *= 1f - (velocity * 0.25f).fastCoerceIn(-0.2f, 0.2f)
                    },
                    onDrawSurface = {
                        val progress = dampedDragAnimation.pressProgress
                        drawRect(
                            if (isLightTheme) Color.Black.copy(0.1f)
                            else Color.White.copy(0.1f),
                            alpha = 1f - progress,
                        )
                        drawRect(Color.Black.copy(alpha = 0.03f * progress))
                    },
                )
                .height(56f.dp)
                .fillMaxWidth(
                    tabShrinkWidth(indicatorProgress(), tabsCount),
                ),
        )
    }
}

object BottomNavBar {
    data class NavItem(val label: String, val iconUnselected: ImageVector, val iconSelected: ImageVector)

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    fun BottomNavigationBar(
        selectedTabIndex: () -> Int,
        pagerProgress: () -> Float = { selectedTabIndex().toFloat() },
        onTabSelected: (Int) -> Unit,
        backdrop: Backdrop,
        modifier: Modifier = Modifier,
    ) {
        val navBarIsFloating = LocalNavBarIsFloating.current
        val navBarBlurEffectEnabled = LocalNavBarBlurEffectEnabled.current
        val context = LocalContext.current

        val items = remember(context) {
            listOf(
                NavItem(
                    label = context.getString(R.string.nav_label_home),
                    iconUnselected = HomeRounded,
                    iconSelected = HomeFilled,
                ),
                NavItem(
                    label = context.getString(R.string.nav_label_cpu),
                    iconUnselected = MemoryRounded,
                    iconSelected = MemoryFilled,
                ),
                NavItem(
                    label = context.getString(R.string.nav_label_memory),
                    iconUnselected = MemoryAltRounded,
                    iconSelected = MemoryAltFilled,
                ),
                NavItem(
                    label = context.getString(R.string.nav_label_battery),
                    iconUnselected = BatteryAndroid0Rounded,
                    iconSelected = BatteryAndroidFullRounded,
                ),
            )
        }

        if (!navBarIsFloating) {
            ShortNavigationBar(modifier = modifier) {
                items.forEachIndexed { index, item ->
                    val isSelected = selectedTabIndex() == index
                    ShortNavigationBarItem(
                        selected = isSelected,
                        onClick = { onTabSelected(index) },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) item.iconSelected else item.iconUnselected,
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

        if (!navBarBlurEffectEnabled) {
            SolidFloatingNavigationBar(
                items = items,
                selectedTabIndex = selectedTabIndex,
                pagerProgress = pagerProgress,
                onTabSelected = onTabSelected,
                modifier = modifier,
            )
            return
        }

        LiquidBottomTabs(
            selectedTabIndex = selectedTabIndex,
            pagerProgress = pagerProgress,
            onTabSelected = onTabSelected,
            backdrop = backdrop,
            tabsCount = items.size,
            modifier = modifier,
        ) {
            items.forEachIndexed { index, item ->
                LiquidBottomTab(
                    onClick = { onTabSelected(index) },
                ) {
                    NavItemContent(item = item, isSelected = selectedTabIndex() == index)
                }
            }
        }
    }

    @Composable
    private fun SolidFloatingNavigationBar(
        items: List<NavItem>,
        selectedTabIndex: () -> Int,
        pagerProgress: () -> Float,
        onTabSelected: (Int) -> Unit,
        modifier: Modifier = Modifier,
    ) {
        val solidBackgroundColor = MaterialTheme.colorScheme.surfaceContainer
        val indicatorColor = MaterialTheme.colorScheme.secondaryContainer
        val barShape = CircleShape

        Box(
            modifier = modifier
                .clip(barShape)
                .background(solidBackgroundColor),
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
                                val offset = pagerProgress()
                                translationX = offset * (size.width + spacingPx)
                            }
                            .clip(CircleShape)
                            .background(indicatorColor),
                    )
                }

                var lastTargetIndex by remember { mutableIntStateOf(selectedTabIndex()) }

                SideEffect(selectedTabIndex()) {
                    lastTargetIndex = selectedTabIndex()
                }

                Row(
                    modifier = Modifier.pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragEnd = { lastTargetIndex = selectedTabIndex() },
                            onDragCancel = { lastTargetIndex = selectedTabIndex() },
                            onHorizontalDrag = { change, _ ->
                                val x = change.position.x
                                val targetIndex = (x / (size.width.toFloat() / items.size)).toInt().coerceIn(0, items.size - 1)
                                if (targetIndex != lastTargetIndex) {
                                    lastTargetIndex = targetIndex
                                    onTabSelected(targetIndex)
                                }
                            },
                        )
                    },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items.forEachIndexed { index, item ->
                        val isSelected = selectedTabIndex() == index

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .hapticClickable(onClick = { onTabSelected(index) }, ripple = false),
                            contentAlignment = Alignment.Center,
                        ) {
                            NavItemContent(item = item, isSelected = isSelected)
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun NavItemContent(item: NavItem, isSelected: Boolean, modifier: Modifier = Modifier) {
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

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = modifier.padding(vertical = 6.5.dp),
        ) {
            Crossfade(
                targetState = isSelected,
                animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
                label = "Icon Crossfade Animation",
            ) {
                Icon(
                    imageVector = if (it) item.iconSelected else item.iconUnselected,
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
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.5.sp),
            )
        }
    }
}
