package com.rve.systemmonitor.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.Snapshot
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack

/**
 * Navigation state holder that centralizes back stack mutations for [AppNavigation].
 */
@Stable
class Navigator(val backStack: NavBackStack<NavKey>) {

    /**
     * Pushes [destination] onto the back stack unless it is already the top destination.
     */
    fun navigate(destination: Route) {
        if (backStack.lastOrNull() != destination) {
            backStack.add(destination)
        }
    }

    /**
     * Pops the current top destination while keeping at least the root destination on the stack.
     */
    fun goBack() {
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
        }
    }

    /**
     * Completes the setup flow, returning to the caller in test mode or replacing the root stack
     * with [Route.Main] after initial onboarding.
     */
    fun completeSetup(isTestFlow: Boolean) {
        if (isTestFlow) {
            goBack()
        } else {
            Snapshot.withMutableSnapshot {
                backStack.clear()
                backStack.add(Route.Main)
            }
        }
    }
}

/**
 * Remembers a [Navigator] backed by a saveable [NavBackStack] starting at [startDestination].
 */
@Composable
fun rememberNavigator(startDestination: Route): Navigator {
    val backStack = rememberNavBackStack(startDestination)
    return remember(backStack) { Navigator(backStack) }
}
