# Session 5 — Order Tracking Lifecycle

## Your task

Implement `OrderReducer.reduce(order, event): OrderTransition` in
`delivery-core/src/main/kotlin/dev/prep/order/OrderReducer.kt`.

The tests are red. Make them green without editing them.

```bash
cd ~/StudioProjects/food-delivery-prep && ./gradlew :delivery-core:test --tests "dev.prep.order.*"
```

## Read the model first

The delivery lifecycle, driven by the (now ordered, session 4) event stream:

- **It only moves forward.** Placed → Confirmed → Preparing → ReadyForPickup → PickedUp →
  Arrived → Delivered. `Delivered`/`Cancelled` are terminal and absorb every later event — a
  stale "on the way" must never un-deliver an order.
- **Rider assignment is not a lifecycle step.** A rider can be assigned while the food is still
  preparing, so `AssignRider` sets `order.rider` and leaves the state alone. But `PickUp`
  *requires* a rider — picking up with none assigned is a data error worth flagging `Illegal`.
- **Three-way result.** `Valid` / `Ignored` (stale seq, terminal absorb) / `Illegal` (a step
  skipped, a pickup with no rider). Same discipline as every reducer in these tracks.

## Rules the tests encode

1. Stale/duplicate seq → `Ignored`; terminals absorb everything.
2. Each step advances by exactly one; skipping is `Illegal`.
3. `PickUp` needs a rider; without one → `Illegal`.
4. `AssignRider` sets the rider, state unchanged.
5. `Deliver` → one `NotifyDelivered`; `Cancel` → `NotifyCancelled`.

## Hints

- Gate order: seq gate → advance the high-water mark → terminal absorb → `when (event)`.
- Advance `lastSeq` even on an `Ignored` (rank-blocked) event — same reason as the other
  tracks: a rank/step-blocked event still tells you where the server's clock is.
- `AssignRider` is the one event that returns `Valid` without a state change.

## When you're green

- A Blinkit Instamart order has items from two dark stores, each preparing on its own clock,
  delivered together. Your machine has one lifecycle state. How do you model "one item ready,
  one still packing"?
- The order was delivered, then the customer reports it never arrived. What state captures a
  disputed delivery, and does your terminal absorption make that impossible to represent?
- Two riders get assigned to the same order 200 ms apart (a dispatch race). Your `AssignRider`
  just takes the latest. Is that right?

That first question is the **planted model deficiency**. A single `OrderState` can't express a
**multi-item / sub-order** where each line has its own prep lifecycle — the very common
Instamart/Swiggy-multi-restaurant case. Name the structure you'd use (per-line sub-orders,
echoing every "one field can't hold N truths" deficiency in these tracks). Fifth time asking.
