package com.zenfish.app.core.common

import java.time.Clock
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Provides current timestamps and calendar date keys for deterministic testing.
 */
interface TimeProvider {
    /** Returns current epoch time in milliseconds. */
    fun nowMillis(): Long

    /** Returns today's calendar key in `yyyy-MM-dd` format. */
    fun todayDateKey(): String

    /** Returns ordered calendar keys covering the past [days] days ending today. */
    fun recentDateKeys(days: Int): List<String>
}

/**
 * Production [TimeProvider] backed by [Clock.systemDefaultZone].
 */
class SystemTimeProvider(
    private val clock: Clock = Clock.systemDefaultZone()
) : TimeProvider {

    override fun nowMillis(): Long = clock.millis()

    override fun todayDateKey(): String = LocalDate.now(clock).format(DATE_FORMATTER)

    override fun recentDateKeys(days: Int): List<String> {
        if (days <= 0) return emptyList()
        val today = LocalDate.now(clock)
        return (days - 1 downTo 0).map { offset ->
            today.minusDays(offset.toLong()).format(DATE_FORMATTER)
        }
    }

    private companion object {
        val DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    }
}
