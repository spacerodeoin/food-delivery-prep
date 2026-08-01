package dev.prep.eta

import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

/**
 * This suite IS the spec. The theme: **an ETA only ticks down within a phase** — hold small
 * upward noise, surface a real delay, and know which leg dominates.
 */
class EtaCalculatorTest {

    private fun leg(kind: LegKind, secs: Int) = Leg(kind, secs)

    // ------------------------------------------------------------------ compose

    @Nested
    inner class Compose {

        @Test
        fun `the eta is the sum of the legs`() {
            val e = EtaCalculator.computeEta(listOf(leg(LegKind.TO_RESTAURANT, 120), leg(LegKind.PREP, 300), leg(LegKind.TO_CUSTOMER, 480)))
            assertEquals(900, e.totalSeconds)
        }

        @Test
        fun `the dominant leg is the one with the most time remaining`() {
            val e = EtaCalculator.computeEta(listOf(leg(LegKind.TO_RESTAURANT, 120), leg(LegKind.PREP, 300), leg(LegKind.TO_CUSTOMER, 480)))
            assertEquals(LegKind.TO_CUSTOMER, e.dominantLeg)
        }

        @Test
        fun `a fresh composed estimate is high confidence`() {
            val e = EtaCalculator.computeEta(listOf(leg(LegKind.PREP, 300)))
            assertEquals(Confidence.HIGH, e.confidence)
        }
    }

    // ------------------------------------------------------------------ smooth

    @Nested
    inner class Smooth {

        private fun eta(total: Int, dominant: LegKind = LegKind.TO_CUSTOMER, confidence: Confidence = Confidence.HIGH) =
            EtaEstimate(total, dominant, confidence)

        @Test
        fun `the first estimate is taken as-is`() {
            val fresh = eta(600)
            assertEquals(fresh, EtaCalculator.smooth(previous = null, fresh = fresh))
        }

        @Test
        fun `forward progress is accepted`() {
            val r = EtaCalculator.smooth(previous = eta(600), fresh = eta(540))
            assertEquals(540, r.totalSeconds)
        }

        @Test
        fun `a small upward wobble is held at the previous value`() {
            // +20 s of GPS/traffic noise must not make the ETA tick up.
            val r = EtaCalculator.smooth(previous = eta(600), fresh = eta(620))
            assertEquals(600, r.totalSeconds, "small noise is not a delay")
        }

        @Test
        fun `a large jump up is accepted as a real delay at low confidence`() {
            val r = EtaCalculator.smooth(previous = eta(600), fresh = eta(900))
            assertEquals(900, r.totalSeconds)
            assertEquals(Confidence.LOW, r.confidence, "a real delay is surfaced, but flagged")
        }
    }
}
