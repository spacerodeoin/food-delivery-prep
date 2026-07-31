# Session 3 — Heartbeat / Liveness & Stale Detection

## Your task

Implement `reduce` and `classify` in
`delivery-core/src/main/kotlin/dev/prep/heartbeat/HeartbeatMonitor.kt`.

The tests are red. Make them green without editing them.

```bash
cd ~/StudioProjects/food-delivery-prep && ./gradlew :delivery-core:test --tests "dev.prep.heartbeat.*"
```

## The one idea

TCP will happily hold a socket "open" that's actually dead — a peer that vanished, a NAT that
dropped the mapping, a train that went into a tunnel. The only way to know is to notice you've
heard nothing and prove liveness with a ping. But you must not overreact: a socket that's simply
*idle* (nothing to send during a lull in the order) is not dead.

So there are three zones by idle time, not two:
- Recent activity → **ALIVE**, do nothing.
- Silent a while → **QUIET**: send a ping to probe. Any inbound frame — data *or* a pong —
  resets the clock and proves it alive.
- Silent past the point of doubt → **DEAD**: reconnect.

**Silence is not death.** Tear down a healthy-but-quiet socket and you thrash reconnects during
every quiet minute; sit on a truly dead one and the map freezes with the driver "still coming."

## Rules the tests encode

1. `Inbound` resets `lastInboundAtEpochMs`.
2. `Tick`: idle `< QUIET` → ALIVE (no effect); `< DEAD` → QUIET (`SendPing`); `>= DEAD` →
   DEAD (`Reconnect`).
3. `classify` returns the same three-way verdict.

## Hints

- Idle = `now - state.lastInboundAtEpochMs`; both `reduce` (for the `Tick`) and `classify` are
  the same two comparisons.
- Any inbound resets — you don't need a separate pong event; a data frame is just as good a
  proof of life.

## When you're green

- On rural 2G a healthy pong round-trips in 4 seconds; on wifi it's 40 ms. Your thresholds are
  fixed. On which network do you falsely declare dead, and on which do you notice death too
  late?
- The app is backgrounded and the OS suspends your timer. Ticks stop firing for 10 minutes. On
  resume, your first tick sees a huge idle. Dead, or just suspended?
- You declared DEAD and reconnected, but the old socket was actually alive and now you have two.
  How do you avoid that?

That first question is the **planted model deficiency**. Fixed `QUIET`/`DEAD` thresholds can't
adapt to the connection's real round-trip time — they're wrong on both fast and slow networks.
Name what you'd measure and carry so the thresholds track actual RTT. Third time asking.
