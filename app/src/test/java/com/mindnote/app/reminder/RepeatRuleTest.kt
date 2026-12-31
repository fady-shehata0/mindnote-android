package com.mindnote.app.reminder

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class RepeatRuleTest {
    @Test
    fun dailyKeepsLocalTime() {
        val from = Instant.parse("2026-03-28T08:30:00Z").toEpochMilli()
        val next = RepeatRule.nextOccurrence("DAILY", from, "Africa/Cairo")!!
        assertEquals(
            Instant.ofEpochMilli(from)
                .atZone(ZoneId.of("Africa/Cairo"))
                .plusDays(1)
                .toInstant(),
            Instant.ofEpochMilli(next)
        )
    }

    @Test
    fun weeklyFindsRequestedDay() {
        val from = Instant.parse("2026-06-01T08:00:00Z").toEpochMilli()
        val next = RepeatRule.nextOccurrence("WEEKLY:3", from, "UTC")!!
        assertEquals(3, Instant.ofEpochMilli(next).atZone(ZoneId.of("UTC")).dayOfWeek.value)
    }

    @Test
    fun monthlyClampsThirtyOneToShortMonth() {
        val from = Instant.parse("2026-01-31T10:00:00Z").toEpochMilli()
        val next = RepeatRule.nextOccurrence("MONTHLY:31", from, "UTC")!!
        assertEquals(28, Instant.ofEpochMilli(next).atZone(ZoneId.of("UTC")).dayOfMonth)
    }

    @Test
    fun dailyHandlesDstByLocalCalendar() {
        val from = Instant.parse("2026-03-08T05:30:00Z").toEpochMilli()
        val next = RepeatRule.nextOccurrence("DAILY", from, "America/New_York")!!
        val local = Instant.ofEpochMilli(next).atZone(ZoneId.of("America/New_York"))
        assertEquals(0, local.hour)
        assertEquals(30, local.minute)
    }
}
