package dev.prep.tracking

/** A location fix from the driver's stream. */
data class Fix(val lat: Double, val lng: Double, val atEpochMs: Long)

/** How a rendered position was derived — its trustworthiness, in effect. */
enum class PositionSource {
    /** The render time falls between two real fixes: honest interpolation. */
    INTERPOLATED,

    /** The render time is ahead of the last fix, within the staleness cap: a dead-reckoned guess. */
    EXTRAPOLATED,

    /** Too long since the last fix: stop guessing and hold the last known position. */
    FROZEN,
}

/** A position to draw on the map, tagged with how much to trust it. */
data class RenderedPosition(val lat: Double, val lng: Double, val source: PositionSource)
