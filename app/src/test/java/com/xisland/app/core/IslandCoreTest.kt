package com.xisland.app.core

import org.junit.Assert.*
import org.junit.Test

class IslandCoreTest {
    @Test fun timerPausesResumesAndClampsAtZero() {
        val timer = IslandClock.timer(60, 1000)
        assertEquals(50000L, timer.milliseconds(11000))
        val paused = timer.toggle(11000)
        assertFalse(paused.running)
        assertEquals(50000L, paused.milliseconds(91000))
        val resumed = paused.toggle(91000)
        assertEquals(1000L, resumed.milliseconds(140000))
        assertTrue(resumed.done(141000))
        assertEquals(0L, resumed.milliseconds(150000))
    }

    @Test fun stopwatchDoesNotCountPausedTime() {
        val watch = IslandClock.stopwatch(0).toggle(5000).toggle(15000)
        assertEquals(7000L, watch.milliseconds(17000))
    }

    @Test fun countdownRoundsUpButStopwatchRoundsDown() {
        assertEquals("00:01", clockLabel(ClockKind.TIMER, 1))
        assertEquals("00:00", clockLabel(ClockKind.STOPWATCH, 999))
        assertEquals("1:00:01", clockLabel(ClockKind.TIMER, 3600001))
    }

    @Test fun cameraAlignmentAndCalibratedFallbackAreClamped() {
        assertEquals(Anchor(541, 9), anchorFor(1080, 360, 90, 60, Bounds(525, 30, 557, 78), 0, 0))
        assertEquals(Anchor(900, 55), anchorFor(1080, 360, 90, 60, null, 1000, 40))
        assertEquals(Anchor(180, 0), anchorFor(1080, 360, 90, 10, null, -1000, -40))
    }
    @Test fun compactHeightFollowsBothSliderEndsEvenWithATallCutout() {
        val cutout = Bounds(518, 0, 562, 136)
        val config = IslandConfig()
        val short = compactSizeFor(config.copy(heightDp = 24), 2.625f, cutout, hasActivity = false)
        val tall = compactSizeFor(config.copy(heightDp = 48), 2.625f, cutout, hasActivity = false)
        assertEquals(63, short.heightPx)
        assertEquals(126, tall.heightPx)
        assertEquals(short.widthPx, tall.widthPx)

        val shortAnchor = anchorFor(1080, short.widthPx, short.heightPx, 0, cutout, 0, 0)
        val tallAnchor = anchorFor(1080, tall.widthPx, tall.heightPx, 0, cutout, 0, 0)
        assertEquals(540, shortAnchor.center)
        assertEquals(shortAnchor.center, tallAnchor.center)
        assertEquals(68, shortAnchor.top + short.heightPx / 2)
        assertEquals(68, tallAnchor.top + tall.heightPx / 2)
    }

    @Test fun ringAndActivitySizingKeepTheirWidthRulesWithoutOverridingHeight() {
        val cutout = Bounds(490, 0, 590, 141)
        val ring = IslandConfig(shape = IslandShape.RING, heightDp = 24)
        assertEquals(CompactSize(116, 48), compactSizeFor(ring, 2f, cutout, hasActivity = false))
        assertEquals(CompactSize(236, 48), compactSizeFor(ring, 2f, cutout, hasActivity = true))
        assertEquals(CompactSize(54, 48), compactSizeFor(ring, 2f, null, hasActivity = false))
    }
}
