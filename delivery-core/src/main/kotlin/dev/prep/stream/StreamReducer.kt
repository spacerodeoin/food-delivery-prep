package dev.prep.stream

/**
 * Pure function: (stream state, incoming event) -> (new state, outcome, effects).
 *
 * Rules the tests encode:
 *
 *  1. `seq <= lastSeq` → `Ignored("stale")` — already past it (this also catches an exact
 *     redelivery).
 *  2. A duplicate `id` → `Ignored("duplicate")`, even if the seq looks in-order.
 *  3. `seq == lastSeq + 1` → `Applied`; advance `lastSeq` and record the id.
 *  4. `seq > lastSeq + 1` → `Gap(fromSeq = lastSeq + 1)` + `RequestReplay(lastSeq + 1)`, and
 *     the state is NOT advanced — you must not apply an event that skips a hole.
 *
 * The whole point: **an out-of-order event is not a new truth.** Fill the gap first.
 *
 * Keep it pure.
 */
object StreamReducer {

    fun reduce(state: StreamState, event: StreamEvent): StreamResult {
        TODO("Session 4: implement me — read StreamReducerTest first, it is the spec")
    }
}
