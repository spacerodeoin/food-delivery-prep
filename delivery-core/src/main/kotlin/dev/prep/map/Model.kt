package dev.prep.map

data class LatLng(val lat: Double, val lng: Double)

/** A map marker. Identity is [id]; two markers with the same id are the same entity moving. */
data class Marker(val id: String, val position: LatLng)

/** The visible map rectangle (inclusive edges). */
data class Bounds(val minLat: Double, val minLng: Double, val maxLat: Double, val maxLng: Double) {
    fun contains(p: LatLng): Boolean =
        p.lat in minLat..maxLat && p.lng in minLng..maxLng
}

/**
 * What changed between two frames of visible markers. Feeding the map ONLY these — instead of
 * re-adding every marker every frame — is the difference between a smooth map and a slideshow.
 */
data class MarkerDiff(
    val entered: List<Marker> = emptyList(),
    val exited: List<String> = emptyList(),
    val moved: List<Marker> = emptyList(),
) {
    val isEmpty: Boolean get() = entered.isEmpty() && exited.isEmpty() && moved.isEmpty()
}
