package com.cybernexus.ai.core.config

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppConfigTest {

    @Test
    fun test_appConfig_constants() {
        assertEquals("CYBERNEXUS AI", AppConfig.APP_NAME)
        assertEquals(26, AppConfig.MIN_SDK_API)
        assertEquals(35, AppConfig.TARGET_SDK_API)
        assertEquals(36, AppConfig.COMPILE_SDK_API)
        assertTrue(AppConfig.MIN_SDK_API <= AppConfig.TARGET_SDK_API)
        assertTrue(AppConfig.TARGET_SDK_API <= AppConfig.COMPILE_SDK_API)
    }
}
