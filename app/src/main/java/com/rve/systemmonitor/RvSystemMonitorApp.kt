package com.rve.systemmonitor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.rve.systemmonitor.ui.components.AppBars.SimpleTopAppBar
import com.rve.systemmonitor.ui.navigation.BottomNavBar.BottomNavigationBar
import com.rve.systemmonitor.ui.screens.BatteryScreen
import com.rve.systemmonitor.ui.screens.CPUScreen
import com.rve.systemmonitor.ui.screens.HomeScreen
import com.rve.systemmonitor.ui.screens.MemoryScreen
import com.rve.systemmonitor.ui.theme.LocalNavBarIsFloating

@Composable
fun RvSystemMonitorApp(
    onNavigateToSettings: () -> Unit,
    onNavigateToGPU: () -> Unit,
    onNavigateToNetwork: () -> Unit,
    onNavigateToCpuTimes: () -> Unit,
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    BackHandler(enabled = selectedTabIndex != 0) {
        selectedTabIndex = 0
    }

    val backgroundColor = MaterialTheme.colorScheme.surfaceContainer
    val backdropBackgroundColor = MaterialTheme.colorScheme.background
    val backdrop = rememberLayerBackdrop {
        drawRect(backdropBackgroundColor)
        drawContent()
    }

    val subtitle = when (selectedTabIndex) {
        0 -> stringResource(R.string.nav_label_home)
        1 -> stringResource(R.string.nav_label_cpu)
        2 -> stringResource(R.string.nav_label_memory)
        3 -> stringResource(R.string.nav_label_battery)
        else -> ""
    }

    Scaffold(
        topBar = {
            SimpleTopAppBar(
                title = stringResource(R.string.app_title),
                subtitle = subtitle,
                onNavigateToSettings = onNavigateToSettings,
            )
        },
        containerColor = backgroundColor,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
                .background(backgroundColor),
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize(),
                shape = RoundedCornerShape(
                    topStart = 32.dp,
                    topEnd = 32.dp,
                ),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .layerBackdrop(backdrop),
                ) {
                    when (selectedTabIndex) {
                        0 -> HomeScreen(
                            isActive = selectedTabIndex == 0,
                            onNavigateToCPU = { selectedTabIndex = 1 },
                            onNavigateToGPU = onNavigateToGPU,
                            onNavigateToNetwork = onNavigateToNetwork,
                        )

                        1 -> CPUScreen(
                            isActive = selectedTabIndex == 1,
                            onNavigateToCpuTimes = onNavigateToCpuTimes,
                        )

                        2 -> MemoryScreen(
                            isActive = selectedTabIndex == 2,
                        )

                        3 -> BatteryScreen(
                            isActive = selectedTabIndex == 3,
                        )
                    }
                }
            }

            val navBarIsFloating = LocalNavBarIsFloating.current

            val selectedTabIndexProvider = remember { { selectedTabIndex } }

            BottomNavigationBar(
                selectedTabIndex = selectedTabIndexProvider,
                onTabSelected = { selectedTabIndex = it },
                backdrop = backdrop,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .then(
                        if (navBarIsFloating) {
                            Modifier
                                .windowInsetsPadding(
                                    WindowInsets.navigationBars.union(WindowInsets(bottom = 15.dp)),
                                )
                                .padding(horizontal = 19.dp)
                                .padding(bottom = 6.dp)
                                .fillMaxWidth()
                        } else {
                            Modifier
                        },
                    ),
            )
        }
    }
}
