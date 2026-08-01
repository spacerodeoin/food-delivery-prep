package dev.prep.throttle

/**
 * Pure backpressure: collapse a burst of buffered updates into the minimum set worth rendering.
 *
 * Rules the tests encode (per entity):
 *
 *  1. Plain (non-significant) jitters collapse to just the LATEST one — you can't render 60
 *     positions a second, and only the newest matters.
 *  2. Every `significant` update is kept, even if a newer position arrived after it — an
 *     arrival must never be dropped in favour of a redundant jitter.
 *  3. If the latest update isn't itself significant, it's kept too (the current position),
 *     alongside the significant ones.
 *  4. Different entities are coalesced independently.
 *
 * Return the survivors sorted by `atEpochMs`, then `entityId`, for determinism.
 *
 * Keep it pure.
 */
object UpdateCoalescer {

    fun coalesce(updates: List<Update>): List<Update> {
        TODO("Session 9: implement me — read UpdateCoalescerTest first, it is the spec")
    }
}
