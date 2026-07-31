package dev.prep.stream

import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * This suite IS the spec. The theme: **an out-of-order event is not a new truth** — apply only
 * what's exactly next, drop the stale, and fill a gap with a replay before moving on.
 */
class StreamReducerTest {

    private fun event(seq: Long, id: String = "e$seq") = StreamEvent(EventId(id), seq, "payload-$seq")
    private fun reduce(state: StreamState, e: StreamEvent) = StreamReducer.reduce(state, e)

    // -------------------------------------------------------------- in order

    @Nested
    inner class InOrder {

        @Test
        fun `the next event in sequence is applied and advances the high-water mark`() {
            val r = reduce(StreamState(lastSeq = 5, seenIds = setOf(EventId("e5"))), event(6))
            assertIs<StreamOutcome.Applied>(r.outcome)
            assertEquals(6, r.state.lastSeq)
        }

        @Test
        fun `consecutive events apply in order`() {
            var s = StreamState()
            s = reduce(s, event(1)).state
            val r = reduce(s, event(2))
            assertIs<StreamOutcome.Applied>(r.outcome)
            assertEquals(2, r.state.lastSeq)
        }
    }

    // --------------------------------------------------------------- ignored

    @Nested
    inner class Ignored {

        @Test
        fun `a stale event at or below the high-water mark is ignored`() {
            val r = reduce(StreamState(lastSeq = 5), event(3))
            assertIs<StreamOutcome.Ignored>(r.outcome)
            assertEquals(5, r.state.lastSeq, "a stale event must not move anything")
        }

        @Test
        fun `an exact redelivery is ignored`() {
            val s = StreamState(lastSeq = 5, seenIds = setOf(EventId("e5")))
            val r = reduce(s, event(5))
            assertIs<StreamOutcome.Ignored>(r.outcome)
        }

        @Test
        fun `a duplicate id is ignored even when the seq looks in order`() {
            val s = StreamState(lastSeq = 5, seenIds = setOf(EventId("dup")))
            val r = reduce(s, event(6, id = "dup"))
            assertIs<StreamOutcome.Ignored>(r.outcome)
        }
    }

    // ------------------------------------------------------------------ gap

    @Nested
    inner class GapHandling {

        @Test
        fun `a jump in sequence is a gap that requests a replay and does not apply`() {
            val r = reduce(StreamState(lastSeq = 5), event(8))
            assertEquals(StreamOutcome.Gap(fromSeq = 6), r.outcome)
            assertEquals(5, r.state.lastSeq, "a gap must not advance the high-water mark")
            assertTrue(r.effects.contains(StreamEffect.RequestReplay(6)))
        }

        @Test
        fun `once the gap is filled by replay, events apply in order again`() {
            var s = StreamState(lastSeq = 5)
            // seq 8 arrives early → gap
            assertIs<StreamOutcome.Gap>(reduce(s, event(8)).outcome)
            // replay delivers 6, 7, 8
            s = reduce(s, event(6)).state
            s = reduce(s, event(7)).state
            val r = reduce(s, event(8))
            assertIs<StreamOutcome.Applied>(r.outcome)
            assertEquals(8, r.state.lastSeq)
        }
    }
}
