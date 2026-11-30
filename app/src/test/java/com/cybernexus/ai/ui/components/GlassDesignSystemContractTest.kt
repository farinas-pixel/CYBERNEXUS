package com.cybernexus.ai.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cybernexus.ai.ui.theme.AiViolet
import com.cybernexus.ai.ui.theme.CyberError
import com.cybernexus.ai.ui.theme.CyberGlassBorderTokens
import com.cybernexus.ai.ui.theme.CyberGlassOpacity
import com.cybernexus.ai.ui.theme.ElectricCyan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class GlassDesignSystemContractTest {

    private fun resolveUiSourceRoot(): File {
        val candidates = listOf(
            File("src/main/java/com/cybernexus/ai/ui"),
            File("app/src/main/java/com/cybernexus/ai/ui")
        )
        return candidates.firstOrNull { it.exists() && it.isDirectory }
            ?: error("Could not locate ui source directory from user.dir=${System.getProperty("user.dir")}")
    }

    @Test
    fun test_all15GlassComponents_existViaReflection() {
        val expectedComponents = listOf(
            "com.cybernexus.ai.ui.components.CyberCardKt" to "GlassCard",
            "com.cybernexus.ai.ui.components.GlassPanelKt" to "GlassPanel",
            "com.cybernexus.ai.ui.components.CyberButtonKt" to "GlassButton",
            "com.cybernexus.ai.ui.components.GlassIconButtonKt" to "GlassIconButton",
            "com.cybernexus.ai.ui.components.GlassSwitchKt" to "GlassSwitch",
            "com.cybernexus.ai.ui.components.CyberTextFieldKt" to "GlassInputField",
            "com.cybernexus.ai.ui.components.GlassNavigationBarKt" to "GlassNavigationBar",
            "com.cybernexus.ai.ui.components.CyberTopBarKt" to "GlassTopBar",
            "com.cybernexus.ai.ui.components.GlassDialogKt" to "GlassDialog",
            "com.cybernexus.ai.ui.components.GlassBottomSheetKt" to "GlassBottomSheet",
            "com.cybernexus.ai.ui.components.CyberBadgeKt" to "GlassChip",
            "com.cybernexus.ai.ui.components.GlassProgressIndicatorKt" to "GlassProgressIndicator",
            "com.cybernexus.ai.ui.components.CyberStateComponentsKt" to "GlassLoadingState",
            "com.cybernexus.ai.ui.components.CyberStateComponentsKt" to "GlassEmptyState",
            "com.cybernexus.ai.ui.components.CyberStateComponentsKt" to "GlassErrorState"
        )

        expectedComponents.forEach { (className, methodName) ->
            val clazz = Class.forName(className)
            val found = clazz.declaredMethods.any {
                it.name == methodName || it.name.startsWith("$methodName-")
            }
            assertTrue("Expected @$methodName in $className", found)
        }
    }

    @Test
    fun test_glassModifiers_handleStandardZeroAndNegativeBoundaries() {
        assertNotNull(Modifier.glassAmbientShadow(GlassElevation.Subtle, 0.dp, null))
        assertNotNull(Modifier.glassAmbientShadow(GlassElevation.Hero, 20.dp, ElectricCyan))
        assertNotNull(Modifier.glassAmbientShadow(GlassElevation.Standard, (-4).dp, AiViolet))

        assertNotNull(Modifier.glassInnerDepth(cornerRadius = 0.dp, isRecessed = true))
        assertNotNull(Modifier.glassInnerDepth(cornerRadius = 18.dp, isRecessed = false))
    }

    @Test
    fun test_glassComponentPureLogicHelpers_coverAllBranches() {
        // GlassElevation dp ordering
        assertTrue(resolveGlassElevationDp(GlassElevation.Subtle) < resolveGlassElevationDp(GlassElevation.Standard))
        assertTrue(resolveGlassElevationDp(GlassElevation.Standard) < resolveGlassElevationDp(GlassElevation.Elevated))
        assertTrue(resolveGlassElevationDp(GlassElevation.Elevated) < resolveGlassElevationDp(GlassElevation.Hero))

        // GlassPanel surface alpha
        assertTrue(resolveGlassPanelSurfaceAlpha(GlassPanelStyle.Recessed) < resolveGlassPanelSurfaceAlpha(GlassPanelStyle.Elevated))

        // GlassButton visual state
        val primaryEnabled = resolveGlassButtonVisualState(GlassButtonVariant.Primary, enabled = true, isLoading = false)
        assertEquals(1f, primaryEnabled.containerAlpha, 0.0001f)
        assertTrue(primaryEnabled.hasGlow)

        val primaryLoading = resolveGlassButtonVisualState(GlassButtonVariant.Primary, enabled = true, isLoading = true)
        assertFalse(primaryLoading.hasGlow)

        val primaryDisabled = resolveGlassButtonVisualState(GlassButtonVariant.Primary, enabled = false, isLoading = false)
        assertEquals(CyberGlassOpacity.DISABLED_CONTAINER, primaryDisabled.containerAlpha, 0.0001f)
        assertEquals(CyberGlassOpacity.DISABLED_CONTENT, primaryDisabled.contentAlpha, 0.0001f)
        assertFalse(primaryDisabled.hasGlow)

        // GlassProgressIndicator helpers
        assertEquals(0f, clampGlassProgress(-0.5f), 0.0001f)
        assertEquals(0f, clampGlassProgress(Float.NaN), 0.0001f)
        assertEquals(0.45f, clampGlassProgress(0.45f), 0.0001f)
        assertEquals(1f, clampGlassProgress(1.8f), 0.0001f)

        assertEquals(0, computeLitSegmentCount(0f, 10))
        assertEquals(5, computeLitSegmentCount(0.5f, 10))
        assertEquals(10, computeLitSegmentCount(1.5f, 10))
        assertEquals(1, computeLitSegmentCount(1f, 0))

        // GlassInputField border resolver
        assertEquals(
            CyberGlassBorderTokens.DisabledRimColor,
            resolveGlassInputBorderColor(isError = true, isFocused = true, enabled = false)
        )
        assertEquals(
            CyberError,
            resolveGlassInputBorderColor(isError = true, isFocused = true, enabled = true)
        )
        assertEquals(
            AiViolet,
            resolveGlassInputBorderColor(isError = false, isFocused = true, enabled = true, accentColor = AiViolet)
        )

        // GlassNavigationBar index resolver
        val navItems = listOf(
            GlassNavItem("home", "Home", {}),
            GlassNavItem("scan", "Scan", {})
        )
        assertEquals(1, resolveGlassNavSelectedIndex(navItems, "scan"))
        assertEquals(0, resolveGlassNavSelectedIndex(navItems, "missing"))
        assertEquals(-1, resolveGlassNavSelectedIndex(emptyList(), "home"))

        // GlassBottomSheet drag threshold
        assertFalse(shouldDismissBottomSheet(99f, 100f))
        assertTrue(shouldDismissBottomSheet(100f, 100f))
        assertFalse(shouldDismissBottomSheet(100f, 0f))
    }

    @Test
    fun test_uiSourceContract_noBlurOrRenderEffectAndThemeProvidesGlassTokens() {
        val uiDir = resolveUiSourceRoot()
        val ktFiles = uiDir.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()
        assertTrue("Expected UI Kotlin source files", ktFiles.isNotEmpty())

        ktFiles.forEach { file ->
            val content = file.readText()
            assertFalse(
                "Modifier.blur( is forbidden for minSdk=26 performance in ${file.name}",
                content.contains("Modifier.blur(") || content.contains(".blur(")
            )
            assertFalse(
                "RenderEffect is forbidden for minSdk=26 compatibility in ${file.name}",
                content.contains("RenderEffect")
            )
        }

        val themeFile = File(uiDir, "theme/Theme.kt")
        assertTrue("Theme.kt must exist", themeFile.exists())
        val themeText = themeFile.readText()
        assertTrue(
            "CybernexusTheme must provide LocalCyberGlassTokens via CompositionLocalProvider",
            themeText.contains("CompositionLocalProvider") && themeText.contains("LocalCyberGlassTokens")
        )
    }
}
