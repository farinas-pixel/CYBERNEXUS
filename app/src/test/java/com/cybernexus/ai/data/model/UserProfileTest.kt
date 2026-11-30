package com.cybernexus.ai.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UserProfileTest {

    @Test
    fun test_userProfile_defaultValues() {
        val profile = UserProfile(
            uid = "user_123",
            email = "agent@cybernexus.ai",
            displayName = "Agent Zero"
        )

        assertEquals("user_123", profile.uid)
        assertEquals("agent@cybernexus.ai", profile.email)
        assertEquals("Agent Zero", profile.displayName)
        assertTrue(profile.createdAt > 0L)
        assertTrue(profile.updatedAt > 0L)
    }

    @Test
    fun test_userProfile_toFirestoreMap_containsRequiredFields() {
        val now = 1700000000000L
        val profile = UserProfile(
            uid = "uid_sec_456",
            email = "secops@cybernexus.ai",
            displayName = "SecOps Lead",
            createdAt = now,
            updatedAt = now
        )

        val map = profile.toFirestoreMap()

        assertEquals("uid_sec_456", map["uid"])
        assertEquals("secops@cybernexus.ai", map["email"])
        assertEquals("SecOps Lead", map["displayName"])
        assertEquals(now, map["createdAt"])
        assertNotNull(map["updatedAt"])
    }
}
