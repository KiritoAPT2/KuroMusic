package com.kuromusic

import com.kuromusic.ui.support.SupportPromptSchedule
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SupportPromptScheduleTest {

    @Test
    fun `the first prompt waits five minutes of playback`() {
        assertFalse(SupportPromptSchedule.firstDue(SupportPromptSchedule.FirstAfterMs - 1))
        assertTrue(SupportPromptSchedule.firstDue(SupportPromptSchedule.FirstAfterMs))
    }

    @Test
    fun `two asks never land closer than twelve hours`() {
        val now = 1_900_000_000_000L
        assertTrue(SupportPromptSchedule.tooSoon(now - SupportPromptSchedule.MinGapMs + 1, now))
        assertFalse(SupportPromptSchedule.tooSoon(now - SupportPromptSchedule.MinGapMs, now))
    }

    @Test
    fun `a week window ends after seven days`() {
        val now = 1_900_000_000_000L
        assertTrue(
            SupportPromptSchedule.windowRunning(
                firstShown = true,
                windowStart = now - SupportPromptSchedule.WeekMs + 1,
                now = now,
            ),
        )
        assertFalse(
            SupportPromptSchedule.windowRunning(
                firstShown = true,
                windowStart = now - SupportPromptSchedule.WeekMs,
                now = now,
            ),
        )
        assertFalse(
            SupportPromptSchedule.windowRunning(
                firstShown = false,
                windowStart = now,
                now = now,
            ),
        )
    }

    @Test
    fun `overdue slots come due as one ask`() {
        val now = 1_900_000_000_000L
        assertTrue(SupportPromptSchedule.slotDue(listOf(now - 1, now - 1_000), now))
        assertFalse(SupportPromptSchedule.slotDue(listOf(now + 1), now))
        assertFalse(SupportPromptSchedule.slotDue(emptyList(), now))
    }

    @Test
    fun `the app open ask waits for its slot`() {
        val now = 1_900_000_000_000L
        assertFalse(SupportPromptSchedule.openDue(0L, now))
        assertFalse(SupportPromptSchedule.openDue(now + 1, now))
        assertTrue(SupportPromptSchedule.openDue(now, now))
    }
}
