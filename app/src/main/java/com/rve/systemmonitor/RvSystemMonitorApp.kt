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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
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
import kotlinx.coroutines.launch

@Composable
fun RvSystemMonitorApp(
    onNavigateToSettings: () -> Unit,
    onNavigateToGPU: () -> Unit,
    onNavigateToNetwork: () -> Unit,
    onNavigateToCpuTimes: () -> Unit,
    onNavigateToSensors: () -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { 4 })
    val coroutineScope = rememberCoroutineScope()
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            selectedTabIndex = page
        }
    }

    val pagerProgress = remember(pagerState) {
        {
            pagerState.currentPage.toFloat() + pagerState.currentPageOffsetFraction
        }
    }

    val navigateToTab: (Int) -> Unit = { index ->
        selectedTabIndex = index
        coroutineScope.launch {
            pagerState.animateScrollToPage(index)
        }
    }

    BackHandler(enabled = selectedTabIndex != 0) {
        navigateToTab(0)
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
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxSize()
                        .layerBackdrop(backdrop),
                    userScrollEnabled = true,
                    beyondViewportPageCount = 1,
                    key = { it },
                ) { page ->
                    val isPageActive by remember(pagerState, page) {
                        computedStateOf { pagerState.settledPage == page }
                    }
                    when (page) {
                        0 -> HomeScreen(
                            isActive = isPageActive,
                            onNavigateToCPU = { navigateToTab(1) },
                            onNavigateToGPU = onNavigateToGPU,
                            onNavigateToNetwork = onNavigateToNetwork,
                            onNavigateToSensors = onNavigateToSensors,
                        )

                        1 -> CPUScreen(
                            isActive = isPageActive,
                            onNavigateToCpuTimes = onNavigateToCpuTimes,
                        )

                        2 -> MemoryScreen(
                            isActive = isPageActive,
                        )

                        3 -> BatteryScreen(
                            isActive = isPageActive,
                        )
                    }
                }
            }

            val navBarIsFloating = LocalNavBarIsFloating.current

            val selectedTabIndexProvider = remember { { selectedTabIndex } }

            BottomNavigationBar(
                selectedTabIndex = selectedTabIndexProvider,
                pagerProgress = pagerProgress,
                onTabSelected = navigateToTab,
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
