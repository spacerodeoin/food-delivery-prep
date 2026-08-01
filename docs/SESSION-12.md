# Session 12 — Silent-Push Reconciliation

## Your task

Implement `PushReconciler.reconcile(localSeq, seenEventIds, push): PushDecision` in
`delivery-core/src/main/kotlin/dev/prep/pushsync/PushReconciler.kt`.

The tests are red. Make them green without editing them.

```bash
cd ~/StudioProjects/food-delivery-prep && ./gradlew :delivery-core:test --tests "dev.prep.pushsync.*"
```

## The one idea

When the app is backgrounded, the OS suspends your socket, so the backend also sends order
updates as silent pushes. But a push is a tiny, potentially-stale, out-of-band nudge — never
the full truth. So you never *apply* it; you decide whether to **resync**:

- Already applied that event over the socket (its id is in `seenEventIds`) → **ignore**. This is
  the dedup that stops a push and a socket event from double-firing the same update.
- Stale (`seq <= localSeq`) → **ignore**.
- Genuinely ahead (`seq > localSeq`, unseen) → **resync** from `localSeq + 1` and let the
  ordered stream (session 4) fill the gap properly.

**A push is a hint to resync, not the truth.** Trust its partial body and you'll show a "picked
up" that skipped the "preparing" you never got.

## Rules the tests encode

1. Seen id → `Ignore` (dedup wins even if the seq is ahead).
2. `seq <= localSeq` → `Ignore("stale")`.
3. Otherwise → `Resync(localSeq + 1)`.

## Hints

- Check the `seenEventIds` dedup *first*, then the stale check, then resync.
- `Resync.fromSeq` is always `localSeq + 1` — you fetch from your high-water mark, not the
  push's seq (there may be a gap between them).

## When you're green

- The socket is alive and healthy, and a redundant push arrives for an event the socket is
  about to deliver anyway. Your reconciler resyncs. Was that wasted work, and what input would
  have told you to skip it?
- The push's `seq` is from before a server-side sequence reset (session 4's epoch problem). It
  looks stale but is actually a brand-new stream. What happens?
- Ten pushes arrive in a burst while backgrounded. Do you resync ten times, or once?

That first question is the **planted model deficiency**. `reconcile` can't tell whether the
socket is currently *alive* — so it resyncs on pushes the live socket would have delivered for
free. Name the input you'd add (connection liveness from session 3) so a push during a healthy
connection is a no-op. Twelfth time asking.
