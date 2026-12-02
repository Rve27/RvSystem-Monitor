package com.rve.systemmonitor.ui.navigation

import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.unveilIn
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.NavigationEvent
import com.rve.systemmonitor.RvSystemMonitorApp
import com.rve.systemmonitor.ui.screens.AboutScreen
import com.rve.systemmonitor.ui.screens.AppSettingsScreen
import com.rve.systemmonitor.ui.screens.AppearanceSettingsScreen
import com.rve.systemmonitor.ui.screens.AutoToggleSettingsScreen
import com.rve.systemmonitor.ui.screens.GPUScreen
import com.rve.systemmonitor.ui.screens.MonitoringSettingsScreen
import com.rve.systemmonitor.ui.screens.OverlaySettingsScreen
import com.rve.systemmonitor.ui.screens.RustLibraryScreen
import com.rve.systemmonitor.ui.screens.SettingsScreen
import com.rve.systemmonitor.ui.screens.SetupScreen

const val PIVOT_FRACTION_OFFSET = .2f

@Composable
fun AppNavigation(isSetupCompleted: Boolean) {
    val startDestination = remember {
        if (isSetupCompleted) Route.Main else Route.Setup(isTestFlow = false)
    }
    val navigator = rememberNavigator(startDestination)

    val entryProvider = entryProvider {
        mainSection(navigator)
        settingsSection(navigator)
    }

    NavDisplay(
        backStack = navigator.backStack,
        onBack = navigator::goBack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider,
        predictivePopTransitionSpec = {
            unveilIn() togetherWith scaleOut(
                targetScale = .8f,
                transformOrigin = when (it) {
                    NavigationEvent.EDGE_LEFT -> TransformOrigin(1 - PIVOT_FRACTION_OFFSET, .5f)
                    NavigationEvent.EDGE_RIGHT -> TransformOrigin(PIVOT_FRACTION_OFFSET, .5f)
                    else -> TransformOrigin.Center
                },
            )
        },
        modifier = Modifier.background(MaterialTheme.colorScheme.background),
    )
}

private fun EntryProviderScope<NavKey>.mainSection(navigator: Navigator) {
    entry<Route.Setup> { setup ->
        SetupScreen(
            onSetupCompleted = dropUnlessResumed {
                navigator.completeSetup(isTestFlow = setup.isTestFlow)
            },
        )
    }

    entry<Route.Main> {
        RvSystemMonitorApp(
            onNavigateToSettings = dropUnlessResumed { navigator.navigate(Route.Settings) },
            onNavigateToGPU = dropUnlessResumed { navigator.navigate(Route.GPU) },
        )
    }

    entry<Route.GPU> {
        GPUScreen(
            onNavigateBack = dropUnlessResumed { navigator.goBack() },
        )
    }
}

private fun EntryProviderScope<NavKey>.settingsSection(navigator: Navigator) {
    entry<Route.Settings> {
        SettingsScreen(
            onNavigateBack = dropUnlessResumed { navigator.goBack() },
            onNavigateToApp = dropUnlessResumed { navigator.navigate(Route.AppSettings) },
            onNavigateToAppearance = dropUnlessResumed { navigator.navigate(Route.AppearanceSettings) },
            onNavigateToMonitoring = dropUnlessResumed { navigator.navigate(Route.MonitoringSettings) },
            onNavigateToOverlay = dropUnlessResumed { navigator.navigate(Route.OverlaySettings) },
            onNavigateToRustLibrary = dropUnlessResumed { navigator.navigate(Route.RustLibrary) },
            onNavigateToAbout = dropUnlessResumed { navigator.navigate(Route.About) },
        )
    }

    entry<Route.RustLibrary> {
        RustLibraryScreen(
            onNavigateBack = dropUnlessResumed { navigator.goBack() },
        )
    }

    entry<Route.AppSettings> {
        AppSettingsScreen(
            onNavigateBack = dropUnlessResumed { navigator.goBack() },
            onNavigateToSetup = dropUnlessResumed {
                navigator.navigate(Route.Setup(isTestFlow = true))
            },
        )
    }

    entry<Route.About> {
        AboutScreen(
            onNavigateBack = dropUnlessResumed { navigator.goBack() },
        )
    }

    entry<Route.AppearanceSettings> {
        AppearanceSettingsScreen(
            onNavigateBack = dropUnlessResumed { navigator.goBack() },
        )
    }

    entry<Route.MonitoringSettings> {
        MonitoringSettingsScreen(
            onNavigateBack = dropUnlessResumed { navigator.goBack() },
        )
    }

    entry<Route.OverlaySettings> {
        OverlaySettingsScreen(
            onNavigateBack = dropUnlessResumed { navigator.goBack() },
            onNavigateToAutoToggle = dropUnlessResumed { navigator.navigate(Route.AutoToggleSettings) },
        )
    }

    entry<Route.AutoToggleSettings> {
        AutoToggleSettingsScreen(
            onNavigateBack = dropUnlessResumed { navigator.goBack() },
        )
    }
}
