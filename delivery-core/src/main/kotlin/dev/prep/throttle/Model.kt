package dev.prep.throttle

/**
 * One buffered location update.
 *
 * [significant] marks an update that must survive coalescing no matter what — an arrival, a
 * pickup, a status change. A plain position jitter is expendable; a "reached the customer" is
 * not, even if a newer position arrived a frame later.
 */
data class Update(
    val entityId: String,
    val atEpochMs: Long,
    val significant: Boolean,
    val value: String,
)
