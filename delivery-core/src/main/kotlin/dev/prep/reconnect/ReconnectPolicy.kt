package dev.prep.reconnect

/**
 * Pure reconnection policy: backoff timing and the resume-vs-snapshot decision.
 *
 * Rules the tests encode:
 *
 *  1. `backoffMs` is capped exponential in the (1-based) attempt: BASE, 2·BASE, 4·BASE, …,
 *     clamped to MAX.
 *  2. `withJitter` spreads a delay uniformly across `[0, delay)` from a caller-supplied
 *     random fraction (so this stays pure).
 *  3. `resume`: with a `Last-Event-ID` and inside the resume window → `Resume(id)`; otherwise
 *     (no id, or window elapsed) → `Snapshot`. The window boundary is inclusive.
 *
 * Keep it pure. The clock arrives as a parameter.
 */
object ReconnectPolicy {

    const val BASE_DELAY_MS: Long = 500
    const val MAX_DELAY_MS: Long = 30_000

    /** How long the server retains events for a resume. Past this, only a snapshot is correct. */
    const val RESUME_WINDOW_MS: Long = 120_000

    fun backoffMs(attempt: Int): Long {
        TODO("Session 2: implement me — read ReconnectPolicyTest first, it is the spec")
    }

    fun withJitter(delayMs: Long, randomFraction: Double): Long {
        TODO("Session 2: implement me")
    }

    fun resume(lastEventId: EventId?, disconnectedAtEpochMs: Long, nowEpochMs: Long): ResumeStrategy {
        TODO("Session 2: implement me")
    }
}
