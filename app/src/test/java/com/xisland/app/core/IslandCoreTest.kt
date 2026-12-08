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
}
