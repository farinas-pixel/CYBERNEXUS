package com.cybernexus.ai.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NavDestinationTest {

    @Test
    fun test_allDestinations_containsExpected14Screens() {
        val destinations = NavDestination.allDestinations
        assertEquals(14, destinations.size)

        // Verify all 13 Phase 2 screens are present
        assertTrue(destinations.contains(NavDestination.Splash))
        assertTrue(destinations.contains(NavDestination.Login))
        assertTrue(destinations.contains(NavDestination.Register))
        assertTrue(destinations.contains(NavDestination.Dashboard))
        assertTrue(destinations.contains(NavDestination.LinkIntelligence))
        assertTrue(destinations.contains(NavDestination.MessageIntelligence))
        assertTrue(destinations.contains(NavDestination.QrShield))
        assertTrue(destinations.contains(NavDestination.OpportunityXRay))
        assertTrue(destinations.contains(NavDestination.NexusAssistant))
        assertTrue(destinations.contains(NavDestination.PrivacyGuardian))
        assertTrue(destinations.contains(NavDestination.AppSecurity))
        assertTrue(destinations.contains(NavDestination.ThreatConnection))
        assertTrue(destinations.contains(NavDestination.ActivityHistory))

        // Verify Phase 1 foundation destination is preserved
        assertTrue(destinations.contains(NavDestination.Foundation))
    }

    @Test
    fun test_destinations_haveUniqueRoutesAndNonEmptyTitles() {
        val destinations = NavDestination.allDestinations
        val routes = mutableSetOf<String>()

        for (dest in destinations) {
            assertTrue("Route cannot be blank", dest.route.isNotBlank())
            assertTrue("Title cannot be blank", dest.title.isNotBlank())
            assertFalse("Duplicate route found: ${dest.route}", routes.contains(dest.route))
            routes.add(dest.route)
        }

        assertEquals(destinations.size, routes.size)
    }

    @Test
    fun test_dashboard_destination_properties() {
        assertEquals("dashboard_screen", NavDestination.Dashboard.route)
        assertEquals("Nexus Command Centre", NavDestination.Dashboard.title)
    }
}
