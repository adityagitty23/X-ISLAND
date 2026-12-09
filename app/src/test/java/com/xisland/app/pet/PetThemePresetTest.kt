package com.xisland.app.pet

import org.junit.Assert.*
import org.junit.Test

class PetThemePresetTest {
    @Test fun approvedNamesKeepExistingPreferenceKeys() {
        val expected = mapOf(
            "AMOLED" to "Pure Black", "NOTHING" to "Nothing Classic", "GLASS" to "Clear Glass",
            "PAPER" to "Pastel Journal", "LIQUID" to "Clear Liquid", "HYBRID" to "Frosted Liquid",
            "MONO" to "Outline Mono", "PASTEL" to "Peach Mochi", "ANIME" to "Kawaii"
        )
        assertEquals(expected, PetTheme.entries.associate { it.name to it.preset })
        assertEquals(9, PetTheme.entries.map { it.displayName }.distinct().size)
    }

    @Test fun wholeThemeUpdatesAllMaterialsButNotBehavior() {
        val mix = PetAppearance(body = PetTheme.AMOLED, eyes = PetTheme.ANIME, panel = PetTheme.NOTHING,
            tiles = PetTheme.LIQUID, bubble = PetTheme.GLASS, shape = PetShape.CAT, reduceMotion = true,
            outline = 0xFF333333.toInt(), motion = PetMotion.SQUASH)
        assertNull(mix.coordinatedTheme)
        val result = mix.withCoordinatedTheme(PetTheme.PASTEL)
        assertEquals(PetTheme.PASTEL, result.coordinatedTheme)
        assertEquals(PetTheme.PASTEL, result.bubbleTheme)
        assertEquals(mix.copy(body = result.body, eyes = null, panel = result.panel, tiles = null, bubble = null), result)
        assertEquals(PetTheme.GLASS, mix.bubbleTheme)
    }

    @Test fun independentBubbleTracksPanelOnlyWhenLinked() {
        val base = PetAppearance(panel = PetTheme.HYBRID)
        assertEquals(PetTheme.HYBRID, base.bubbleTheme)
        val custom = base.copy(bubble = PetTheme.MONO).copy(panel = PetTheme.LIQUID)
        assertEquals(PetTheme.MONO, custom.bubbleTheme)
    }

    @Test fun monoAndPaperOutlinesAreOptionalWithExplicitCustomPrecedence() {
        val mono = PetAppearance(body = PetTheme.MONO)
        assertEquals(0xFF222222.toInt(), mono.bodyOutline()?.color)
        assertEquals(0xFFFFF1D8.toInt(), mono.copy(body = PetTheme.PAPER).bodyOutline()?.color)
        assertNull(mono.copy(themeOutline = false).bodyOutline())
        assertNull(mono.copy(body = PetTheme.AMOLED).bodyOutline())
        assertEquals(13, mono.copy(outline = 13).bodyOutline()?.color)
    }

    @Test fun foundationColorsAreLegibleAndAmoledIsPureBlack() {
        for (theme in PetTheme.entries) {
            assertTrue(theme.name, contrastRatio(theme.panelInk.toInt(), theme.panel.toInt()) >= 4.5)
            assertTrue(theme.name, contrastRatio(theme.tileInk, theme.tile.toInt()) >= 4.5)
        }
        assertEquals(0xFF000000L, PetTheme.AMOLED.body)
        assertEquals(0xFF000000L, PetTheme.AMOLED.panel)
        assertEquals(0xFFF5CDB7L, PetTheme.PASTEL.body)
    }
}
