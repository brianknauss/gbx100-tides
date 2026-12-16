package io.github.brianknauss.gbx100tides.provider

import io.github.brianknauss.gbx100tides.domain.model.Station
import io.github.brianknauss.gbx100tides.domain.model.TideEvent
import io.github.brianknauss.gbx100tides.domain.model.TideSample
import java.time.LocalDate

sealed interface StationQuery {
    data class ByName(val text: String) : StationQuery
    data class Near(val latitude: Double, val longitude: Double) : StationQuery
}

data class StationHit(
    val station: Station,
    /** Distance from the query point; null for a name search without a reference location. */
    val distanceKm: Double?,
)

enum class HeightInterval { SIX_MINUTES, HOURLY }

/**
 * A source of tide predictions. v1 implementation: NOAA CO-OPS (REQUIREMENTS §4.1).
 * Dates are station-local and the range is inclusive.
 */
interface TideProvider {
    suspend fun station(id: String): Station

    /** Results sorted by distance, harmonic stations first on ties (FR-1). */
    suspend fun searchStations(query: StationQuery): List<StationHit>

    suspend fun hilo(stationId: String, from: LocalDate, through: LocalDate): List<TideEvent>

    /** Harmonic stations only; a subordinate station cannot serve continuous heights. */
    suspend fun heights(
        stationId: String,
        from: LocalDate,
        through: LocalDate,
        interval: HeightInterval,
    ): List<TideSample>
}
