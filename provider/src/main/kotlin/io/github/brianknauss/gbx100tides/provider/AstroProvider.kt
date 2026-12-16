package io.github.brianknauss.gbx100tides.provider

import io.github.brianknauss.gbx100tides.domain.model.MoonInfo
import io.github.brianknauss.gbx100tides.domain.model.SunTimes
import io.github.brianknauss.gbx100tides.domain.model.TideCycle
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Local astronomical computation, with no network (REQUIREMENTS §4.2, FR-4). */
interface AstroProvider {
    fun sunTimes(latitude: Double, longitude: Double, date: LocalDate, zone: ZoneId): SunTimes

    fun moon(at: Instant): MoonInfo

    fun tideCycle(moon: MoonInfo): TideCycle
}
