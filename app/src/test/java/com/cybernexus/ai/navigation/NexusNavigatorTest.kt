package com.cybernexus.ai.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NexusNavigatorTest {

    @Test
    fun test_initialDestination_isSplashByDefault() {
        val navigator = NexusNavigator()
        assertEquals(NavDestination.Splash, navigator.currentDestination)
        assertFalse(navigator.canGoBack)
    }

    @Test
    fun test_navigate_pushesToBackStack() {
        val navigator = NexusNavigator(NavDestination.Splash)
        navigator.navigate(NavDestination.Login)

        assertEquals(NavDestination.Login, navigator.currentDestination)
        assertTrue(navigator.canGoBack)

        navigator.navigate(NavDestination.Dashboard)
        assertEquals(NavDestination.Dashboard, navigator.currentDestination)
        assertTrue(navigator.canGoBack)
    }

    @Test
    fun test_popBackStack_revertsToPreviousDestination() {
        val navigator = NexusNavigator(NavDestination.Splash)
        navigator.navigate(NavDestination.Dashboard)
        navigator.navigate(NavDestination.LinkIntelligence)

        assertEquals(NavDestination.LinkIntelligence, navigator.currentDestination)

        val popped = navigator.popBackStack()
        assertTrue(popped)
        assertEquals(NavDestination.Dashboard, navigator.currentDestination)
        assertTrue(navigator.canGoBack)

        val poppedAgain = navigator.popBackStack()
        assertTrue(poppedAgain)
        assertEquals(NavDestination.Splash, navigator.currentDestination)
        assertFalse(navigator.canGoBack)

        // Cannot pop when at root
        val popAtRoot = navigator.popBackStack()
        assertFalse(popAtRoot)
        assertEquals(NavDestination.Splash, navigator.currentDestination)
    }

    @Test
    fun test_navigateAndClear_replacesStack() {
        val navigator = NexusNavigator(NavDestination.Splash)
        navigator.navigate(NavDestination.Login)
        navigator.navigateAndClear(NavDestination.Dashboard)

        assertEquals(NavDestination.Dashboard, navigator.currentDestination)
        assertFalse(navigator.canGoBack)
    }
}
