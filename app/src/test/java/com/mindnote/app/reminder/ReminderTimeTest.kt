package com.mindnote.app.reminder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

class ReminderTimeTest {
    @Test
    fun `with local time preserves the selected date`() {
        val timestamp = Instant.parse("2026-06-10T10:20:00Z").toEpochMilli()

        val result = ReminderTime.withLocalTime(timestamp, 18, 45, "UTC")

        assertEquals(
            Instant.parse("2026-06-10T18:45:00Z"),
            Instant.ofEpochMilli(result)
        )
    }

    @Test
    fun `zone conversion stores an absolute instant`() {
        val timestamp = Instant.parse("2026-06-10T10:20:00Z").toEpochMilli()

        val cairo = ReminderTime.withLocalTime(timestamp, 10, 20, "Africa/Cairo")
        val utc = ReminderTime.withLocalTime(timestamp, 10, 20, "UTC")

        assertNotEquals(cairo, utc)
        assertEquals(
            LocalDateTime.of(2026, 6, 10, 10, 20),
            Instant.ofEpochMilli(cairo).atZone(ZoneId.of("Africa/Cairo")).toLocalDateTime()
        )
    }

    @Test
    fun `spring forward moves a nonexistent local time forward`() {
        val date = Instant.parse("2026-03-08T00:00:00Z").toEpochMilli()
        val original = Instant.parse("2026-03-07T12:00:00Z").toEpochMilli()

        val result = ReminderTime.combineDateAndTime(
            date,
            original,
            "America/New_York"
        )

        val local = Instant.ofEpochMilli(result).atZone(ZoneId.of("America/New_York"))
        assertTrue(local.hour >= 3)
    }

    @Test
    fun `invalid zone falls back to the system zone`() {
        val fallback = ReminderTime.zoneOrSystem("not/a-zone")

        assertEquals(ZoneId.systemDefault(), fallback)
    }
}
