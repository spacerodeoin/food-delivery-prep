package dev.prep.coldstart

import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

/**
 * This suite IS the spec. The theme: **a cold cache is not an empty screen** — restore what you
 * have, refresh underneath, and only ever show empty when there's genuinely nothing.
 */
class ColdStartPlannerTest {

    private val snap = Snapshot("home")

    private fun ctx(
        cachedSnapshot: Snapshot? = snap,
        cacheAgeMs: Long? = 0,
        deepLink: DeepLink? = null,
        hasNetwork: Boolean = true,
    ) = LaunchContext(cachedSnapshot, cacheAgeMs, deepLink, hasNetwork)

    // ------------------------------------------------------------- cache freshness

    @Nested
    inner class CacheFreshness {

        @Test
        fun `a fresh cache restores without staleness`() {
            assertEquals(LaunchPlan.RestoreCached(snap, stale = false), ColdStartPlanner.plan(ctx(cacheAgeMs = 5_000)))
        }

        @Test
        fun `a usable-but-old cache restores stale to refresh underneath`() {
            assertEquals(LaunchPlan.RestoreCached(snap, stale = true), ColdStartPlanner.plan(ctx(cacheAgeMs = 120_000)))
        }

        @Test
        fun `a too-old cache with network shows a skeleton`() {
            assertEquals(LaunchPlan.Skeleton, ColdStartPlanner.plan(ctx(cacheAgeMs = 600_000)))
        }

        @Test
        fun `a too-old cache with no network is shown anyway, not blanked`() {
            assertEquals(
                LaunchPlan.RestoreCached(snap, stale = true),
                ColdStartPlanner.plan(ctx(cacheAgeMs = 600_000, hasNetwork = false)),
            )
        }
    }

    // ------------------------------------------------------------------ no cache

    @Nested
    inner class NoCache {

        @Test
        fun `no cache with network shows a skeleton`() {
            assertEquals(LaunchPlan.Skeleton, ColdStartPlanner.plan(ctx(cachedSnapshot = null, cacheAgeMs = null)))
        }

        @Test
        fun `no cache and no network is the only empty state`() {
            assertEquals(
                LaunchPlan.OfflineEmpty,
                ColdStartPlanner.plan(ctx(cachedSnapshot = null, cacheAgeMs = null, hasNetwork = false)),
            )
        }
    }

    // ---------------------------------------------------------------- deep link

    @Nested
    inner class DeepLinkPriority {

        @Test
        fun `a deep link takes precedence over restoring the home snapshot`() {
            val r = ColdStartPlanner.plan(ctx(cacheAgeMs = 0, deepLink = DeepLink("order/42")))
            assertEquals(LaunchPlan.ResolveDeepLink("order/42"), r)
        }
    }
}
