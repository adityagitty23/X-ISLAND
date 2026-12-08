package com.xisland.app.pet

import com.xisland.app.overlay.TileAction
import org.junit.Assert.*
import org.junit.Test

class QuickPanelLayoutTest {
    @Test fun allExistingControlsHaveOneRealTile() {
        assertEquals(TileAction.entries.size, quickTiles.size)
        assertEquals(TileAction.entries.toSet(), quickTiles.map { it.action }.toSet())
        assertEquals(quickTiles.size, quickTiles.map { it.glyph }.distinct().size)
    }
    @Test fun typicalWidthHasTwoRowsOfFour() {
        val columns = quickTileColumns(286f, 1f, true)
        assertEquals(4, columns)
        assertEquals(listOf(4, 4), quickTiles.chunked(columns).map { it.size })
    }
    @Test fun narrowWindowsOrLargerLabelsUseMoreRows() {
        assertEquals(3, quickTileColumns(270f, 1.35f, true))
        assertEquals(2, quickTileColumns(170f, 1f, true))
        assertEquals(1, quickTileColumns(40f, 2f, true))
        assertEquals(4, quickTileColumns(250f, 2f, false))
    }
    @Test fun everyIconHasAnAccessibleActionName() {
        assertTrue(quickTiles.all { it.caption.isNotBlank() && it.spoken.isNotBlank() })
        assertTrue(quickTiles.first { it.action == TileAction.INTERNET }.spoken.startsWith("Open Android"))
        assertTrue(quickTiles.first { it.action == TileAction.TIMER }.spoken.contains("one-minute"))
    }
}
