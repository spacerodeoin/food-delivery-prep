package dev.prep.batching

/**
 * Pure multi-stop sequencing for a batched rider.
 *
 * Rules the tests encode:
 *
 *  1. `nextStop` returns the first *actionable* stop in the remaining list:
 *       - a `PICKUP` is actionable only if `ready`;
 *       - a `DROPOFF` is actionable only once its order's `PICKUP` is done (no longer in
 *         `remaining`).
 *     If nothing is actionable → `Waiting`.
 *  2. `isValidSequence`: every `DROPOFF` must appear after its order's `PICKUP`, and that
 *     pickup must exist.
 *
 * The point: **a batch is an ordered set of stops with precedence** — you can't drop off what
 * you haven't picked up, or pick up what isn't ready.
 *
 * Keep it pure and deterministic.
 */
object StopSequencer {

    fun nextStop(remaining: List<Stop>): NextStop {
        TODO("Session 13: implement me — read StopSequencerTest first, it is the spec")
    }

    fun isValidSequence(stops: List<Stop>): Boolean {
        TODO("Session 13: implement me")
    }
}
