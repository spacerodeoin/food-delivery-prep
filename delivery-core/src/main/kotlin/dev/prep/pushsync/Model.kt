package dev.prep.pushsync

@JvmInline
value class EventId(val value: String)

/**
 * A silent push. It carries just enough to *locate* an update — the order, the event's [seq]
 * and [eventId] — not the full new state. That's deliberate: a push is a nudge to go resync
 * from the source of truth, not the truth itself.
 */
data class PushNotification(val orderId: String, val seq: Long, val eventId: EventId)

/**
 * What to do with a push.
 *  - [Ignore]: it's stale, or we already applied that event over the socket (dedup).
 *  - [Resync]: it's genuinely ahead of us — fetch the events we missed from [fromSeq].
 *
 * Note there is no "apply directly": a push never carries enough to trust as state.
 */
sealed interface PushDecision {
    data class Ignore(val reason: String) : PushDecision
    data class Resync(val fromSeq: Long) : PushDecision
}
