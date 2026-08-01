# Session 7 — ETA / Multi-Leg Delivery Estimate

## Your task

Implement `computeEta` and `smooth` in
`delivery-core/src/main/kotlin/dev/prep/eta/EtaCalculator.kt`.

The tests are red. Make them green without editing them.

```bash
cd ~/StudioProjects/food-delivery-prep && ./gradlew :delivery-core:test --tests "dev.prep.eta.*"
```

## The one idea

A food ETA is not one number — it's a sum of legs: the rider getting to the restaurant, the
kitchen cooking, the rider getting to you. `computeEta` composes them and reports which leg
*dominates* (that's your "cooking your food" vs "5 min away" copy).

Then `smooth`, which is the part people get wrong: **an ETA only ticks down within a phase.**
Traffic and GPS make each leg's estimate wobble ±20s every refresh; if you pass that through,
the countdown ticks *up*, and nothing erodes trust faster than an ETA that grows while you
wait. So a small upward move is *held*; only a large jump is a real delay — and that one you
surface honestly, at lowered confidence, rather than hiding it.

## Rules the tests encode

1. `computeEta` sums legs; `dominantLeg` = most remaining (first wins ties); confidence HIGH.
2. `smooth(null, fresh)` = `fresh`.
3. `smooth`: down → accept; up `<= NOISE_SECONDS` → hold previous; up `>` that → accept at
   `Confidence.LOW`.

## Hints

- `dominantLeg` is `legs.maxByOrNull { remaining }` — but keep it deterministic on ties (first).
- `smooth` is a three-way on `fresh.total - previous.total`.

## When you're green

- The restaurant hasn't accepted yet, so the prep leg's time is genuinely *unknown* — not zero.
  Your `computeEta` sums it as 0 and shows an ETA that's 8 minutes too optimistic. How should
  the type represent "this leg's time isn't known yet"?
- The rider just picked up. The `TO_RESTAURANT` leg is now 0 and `TO_CUSTOMER` dominates — a
  legitimate, large basis change. Does your `smooth` treat that as a "delay" and flag low
  confidence when it shouldn't?
- Two customers on one batched order (session 13) — whose ETA does each see?

That first question is the **planted model deficiency**. `Leg.remainingSeconds` is a non-null
`Int`, so an *unknown* leg (restaurant hasn't given a prep time) is indistinguishable from a
zero leg, and the total lies. Name what you'd change so `computeEta` can return a partial/known-
incomplete ETA. Seventh time asking.
