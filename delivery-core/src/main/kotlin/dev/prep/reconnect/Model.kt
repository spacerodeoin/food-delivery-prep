package dev.prep.reconnect

/** The id of the last event the client successfully applied — the SSE `Last-Event-ID`. */
@JvmInline
value class EventId(val value: String)

/**
 * How to come back after a drop.
 *
 * [Resume] replays only the events missed since [fromEventId] — cheap, seamless, and only
 * valid while the server still retains them. [Snapshot] refetches the whole current state —
 * expensive, but the only correct move once the resume window has passed. Getting this wrong
 * either replays an order from scratch on every blip or silently drops the events you missed.
 */
sealed interface ResumeStrategy {
    data class Resume(val fromEventId: EventId) : ResumeStrategy
    data object Snapshot : ResumeStrategy
}
