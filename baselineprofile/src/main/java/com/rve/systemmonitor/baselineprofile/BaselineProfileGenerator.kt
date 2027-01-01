package com.rve.systemmonitor.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {

    @get:Rule
    val baselineProfileRule = BaselineProfileRule()

    @Test
    fun startup() = baselineProfileRule.collect(
        packageName = TARGET_PACKAGE,
        maxIterations = MAX_ITERATIONS,
        stableIterations = STABLE_ITERATIONS,
        includeInStartupProfile = true,
        profileBlock = {
            pressHome()
            startActivityAndWait()
            device.dismissSetupWizard()
        },
    )

    @Test
    fun keyJourneys() = baselineProfileRule.collect(
        packageName = TARGET_PACKAGE,
        maxIterations = MAX_ITERATIONS,
        stableIterations = STABLE_ITERATIONS,
        profileBlock = {
            pressHome()
            startActivityAndWait()
            device.dismissSetupWizard()
            device.scrollMetricsFeed()

            for (label in NAV_TAB_LABELS) {
                device.findObject(By.text(label))?.click()
                device.waitForIdle(IDLE_TIMEOUT_MS)
                device.scrollMetricsFeed()
            }
        },
    )

    /**
     * A fresh install stops on the four-step wizard, so nothing behind it would ever be traced.
     * Only the skip path is tapped: the primary button on the first step opens system settings.
     * Button labels are literals because the wizard is not reachable without them; the run device
     * is an English emulator.
     */
    private fun UiDevice.dismissSetupWizard() {
        repeat(SETUP_MAX_TAPS) {
            if (findObject(By.text(MAIN_UI_MARKER)) != null) return
            val next = findObject(By.text("Skip")) ?: findObject(By.text("Continue")) ?: return
            next.click()
            waitForIdle(IDLE_TIMEOUT_MS)
        }
    }

    private fun UiDevice.scrollMetricsFeed() {
        val x = displayWidth / 2
        // Stay clear of the floating navigation bar at the bottom of the viewport.
        val from = (displayHeight * 0.72f).toInt()
        val to = (displayHeight * 0.28f).toInt()
        repeat(3) { swipe(x, from, x, to, GESTURE_STEPS) }
        repeat(2) { swipe(x, to, x, from, GESTURE_STEPS) }
    }

    companion object {
        private const val TARGET_PACKAGE = "com.rve.systemmonitor"
        private const val MAIN_UI_MARKER = "CPU"
        private const val MAX_ITERATIONS = 20
        private const val STABLE_ITERATIONS = 5
        private const val GESTURE_STEPS = 20
        private const val IDLE_TIMEOUT_MS = 2_000L
        private const val SETUP_MAX_TAPS = 6
        private val NAV_TAB_LABELS = listOf("CPU", "Memory", "Battery", "Home")
    }
}
