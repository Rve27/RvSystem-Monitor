package com.rve.systemmonitor.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rve.systemmonitor.R
import com.rve.systemmonitor.ui.components.ExitUntilCollapsedMediumTopAppBar
import com.rve.systemmonitor.ui.components.SectionHeader
import com.rve.systemmonitor.ui.components.haptic.hapticClickable
import com.rve.systemmonitor.ui.components.haptic.rememberHapticOnClick
import com.rve.systemmonitor.ui.components.shape.LShape
import com.rve.systemmonitor.ui.components.topProgressiveBlur
import com.rve.systemmonitor.ui.theme.LocalBlurEffectMode
import com.rve.systemmonitor.ui.viewmodel.SettingsViewModel
import com.rve.systemmonitor.utils.BlurEffectMode
import com.rve.systemmonitor.utils.ThemeMode
import com.rve.systemmonitor.utils.VibrationIntensity
import kotlinx.coroutines.launch

@Composable
fun AppearanceSettingsScreen(viewModel: SettingsViewModel = hiltViewModel(), onNavigateBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val currentTheme by viewModel.themeMode.collectAsStateWithLifecycle()
    val amoledMode by viewModel.amoledMode.collectAsStateWithLifecycle()
    val blurEffectMode by viewModel.blurEffectMode.collectAsStateWithLifecycle()
    val navBarBlurEffectEnabled by viewModel.navBarBlurEffectEnabled.collectAsStateWithLifecycle()
    val navBarIsFloating by viewModel.navBarIsFloating.collectAsStateWithLifecycle()
    val hapticEnabled by viewModel.hapticFeedbackEnabled.collectAsStateWithLifecycle()
    val vibrationIntensity by viewModel.vibrationIntensity.collectAsStateWithLifecycle()

    val darkTheme = when (currentTheme) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            ExitUntilCollapsedMediumTopAppBar(
                title = stringResource(R.string.title_appearance),
                onNavigateBack = onNavigateBack,
                scrollBehavior = scrollBehavior,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().topProgressiveBlur(),
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + 16.dp,
                bottom = innerPadding.calculateBottomPadding() + 16.dp,
                start = 16.dp,
                end = 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            item(key = "appearance_hero", contentType = "hero") {
                AppearanceHero(
                    hapticEnabled = hapticEnabled,
                    vibrationIntensity = vibrationIntensity,
                    currentTheme = currentTheme,
                    amoledMode = amoledMode,
                )
            }
            item(key = "visual_style", contentType = "settings_section") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SectionHeader(title = stringResource(R.string.label_visual_style))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 8.dp, bottomEnd = 8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 20.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.brightness_medium_filled),
                                            contentDescription = stringResource(R.string.cd_theme_icon),
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = stringResource(R.string.settings_app_theme),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = stringResource(R.string.settings_app_theme_description),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }

                                val themeOptions = listOf(
                                    ThemeMode.LIGHT to R.string.theme_light,
                                    ThemeMode.SYSTEM to R.string.theme_system,
                                    ThemeMode.DARK to R.string.theme_dark,
                                )

                                SingleChoiceSegmentedButtonRow(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp),
                                ) {
                                    themeOptions.forEachIndexed { index, (mode, labelRes) ->
                                        SegmentedButton(
                                            shape = SegmentedButtonDefaults.itemShape(
                                                index = index,
                                                count = themeOptions.size,
                                            ),
                                            onClick = rememberHapticOnClick { viewModel.setThemeMode(mode) },
                                            selected = currentTheme == mode,
                                        ) {
                                            Text(
                                                text = stringResource(labelRes),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (currentTheme == mode) FontWeight.Bold else FontWeight.Normal,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .hapticClickable(enabled = darkTheme) { viewModel.setAmoledMode(!amoledMode) }
                                    .padding(horizontal = 20.dp, vertical = 20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (darkTheme) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.38f),
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.night_mode_filled),
                                            contentDescription = stringResource(R.string.cd_amoled_icon),
                                            tint = if (darkTheme) MaterialTheme.colorScheme.onPrimary
                                            else MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.38f),
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = stringResource(R.string.settings_amoled_mode),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (darkTheme) MaterialTheme.colorScheme.onSurface
                                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                                        )
                                        Text(
                                            text = if (darkTheme) stringResource(R.string.settings_amoled_description_enabled)
                                            else stringResource(R.string.settings_amoled_description_disabled),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (darkTheme) MaterialTheme.colorScheme.onSurfaceVariant
                                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                                        )
                                    }
                                }

                                Switch(
                                    enabled = darkTheme,
                                    checked = amoledMode && darkTheme,
                                    onCheckedChange = { viewModel.setAmoledMode(it) },
                                    colors = SwitchDefaults.colors(
                                        checkedIconColor = MaterialTheme.colorScheme.primary,
                                    ),
                                    thumbContent = {
                                        Crossfade(
                                            targetState = amoledMode && darkTheme,
                                            animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
                                            label = "Amoled Switch Icon",
                                        ) { enabled ->
                                            Icon(
                                                painter = painterResource(
                                                    if (enabled) R.drawable.check_rounded else R.drawable.close_rounded,
                                                ),
                                                contentDescription = null,
                                                modifier = Modifier.size(SwitchDefaults.IconSize),
                                            )
                                        }
                                    },
                                )
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.lens_blur),
                                            contentDescription = stringResource(R.string.settings_blur_effect),
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = stringResource(R.string.settings_blur_effect),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = stringResource(R.string.settings_blur_description),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }

                                val blurOptions = listOf(
                                    BlurEffectMode.ENABLED to R.string.blur_effect_enabled,
                                    BlurEffectMode.DISABLED to R.string.blur_effect_disabled,
                                    BlurEffectMode.REDUCED to R.string.blur_effect_reduced,
                                )

                                SingleChoiceSegmentedButtonRow(
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    blurOptions.forEachIndexed { index, (mode, labelRes) ->
                                        SegmentedButton(
                                            shape = SegmentedButtonDefaults.itemShape(
                                                index = index,
                                                count = blurOptions.size,
                                            ),
                                            onClick = rememberHapticOnClick { viewModel.setBlurEffectMode(mode) },
                                            selected = blurEffectMode == mode,
                                        ) {
                                            Text(
                                                text = stringResource(labelRes),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (blurEffectMode == mode) FontWeight.Bold else FontWeight.Normal,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 24.dp, bottomEnd = 24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .hapticClickable { viewModel.setHapticFeedbackEnabled(!hapticEnabled) }
                                        .padding(horizontal = 20.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(MaterialTheme.colorScheme.primary),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                painter = painterResource(R.drawable.mobile_vibrate_filled),
                                                contentDescription = stringResource(R.string.cd_haptic_icon),
                                                tint = MaterialTheme.colorScheme.onSecondary,
                                            )
                                        }

                                        Column {
                                            Text(
                                                text = stringResource(R.string.settings_haptic_feedback),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            Text(
                                                text = stringResource(R.string.settings_haptic_description),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }

                                    Switch(
                                        checked = hapticEnabled,
                                        onCheckedChange = { viewModel.setHapticFeedbackEnabled(it) },
                                        colors = SwitchDefaults.colors(
                                            checkedIconColor = MaterialTheme.colorScheme.primary,
                                        ),
                                        thumbContent = {
                                            Crossfade(
                                                targetState = hapticEnabled,
                                                animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
                                                label = "Haptic Switch Icon",
                                            ) { enabled ->
                                                Icon(
                                                    painter = painterResource(
                                                        if (enabled) R.drawable.check_rounded else R.drawable.close_rounded,
                                                    ),
                                                    contentDescription = null,
                                                    modifier = Modifier.size(SwitchDefaults.IconSize),
                                                )
                                            }
                                        },
                                    )
                                }

                                AnimatedVisibility(
                                    visible = hapticEnabled,
                                    enter = expandVertically(
                                        animationSpec = MaterialTheme.motionScheme.slowSpatialSpec(),
                                    ) + fadeIn(
                                        animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
                                    ),
                                    exit = shrinkVertically(
                                        animationSpec = MaterialTheme.motionScheme.slowSpatialSpec(),
                                    ) + fadeOut(
                                        animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
                                    ),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 8.dp, top = 8.dp),
                                    ) {
                                        Text(
                                            text = stringResource(R.string.settings_vibration_intensity),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(bottom = 8.dp),
                                        )

                                        val intensityOptions = listOf(
                                            VibrationIntensity.LIGHT to R.string.vibration_light,
                                            VibrationIntensity.MEDIUM to R.string.vibration_medium,
                                            VibrationIntensity.STRONG to R.string.vibration_strong,
                                        )

                                        SingleChoiceSegmentedButtonRow(
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            intensityOptions.forEachIndexed { index, (intensity, labelRes) ->
                                                SegmentedButton(
                                                    shape = SegmentedButtonDefaults.itemShape(
                                                        index = index,
                                                        count = intensityOptions.size,
                                                    ),
                                                    onClick = rememberHapticOnClick {
                                                        viewModel.setVibrationIntensity(
                                                            intensity,
                                                        )
                                                    },
                                                    selected = vibrationIntensity == intensity,
                                                ) {
                                                    Text(
                                                        text = stringResource(labelRes),
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = if (vibrationIntensity ==
                                                            intensity
                                                        ) FontWeight.Bold else FontWeight.Normal,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item(key = "navigation_bar_style", contentType = "settings_section") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SectionHeader(title = stringResource(R.string.settings_category_navigation_bar))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 8.dp, bottomEnd = 8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .hapticClickable { viewModel.setNavBarBlurEffectEnabled(!navBarBlurEffectEnabled) }
                                    .padding(horizontal = 20.dp, vertical = 20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.lens_blur),
                                            contentDescription = stringResource(R.string.settings_nav_bar_blur_effect),
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = stringResource(R.string.settings_nav_bar_blur_effect),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = stringResource(R.string.settings_nav_bar_blur_description),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }

                                Switch(
                                    checked = navBarBlurEffectEnabled,
                                    onCheckedChange = { viewModel.setNavBarBlurEffectEnabled(it) },
                                    colors = SwitchDefaults.colors(
                                        checkedIconColor = MaterialTheme.colorScheme.primary,
                                    ),
                                    thumbContent = {
                                        Crossfade(
                                            targetState = navBarBlurEffectEnabled,
                                            animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
                                            label = "NavBar Blur Switch Icon",
                                        ) { enabled ->
                                            Icon(
                                                painter = painterResource(
                                                    if (enabled) R.drawable.check_rounded else R.drawable.close_rounded,
                                                ),
                                                contentDescription = null,
                                                modifier = Modifier.size(SwitchDefaults.IconSize),
                                            )
                                        }
                                    },
                                )
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 24.dp, bottomEnd = 24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                                    .copy(alpha = if (navBarBlurEffectEnabled) 0.3f else 0.7f),
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(
                                        if (!navBarBlurEffectEnabled) {
                                            Modifier.hapticClickable { viewModel.setNavBarIsFloating(!navBarIsFloating) }
                                        } else {
                                            Modifier
                                        },
                                    )
                                    .padding(horizontal = 20.dp, vertical = 20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (navBarBlurEffectEnabled) {
                                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                                                } else {
                                                    MaterialTheme.colorScheme.primary
                                                },
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.bottom_navigation),
                                            contentDescription = stringResource(R.string.settings_nav_bar_floating),
                                            tint = if (navBarBlurEffectEnabled) {
                                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                                            } else {
                                                MaterialTheme.colorScheme.onPrimary
                                            },
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = stringResource(R.string.settings_nav_bar_floating),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (navBarBlurEffectEnabled) {
                                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                        )
                                        Text(
                                            text = stringResource(R.string.settings_nav_bar_floating_description),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (navBarBlurEffectEnabled) {
                                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                        )
                                    }
                                }

                                Switch(
                                    checked = navBarIsFloating,
                                    onCheckedChange = { viewModel.setNavBarIsFloating(it) },
                                    enabled = !navBarBlurEffectEnabled,
                                    colors = SwitchDefaults.colors(
                                        checkedIconColor = MaterialTheme.colorScheme.primary,
                                    ),
                                    thumbContent = {
                                        Crossfade(
                                            targetState = navBarIsFloating,
                                            animationSpec = MaterialTheme.motionScheme.slowEffectsSpec(),
                                            label = "NavBar Floating Switch Icon",
                                        ) { enabled ->
                                            Icon(
                                                painter = painterResource(
                                                    if (enabled) R.drawable.check_rounded else R.drawable.close_rounded,
                                                ),
                                                contentDescription = null,
                                                modifier = Modifier.size(SwitchDefaults.IconSize),
                                            )
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private val ShimmerColors = listOf(
    Color.White.copy(alpha = 0.0f),
    Color.White.copy(alpha = 0.3f),
    Color.White.copy(alpha = 0.0f),
)

fun Modifier.shimmerEffect(): Modifier = this then ShimmerElement

private data object ShimmerElement : ModifierNodeElement<ShimmerNode>() {
    override fun create() = ShimmerNode()
    override fun update(node: ShimmerNode) {}
}

private class ShimmerNode :
    Modifier.Node(),
    DrawModifierNode {
    private val translateAnim = Animatable(0f)

    override fun onAttach() {
        coroutineScope.launch {
            translateAnim.snapTo(0f)
            translateAnim.animateTo(
                targetValue = 1000f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1200, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
            )
        }
    }

    override fun ContentDrawScope.draw() {
        val offset = translateAnim.value
        val brush = Brush.linearGradient(
            colors = ShimmerColors,
            start = Offset.Zero,
            end = Offset(x = offset, y = offset),
        )
        drawRect(brush = brush)
        drawContent()
    }
}

@Composable
private fun AppearanceHero(hapticEnabled: Boolean, vibrationIntensity: VibrationIntensity, currentTheme: ThemeMode, amoledMode: Boolean) {
    val isDark = when (currentTheme) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val iconRes = remember(isDark, amoledMode) {
        if (isDark) {
            if (amoledMode) R.drawable.night_mode_filled else R.drawable.dark_mode
        } else {
            R.drawable.light_mode
        }
    }

    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(hapticEnabled, vibrationIntensity) {
        if (hapticEnabled) {
            val amplitude = when (vibrationIntensity) {
                VibrationIntensity.LIGHT -> 2f
                VibrationIntensity.MEDIUM -> 4f
                VibrationIntensity.STRONG -> 8f
            }
            val duration = when (vibrationIntensity) {
                VibrationIntensity.LIGHT -> 40
                VibrationIntensity.MEDIUM -> 30
                VibrationIntensity.STRONG -> 20
            }

            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = duration * 8
                    amplitude at duration using FastOutSlowInEasing
                    amplitude at duration * 2 using FastOutSlowInEasing
                    amplitude at duration * 3 using FastOutSlowInEasing
                    amplitude at duration * 4 using FastOutSlowInEasing
                    amplitude at duration * 5 using FastOutSlowInEasing
                    amplitude at duration * 6 using FastOutSlowInEasing
                    amplitude at duration * 7 using FastOutSlowInEasing
                    0f at duration * 8 using FastOutSlowInEasing
                },
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp),
    ) {
        Card(
            modifier = Modifier
                .fillMaxSize(),
            shape = LShape(cornerRadius = 32.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.30f),
                                    Color.Transparent,
                                ),
                            ),
                        ),
                )

                Icon(
                    painter = painterResource(R.drawable.palm_tree),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(210.dp)
                        .offset(x = 24.dp, y = 56.dp)
                        .alpha(0.16f),
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(0.73f),
                    ) {
                        Text(
                            text = stringResource(R.string.title_appearance),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = stringResource(R.string.appearance_hero_subtitle),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(68.dp)
                                .graphicsLayer {
                                    translationX = shakeOffset.value
                                }
                                .clip(RoundedCornerShape(18.dp))
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                                .padding(12.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)),
                                ) {
                                    Box(modifier = Modifier.fillMaxSize().shimmerEffect())
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.7f)
                                            .height(6.6.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)),
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize().shimmerEffect())
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.5f)
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)),
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize().shimmerEffect())
                                    }
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(68.dp)
                                .graphicsLayer {
                                    translationX = shakeOffset.value
                                }
                                .clip(RoundedCornerShape(18.dp))
                                .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f))
                                .padding(12.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.onTertiary),
                                ) {
                                    Box(modifier = Modifier.fillMaxSize().shimmerEffect())
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.7f)
                                            .height(6.6.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.6f)),
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize().shimmerEffect())
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.5f)
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.3f)),
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize().shimmerEffect())
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val spatialSpec = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
        val effectsSpec = MaterialTheme.motionScheme.slowEffectsSpec<Float>()
        val spatialSpecInt = MaterialTheme.motionScheme.slowSpatialSpec<IntOffset>()

        AnimatedContent(
            targetState = iconRes,
            transitionSpec = {
                (
                    fadeIn(animationSpec = effectsSpec) +
                        scaleIn(
                            initialScale = 0f,
                            transformOrigin = TransformOrigin(0.5f, 1f),
                            animationSpec = spatialSpec,
                        ) +
                        slideInVertically(
                            initialOffsetY = { it },
                            animationSpec = spatialSpecInt,
                        )
                    )
                    .togetherWith(
                        fadeOut(animationSpec = effectsSpec) +
                            scaleOut(
                                targetScale = 0f,
                                transformOrigin = TransformOrigin(0.5f, 1f),
                                animationSpec = spatialSpec,
                            ) +
                            slideOutVertically(
                                targetOffsetY = { it },
                                animationSpec = spatialSpecInt,
                            ),
                    )
            },
            label = "Icon Transition",
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 16.dp, top = 16.dp)
                .size(48.dp),
        ) { targetIcon ->
            val motionBlurRadius = 10f * LocalBlurEffectMode.current.radiusScale
            val iconMotionBlurState = transition.animateFloat(
                transitionSpec = { MaterialTheme.motionScheme.defaultEffectsSpec() },
                label = "Icon motion blur",
            ) { state ->
                when (state) {
                    EnterExitState.PreEnter -> motionBlurRadius
                    EnterExitState.Visible -> 0f
                    EnterExitState.PostExit -> motionBlurRadius
                }
            }

            Icon(
                painter = painterResource(targetIcon),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val r = iconMotionBlurState.value.dp.toPx()
                        shape = RectangleShape
                        clip = true
                        renderEffect = if (r > 0f) BlurEffect(r, r, TileMode.Clamp) else null
                    },
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}
