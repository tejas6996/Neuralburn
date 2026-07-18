package com.neuralburn.core.util

import java.time.LocalDate
import java.time.ZoneId

/**
 * Abstraction over "now" so streak / rotation logic is deterministic in tests.
 */
interface Clock {
    fun nowMillis(): Long
    fun today(): LocalDate
}

class SystemClock(private val zoneId: ZoneId = ZoneId.systemDefault()) : Clock {
    override fun nowMillis(): Long = System.currentTimeMillis()
    override fun today(): LocalDate = LocalDate.now(zoneId)
}
