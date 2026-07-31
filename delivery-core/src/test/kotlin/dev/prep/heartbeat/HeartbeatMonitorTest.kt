package dev.prep.heartbeat

import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * This suite IS the spec. The theme: **silence is not death** — a quiet socket gets a probing
 * ping; only sustained silence past the dead threshold is a reconnect.
 */
class HeartbeatMonitorTest {

    private val t0 = 1_785_000_000_000L
    private fun state(lastInbound: Long) = HeartbeatState(lastInbound)
    private fun reduce(s: HeartbeatState, e: HeartbeatEvent) = HeartbeatMonitor.reduce(s, e)

    // ------------------------------------------------------------------- inbound

    @Nested
    inner class Inbound {

        @Test
        fun `any inbound frame resets the liveness clock`() {
            val r = reduce(state(t0), HeartbeatEvent.Inbound(t0 + 20_000))
            assertEquals(HeartbeatState(t0 + 20_000), r.state)
            assertTrue(r.effects.isEmpty())
        }
    }

    // ------------------------------------------------------------------- ticks

    @Nested
    inner class Ticks {

        @Test
        fun `a tick with recent activity is alive and does nothing`() {
            val r = reduce(state(t0), HeartbeatEvent.Tick(t0 + 5_000))
            assertEquals(state(t0), r.state)
            assertTrue(r.effects.isEmpty())
        }

        @Test
        fun `a tick past the quiet threshold sends a ping, not a reconnect`() {
            val r = reduce(state(t0), HeartbeatEvent.Tick(t0 + HeartbeatMonitor.QUIET_THRESHOLD_MS + 1))
            assertTrue(r.effects.contains(HeartbeatEffect.SendPing))
            assertTrue(r.effects.none { it is HeartbeatEffect.Reconnect }, "quiet is not dead")
        }

        @Test
        fun `a tick past the dead threshold reconnects`() {
            val r = reduce(state(t0), HeartbeatEvent.Tick(t0 + HeartbeatMonitor.DEAD_THRESHOLD_MS + 1))
            assertTrue(r.effects.contains(HeartbeatEffect.Reconnect))
        }

        @Test
        fun `a pong after going quiet restores liveness`() {
            var s = state(t0)
            // goes quiet
            reduce(s, HeartbeatEvent.Tick(t0 + 20_000)).also { assertTrue(it.effects.contains(HeartbeatEffect.SendPing)) }
            // pong arrives
            s = reduce(s, HeartbeatEvent.Inbound(t0 + 20_500)).state
            // next tick is alive again
            val r = reduce(s, HeartbeatEvent.Tick(t0 + 22_000))
            assertTrue(r.effects.isEmpty(), "the pong proved it alive")
        }
    }

    // ------------------------------------------------------------------ classify

    @Nested
    inner class Classify {

        @Test
        fun `classify is alive below the quiet threshold`() {
            assertEquals(Liveness.ALIVE, HeartbeatMonitor.classify(state(t0), t0 + 5_000))
        }

        @Test
        fun `classify is quiet between the thresholds`() {
            assertEquals(Liveness.QUIET, HeartbeatMonitor.classify(state(t0), t0 + 20_000))
        }

        @Test
        fun `classify is dead past the dead threshold`() {
            assertEquals(Liveness.DEAD, HeartbeatMonitor.classify(state(t0), t0 + 31_000))
        }
    }
}
