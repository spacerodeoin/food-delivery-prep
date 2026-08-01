package dev.prep.pushsync

import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

/**
 * This suite IS the spec. The theme: **a push is a hint to resync, not the truth** — dedup it
 * against the socket, drop the stale, and only resync when it's genuinely ahead.
 */
class PushReconcilerTest {

    private fun push(seq: Long, id: String = "evt-$seq") = PushNotification("ord-1", seq, EventId(id))

    // ------------------------------------------------------------------- ignore

    @Nested
    inner class Ignore {

        @Test
        fun `a push whose event was already applied over the socket is ignored`() {
            val r = PushReconciler.reconcile(localSeq = 5, seenEventIds = setOf(EventId("evt-6")), push = push(6, "evt-6"))
            assertIs<PushDecision.Ignore>(r)
        }

        @Test
        fun `a stale push at or below the local sequence is ignored`() {
            val r = PushReconciler.reconcile(localSeq = 10, seenEventIds = emptySet(), push = push(4))
            assertIs<PushDecision.Ignore>(r)
        }
    }

    // ------------------------------------------------------------------- resync

    @Nested
    inner class Resync {

        @Test
        fun `a push ahead of local triggers a resync from the next sequence`() {
            val r = PushReconciler.reconcile(localSeq = 5, seenEventIds = emptySet(), push = push(9))
            assertEquals(PushDecision.Resync(fromSeq = 6), r)
        }

        @Test
        fun `an unseen push exactly one ahead still resyncs`() {
            val r = PushReconciler.reconcile(localSeq = 5, seenEventIds = emptySet(), push = push(6))
            assertEquals(PushDecision.Resync(fromSeq = 6), r)
        }

        @Test
        fun `dedup takes precedence over the ahead check`() {
            // seq is ahead, but we've already applied this exact event via the socket.
            val r = PushReconciler.reconcile(localSeq = 5, seenEventIds = setOf(EventId("evt-9")), push = push(9, "evt-9"))
            assertIs<PushDecision.Ignore>(r)
        }
    }
}
