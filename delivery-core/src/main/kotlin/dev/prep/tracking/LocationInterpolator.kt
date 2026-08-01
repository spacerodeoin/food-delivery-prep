package dev.prep.tracking

/**
 * Pure position rendering: given the last two known fixes and a render timestamp, produce a
 * smooth position for the map — and know when to stop guessing.
 *
 * Rules the tests encode:
 *
 *  1. `renderTime` between the two fixes → linear `INTERPOLATED` position (`t = 0` at [prev],
 *     `t = 1` at [last]).
 *  2. `renderTime` before [prev] clamps to [prev] (`t = 0`).
 *  3. `renderTime` after [last], within [STALENESS_CAP_MS] of it → `EXTRAPOLATED` along the
 *     [prev]→[last] velocity (dead reckoning).
 *  4. Past the cap → `FROZEN` at [last]'s position — never fling the marker across the city.
 *  5. Degenerate equal timestamps → return [last] safely (no divide-by-zero).
 *
 * The whole point: **between updates you are guessing; past the staleness cap, stop guessing.**
 *
 * Keep it pure.
 */
object LocationInterpolator {

    /** How far past the last fix we'll dead-reckon before freezing. */
    const val STALENESS_CAP_MS: Long = 5_000

    fun positionAt(prev: Fix, last: Fix, renderTimeEpochMs: Long): RenderedPosition {
        TODO("Session 6: implement me — read LocationInterpolatorTest first, it is the spec")
    }
}
