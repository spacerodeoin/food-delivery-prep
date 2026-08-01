package dev.prep.tracking

import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

/**
 * This suite IS the spec. Coordinates and times are chosen so the arithmetic is exact. The
 * theme: **between updates you are guessing; past the staleness cap, stop guessing.**
 */
class LocationInterpolatorTest {

    private val t0 = 1_785_000_000_000L
    // prev at t0 = (0.0, 0.0); last 2 s later at (0.002, 0.0). Velocity = 1e-6 deg/ms in lat.
    private val prev = Fix(lat = 0.0, lng = 0.0, atEpochMs = t0)
    private val last = Fix(lat = 0.002, lng = 0.0, atEpochMs = t0 + 2_000)

    private fun at(renderTime: Long) = LocationInterpolator.positionAt(prev, last, renderTime)
    private val eps = 1e-9

    // ------------------------------------------------------------- interpolate

    @Nested
    inner class Interpolate {

        @Test
        fun `the midpoint interpolates halfway`() {
            val p = at(t0 + 1_000)
            assertEquals(0.001, p.lat, eps)
            assertEquals(PositionSource.INTERPOLATED, p.source)
        }

        @Test
        fun `a quarter of the way interpolates a quarter`() {
            assertEquals(0.0005, at(t0 + 500).lat, eps)
        }

        @Test
        fun `at the last fix time it equals the last fix`() {
            val p = at(t0 + 2_000)
            assertEquals(0.002, p.lat, eps)
        }

        @Test
        fun `a render time before the first fix clamps to it`() {
            val p = at(t0 - 1_000)
            assertEquals(0.0, p.lat, eps)
            assertEquals(PositionSource.INTERPOLATED, p.source)
        }
    }

    // ------------------------------------------------------------- extrapolate

    @Nested
    inner class Extrapolate {

        @Test
        fun `just past the last fix, within the cap, dead-reckons forward`() {
            // 1 s past last at velocity 1e-6/ms → 0.002 + 0.001 = 0.003.
            val p = at(t0 + 3_000)
            assertEquals(0.003, p.lat, eps)
            assertEquals(PositionSource.EXTRAPOLATED, p.source)
        }

        @Test
        fun `past the staleness cap it freezes at the last position`() {
            val p = at(t0 + 2_000 + LocationInterpolator.STALENESS_CAP_MS + 1_000)
            assertEquals(0.002, p.lat, eps, "frozen at the last known fix, not flung ahead")
            assertEquals(PositionSource.FROZEN, p.source)
        }

        @Test
        fun `exactly at the cap it is still extrapolating, not frozen`() {
            val p = at(t0 + 2_000 + LocationInterpolator.STALENESS_CAP_MS)
            assertEquals(PositionSource.EXTRAPOLATED, p.source)
        }
    }

    // ------------------------------------------------------------- degenerate

    @Nested
    inner class Degenerate {

        @Test
        fun `two fixes with the same timestamp return the last safely`() {
            val same = Fix(0.005, 0.0, t0)
            val p = LocationInterpolator.positionAt(Fix(0.0, 0.0, t0), same, t0)
            assertEquals(0.005, p.lat, eps)
        }
    }
}
