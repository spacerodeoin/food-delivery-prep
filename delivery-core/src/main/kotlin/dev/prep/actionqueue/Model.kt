package dev.prep.actionqueue

/**
 * A user action taken (possibly offline) that must reach the server.
 *
 * [coalesceKey] is what makes edits cheap: two changes to the same tip carry the same key, so
 * the later one *supersedes* the earlier — you send the final tip once, not every keystroke. A
 * `null` key means every action is distinct (a chat message coalesces with nothing).
 */
data class Action(
    val id: String,
    val coalesceKey: String?,
    val payload: String,
)

/** The durable queue of pending actions, in send order. */
data class Outbox(val pending: List<Action> = emptyList())
