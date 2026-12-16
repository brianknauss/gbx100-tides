package io.github.brianknauss.gbx100tides.domain.model

import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime

/**
 * Station-local sunrise and sunset (watch elements 2, 3). Either is null when the
 * sun does not rise or set that day.
 */
data class SunTimes(
    val date: LocalDate,
    val sunrise: ZonedDateTime?,
    val sunset: ZonedDateTime?,
) {
    /** Sunshine hours (watch element 9), or null when sunrise or sunset is missing. */
    val daylight: Duration?
        get() = if (sunrise != null && sunset != null) Duration.between(sunrise, sunset) else null
}

/** Moon age in days since the last new moon (watch element 4). */
data class MoonInfo(val ageDays: Double)

/** The watch's tide-cycle class (element 7). */
enum class TideCycle { SPRING, HALF, NEAP }
