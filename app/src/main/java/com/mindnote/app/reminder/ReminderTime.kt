package com.mindnote.app.reminder

import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

object ReminderTime {
    fun combineDateAndTime(
        dateInUtc: Long,
        currentTimestamp: Long,
        zoneId: String
    ): Long {
        val zone = zoneOrSystem(zoneId)
        val date = Instant.ofEpochMilli(dateInUtc).atZone(ZoneOffset.UTC).toLocalDate()
        val current = Instant.ofEpochMilli(currentTimestamp).atZone(zone).toLocalTime()
        return date.atTime(current).atZone(zone).toInstant().toEpochMilli()
    }

    fun withLocalTime(timestamp: Long, hour: Int, minute: Int, zoneId: String): Long {
        val zone = zoneOrSystem(zoneId)
        return Instant.ofEpochMilli(timestamp)
            .atZone(zone)
            .toLocalDate()
            .atTime(LocalTime.of(hour, minute))
            .atZone(zone)
            .toInstant()
            .toEpochMilli()
    }

    fun zoneOrSystem(zoneId: String): ZoneId = runCatching { ZoneId.of(zoneId) }
        .getOrElse { ZoneId.systemDefault() }
}
