# Session 1 — Connection State Machine (WS/SSE)

## Your task

Implement `ConnectionReducer.reduce(state, event): ConnectionResult` in
`delivery-core/src/main/kotlin/dev/prep/connection/ConnectionReducer.kt`.

11 tests are red. Make them green without editing them.

```bash
cd ~/StudioProjects/food-delivery-prep && ./gradlew :delivery-core:test --tests "dev.prep.connection.*"
```

## Read the model first

The transport lifecycle of the socket that feeds live tracking. `Model.kt` encodes two
decisions I made deliberately:

1. **Only the user's close is terminal.** A `Dropped` transport goes to `Reconnecting`, never
   to a closed/failed end state. This is the whole domain: a socket drop on the metro is not
   the order being cancelled — you reconnect. `ClosedByUser` is the only state auto-reconnect
   won't fire from.
2. **Open is not subscribed.** `Connected` means the socket opened; it does *not* mean you're
   receiving order events. The reducer emits a `Subscribe` effect on open, and until that lands
   the screen is live-looking but fed by nothing.

## Rules the tests encode

1. `OpenRequested` from `Disconnected`/`ClosedByUser` → `Connecting` + `OpenSocket`.
2. `Opened` → `Connected` + `Subscribe`.
3. `Dropped` → `Reconnecting` + `ScheduleReconnect`; from `Reconnecting` it increments
   `attempt`.
4. `RetryTimerFired` from `Reconnecting` → `Connecting` + `OpenSocket`.
5. `CloseRequested` → `ClosedByUser` + `CloseSocket`; a later `Dropped` is ignored.

## Hints

- One `when (event)`, each arm gated by the current state; the default is
  `ConnectionResult(state)` (unchanged, no effect).
- `attempt` lives only on `Reconnecting`; reaching `Connected` drops it (a live socket has no
  attempt count). A `Dropped` from `Connected` starts at attempt 1; from `Reconnecting(n)` it's
  `n + 1`.
- The backoff *delay* is not here — you emit `ScheduleReconnect(attempt)` and session 2 turns
  the attempt into a delay.

## When you're green

- The socket opened but your `Subscribe` frame was lost. The user stares at a "live" map that
  never moves. What state are you in, and how would you even know?
- The server closes the socket for load-shedding (a clean close, not a network drop). Is that a
  `Dropped` or a `CloseRequested` to your machine? Does it matter?
- The user backgrounds the app for 20 minutes. On foreground, reconnect or resume? (Session 2.)

That first question is the **planted model deficiency**. `Connected` has no notion of *whether
the subscription was confirmed* — the type cannot tell "open, subscribe in flight" from "open
and receiving". Name the sub-state (or field) you'd add so the UI can wait for real data
instead of a dead-live screen. First time asking — it becomes a habit.
