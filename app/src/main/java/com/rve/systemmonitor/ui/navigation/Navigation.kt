package com.rve.systemmonitor.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.NavigationBackHandler
import androidx.navigation3.scene.SinglePaneSceneStrategy
import androidx.navigation3.scene.rememberNavigationEventState
import androidx.navigation3.scene.rememberSceneState
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.NavigationEventTransitionState.InProgress
import com.rve.systemmonitor.RvSystemMonitorApp
import com.rve.systemmonitor.ui.screens.AboutScreen
import com.rve.systemmonitor.ui.screens.AppSettingsScreen
import com.rve.systemmonitor.ui.screens.AppearanceSettingsScreen
import com.rve.systemmonitor.ui.screens.AutoToggleSettingsScreen
import com.rve.systemmonitor.ui.screens.CpuTimesScreen
import com.rve.systemmonitor.ui.screens.DeveloperOptionsScreen
import com.rve.systemmonitor.ui.screens.GPUScreen
import com.rve.systemmonitor.ui.screens.MonitoringSettingsScreen
import com.rve.systemmonitor.ui.screens.NetworkScreen
import com.rve.systemmonitor.ui.screens.NotificationMonitorScreen
import com.rve.systemmonitor.ui.screens.OverlaySettingsScreen
import com.rve.systemmonitor.ui.screens.RustLibraryScreen
import com.rve.systemmonitor.ui.screens.SensorsScreen
import com.rve.systemmonitor.ui.screens.SettingsScreen
import com.rve.systemmonitor.ui.screens.SetupScreen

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

    val isPopState = remember { mutableStateOf(false) }
    val isGestureBackState = remember { mutableStateOf(false) }
    val depthLayerDecorator =
        remember {
            depthLayerNavEntryDecorator(
                isPop = { isPopState.value },
                isGestureBack = { isGestureBackState.value },
            )
        }

    val entries =
        rememberDecoratedNavEntries(
            backStack = navigator.backStack,
            entryDecorators =
                listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                    depthLayerDecorator,
                ),
            entryProvider = entryProvider,
        )

    val sceneState =
        rememberSceneState(
            entries = entries,
            sceneStrategies = listOf(SinglePaneSceneStrategy()),
            onBack = navigator::goBack,
        )
    val navigationEventState = rememberNavigationEventState(sceneState)
    NavigationBackHandler(sceneState, navigationEventState, onBackCompleted = navigator::goBack)

    // Direction of the active transition: a pop when the back stack shrank or a predictive back
    // gesture is in progress. The depth decorator latches both flags per transition segment.
    val previousSize = remember { mutableIntStateOf(navigator.backStack.size) }
    val gestureInProgress = navigationEventState.transitionState is InProgress
    isPopState.value = gestureInProgress || navigator.backStack.size < previousSize.intValue
    isGestureBackState.value = gestureInProgress
    SideEffect { previousSize.intValue = navigator.backStack.size }

    NavDisplay(
        sceneState = sceneState,
        navigationEventState = navigationEventState,
        transitionSpec = NavTransitions.enterTransition(),
        popTransitionSpec = NavTransitions.popTransition(),
        predictivePopTransitionSpec = NavTransitions.predictivePopTransition(),
        modifier = Modifier.background(MaterialTheme.colorScheme.background),
    )
}

private fun EntryProviderScope<NavKey>.mainSection(navigator: Navigator) {
    entry<Route.Setup>(metadata = depthRootMetadata()) { setup ->
        SetupScreen(
            onSetupCompleted = dropUnlessResumed {
                navigator.completeSetup(isTestFlow = setup.isTestFlow)
            },
        )
    }

    entry<Route.Main>(metadata = depthRootMetadata()) {
        RvSystemMonitorApp(
            onNavigateToSettings = dropUnlessResumed { navigator.navigate(Route.Settings) },
            onNavigateToGPU = dropUnlessResumed { navigator.navigate(Route.GPU) },
            onNavigateToNetwork = dropUnlessResumed { navigator.navigate(Route.Network) },
            onNavigateToCpuTimes = dropUnlessResumed { navigator.navigate(Route.CpuTimes) },
            onNavigateToSensors = dropUnlessResumed { navigator.navigate(Route.Sensors) },
        )
    }

    entry<Route.GPU> {
        GPUScreen(
            onNavigateBack = dropUnlessResumed { navigator.goBack() },
        )
    }

    entry<Route.Network> {
        NetworkScreen(
            onNavigateBack = dropUnlessResumed { navigator.goBack() },
        )
    }

    entry<Route.CpuTimes> {
        CpuTimesScreen(
            onNavigateBack = dropUnlessResumed { navigator.goBack() },
        )
    }

    entry<Route.Sensors> {
        SensorsScreen(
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
            onNavigateToNotificationMonitor = dropUnlessResumed { navigator.navigate(Route.NotificationMonitor) },
            onNavigateToRustLibrary = dropUnlessResumed { navigator.navigate(Route.RustLibrary) },
            onNavigateToDeveloperOptions = dropUnlessResumed { navigator.navigate(Route.DeveloperOptions) },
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
        )
    }

    entry<Route.DeveloperOptions> {
        DeveloperOptionsScreen(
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

    entry<Route.NotificationMonitor> {
        NotificationMonitorScreen(
            onNavigateBack = dropUnlessResumed { navigator.goBack() },
        )
    }
}
