package com.rve.systemmonitor.ui.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import org.junit.Assert.assertEquals
import org.junit.Test

class NavigatorTest {

    @Test
    fun navigate_pushesDestination_andIgnoresConsecutiveDuplicate() {
        val backStack = NavBackStack<NavKey>(Route.Main)
        val navigator = Navigator(backStack)

        navigator.navigate(Route.Settings)
        navigator.navigate(Route.Settings)
        navigator.navigate(Route.AppSettings)

        assertEquals(listOf(Route.Main, Route.Settings, Route.AppSettings), backStack.toList())
    }

    @Test
    fun goBack_popsTopDestination_andKeepsRootDestination() {
        val backStack = NavBackStack<NavKey>(Route.Main, Route.Settings)
        val navigator = Navigator(backStack)

        navigator.goBack()
        assertEquals(listOf(Route.Main), backStack.toList())

        navigator.goBack()
        assertEquals(listOf(Route.Main), backStack.toList())
    }

    @Test
    fun completeSetup_initialFlow_replacesStackWithMain() {
        val backStack = NavBackStack<NavKey>(Route.Setup(isTestFlow = false))
        val navigator = Navigator(backStack)

        navigator.completeSetup(isTestFlow = false)

        assertEquals(listOf(Route.Main), backStack.toList())
    }

    @Test
    fun completeSetup_testFlow_popsBackToDeveloperOptions() {
        val backStack = NavBackStack<NavKey>(
            Route.Main,
            Route.Settings,
            Route.DeveloperOptions,
            Route.Setup(isTestFlow = true),
        )
        val navigator = Navigator(backStack)

        navigator.completeSetup(isTestFlow = true)

        assertEquals(listOf(Route.Main, Route.Settings, Route.DeveloperOptions), backStack.toList())
    }

    @Test
    fun developerOptions_ignoresDuplicate_andReturnsToSettings() {
        val backStack = NavBackStack<NavKey>(Route.Main, Route.Settings)
        val navigator = Navigator(backStack)

        navigator.navigate(Route.DeveloperOptions)
        navigator.navigate(Route.DeveloperOptions)
        assertEquals(listOf(Route.Main, Route.Settings, Route.DeveloperOptions), backStack.toList())

        navigator.goBack()
        assertEquals(listOf(Route.Main, Route.Settings), backStack.toList())
    }
}
