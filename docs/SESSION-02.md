# Session 2 — Reconnection Strategy + Resume

## Your task

Implement `backoffMs`, `withJitter`, and `resume` in
`delivery-core/src/main/kotlin/dev/prep/reconnect/ReconnectPolicy.kt`.

The tests are red. Make them green without editing them.

```bash
cd ~/StudioProjects/food-delivery-prep && ./gradlew :delivery-core:test --tests "dev.prep.reconnect.*"
```

## The one idea

**A reconnect is not a fresh start.** When the socket comes back, the naive move is to refetch
the entire order state — every time, on every metro-tunnel blip. The right move is to *resume*:
replay only the events you missed since the `Last-Event-ID` you last applied. That's seamless
and cheap.

But resume has a shelf life. The server only retains recent events; past the **resume window**,
your last-event-id points at data that's been evicted, and resuming would silently skip
whatever happened in the gap. So past the window — or with no id at all — you fall back to a
full `Snapshot`.

The two supporting mechanics are the same as any reconnect loop: **capped exponential backoff**
(so a flapping connection doesn't hammer the gateway) and **full jitter** (so ten thousand
phones reconnecting after a tower blip don't do it in lockstep).

## Rules the tests encode

1. `backoffMs` = `min(BASE · 2^(attempt-1), MAX)`.
2. `withJitter(delay, fraction)` spreads uniformly across `[0, delay)`.
3. `resume`: with an id and `now - disconnectedAt <= RESUME_WINDOW_MS` → `Resume(id)`; else
   `Snapshot`. Boundary is inclusive.

## Hints

- Feed `backoffMs(attempt)` the attempt from session 1's `Reconnecting.attempt`.
- `withJitter(delay, fraction) = (delay * fraction).toLong()` — the caller owns the randomness.
- `resume` is one boolean: `lastEventId != null && (now - disconnectedAt) <= RESUME_WINDOW_MS`.

## When you're green

- Your `RESUME_WINDOW_MS` is a client-side guess at how long the server retains events. The
  server's actual retention is shorter today because of a load spike. You resume inside your
  window; the server 400s. Now what?
- Full jitter can wait near zero and hammer immediately. For a reconnect specifically, is that
  the right trade, or do you want a floor?
- The resume succeeds but delivers 300 buffered events at once. What does session 4 (ordering)
  and session 9 (backpressure) have to say about that burst?

That first question is the **planted model deficiency**. The resume decision uses a *client*
window with no knowledge of the *server's* actual retention — there's no server-provided resume
token TTL or epoch to validate against. Name what the server should hand you at connect time so
`resume` can't guess wrong. Second time asking.
