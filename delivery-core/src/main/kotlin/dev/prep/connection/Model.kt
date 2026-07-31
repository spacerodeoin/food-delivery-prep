package dev.prep.connection

/**
 * The transport lifecycle of a WebSocket/SSE connection.
 *
 * The distinction the whole session guards: a [Connected] socket is *open*, but that is not
 * the same as *subscribed and receiving order events*. The reducer emits a `Subscribe` on
 * open; until that round-trip lands, the screen is live-looking but fed by nothing.
 *
 * And: only a user-initiated close ([ClosedByUser]) stops auto-reconnect. A transport drop is
 * never terminal — a dropped connection is not a stopped order.
 */
sealed interface ConnectionState {
    data object Disconnected : ConnectionState
    data class Connecting(val sinceEpochMs: Long) : ConnectionState
    data class Connected(val sinceEpochMs: Long) : ConnectionState

    /** Waiting out a backoff before the next open attempt. [attempt] is 1-based. */
    data class Reconnecting(val attempt: Int, val sinceEpochMs: Long) : ConnectionState

    /** The user closed the screen. No auto-reconnect from here. */
    data object ClosedByUser : ConnectionState
}

sealed interface ConnectionEvent {
    /** The user opened the tracking screen. */
    data class OpenRequested(val atEpochMs: Long) : ConnectionEvent

    /** The transport connected. */
    data class Opened(val atEpochMs: Long) : ConnectionEvent

    /** The transport dropped unexpectedly. */
    data class Dropped(val atEpochMs: Long) : ConnectionEvent

    /** The backoff timer fired; time to try opening again. */
    data class RetryTimerFired(val atEpochMs: Long) : ConnectionEvent

    /** The user closed the screen. */
    data object CloseRequested : ConnectionEvent
}

sealed interface ConnectionEffect {
    data object OpenSocket : ConnectionEffect

    /** Subscribe to the order/tracking channels. Emitted on open — because open ≠ subscribed. */
    data object Subscribe : ConnectionEffect
    data object CloseSocket : ConnectionEffect

    /** Schedule the next reconnect for the given (1-based) attempt. Delay is session 2's job. */
    data class ScheduleReconnect(val attempt: Int) : ConnectionEffect
}

data class ConnectionResult(val state: ConnectionState, val effects: List<ConnectionEffect> = emptyList())
