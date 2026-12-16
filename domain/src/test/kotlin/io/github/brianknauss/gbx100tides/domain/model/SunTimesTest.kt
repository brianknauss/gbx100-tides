package io.github.brianknauss.gbx100tides.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class SunTimesTest {
    private val zone = ZoneId.of("America/Los_Angeles")
    private val date = LocalDate.of(2026, 6, 21)

    @Test
    fun daylightIsSunsetMinusSunrise() {
        val sun = SunTimes(
            date,
            ZonedDateTime.of(date.atTime(5, 50), zone),
            ZonedDateTime.of(date.atTime(20, 30), zone),
        )
        assertEquals(Duration.ofHours(14).plusMinutes(40), sun.daylight)
    }

    @Test
    fun daylightIsNullWithoutSunset() {
        assertNull(SunTimes(date, ZonedDateTime.of(date.atTime(5, 50), zone), null).daylight)
    }
}
