# Session 9 — Location Update Backpressure

## Your task

Implement `UpdateCoalescer.coalesce(updates): List<Update>` in
`delivery-core/src/main/kotlin/dev/prep/throttle/UpdateCoalescer.kt`.

The tests are red. Make them green without editing them.

```bash
cd ~/StudioProjects/food-delivery-prep && ./gradlew :delivery-core:test --tests "dev.prep.throttle.*"
```

## The one idea

A busy socket can deliver location updates far faster than the screen can render — dozens per
second per rider during a re-broadcast or a resume burst (session 2). Rendering each one is
wasted work and a stutter. So a render tick coalesces the buffered batch:

- Per entity, **collapse plain jitters to just the latest** — the newest position is the only
  one worth drawing.
- But **never drop a `significant` update** — an arrival, a pickup — just because a newer
  position came a frame later. That transition drives UI and analytics; losing it to a jitter
  is a real bug.

**Keep the latest per entity, but never at the cost of a significant transition.**

## Rules the tests encode

1. Non-significant updates for one entity → keep only the latest.
2. Every significant update survives, even if superseded by a newer position.
3. If the latest update is itself significant, keep it once (no duplicate).
4. Entities coalesce independently; output sorted by `atEpochMs`, then `entityId`.

## Hints

- Group by `entityId`. Per group: take all `significant` updates, then add the overall latest
  if it isn't already one of them.
- Flatten and sort by `(atEpochMs, entityId)`.

## When you're green

- Session 6's interpolator needs the *previous* fix to interpolate from. Your coalescer just
  threw away every position except the latest. What did that do to the animation?
- "Significant" is a boolean the producer sets. What if the client is the only thing that can
  tell a significant move (crossed a geofence) from a jitter — can this function decide it?
- The buffer holds 500 updates after a 30 s stall. Coalescing helps, but they still all arrived
  as events. Where's the actual backpressure — here, or upstream at the socket read?

That first question is the **planted model deficiency**. Coalescing to *latest-only* starves the
interpolator, which needs the last *two* fixes per entity to render a smooth path. Name what the
coalescer should keep instead of a single latest (the last-N per entity), and how that trades
against the render budget. Ninth time asking.
