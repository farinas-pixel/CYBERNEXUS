package com.cybernexus.ai.core.security

import android.app.Application
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SecurityIntegrityTest {

    @Test
    fun test_appCheckInitializer_hasExpectedContract() {
        val clazz = AppCheckInitializer::class.java
        val method = clazz.getMethod("initialize", Application::class.java)
        assertNotNull("initialize(Application) method must exist", method)

        val isInitializedMethod = clazz.getMethod("isInitialized")
        assertNotNull("isInitialized getter must exist", isInitializedMethod)
    }

    @Test
    fun test_noHardcodedTokensInSourceCode() {
        // Inspect debug and release source files to ensure no hardcoded tokens or secrets exist.
        val projectRoot = File(System.getProperty("user.dir") ?: ".")
        val debugSource = File(projectRoot, "app/src/debug/java/com/cybernexus/ai/core/security/AppCheckInitializer.kt")
        val releaseSource = File(projectRoot, "app/src/release/java/com/cybernexus/ai/core/security/AppCheckInitializer.kt")

        val forbiddenKeywords = listOf(
            "debug_secret",
            "debugtoken",
            "debug_token",
            "bearer",
            "api_key",
            "private_key",
            "secret_key"
        )

        listOf(debugSource, releaseSource).forEach { file ->
            if (file.exists()) {
                val content = file.readText().lowercase()
                forbiddenKeywords.forEach { keyword ->
                    assertTrue(
                        "File ${file.name} must not contain forbidden secret token keyword '$keyword'",
                        !content.contains("\"$keyword") && !content.contains("val $keyword")
                    )
                }
            }
        }
    }
}
