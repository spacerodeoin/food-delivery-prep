package dev.prep.throttle

import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

/**
 * This suite IS the spec. The theme: **you can't render 60 updates a second — keep the latest
 * per entity — but never drop a significant transition in favour of a redundant jitter.**
 */
class UpdateCoalescerTest {

    private fun up(entity: String, at: Long, value: String, significant: Boolean = false) =
        Update(entity, at, significant, value)

    private fun coalesce(vararg u: Update) = UpdateCoalescer.coalesce(u.toList())

    // ------------------------------------------------------------- collapse jitter

    @Nested
    inner class CollapseJitter {

        @Test
        fun `plain jitters for one entity collapse to the latest`() {
            val r = coalesce(
                up("A", 1, "p1"),
                up("A", 2, "p2"),
                up("A", 3, "p3"),
            )
            assertEquals(listOf("p3"), r.map { it.value })
        }

        @Test
        fun `an empty batch coalesces to empty`() {
            assertEquals(emptyList(), UpdateCoalescer.coalesce(emptyList()))
        }

        @Test
        fun `different entities coalesce independently`() {
            val r = coalesce(
                up("A", 1, "a1"), up("A", 2, "a2"),
                up("B", 1, "b1"), up("B", 3, "b2"),
            )
            assertEquals(setOf("a2", "b2"), r.map { it.value }.toSet())
        }
    }

    // --------------------------------------------------- significant survives

    @Nested
    inner class SignificantSurvives {

        @Test
        fun `a significant update is kept even when a newer position follows`() {
            val r = coalesce(
                up("A", 1, "arrived", significant = true),
                up("A", 2, "p2"),
                up("A", 3, "p3"),
            )
            // the arrival AND the latest position both survive, time-ordered
            assertEquals(listOf("arrived", "p3"), r.map { it.value })
        }

        @Test
        fun `two significant updates for one entity are both kept`() {
            val r = coalesce(
                up("A", 1, "picked_up", significant = true),
                up("A", 2, "p2"),
                up("A", 3, "arrived", significant = true),
            )
            assertEquals(listOf("picked_up", "arrived"), r.map { it.value })
        }

        @Test
        fun `a significant latest update is not duplicated`() {
            val r = coalesce(
                up("A", 1, "p1"),
                up("A", 2, "arrived", significant = true),
            )
            assertEquals(listOf("arrived"), r.map { it.value }, "the latest is the significant one; keep it once")
        }
    }
}
