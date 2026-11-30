package com.cybernexus.ai.ui.components

import com.cybernexus.ai.ui.theme.GlassSwitchThumbPadding
import com.cybernexus.ai.ui.theme.GlassSwitchThumbSize
import com.cybernexus.ai.ui.theme.GlassSwitchTrackHeight
import com.cybernexus.ai.ui.theme.GlassSwitchTrackWidth
import com.cybernexus.ai.ui.theme.TouchTargetMin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GlassSwitchContractTest {

    @Test
    fun test_glassSwitchPureStateHelpers_computeExpectedValues() {
        assertEquals(0f, computeGlassSwitchThumbFraction(checked = false), 0.0001f)
        assertEquals(1f, computeGlassSwitchThumbFraction(checked = true), 0.0001f)

        assertEquals(1f, computeGlassSwitchActiveGlow(checked = true, enabled = true), 0.0001f)
        assertEquals(0f, computeGlassSwitchActiveGlow(checked = false, enabled = true), 0.0001f)
        assertEquals(0f, computeGlassSwitchActiveGlow(checked = true, enabled = false), 0.0001f)
        assertEquals(0f, computeGlassSwitchActiveGlow(checked = false, enabled = false), 0.0001f)

        assertEquals(1f, resolveGlassSwitchAlpha(enabled = true), 0.0001f)
        assertTrue(resolveGlassSwitchAlpha(enabled = false) in 0.35f..0.50f)
    }

    @Test
    fun test_glassSwitchDimensions_maintainAccessibleProportions() {
        assertTrue(TouchTargetMin.value >= 48f)
        assertTrue(GlassSwitchTrackWidth.value > GlassSwitchTrackHeight.value)
        val thumbSpan = GlassSwitchThumbSize.value + GlassSwitchThumbPadding.value * 2f
        assertTrue(thumbSpan <= GlassSwitchTrackHeight.value)
    }

    @Test
    fun test_glassSwitchComposable_existsWithRequiredSignatureParameters() {
        val switchKt = Class.forName("com.cybernexus.ai.ui.components.GlassSwitchKt")
        val methods = switchKt.declaredMethods.filter {
            it.name == "GlassSwitch" || it.name.startsWith("GlassSwitch-")
        }
        assertTrue("GlassSwitch composable must exist", methods.isNotEmpty())

        val signature = methods.first()
        val paramTypes = signature.parameterTypes.toList()
        assertTrue(
            "GlassSwitch must accept Boolean (checked)",
            paramTypes.contains(Boolean::class.javaPrimitiveType)
        )
        assertTrue(
            "GlassSwitch must accept Function1 (onCheckedChange)",
            paramTypes.any { it.name.contains("Function1") }
        )
    }
}
