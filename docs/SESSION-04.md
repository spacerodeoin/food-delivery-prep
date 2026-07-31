# Session 4 — Event Ordering & Dedup

## Your task

Implement `StreamReducer.reduce(state, event): StreamResult` in
`delivery-core/src/main/kotlin/dev/prep/stream/StreamReducer.kt`.

The tests are red. Make them green without editing them.

```bash
cd ~/StudioProjects/food-delivery-prep && ./gradlew :delivery-core:test --tests "dev.prep.stream.*"
```

## The one idea

A socket delivers at-least-once, and over a flaky network events arrive late, twice, or out of
order. The stream carries a monotonic `seq`, and your job is to turn a messy arrival order back
into a clean applied order:

- **In order** (`seq == lastSeq + 1`) → apply, advance.
- **Stale or duplicate** (`seq <= lastSeq`, or an id you've seen) → ignore. Expected, not an
  error.
- **Ahead** (`seq > lastSeq + 1`) → there's a *gap*. Do **not** apply it — that would skip
  whatever you missed and quietly corrupt state (a "picked up" applied over a hole where
  "preparing" and "ready" should have been). Request a replay from `lastSeq + 1` and wait.

**An out-of-order event is not a new truth.** The gap is the hard part — the instinct is to
apply the newest thing you see, and that's exactly the bug.

## Rules the tests encode

1. `seq <= lastSeq` → `Ignored("stale")`; a seen id → `Ignored("duplicate")`.
2. `seq == lastSeq + 1` → `Applied` (advance `lastSeq`, record id).
3. `seq > lastSeq + 1` → `Gap(lastSeq + 1)` + `RequestReplay(lastSeq + 1)`, state unchanged.

## Hints

- Order the checks: stale → duplicate id → in-order → gap.
- On a gap, return the *unchanged* state — the replay events will arrive and apply in order.

## When you're green

- You reconnect (session 2) and resume from event 6, but locally you were at 5 — except the
  server's sequence *reset* to 1 on its side after a deploy. Your gap logic now sees "1 after
  5" as stale and drops the whole new stream. What's missing?
- `seenIds` grows forever. On a long-running trip that's thousands of ids. How do you bound it
  without breaking dedup?
- The replay for a gap itself has a gap. Does your machine handle a gap-within-a-replay, or
  loop?

That first question is the **planted model deficiency**. `seq` alone can't survive a server-side
sequence reset — there's no **stream epoch / generation** to say "this is a new numbering, start
over" versus "this is stale." Name the field you'd add to `StreamEvent`/`StreamState` (it's the
same idea session 2's resume token wanted). Fourth time asking.
