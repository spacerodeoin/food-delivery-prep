# Session 10 — Cold Start Planner

## Your task

Implement `ColdStartPlanner.plan(context): LaunchPlan` in
`delivery-core/src/main/kotlin/dev/prep/coldstart/ColdStartPlanner.kt`.

The tests are red. Make them green without editing them.

```bash
cd ~/StudioProjects/food-delivery-prep && ./gradlew :delivery-core:test --tests "dev.prep.coldstart.*"
```

## The one idea

The first frame after a cold launch is the most-judged moment in the app. The lazy version
blocks on a network call and shows a spinner; the wrong version shows "no active orders" over
an order that's out for delivery. The right version reads what it already has and decides:

- Fresh cache → paint it, no fuss.
- Usable-but-old cache → paint it *now*, refresh underneath (session 9's SWR instinct).
- Too old, but online → skeleton, then load.
- Too old and **offline** → *still show it* with a banner. An old screen beats a blank one.
- No cache, online → skeleton. No cache, offline → the one honest empty state.
- A deep link → resolve that target first; the user launched into a specific order, not home.

**A cold cache is not an empty screen.** Every branch here exists to avoid blanking a screen
you had the data to fill.

## Rules the tests encode

1. Deep link wins over everything.
2. Cache: `<= FRESH_MS` → not stale; `<= USABLE_MS` → stale; older + online → skeleton; older +
   offline → stale restore.
3. No cache: online → skeleton; offline → offline-empty.

## Hints

- Check the deep link first, then the cache branch, then the no-cache branch.
- The offline-with-old-cache case is the one people miss — it restores stale rather than
  skeleton/empty.

## When you're green

- Your snapshot is one blob with one age. But the *active order* must show in 100 ms while the
  *recommendation feed* can wait 2 s. One staleness threshold can't say that. What would?
- The deep link is `order/42`, but order 42 was delivered an hour ago. Do you still
  `ResolveDeepLink`, and what does that screen show?
- The app was killed by the OS mid-trip and relaunched by a silent push (session 12). Is that a
  cold start, and does your planner even know?

That first question is the **planted model deficiency**. `LaunchContext` carries one snapshot
with one `cacheAgeMs`, so the planner can't prioritise a critical section (the live order) over
a deferrable one (the feed) — it's all-or-nothing. Name what you'd add to model per-section
priority and TTL. Tenth time asking.
