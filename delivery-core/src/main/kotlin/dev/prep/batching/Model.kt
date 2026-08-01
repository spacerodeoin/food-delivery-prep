package dev.prep.batching

enum class StopKind { PICKUP, DROPOFF }

/**
 * One stop on a batched rider's route. [ready] matters for a `PICKUP` — you can't collect food
 * that isn't cooked yet. A `DROPOFF`'s precedence is structural: it can't happen before its
 * own order's pickup.
 */
data class Stop(
    val id: String,
    val kind: StopKind,
    val orderId: String,
    val ready: Boolean = true,
)

/**
 * What to do next on the route.
 *  - [Go]: this stop is actionable now.
 *  - [Waiting]: nothing is actionable — a pickup isn't ready, or every remaining dropoff is
 *    still waiting on its pickup.
 */
sealed interface NextStop {
    data class Go(val stop: Stop) : NextStop
    data class Waiting(val reason: String) : NextStop
}
