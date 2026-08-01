package dev.prep.eta

/**
 * Pure ETA composition and smoothing.
 *
 * Rules the tests encode:
 *
 *  1. `computeEta` sums the legs' remaining time; `dominantLeg` is the leg with the most
 *     remaining (first one wins a tie); confidence starts HIGH.
 *  2. `smooth`: the first estimate is taken as-is. After that, an ETA that goes down (progress)
 *     is accepted; a small upward wobble (`<= NOISE_SECONDS`) is held at the previous value; a
 *     large jump up is a real delay — accept it, but drop confidence to LOW.
 *
 * The point: **an ETA only ticks down within a phase; a real delay is the exception you
 * surface**, not the noise you propagate.
 *
 * Keep it pure.
 */
object EtaCalculator {

    /** Upward wobble at or below this is treated as noise and held. */
    const val NOISE_SECONDS: Int = 30

    fun computeEta(legs: List<Leg>): EtaEstimate {
        TODO("Session 7: implement me — read EtaCalculatorTest first, it is the spec")
    }

    fun smooth(previous: EtaEstimate?, fresh: EtaEstimate): EtaEstimate {
        TODO("Session 7: implement me")
    }
}
