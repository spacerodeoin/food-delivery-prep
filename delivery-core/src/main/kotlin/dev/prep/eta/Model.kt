package dev.prep.eta

/** Which leg of the delivery an estimate concerns. */
enum class LegKind {
    TO_RESTAURANT, // rider heading to pick up
    PREP,          // restaurant cooking
    TO_CUSTOMER,   // rider heading to the customer
}

/** One leg's remaining time. */
data class Leg(val kind: LegKind, val remainingSeconds: Int) {
    init { require(remainingSeconds >= 0) { "remaining cannot be negative" } }
}

enum class Confidence { HIGH, LOW }

/**
 * A composed delivery ETA. [dominantLeg] is the leg that owns most of the wait — useful copy
 * ("cooking your food", "5 min away") and a signal for where the risk is.
 */
data class EtaEstimate(
    val totalSeconds: Int,
    val dominantLeg: LegKind,
    val confidence: Confidence,
)
