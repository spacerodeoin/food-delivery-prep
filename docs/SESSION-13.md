# Session 13 — Delivery Batching / Multi-Stop

## Your task

Implement `nextStop` and `isValidSequence` in
`delivery-core/src/main/kotlin/dev/prep/batching/StopSequencer.kt`.

The tests are red. Make them green without editing them.

```bash
cd ~/StudioProjects/food-delivery-prep && ./gradlew :delivery-core:test --tests "dev.prep.batching.*"
```

## The one idea

To keep costs down, one rider carries several orders at once — a *batch*. That turns a simple
"go here, then there" into a route with **precedence constraints**:

- You can't drop off an order you haven't picked up. (structural)
- You can't pick up food that isn't cooked yet. (readiness)

`nextStop` answers "what can the rider do *right now*": the first actionable stop, where a
pickup is actionable only if it's ready and a dropoff only once its pickup is done. If nothing
is actionable — an unready pickup and a dropoff still waiting on it — the answer is `Waiting`,
not a stop that can't happen. `isValidSequence` checks a whole proposed order respects the
pickup-before-its-dropoff rule.

**A batch is an ordered set of stops with precedence.** Sequence it wrong and the rider arrives
at a restaurant to wait 10 minutes, or shows up at a customer's door with food still at the
kitchen.

## Rules the tests encode

1. `nextStop` = first actionable stop; pickup needs `ready`; dropoff needs its pickup absent
   from `remaining`; none actionable → `Waiting`.
2. `isValidSequence` = every dropoff after its (existing) pickup.

## Hints

- Actionable pickup: `stop.ready`. Actionable dropoff:
  `remaining.none { it.kind == PICKUP && it.orderId == stop.orderId }`.
- `nextStop` returns the first actionable in list order (deterministic); else `Waiting`.
- `isValidSequence`: for each dropoff index, its order's pickup index must exist and be smaller.

## When you're green

- Two ready pickups, one 200m away and one 3km away. Your `nextStop` picks the first in the
  list. What did you just cost the rider, and what does the model lack to do better?
- Order 1's food will be ready in 2 minutes; order 2's is ready now but its customer is a
  detour. Greedy "ready first" sends the rider away and back. How would you weigh readiness
  against distance?
- A third order gets batched onto the rider mid-route. Does re-sequencing keep the stops already
  completed fixed?

That first question is the **planted model deficiency**. `Stop` carries precedence and readiness
but no **location or cost**, so the sequencer can only satisfy constraints, never *minimize*
route time — the actual job of a batcher. Name what you'd add to `Stop` (coordinates / a
cost/time matrix) and how `nextStop` would use it. Thirteenth and last time asking — then
session 14 ties every deficiency together.
