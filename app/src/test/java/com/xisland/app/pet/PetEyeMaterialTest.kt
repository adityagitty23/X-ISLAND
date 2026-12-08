package com.xisland.app.pet

import org.junit.Assert.*
import org.junit.Test

class PetEyeMaterialTest {
    @Test fun autoChangesIdleEyesAndReturnsToBlink() {
        assertEquals(PetEye.BLINK, idleEyeFrame(0).current)
        assertEquals(PetEye.CURIOUS, idleEyeFrame(4100).current)
        assertEquals(PetEye.BLINK, idleEyeFrame(5800).current)
        assertEquals(PetEye.HAPPY, idleEyeFrame(9480).current)
    }
    @Test fun autoBlendPreservesThePreviousEyeAtTheBoundary() {
        val frame = idleEyeFrame(3_800)
        assertEquals(PetEye.BLINK, frame.previous)
        assertEquals(PetEye.CURIOUS, frame.current)
        assertEquals(0f, frame.mix, .001f)
        assertTrue(idleEyeFrame(3_890).mix in .4f.. .7f)
        assertNull(idleEyeFrame(4_100).previous)
    }
    @Test fun manualReducedAndActivityModesHavePredictablePriority() {
        assertEquals(PetEye.HEART, chooseEyeFrame(PetEye.HEART, false, false, null, false, 4_200).current)
        assertEquals(PetEye.BLINK, chooseEyeFrame(PetEye.HEART, true, true, null, false, 4_200).current)
        assertEquals(PetEye.SURPRISE, chooseEyeFrame(PetEye.HEART, true, false, PetEye.SURPRISE, false, 4_200).current)
        assertEquals(PetEye.CURIOUS, chooseEyeFrame(PetEye.HEART, true, false, null, true, 4_200).current)
    }
    @Test fun activityEyesReflectOnlyRealSignals() {
        assertEquals(PetEye.SURPRISE, activityEyes(true, true, 100, true))
        assertEquals(PetEye.HAPPY, activityEyes(false, true, 100, true))
        assertEquals(PetEye.STAR, activityEyes(false, true, 100, false))
        assertEquals(PetEye.ENERGY, activityEyes(false, true, 20, false))
        assertEquals(PetEye.SLEEPY, activityEyes(false, false, 15, false))
        assertNull(activityEyes(false, false, -1, false))
    }
    @Test fun updatePreservesPreviousManualChoice() {
        assertTrue(autoEyesMigration(null))
        assertFalse(autoEyesMigration("BLINK"))
        assertFalse(autoEyesMigration("WINK"))
    }
    @Test fun allNineThemesHaveDistinctFinishes() {
        assertEquals(9, PetTheme.entries.map(::finishFor).distinct().size)
    }
    @Test fun protectsContrastWhenMixingEveryBodyAndEyeTheme() {
        for (body in PetTheme.entries) for (eye in PetTheme.entries) {
            val ink = eye.ink.toInt()
            val base = body.body.toInt()
            val corrected = readableInk(ink, base)
            assertTrue(contrastRatio(corrected, base) >= 4.5)
            if (contrastRatio(ink, base) >= 4.5) assertEquals(ink, corrected)
        }
    }
}
