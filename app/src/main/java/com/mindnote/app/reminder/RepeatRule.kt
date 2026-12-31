package com.mindnote.app.reminder

import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZonedDateTime
import java.time.ZoneId

object RepeatRule {
    fun nextOccurrence(rule: String?, fromMillis: Long, zoneId: String): Long? {
        if (rule.isNullOrBlank()) return null
        val zone = runCatching { ZoneId.of(zoneId) }.getOrElse { ZoneId.systemDefault() }
        val from = Instant.ofEpochMilli(fromMillis).atZone(zone)
        return when {
            rule == "DAILY" -> from.plusDays(1).toInstant().toEpochMilli()
            rule.startsWith("WEEKLY:") -> {
                val days = rule.removePrefix("WEEKLY:")
                    .split(',')
                    .filter(String::isNotBlank)
                    .map(String::toInt)
                    .filter { it in 1..7 }
                    .toSet()
                require(days.isNotEmpty()) { "Weekly repeat has no valid days" }
                var candidate = from.plusDays(1).withHour(from.hour).withMinute(from.minute).withSecond(from.second).withNano(0)
                while (candidate.dayOfWeek.value !in days) candidate = candidate.plusDays(1)
                candidate.toInstant().toEpochMilli()
            }
            rule.startsWith("MONTHLY:") -> {
                val day = rule.removePrefix("MONTHLY:").toInt()
                require(day in 1..31) { "Invalid monthly repeat day" }
                var month = YearMonth.from(from.plusMonths(1))
                var candidateDate: LocalDate = month.atDay(day.coerceAtMost(month.lengthOfMonth()))
                while (!candidateDate.atTime(from.toLocalTime()).atZone(zone).isAfter(from)) {
                    month = month.plusMonths(1)
                    candidateDate = month.atDay(day.coerceAtMost(month.lengthOfMonth()))
                }
                ZonedDateTime.of(
                    candidateDate,
                    from.toLocalTime(),
                    zone
                ).toInstant().toEpochMilli()
            }
            else -> null
        }
    }

    fun description(rule: String?): String = when {
        rule == null -> ""
        rule == "DAILY" -> "Daily"
        rule.startsWith("WEEKLY:") -> "Weekly"
        rule.startsWith("MONTHLY:") -> "Monthly"
        else -> "Custom"
    }
}
