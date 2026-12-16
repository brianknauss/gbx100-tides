package io.github.brianknauss.gbx100tides.domain.model

import java.time.Instant

enum class LengthUnit { FEET, METERS }

/** Tide datum. The watch uses MLLW (REQUIREMENTS §3.3). */
enum class Datum { MLLW }

data class TideHeight(
    val value: Double,
    val unit: LengthUnit,
    val datum: Datum = Datum.MLLW,
)

enum class TideEventKind { HIGH, LOW }

/** One high or low tide prediction (watch element 6). */
data class TideEvent(
    val time: Instant,
    val height: TideHeight,
    val kind: TideEventKind,
)

/** One point on the continuous prediction curve (watch elements 5 and 8). */
data class TideSample(
    val time: Instant,
    val height: TideHeight,
)
