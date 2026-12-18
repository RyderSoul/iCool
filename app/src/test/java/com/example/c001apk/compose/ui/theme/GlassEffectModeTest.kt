package com.example.c001apk.compose.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GlassEffectModeTest {

    @Test
    fun fromValue_mapsKnownValuesAndDefaultsUnknownToLightweight() {
        assertEquals(GlassEffectMode.LIGHTWEIGHT, GlassEffectMode.fromValue(0))
        assertEquals(GlassEffectMode.REALTIME, GlassEffectMode.fromValue(1))
        assertEquals(GlassEffectMode.OFF, GlassEffectMode.fromValue(2))

        assertEquals(GlassEffectMode.LIGHTWEIGHT, GlassEffectMode.fromValue(-1))
        assertEquals(GlassEffectMode.LIGHTWEIGHT, GlassEffectMode.fromValue(3))
        assertEquals(GlassEffectMode.LIGHTWEIGHT, GlassEffectMode.fromValue(99))
        assertEquals(GlassEffectMode.LIGHTWEIGHT, GlassEffectMode.fromValue(Int.MIN_VALUE))
        assertEquals(GlassEffectMode.LIGHTWEIGHT, GlassEffectMode.fromValue(Int.MAX_VALUE))
    }

    @Test
    fun isBlurEnabled_matchesModeSemantics() {
        assertTrue(GlassEffectMode.LIGHTWEIGHT.isBlurEnabled)
        assertTrue(GlassEffectMode.REALTIME.isBlurEnabled)
        assertFalse(GlassEffectMode.OFF.isBlurEnabled)
    }

    @Test
    fun allEntries_haveUniqueValuesAndRoundTrip() {
        val values = GlassEffectMode.entries.map { it.value }
        assertEquals(values.size, values.toSet().size)
        for (mode in GlassEffectMode.entries) {
            assertEquals(mode, GlassEffectMode.fromValue(mode.value))
        }
    }
}
