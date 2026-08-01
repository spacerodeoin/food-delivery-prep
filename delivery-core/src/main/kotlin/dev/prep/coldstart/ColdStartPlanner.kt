package dev.prep.coldstart

/**
 * Pure launch decision. No I/O — the caller gathers the [LaunchContext] and executes the plan.
 *
 * Rules the tests encode (in priority order):
 *
 *  1. A deep link wins: `ResolveDeepLink` ahead of any home restore.
 *  2. Otherwise, with a cached snapshot:
 *       - age `<= FRESH_MS`   → `RestoreCached(stale = false)`.
 *       - age `<= USABLE_MS`  → `RestoreCached(stale = true)` (show + refresh).
 *       - older, with network → `Skeleton`.
 *       - older, offline      → `RestoreCached(stale = true)` — an old screen beats a blank one.
 *  3. With no cache: network → `Skeleton`; offline → `OfflineEmpty`.
 *
 * Keep it pure.
 */
object ColdStartPlanner {

    const val FRESH_MS: Long = 30_000
    const val USABLE_MS: Long = 300_000

    fun plan(context: LaunchContext): LaunchPlan {
        TODO("Session 10: implement me — read ColdStartPlannerTest first, it is the spec")
    }
}
