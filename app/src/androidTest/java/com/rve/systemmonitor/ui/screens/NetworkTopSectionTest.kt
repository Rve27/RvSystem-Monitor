package com.rve.systemmonitor.ui.screens

import android.net.wifi.ScanResult
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rve.systemmonitor.R
import com.rve.systemmonitor.domain.model.WifiSpecs
import com.rve.systemmonitor.ui.theme.RvSystemMonitorTheme
import com.rve.systemmonitor.ui.viewmodel.NetworkUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class NetworkTopSectionTest {
    private val durationScale = object : MotionDurationScale {
        override var scaleFactor = 1f
    }

    @get:Rule
    val composeRule = createComposeRule(effectContext = durationScale)

    private val uiState = mutableStateOf(NetworkUiState())
    private val specs = WifiSpecs(rssiDbm = -62, linkSpeedMbps = 300, frequencyMHz = 5180, standard = ScanResult.WIFI_STANDARD_11AX)
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val wifiTitle = context.getString(R.string.network_iface_wifi)
    private val overviewTitle = context.getString(R.string.network_overview_title)

    @Before
    fun setUp() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            RvSystemMonitorTheme(darkTheme = true) {
                Box(Modifier.fillMaxWidth().padding(16.dp)) {
                    NetworkTopSection(uiState = uiState.value)
                }
            }
        }
        composeRule.mainClock.advanceTimeByFrame()
    }

    @Test
    fun wifiCardExpandsAndCollapsesWithoutLeavingAGap() {
        val collapsedTop = overviewTop()
        composeRule.onNodeWithText(wifiTitle).assertDoesNotExist()

        setWifiSpecs(specs)
        composeRule.mainClock.advanceTimeBy(96)
        val enteringTop = overviewTop()
        settle()
        val expandedTop = overviewTop()
        assertTrue(enteringTop > collapsedTop)
        assertTrue(enteringTop < expandedTop)
        composeRule.onNodeWithText("-62 dBm").assertExists()

        setWifiSpecs(null)
        composeRule.mainClock.advanceTimeBy(96)
        val exitingTop = overviewTop()
        assertTrue(exitingTop > collapsedTop)
        assertTrue(exitingTop < expandedTop)
        composeRule.onNodeWithText(wifiTitle).assertDoesNotExist()
        composeRule.onNodeWithText("-62 dBm").assertDoesNotExist()

        settle()
        composeRule.onNodeWithText(wifiTitle).assertDoesNotExist()
        composeRule.onNodeWithText("-62 dBm").assertDoesNotExist()
        assertEquals(collapsedTop, overviewTop(), 1f)
    }

    @Test
    fun wifiReadingsUpdateWithoutRestartingVisibility() {
        setWifiSpecs(specs)
        settle()
        val expandedTop = overviewTop()

        setWifiSpecs(specs.copy(rssiDbm = -48, linkSpeedMbps = 540))
        composeRule.mainClock.advanceTimeBy(96)
        composeRule.onNodeWithText("-48 dBm").assertExists()
        composeRule.onNodeWithText("540 Mbps").assertExists()
        composeRule.onNodeWithText("-62 dBm").assertDoesNotExist()
        assertEquals(expandedTop, overviewTop(), 1f)
    }

    @Test
    fun reconnectDuringExitShowsFreshReadings() {
        setWifiSpecs(specs)
        settle()
        val expandedTop = overviewTop()

        setWifiSpecs(null)
        composeRule.mainClock.advanceTimeBy(96)
        composeRule.onNodeWithText("-62 dBm").assertDoesNotExist()

        setWifiSpecs(specs.copy(rssiDbm = -48, linkSpeedMbps = 540))
        composeRule.mainClock.advanceTimeBy(96)
        composeRule.onNodeWithText("-48 dBm").assertExists()
        composeRule.onNodeWithText("540 Mbps").assertExists()
        composeRule.onNodeWithText("-62 dBm").assertDoesNotExist()
        settle()
        assertEquals(expandedTop, overviewTop(), 1f)
    }

    @Test
    fun rapidTogglesDoNotLeaveAStaleCard() {
        val collapsedTop = overviewTop()
        setWifiSpecs(specs)
        composeRule.mainClock.advanceTimeBy(48)
        setWifiSpecs(null)
        composeRule.mainClock.advanceTimeBy(48)
        setWifiSpecs(specs.copy(rssiDbm = -48))
        composeRule.mainClock.advanceTimeBy(48)
        setWifiSpecs(null)
        settle()

        composeRule.onNodeWithText(wifiTitle).assertDoesNotExist()
        composeRule.onNodeWithText("-48 dBm").assertDoesNotExist()
        assertEquals(collapsedTop, overviewTop(), 1f)
    }

    @Test
    fun disabledAnimationsUseTheFinalVisibilityState() {
        composeRule.runOnIdle { durationScale.scaleFactor = 0f }
        val collapsedTop = overviewTop()
        setWifiSpecs(specs)
        composeRule.mainClock.advanceTimeBy(64)
        composeRule.onNodeWithText(wifiTitle).assertExists()
        assertTrue(overviewTop() > collapsedTop)

        setWifiSpecs(null)
        composeRule.mainClock.advanceTimeBy(64)
        composeRule.onNodeWithText(wifiTitle).assertDoesNotExist()
        assertEquals(collapsedTop, overviewTop(), 1f)
    }

    private fun setWifiSpecs(value: WifiSpecs?) {
        composeRule.runOnIdle { uiState.value = uiState.value.copy(wifiSpecs = value) }
        composeRule.mainClock.advanceTimeByFrame()
    }

    private fun settle() {
        composeRule.mainClock.advanceTimeBy(2_000)
        composeRule.waitForIdle()
    }

    private fun overviewTop(): Float = composeRule.onNodeWithText(overviewTitle).fetchSemanticsNode().boundsInRoot.top
}
