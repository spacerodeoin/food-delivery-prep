package dev.prep.order

@JvmInline
value class OrderId(val value: String)

@JvmInline
value class Rider(val id: String)

/** Backend monotonic sequence for this order's events. */
@JvmInline
value class Seq(val value: Long) : Comparable<Seq> {
    override fun compareTo(other: Seq) = value.compareTo(other.value)
}

enum class CancelReason { CUSTOMER, RESTAURANT_REJECTED, NO_RIDER, FRAUD_HOLD }

/**
 * The delivery lifecycle. It only moves forward; a late event never walks it back — a
 * `Delivered` order that receives a stale "on the way" stays delivered.
 *
 * Rider assignment is deliberately NOT a lifecycle step: a rider can be assigned while the food
 * is still `Preparing`, so it rides alongside the state (see [Order.rider]) rather than being a
 * transition.
 */
sealed interface OrderState {
    val isTerminal: Boolean get() = false

    data object Placed : OrderState
    data object Confirmed : OrderState
    data object Preparing : OrderState
    data object ReadyForPickup : OrderState
    data object PickedUp : OrderState
    data object Arrived : OrderState
    data object Delivered : OrderState { override val isTerminal = true }
    data class Cancelled(val reason: CancelReason) : OrderState { override val isTerminal = true }
}

sealed interface OrderEvent {
    val seq: Seq
    data class Confirm(override val seq: Seq) : OrderEvent
    data class StartPreparing(override val seq: Seq) : OrderEvent
    data class MarkReady(override val seq: Seq) : OrderEvent
    data class PickUp(override val seq: Seq) : OrderEvent
    data class MarkArrived(override val seq: Seq) : OrderEvent
    data class Deliver(override val seq: Seq) : OrderEvent
    data class Cancel(val reason: CancelReason, override val seq: Seq) : OrderEvent

    /** Out-of-band: assign (or reassign) the rider without advancing the lifecycle. */
    data class AssignRider(val rider: Rider, override val seq: Seq) : OrderEvent
}

sealed interface OrderEffect {
    data class NotifyDelivered(val orderId: OrderId) : OrderEffect
    data class NotifyCancelled(val orderId: OrderId, val reason: CancelReason) : OrderEffect
}

sealed interface OrderTransition {
    sealed interface Persistable : OrderTransition { val order: Order }
    data class Valid(override val order: Order, val effects: List<OrderEffect> = emptyList()) : Persistable {
        val newState: OrderState get() = order.state
    }
    data class Ignored(override val order: Order, val reason: String) : Persistable
    data class Illegal(val from: OrderState, val event: OrderEvent) : OrderTransition
}

data class Order(
    val id: OrderId,
    val state: OrderState,
    val rider: Rider?,
    val lastSeq: Seq?,
)
