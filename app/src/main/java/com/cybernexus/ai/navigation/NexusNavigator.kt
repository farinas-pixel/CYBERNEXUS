package com.cybernexus.ai.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Lightweight, production-ready Jetpack Compose navigation controller for CYBERNEXUS AI.
 * Handles backstack management, Android back navigation, and seamless screen transitions
 * with zero external dependency overhead.
 */
@Stable
class NexusNavigator(
    initialDestination: NavDestination = NavDestination.Splash
) {
    private val backStack = mutableStateListOf<NavDestination>(initialDestination)

    var currentDestination by mutableStateOf<NavDestination>(initialDestination)
        private set

    val canGoBack: Boolean
        get() = backStack.size > 1

    fun navigate(destination: NavDestination) {
        if (currentDestination != destination) {
            backStack.add(destination)
            currentDestination = destination
        }
    }

    fun navigateAndClear(destination: NavDestination) {
        backStack.clear()
        backStack.add(destination)
        currentDestination = destination
    }

    fun popBackStack(): Boolean {
        return if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
            currentDestination = backStack.last()
            true
        } else {
            false
        }
    }

    fun navigateUpTo(destination: NavDestination) {
        val index = backStack.lastIndexOf(destination)
        if (index != -1) {
            while (backStack.lastIndex > index) {
                backStack.removeAt(backStack.lastIndex)
            }
            currentDestination = backStack.last()
        } else {
            navigate(destination)
        }
    }

    /**
     * Navigates directly to any tactical or core destination by route identifier.
     */
    fun navigateToRoute(route: String): Boolean {
        val destination = NavDestination.fromRoute(route) ?: return false
        navigate(destination)
        return true
    }

    /**
     * Explicit tactical destination navigation helper.
     */
    fun navigateTactical(destination: NavDestination) {
        navigate(destination)
    }
}

@Composable
fun rememberNexusNavigator(
    initialDestination: NavDestination = NavDestination.Splash
): NexusNavigator {
    return remember { NexusNavigator(initialDestination) }
}
