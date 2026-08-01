package dev.prep.map

import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * This suite IS the spec. The theme: **only render what's on screen, and mutate only what
 * changed** — cull to the viewport, then diff by id.
 */
class MapViewportTest {

    private val bounds = Bounds(minLat = 0.0, minLng = 0.0, maxLat = 10.0, maxLng = 10.0)
    private fun marker(id: String, lat: Double, lng: Double) = Marker(id, LatLng(lat, lng))

    // -------------------------------------------------------------------- cull

    @Nested
    inner class Cull {

        @Test
        fun `markers inside the bounds are visible`() {
            val inside = marker("a", 5.0, 5.0)
            assertEquals(listOf(inside), MapViewport.visible(listOf(inside), bounds))
        }

        @Test
        fun `a marker outside the bounds is culled`() {
            val outside = marker("b", 20.0, 20.0)
            assertTrue(MapViewport.visible(listOf(outside), bounds).isEmpty())
        }

        @Test
        fun `a marker on the edge counts as visible`() {
            val edge = marker("c", 10.0, 0.0)
            assertEquals(listOf(edge), MapViewport.visible(listOf(edge), bounds))
        }

        @Test
        fun `culling keeps only the in-bounds markers`() {
            val markers = listOf(marker("a", 5.0, 5.0), marker("b", 50.0, 50.0), marker("c", 1.0, 9.0))
            assertEquals(listOf("a", "c"), MapViewport.visible(markers, bounds).map { it.id })
        }
    }

    // -------------------------------------------------------------------- diff

    @Nested
    inner class Diff {

        @Test
        fun `a new marker is entered`() {
            val d = MapViewport.diff(previous = emptyList(), current = listOf(marker("a", 1.0, 1.0)))
            assertEquals(listOf(marker("a", 1.0, 1.0)), d.entered)
            assertTrue(d.exited.isEmpty() && d.moved.isEmpty())
        }

        @Test
        fun `a gone marker is exited`() {
            val d = MapViewport.diff(previous = listOf(marker("a", 1.0, 1.0)), current = emptyList())
            assertEquals(listOf("a"), d.exited)
        }

        @Test
        fun `a repositioned marker is moved, not re-entered`() {
            val d = MapViewport.diff(
                previous = listOf(marker("a", 1.0, 1.0)),
                current = listOf(marker("a", 2.0, 2.0)),
            )
            assertEquals(listOf(marker("a", 2.0, 2.0)), d.moved)
            assertTrue(d.entered.isEmpty() && d.exited.isEmpty(), "the marker kept its identity")
        }

        @Test
        fun `an unchanged marker appears in no bucket`() {
            val same = marker("a", 1.0, 1.0)
            val d = MapViewport.diff(previous = listOf(same), current = listOf(same))
            assertTrue(d.isEmpty)
        }

        @Test
        fun `two empty frames diff to nothing`() {
            assertTrue(MapViewport.diff(emptyList(), emptyList()).isEmpty)
        }
    }
}
