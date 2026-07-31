package dev.prep.reconnect

import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * This suite IS the spec. The theme: **a reconnect is not a fresh start** — resume the missed
 * events while the server still has them; only snapshot once the window has passed.
 */
class ReconnectPolicyTest {

    private val t0 = 1_785_000_000_000L

    // ------------------------------------------------------------------- backoff

    @Nested
    inner class Backoff {

        @Test
        fun `backoff is exponential in the attempt`() {
            assertEquals(500, ReconnectPolicy.backoffMs(1))
            assertEquals(1_000, ReconnectPolicy.backoffMs(2))
            assertEquals(2_000, ReconnectPolicy.backoffMs(3))
        }

        @Test
        fun `backoff is capped`() {
            assertEquals(ReconnectPolicy.MAX_DELAY_MS, ReconnectPolicy.backoffMs(20))
        }
    }

    // -------------------------------------------------------------------- jitter

    @Nested
    inner class Jitter {

        @Test
        fun `full jitter at fraction zero is zero and at half is half`() {
            assertEquals(0, ReconnectPolicy.withJitter(4_000, 0.0))
            assertEquals(2_000, ReconnectPolicy.withJitter(4_000, 0.5))
        }

        @Test
        fun `full jitter stays within the delay window`() {
            listOf(0.0, 0.3, 0.5, 0.99).forEach { f ->
                val j = ReconnectPolicy.withJitter(4_000, f)
                assertTrue(j in 0 until 4_000, "jitter $j for $f escaped [0, 4000)")
            }
        }
    }

    // -------------------------------------------------------------------- resume

    @Nested
    inner class Resume {

        @Test
        fun `a recent drop with a last-event-id resumes from it`() {
            val r = ReconnectPolicy.resume(EventId("evt-42"), disconnectedAtEpochMs = t0, nowEpochMs = t0 + 10_000)
            assertEquals(ResumeStrategy.Resume(EventId("evt-42")), r)
        }

        @Test
        fun `a drop past the resume window takes a full snapshot`() {
            val r = ReconnectPolicy.resume(
                EventId("evt-42"),
                disconnectedAtEpochMs = t0,
                nowEpochMs = t0 + ReconnectPolicy.RESUME_WINDOW_MS + 1,
            )
            assertEquals(ResumeStrategy.Snapshot, r, "the server no longer retains those events")
        }

        @Test
        fun `no last-event-id always snapshots`() {
            assertEquals(ResumeStrategy.Snapshot, ReconnectPolicy.resume(null, t0, t0 + 1_000))
        }

        @Test
        fun `exactly at the window boundary still resumes`() {
            val r = ReconnectPolicy.resume(EventId("e"), t0, t0 + ReconnectPolicy.RESUME_WINDOW_MS)
            assertEquals(ResumeStrategy.Resume(EventId("e")), r)
        }
    }
}
