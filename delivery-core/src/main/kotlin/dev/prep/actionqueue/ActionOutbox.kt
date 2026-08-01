package dev.prep.actionqueue

/**
 * Pure durable outbox for offline user actions.
 *
 * Rules the tests encode:
 *
 *  1. `enqueue` of an action with a NEW (or null) `coalesceKey` appends it.
 *  2. `enqueue` of an action whose `coalesceKey` matches a pending one REPLACES that entry in
 *     place — two tip edits collapse to one send, keeping the earlier one's position.
 *  3. A `null` coalesceKey never coalesces (two chat messages both stay).
 *  4. `onAck` removes the acked action by id; the rest keep their order.
 *
 * The point: **an action taken offline is not a lost action — and two edits of the same thing
 * are one action.**
 *
 * Keep it pure.
 */
object ActionOutbox {

    fun enqueue(outbox: Outbox, action: Action): Outbox {
        TODO("Session 11: implement me — read ActionOutboxTest first, it is the spec")
    }

    fun onAck(outbox: Outbox, actionId: String): Outbox {
        TODO("Session 11: implement me")
    }
}
