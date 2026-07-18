package com.neuralburn.core.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Streak bookkeeping is done on ISO-8601 local dates (yyyy-MM-dd) stored as
 * Strings in [com.neuralburn.domain.model.UserProfile.lastActiveDate].
 */
object DateUtils {
    private val ISO: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun format(date: LocalDate): String = date.format(ISO)

    fun parseOrNull(value: String?): LocalDate? =
        if (value.isNullOrBlank()) null else runCatching { LocalDate.parse(value, ISO) }.getOrNull()

    /** Whole days from [from] to [to] (negative if [to] is earlier). */
    fun daysBetween(from: LocalDate, to: LocalDate): Long =
        java.time.temporal.ChronoUnit.DAYS.between(from, to)
}
