package dev.prep.map

/**
 * Pure map-perf primitives: cull to the viewport, then diff frame-to-frame.
 *
 * Rules the tests encode:
 *
 *  1. `visible` returns only markers whose position is inside [Bounds] (edges inclusive).
 *  2. `diff` compares two frames of visible markers by id:
 *       - `entered`: ids in `current` but not `previous`.
 *       - `exited`:  ids in `previous` but not `current`.
 *       - `moved`:   same id, different position.
 *       - unchanged (same id, same position) appears in none of them.
 *
 * The point: **only render what's on screen, and mutate only what changed.**
 *
 * Keep it pure and deterministic.
 */
object MapViewport {

    fun visible(markers: List<Marker>, bounds: Bounds): List<Marker> {
        TODO("Session 8: implement me — read MapViewportTest first, it is the spec")
    }

    fun diff(previous: List<Marker>, current: List<Marker>): MarkerDiff {
        TODO("Session 8: implement me")
    }
}
