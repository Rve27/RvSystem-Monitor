package com.rve.systemmonitor.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rve.systemmonitor.BuildConfig
import com.rve.systemmonitor.R
import com.rve.systemmonitor.ui.theme.RvSystemMonitorTheme
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DeveloperOptionsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private var setupRequests = 0

    @Before
    fun setUp() {
        composeRule.setContent {
            RvSystemMonitorTheme(darkTheme = true, hapticEnabled = false) {
                DeveloperOptionsScreen(
                    onNavigateBack = {},
                    onNavigateToSetup = { setupRequests++ },
                )
            }
        }
    }

    @Test
    fun setupActionCallsNavigation() {
        composeRule.onNodeWithText(context.getString(R.string.settings_test_setup_flow)).performClick()
        composeRule.runOnIdle { assertEquals(1, setupRequests) }
    }

    @Test
    fun updateActionMatchesDistribution() {
        val updateAction = composeRule.onNodeWithText(context.getString(R.string.settings_test_update_dialog))
        if (BuildConfig.ENABLE_UPDATER) {
            updateAction.assertIsDisplayed()
        } else {
            updateAction.assertDoesNotExist()
        }
    }

    @Test
    fun updatePreviewCanBeDismissedAndReopened() {
        openUpdatePreview()
        composeRule.onNodeWithText(context.getString(R.string.button_later)).performClick()
        composeRule.onNodeWithText(context.getString(R.string.update_available_title)).assertDoesNotExist()
        openUpdatePreview()
    }

    @Test
    fun pauseClosesOnlyThePreview() {
        openUpdatePreview()
        composeRule.onNodeWithText(context.getString(R.string.button_pause)).performClick()
        composeRule.onNodeWithText(context.getString(R.string.pause_for_dialog_title)).assertIsDisplayed()
        composeRule.onNode(
            hasText(context.getString(R.string.button_pause)) and hasAnyAncestor(isDialog()),
        ).performClick()
        composeRule.onNodeWithText(context.getString(R.string.update_available_title)).assertDoesNotExist()
        openUpdatePreview()
    }

    @Test
    fun downloadIsSimulatedAndCanBeKeptOrCancelled() {
        openUpdatePreview()
        composeRule.onNodeWithText(context.getString(R.string.button_download)).performClick()
        composeRule.onNodeWithText("50%").assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.button_cancel)).performClick()
        composeRule.onNodeWithText(context.getString(R.string.cancel_download_dialog_title)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.button_keep)).performClick()
        composeRule.onNodeWithText("50%").assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.button_cancel)).performClick()
        composeRule.onNode(
            hasText(context.getString(R.string.button_cancel)) and hasAnyAncestor(isDialog()),
        ).performClick()
        composeRule.onNodeWithText(context.getString(R.string.downloading_update_title)).assertDoesNotExist()
        openUpdatePreview()
    }

    private fun openUpdatePreview() {
        assumeTrue(BuildConfig.ENABLE_UPDATER)
        composeRule.onNodeWithText(context.getString(R.string.settings_test_update_dialog)).performClick()
        composeRule.onNodeWithText(context.getString(R.string.update_available_title)).assertIsDisplayed()
    }
}
