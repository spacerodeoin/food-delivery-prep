package dev.prep.order

/**
 * Pure function: (order, event) -> outcome.
 *
 * Rules the tests encode:
 *
 *  1. Stale/duplicate sequence → `Ignored`. Terminal states (`Delivered`, `Cancelled`) absorb
 *     every later event — a delivered order never walks back.
 *  2. The lifecycle advances one step at a time: Placed → Confirmed → Preparing →
 *     ReadyForPickup → PickedUp → Arrived → Delivered. Skipping a step is `Illegal`.
 *  3. `PickUp` requires a rider already assigned; without one it is `Illegal`.
 *  4. `AssignRider` sets `order.rider` without changing the lifecycle state.
 *  5. `Deliver` emits exactly one `NotifyDelivered`; `Cancel` (from any non-terminal) emits
 *     `NotifyCancelled`.
 *
 * Keep it pure. The sequence high-water mark advances with every fresh event, even an ignored
 * one (same discipline as the mobility/e-commerce reducers).
 */
object OrderReducer {

    fun reduce(order: Order, event: OrderEvent): OrderTransition {
        TODO("Session 5: implement me — read OrderReducerTest first, it is the spec")
    }
}
