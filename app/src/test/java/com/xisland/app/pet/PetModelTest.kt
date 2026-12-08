package com.xisland.app.pet

import org.junit.Assert.*
import org.junit.Test

class PetModelTest {
    @Test fun onlyTripleTapUnlocksPosition() {
        assertEquals(PetGesture.SINGLE, settledTaps(1, false, false))
        assertEquals(PetGesture.DOUBLE, settledTaps(2, false, false))
        assertEquals(PetGesture.TRIPLE, settledTaps(3, false, false))
        assertEquals(PetGesture.IGNORE, settledTaps(3, true, false))
        assertEquals(PetGesture.IGNORE, settledTaps(3, false, true))
    }
    @Test fun outsideClosesOnlyFullSurface() {
        assertEquals(PetGesture.SAVE, outsideGesture(true, false))
        assertEquals(PetGesture.MINIMIZE, outsideGesture(false, true))
        assertEquals(PetGesture.IGNORE, outsideGesture(false, false))
    }
    @Test fun roundTripsSavedPositionAcrossDifferentDisplaySizes() {
        val portrait = PetArea(10, 28, 330, 690)
        val landscape = PetArea(35, 14, 698, 240)
        val anchor = portrait.anchor(PetPoint(170, 359))
        assertEquals(PetAnchor(.5f, .5f), anchor)
        assertEquals(PetPoint(367, 127), landscape.locate(anchor))
    }
    @Test fun positionClampsToSafeBounds() {
        val area = PetArea(42, 18, 42, 88)
        assertEquals(PetPoint(42, 88), area.clamp(-300, 500))
        assertEquals(PetAnchor(.5f, 1f), area.anchor(PetPoint(42, 500)))
    }
    @Test fun everyReducedMotionPresetIsStatic() {
        for (motion in PetMotion.entries) assertEquals(PetTransform(), petTransform(motion, 2.5f, true))
    }
    @Test fun everyMotionKeepsThePetUpright() {
        for (motion in PetMotion.entries) for (step in 0..150) {
            val pose = petTransform(motion, step / 10f, false)
            assertTrue(pose.sx > 0f && pose.sy > 0f)
        }
    }
    @Test fun springStartsAndSettlesExactly() {
        assertEquals(0f, springFraction(0f), 0f)
        assertEquals(1f, springFraction(1f), 0f)
        assertTrue(springFraction(.35f) > .85f)
    }
    @Test fun outlineUsesValidRgbOnly() {
        assertEquals(0xFFABCDEF.toInt(), parseOutline(" #abcDEF "))
        assertNull(parseOutline("#FFF"))
        assertNull(parseOutline("#FF123456"))
        assertNull(parseOutline("not rgb"))
    }
    @Test fun approvedCharacterCatalogSizes() {
        assertEquals(12, PetShape.entries.size)
        assertEquals(15, PetEye.entries.size)
        assertEquals(8, PetMotion.entries.size)
        assertEquals(9, PetTheme.entries.size)
    }
}
