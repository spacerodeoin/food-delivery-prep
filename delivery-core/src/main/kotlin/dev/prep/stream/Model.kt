package dev.prep.stream

@JvmInline
value class EventId(val value: String)

/** One event off the socket. [seq] is the server's monotonic per-stream sequence. */
data class StreamEvent(val id: EventId, val seq: Long, val payload: String)

/** [lastSeq] is the high-water mark; [seenIds] dedups at-least-once redelivery. */
data class StreamState(val lastSeq: Long = 0, val seenIds: Set<EventId> = emptySet())

/**
 * What happened to an incoming event.
 *  - [Applied]: it was exactly next in sequence.
 *  - [Ignored]: stale (`seq <= lastSeq`) or a duplicate id — expected under at-least-once.
 *  - [Gap]: a jump in `seq`. There's a hole; you must request a replay from [fromSeq] rather
 *    than apply the event and skip whatever you missed.
 */
sealed interface StreamOutcome {
    data object Applied : StreamOutcome
    data class Ignored(val reason: String) : StreamOutcome
    data class Gap(val fromSeq: Long) : StreamOutcome
}

sealed interface StreamEffect {
    /** Ask the server to replay events starting at [fromSeq]. */
    data class RequestReplay(val fromSeq: Long) : StreamEffect
}

data class StreamResult(
    val state: StreamState,
    val outcome: StreamOutcome,
    val effects: List<StreamEffect> = emptyList(),
)
