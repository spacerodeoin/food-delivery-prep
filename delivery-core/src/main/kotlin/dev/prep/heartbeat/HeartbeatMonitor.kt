package dev.prep.heartbeat

/**
 * Pure liveness logic over inbound activity and timer ticks.
 *
 * Rules the tests encode:
 *
 *  1. Any `Inbound` frame resets the clock — the socket just proved it's alive.
 *  2. On a `Tick`, judge by idle time (`now - lastInbound`):
 *       - `< QUIET_THRESHOLD_MS`   → ALIVE, do nothing.
 *       - `< DEAD_THRESHOLD_MS`    → QUIET, send a ping to probe (do NOT reconnect).
 *       - `>= DEAD_THRESHOLD_MS`   → DEAD, reconnect.
 *  3. `classify` returns the same three-way verdict for a given state and time.
 *
 * The whole point: **silence is not death.** A quiet connection gets a ping, not a teardown.
 *
 * Keep it pure. The clock arrives in the event.
 */
object HeartbeatMonitor {

    const val QUIET_THRESHOLD_MS: Long = 15_000
    const val DEAD_THRESHOLD_MS: Long = 30_000

    fun reduce(state: HeartbeatState, event: HeartbeatEvent): HeartbeatResult {
        TODO("Session 3: implement me — read HeartbeatMonitorTest first, it is the spec")
    }

    fun classify(state: HeartbeatState, nowEpochMs: Long): Liveness {
        TODO("Session 3: implement me")
    }
}
