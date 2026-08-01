package dev.prep.batching

import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * This suite IS the spec. The theme: **a batch is an ordered set of stops with precedence** —
 * pick up before you drop off, and don't pick up food that isn't ready.
 */
class StopSequencerTest {

    private fun pickup(order: String, ready: Boolean = true) = Stop("P-$order", StopKind.PICKUP, order, ready)
    private fun dropoff(order: String) = Stop("D-$order", StopKind.DROPOFF, order)

    // ------------------------------------------------------------------ next stop

    @Nested
    inner class Next {

        @Test
        fun `the next stop is the first ready pickup`() {
            val r = StopSequencer.nextStop(listOf(pickup("1"), dropoff("1"), pickup("2"), dropoff("2")))
            assertEquals(NextStop.Go(pickup("1")), r)
        }

        @Test
        fun `an unready pickup is skipped for a ready one`() {
            val r = StopSequencer.nextStop(listOf(pickup("1", ready = false), pickup("2", ready = true), dropoff("1"), dropoff("2")))
            assertEquals(NextStop.Go(pickup("2")), r)
        }

        @Test
        fun `a dropoff is not actionable until its pickup is done`() {
            // Both remaining: the dropoff can't go; the pickup can.
            val r = StopSequencer.nextStop(listOf(dropoff("1"), pickup("1")))
            assertEquals(NextStop.Go(pickup("1")), r)
        }

        @Test
        fun `once the pickup is done its dropoff becomes actionable`() {
            val r = StopSequencer.nextStop(listOf(dropoff("1")))
            assertEquals(NextStop.Go(dropoff("1")), r, "the pickup is no longer in the remaining list")
        }

        @Test
        fun `nothing actionable is a wait`() {
            // An unready pickup, and a dropoff still waiting on that same pickup.
            val r = StopSequencer.nextStop(listOf(pickup("1", ready = false), dropoff("1")))
            assertIs<NextStop.Waiting>(r)
        }
    }

    // ------------------------------------------------------------------ validity

    @Nested
    inner class Validity {

        @Test
        fun `a sequence with each pickup before its dropoff is valid`() {
            assertTrue(StopSequencer.isValidSequence(listOf(pickup("1"), pickup("2"), dropoff("1"), dropoff("2"))))
        }

        @Test
        fun `a dropoff before its pickup is invalid`() {
            assertFalse(StopSequencer.isValidSequence(listOf(dropoff("1"), pickup("1"))))
        }

        @Test
        fun `a dropoff with no pickup is invalid`() {
            assertFalse(StopSequencer.isValidSequence(listOf(dropoff("1"))))
        }
    }
}
