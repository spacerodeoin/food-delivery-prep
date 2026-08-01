package dev.prep.pushsync

/**
 * Pure push reconciliation.
 *
 * Rules the tests encode:
 *
 *  1. If the push's `eventId` is already in `seenEventIds`, it was applied over the socket →
 *     `Ignore("duplicate")`. (dedup push against socket)
 *  2. Else if `push.seq <= localSeq`, we're already past it → `Ignore("stale")`.
 *  3. Else the push is ahead → `Resync(fromSeq = localSeq + 1)`: fetch what we missed.
 *
 * The point: **a push is a hint to resync, not the truth** — it's never applied directly.
 *
 * Keep it pure.
 */
object PushReconciler {

    fun reconcile(localSeq: Long, seenEventIds: Set<EventId>, push: PushNotification): PushDecision {
        TODO("Session 12: implement me — read PushReconcilerTest first, it is the spec")
    }
}
