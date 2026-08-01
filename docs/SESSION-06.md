# Session 6 — Real-Time Location Interpolation

## Your task

Implement `LocationInterpolator.positionAt(prev, last, renderTime): RenderedPosition` in
`delivery-core/src/main/kotlin/dev/prep/tracking/LocationInterpolator.kt`.

The tests are red. Make them green without editing them.

```bash
cd ~/StudioProjects/food-delivery-prep && ./gradlew :delivery-core:test --tests "dev.prep.tracking.*"
```

## The one idea

The driver's location arrives every few seconds, but the map renders at 60fps. If you snap the
marker to each fix, it teleports in jerks. So between updates you **guess** — and the craft is
guessing honestly and knowing when to stop:

- Render time **between** the two fixes → interpolate linearly. This is the smooth, honest case.
- Render time **ahead** of the last fix (rendering "now", a second or two after the last update)
  → extrapolate along the last known velocity — dead reckoning.
- Render time **too far** past the last fix → **freeze**. The driver may have turned, stopped,
  or lost signal; flinging the marker in a straight line across the city on a stale velocity is
  worse than holding still.

**Between updates you are guessing; past the staleness cap, stop guessing.** And every rendered
position carries its `source`, so the UI can show a confident dot vs a faded "last seen" one.

## Rules the tests encode

1. Between fixes → `INTERPOLATED` (`t = 0` at prev, `1` at last); before prev clamps to prev.
2. Within `STALENESS_CAP_MS` past last → `EXTRAPOLATED` along the prev→last velocity.
3. Past the cap → `FROZEN` at last. Exactly at the cap is still extrapolating.
4. Equal timestamps → return last (no divide-by-zero).

## Hints

- `t = (renderTime - prev.at) / (last.at - prev.at)`; clamp `t` to `>= 0` for the pre-prev case.
- Velocity per component = `(last - prev) / (last.at - prev.at)`; extrapolate as
  `last + velocity * (renderTime - last.at)`.
- Guard `last.at == prev.at` up front.

## When you're green

- The road bends 90° between two fixes. Your linear interpolation cuts the corner straight
  through a building. What input would let you follow the road instead?
- The driver stopped at a light right after the last fix. Your extrapolation keeps sliding them
  forward for 5 seconds. Is a constant-velocity model right when you can't see acceleration?
- Two riders, same road, one on a bike weaving through traffic. Should the staleness cap be the
  same for both?

That first question is the **planted model deficiency**. `positionAt` interpolates in a straight
line because it only knows two points — it has no **route polyline** to interpolate *along*, so
the marker cuts corners and drives through buildings. Name what you'd pass in so interpolation
snaps to the route. Sixth time asking.
