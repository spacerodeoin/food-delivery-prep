# Food Delivery / Hyperlocal Android — Staff/Senior Prep Track

Target companies: Swiggy, Zomato, Blinkit.
Format: build → break → interrogate. I write a spec plus a failing test suite; you
implement; I review as a staff interviewer, then escalate.

```bash
cd ~/StudioProjects/food-delivery-prep && ./gradlew :delivery-core:test
```

Pure Kotlin/JVM — the whole suite runs in seconds, no emulator, no real `WebSocket`, no
`OkHttp`, no Maps SDK. Every real-time concern (a socket drop, a missed heartbeat, an
out-of-order event, a map viewport, a cold launch) is modelled as data so the logic that
reacts to it is testable without a device or a network. Session 2's Flow-adjacent pieces stay
pure; the coroutine `Flow` tooling (Turbine, `runTest`) is wired up for any session that needs
virtual time. Each session lives on its own branch, `session-NN`, chained so each contains
everything before it.

## Status

| # | Session | Branch | State |
|---|---|---|---|
| 1 | Connection state machine (WS/SSE) | `session-01` | 🔴 scaffolded |
| 2 | Reconnection strategy + resume | `session-02` | 🔴 scaffolded |
| 3 | Heartbeat / liveness & stale detection | `session-03` | 🔴 scaffolded |
| 4 | Event ordering & dedup | `session-04` | 🔴 scaffolded |
| 5 | Order tracking lifecycle | `session-05` | 🔴 scaffolded |
| 6 | Real-time location interpolation | `session-06` | 🔴 scaffolded |
| 7 | ETA / multi-leg delivery estimate | `session-07` | 🔴 scaffolded |
| 8 | Map viewport culling + marker diffing | `session-08` | 🔴 scaffolded |
| 9 | Location update backpressure | `session-09` | 🔴 scaffolded |
| 10 | Cold start planner | `session-10` | 🔴 scaffolded |
| 11 | Offline action outbox | `session-11` | 🔴 scaffolded |
| 12 | Silent-push reconciliation | `session-12` | 🔴 scaffolded |
| 13 | Delivery batching / multi-stop | `session-13` | 🔴 scaffolded |
| 14 | System design round | `session-14` | 📄 prompt + rubric |

Every session is red on purpose. You build them in order; I review each when it's green.

## The through-line

One idea recurs in every session, in a different costume. **The connection is not the order,
and the last message is not now.**

A real-time app is always reasoning across two gaps. The gap *in time* — the driver's dot is
where they were at the last update, not where they are now, so you interpolate, extrapolate,
and know when to stop guessing. And the gap *in the stream* — a socket drops, an event is
missed, messages arrive out of order, and none of that means the order stopped; it means you
reconnect, resume, and reconcile. Fold either gap into a false certainty and the map freezes,
the ETA lies, or a delivered order still shows "on the way."

| Session | The gap | Cost of pretending it's zero |
|---|---|---|
| 1 | Socket open vs subscribed | Show a live screen off a socket that isn't feeding it |
| 2 | A reconnect vs a fresh start | Replay the whole order, or lose the events you missed |
| 3 | Quiet vs dead | Reconnect a healthy socket, or sit on a dead one forever |
| 4 | Out-of-order vs new | Apply a stale "preparing" over a live "picked up" |
| 5 | A late event vs a state change | Move a delivered order back to "on the way" |
| 6 | Where they were vs where they are | Freeze the dot, or fling it across the map on a bad fix |
| 7 | This leg vs the whole trip | Tick the ETA backwards when a leg changes |
| 8 | On screen vs in the data | Render 4,000 markers to draw the 12 you can see |
| 9 | 60 updates/sec vs one frame | Drop the arrival to render three redundant jitters |
| 10 | A cold cache vs an empty screen | Block on the network, or show "no orders" over a live one |
| 11 | Offline vs lost | Drop the tip the user left in a tunnel |
| 12 | A push vs the truth | Trust a partial push over fresher socket state |

A second theme runs alongside it, worth more than any single session: **can this type express
every correct answer?** Each session plants one model deficiency — a signature that cannot
represent something the caller genuinely needs (open-vs-subscribed, quiet-vs-dead,
stale-position-confidence). Finding it *before* you implement to it is the habit interviewers
are really testing. I plant one every time and tell you to go find it.

## Sessions

**1 — Connection state machine.** The WS/SSE transport lifecycle as a pure reducer:
Disconnected → Connecting → Connected → Reconnecting, with a user-initiated close that does not
auto-reconnect, and the crucial distinction that an *open socket* is not a *subscribed* one.

**2 — Reconnection strategy + resume.** Capped exponential backoff with jitter, and the resume
decision: within the resume window with a `Last-Event-ID`, resume from it; otherwise take a
fresh snapshot. A reconnect is not a fresh start.

**3 — Heartbeat / liveness.** Ping/pong liveness: distinguish a *quiet* connection (no data,
but pongs flowing) from a *dead* one (pongs missed past a threshold), so you reconnect a corpse
and never a healthy-but-idle socket.

**4 — Event ordering & dedup.** A seq-gated stream reducer: dedup by event id, drop stale
sequences, detect a gap (a jump in seq) and request a replay rather than applying a hole.

**5 — Order tracking lifecycle.** The delivery state machine (Placed → Confirmed → Preparing →
PickedUp → Arrived → Delivered, plus Cancelled), with terminal absorption of late events and a
rider-assignment that can arrive out of band.

**6 — Real-time location interpolation.** Given the last two known fixes, interpolate the
driver's position for a render timestamp between them; extrapolate (dead-reckon) up to a
staleness cap, then freeze — never fling the marker across the city on one bad update.

**7 — ETA / multi-leg estimate.** Compose the ETA from legs (to-restaurant + prep + to-
customer), keep it monotonic so it never ticks up on noise, and carry which leg dominates.

**8 — Map viewport culling + marker diffing.** Pure viewport math: which markers fall inside the
visible bounds, and a frame-to-frame diff (enter / exit / move) so you mutate only what changed
instead of redrawing the world.

**9 — Location update backpressure.** Coalesce a high-frequency location stream to a render
budget — latest-wins per entity — while never dropping a significant transition (an arrival)
in favour of a redundant jitter.

**10 — Cold start planner.** What to paint on launch: a cached snapshot (with its staleness), a
skeleton, or a blocking load — plus deep-link restore. A cold cache is not an empty screen.

**11 — Offline action outbox.** A durable queue for user actions taken while disconnected (tip,
rate, chat), flushed idempotently on reconnect, with coalescing so two edits of the same tip
collapse to one.

**12 — Silent-push reconciliation.** Treat a silent push as a *hint to resync*, not the truth:
dedup it against socket events by id, and trigger a reconcile only when it's genuinely ahead of
local state.

**13 — Delivery batching / multi-stop.** A rider carrying several orders: order the stops under
the pickup-before-its-own-dropoff precedence constraint, and refuse to sequence a pickup whose
food isn't ready.

**14 — System design round.** A 45-minute prompt with scripted interruptions and a rubric:
design the live order-tracking pipeline (socket + map + ETA) for a city at dinner-rush scale,
under flaky mobile networks and OEM battery killers. Ties the rest together.

## Not covered, worth knowing exists

gRPC streaming vs SSE vs raw WebSocket trade-offs; protobuf vs JSON on the wire and payload
budgets; map tile caching and offline maps; consumer↔rider chat/VoIP; live-activity / dynamic-
island style ongoing notifications; geofenced arrival detection (see the mobility track);
surge and wait-time pricing; multi-region socket gateway routing; TLS session resumption and
0-RTT for reconnect latency.
