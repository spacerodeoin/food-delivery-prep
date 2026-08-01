package dev.prep.coldstart

/** A persisted snapshot of the last-seen home/tracking state. */
data class Snapshot(val label: String)

/** A deep link the app was launched into (a specific order, a restaurant). */
data class DeepLink(val target: String)

/** Everything the launch planner reads, gathered once at process start. */
data class LaunchContext(
    val cachedSnapshot: Snapshot?,
    val cacheAgeMs: Long?,
    val deepLink: DeepLink?,
    val hasNetwork: Boolean,
)

/**
 * What to paint on the very first frame.
 *
 * The rule the whole session protects: **a cold cache is not an empty screen.** Even a stale
 * snapshot, shown instantly with a refresh underneath (or an offline banner), beats a spinner
 * or — worse — a "no active orders" empty state rendered over an order that's actually live.
 */
sealed interface LaunchPlan {
    /** Paint the cached snapshot now. [stale] drives whether to also refresh / show a banner. */
    data class RestoreCached(val snapshot: Snapshot, val stale: Boolean) : LaunchPlan

    /** No usable cache, but we can load — show a skeleton and fetch. */
    data object Skeleton : LaunchPlan

    /** No cache and no network — the only honest empty state. */
    data object OfflineEmpty : LaunchPlan

    /** Launched into a specific target — resolve it, ahead of restoring the home snapshot. */
    data class ResolveDeepLink(val target: String) : LaunchPlan
}
