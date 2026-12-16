package io.github.brianknauss.gbx100tides.domain.model

import java.time.ZoneId

/**
 * Harmonic stations serve any prediction interval; subordinate stations serve
 * high/low (hilo) only, so they cannot fill the watch's tide graph (REQUIREMENTS §4.1).
 */
enum class StationType { HARMONIC, SUBORDINATE }

/** A NOAA CO-OPS tide station. Field mapping from the Metadata API is TODO until fixtures are valid. */
data class Station(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val zone: ZoneId,
    val type: StationType,
)
