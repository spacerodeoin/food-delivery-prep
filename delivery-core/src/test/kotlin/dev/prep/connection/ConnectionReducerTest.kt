package dev.prep.connection

import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * This suite IS the spec. The theme: **a dropped connection is not a stopped order** — only
 * the user closing the screen is terminal, and an open socket is not a subscribed one.
 */
class ConnectionReducerTest {

    private val now = 1_785_000_000_000L
    private fun reduce(state: ConnectionState, event: ConnectionEvent) = ConnectionReducer.reduce(state, event)

    // ---------------------------------------------------------------- connect

    @Nested
    inner class Connect {

        @Test
        fun `open requested from disconnected connects and opens the socket`() {
            val r = reduce(ConnectionState.Disconnected, ConnectionEvent.OpenRequested(now))
            assertEquals(ConnectionState.Connecting(now), r.state)
            assertTrue(r.effects.contains(ConnectionEffect.OpenSocket))
        }

        @Test
        fun `opened moves connecting to connected and subscribes`() {
            val r = reduce(ConnectionState.Connecting(now), ConnectionEvent.Opened(now + 200))
            assertEquals(ConnectionState.Connected(now + 200), r.state)
            assertTrue(r.effects.contains(ConnectionEffect.Subscribe), "open is not subscribed; must subscribe")
        }

        @Test
        fun `opening while already connected is a no-op`() {
            val connected = ConnectionState.Connected(now)
            val r = reduce(connected, ConnectionEvent.Opened(now + 1))
            assertEquals(connected, r.state)
            assertTrue(r.effects.isEmpty())
        }
    }

    // --------------------------------------------------- a drop is not terminal

    @Nested
    inner class Reconnect {

        @Test
        fun `a drop moves connected to reconnecting and schedules a reconnect`() {
            val r = reduce(ConnectionState.Connected(now), ConnectionEvent.Dropped(now + 5_000))
            assertEquals(ConnectionState.Reconnecting(attempt = 1, sinceEpochMs = now + 5_000), r.state)
            assertTrue(r.effects.contains(ConnectionEffect.ScheduleReconnect(1)))
        }

        @Test
        fun `the retry timer moves reconnecting back to connecting and reopens`() {
            val r = reduce(ConnectionState.Reconnecting(1, now), ConnectionEvent.RetryTimerFired(now + 2_000))
            assertEquals(ConnectionState.Connecting(now + 2_000), r.state)
            assertTrue(r.effects.contains(ConnectionEffect.OpenSocket))
        }

        @Test
        fun `a failed retry increments the attempt`() {
            val r = reduce(ConnectionState.Reconnecting(2, now), ConnectionEvent.Dropped(now + 1_000))
            assertEquals(ConnectionState.Reconnecting(3, now + 1_000), r.state)
            assertTrue(r.effects.contains(ConnectionEffect.ScheduleReconnect(3)))
        }

        @Test
        fun `reconnecting then opening clears the attempt counter`() {
            val r = reduce(ConnectionState.Reconnecting(4, now), ConnectionEvent.Opened(now + 500))
            assertEquals(ConnectionState.Connected(now + 500), r.state, "a live connection has no attempt count")
        }
    }

    // ------------------------------------------------------- user close is terminal

    @Nested
    inner class UserClose {

        @Test
        fun `user close moves to closed and closes the socket`() {
            val r = reduce(ConnectionState.Connected(now), ConnectionEvent.CloseRequested)
            assertEquals(ConnectionState.ClosedByUser, r.state)
            assertTrue(r.effects.contains(ConnectionEffect.CloseSocket))
        }

        @Test
        fun `a drop after a user close is ignored — no auto-reconnect`() {
            val r = reduce(ConnectionState.ClosedByUser, ConnectionEvent.Dropped(now))
            assertEquals(ConnectionState.ClosedByUser, r.state)
            assertTrue(r.effects.isEmpty())
        }

        @Test
        fun `reopening after a user close connects again`() {
            val r = reduce(ConnectionState.ClosedByUser, ConnectionEvent.OpenRequested(now))
            assertEquals(ConnectionState.Connecting(now), r.state)
            assertTrue(r.effects.contains(ConnectionEffect.OpenSocket))
        }
    }
}
