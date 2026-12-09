package com.xisland.app.pet

import org.junit.Assert.*
import org.junit.Test

class PetFaceSettingsTest {
    @Test fun freshStarterIsTheApprovedMochiLook() {
        val starter = initialPetAppearance(false)
        assertEquals(PetShape.MOCHI, starter.shape)
        assertEquals(PetTheme.PASTEL, starter.coordinatedTheme)
        assertEquals(PetEyeStyle.KAWAII_SPARKLE, starter.eyeStyle)
        assertEquals(100, starter.eyeSizePercent)
        assertEquals(100, starter.eyeSpacingPercent)
        assertTrue(starter.cheekBlush)
        assertEquals(100, starter.cheekSizePercent)
        assertEquals(80, starter.blushIntensity)
        assertTrue(starter.autoExpressions)
    }

    @Test fun aLegacySavedLookDoesNotSilentlySelectSparkleOrDimBlush() {
        assertEquals(PetEyeStyle.THEME, initialPetAppearance(true).eyeStyle)
        assertEquals(100, initialPetAppearance(true).blushIntensity)
        assertTrue(themeUsedBlush(PetTheme.PAPER))
        assertFalse(themeUsedBlush(PetTheme.AMOLED))
    }

    @Test fun applyingLookDoesNotOverrideInteractionsOrFixedExpression() {
        val p = PetAppearance(body = PetTheme.MONO, shape = PetShape.CAT, eyeStyle = PetEyeStyle.THEME,
            expression = PetEye.WINK, autoExpressions = false, motion = PetMotion.SLEEP,
            reduceMotion = true, shortcut = PetShortcut.TORCH, sizeDp = 90, restoreAfterRestart = true)
        val mochi = p.withMochiLook()
        assertEquals(PetShape.MOCHI, mochi.shape)
        assertEquals(PetEyeStyle.KAWAII_SPARKLE, mochi.eyeStyle)
        assertEquals(p.expression, mochi.expression)
        assertEquals(p.autoExpressions, mochi.autoExpressions)
        assertEquals(p.shortcut, mochi.shortcut)
        assertEquals(p.motion, mochi.motion)
        assertEquals(p.sizeDp, mochi.sizeDp)
        assertTrue(mochi.reduceMotion)
        assertTrue(mochi.restoreAfterRestart)
    }

    @Test fun eyeSpacingStaysSymmetricAndClampedAcrossStyles() {
        for (style in PetEyeStyle.entries) {
            for (spacing in listOf(-50, 70, 100, 130, 1000)) {
                assertEquals(100f, eyeCenterX(0, spacing, style) + eyeCenterX(1, spacing, style), .001f)
            }
            assertTrue(eyeCenterX(0, 100, style) > eyeCenterX(0, 130, style))
            assertEquals(eyeCenterX(1, 130, style), eyeCenterX(1, 1000, style), .001f)
        }
    }

    @Test fun independentBlushIntensityHasNoOverflowAndCanBeFullyOff() {
        assertEquals(120, scaledBlushAlpha(150, 80))
        assertEquals(0, scaledBlushAlpha(150, 0))
        assertEquals(120, scaledBlushAlpha(120, 200))
        assertEquals(0, scaledBlushAlpha(120, -50))
    }
}
