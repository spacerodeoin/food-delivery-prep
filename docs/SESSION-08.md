# Session 8 — Map Viewport Culling + Marker Diffing

## Your task

Implement `visible` and `diff` in
`delivery-core/src/main/kotlin/dev/prep/map/MapViewport.kt`.

The tests are red. Make them green without editing them.

```bash
cd ~/StudioProjects/food-delivery-prep && ./gradlew :delivery-core:test --tests "dev.prep.map.*"
```

## The one idea

At dinner rush a map might have thousands of riders in the city, but only a dozen inside the
screen. Two cheap primitives keep the map at 60fps:

- **Cull.** Only markers inside the viewport bounds are candidates to draw. Everything else is
  skipped before it ever touches the map.
- **Diff.** Between frames, compute what actually changed — which markers *entered* the screen,
  which *exited*, which *moved* — and apply only those. Re-adding every visible marker every
  frame is what turns a smooth pan into a slideshow.

**Only render what's on screen, and mutate only what changed.** The diff is keyed on marker id
(same idea as the e-commerce `DiffUtil` session): a repositioned rider is a *move*, not a
remove-and-re-add that would drop its marker's animation and rotation.

## Rules the tests encode

1. `visible` = markers whose position `Bounds.contains` (edges inclusive).
2. `diff` by id: `entered` (new), `exited` (gone), `moved` (same id, new position), unchanged →
   none.

## Hints

- `visible` is `markers.filter { bounds.contains(it.position) }`.
- `diff`: index both lists by id; `entered`/`exited` by key set difference; `moved` = common ids
  whose `position` differs.

## When you're green

- A rider's marker anchor is 2px outside the viewport but its 48px icon is half on screen. Your
  point-in-bounds cull drops it, and it pops in as the user pans. What's the fix?
- 3,000 riders inside the bounds at a metro-station cluster. Culling kept them all; the map
  still dies. What's the next primitive? (Clustering — and its own identity/diff problem.)
- The user flings the map fast. You recompute `visible` + `diff` every frame. Is that the right
  cadence, or should culling be throttled like session 9 throttles updates?

That first question is the **planted model deficiency**. `Bounds.contains` treats a marker as a
dimensionless point, so anything whose *icon* straddles the edge gets culled and pops. Name what
you'd add to the cull (a viewport padding / margin) so edge markers stay drawn. Eighth time
asking.
