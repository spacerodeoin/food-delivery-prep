package dev.prep.heartbeat

/** How alive the connection looks, judged purely by how long it's been silent. */
enum class Liveness {
    /** Recent inbound activity. Definitely alive. */
    ALIVE,

    /** Silent for a while — not dead, but worth a ping to prove it's still there. */
    QUIET,

    /** Silent past the point of doubt. Treat as dead and reconnect. */
    DEAD,
}

/** [lastInboundAtEpochMs] is the last time *any* inbound frame arrived — data OR a pong. */
data class HeartbeatState(val lastInboundAtEpochMs: Long)

sealed interface HeartbeatEvent {
    /** Any inbound frame — a data message or a pong. Both prove the socket is alive. */
    data class Inbound(val atEpochMs: Long) : HeartbeatEvent

    /** The heartbeat timer fired; assess liveness as of [atEpochMs]. */
    data class Tick(val atEpochMs: Long) : HeartbeatEvent
}

sealed interface HeartbeatEffect {
    /** Probe a quiet connection. */
    data object SendPing : HeartbeatEffect

    /** The connection is dead; hand off to the reconnect machine (sessions 1–2). */
    data object Reconnect : HeartbeatEffect
}

data class HeartbeatResult(val state: HeartbeatState, val effects: List<HeartbeatEffect> = emptyList())
