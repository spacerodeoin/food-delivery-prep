# Session 14 — System Design Round

No code. A 45-minute design interview, run against the clock, with scripted interruptions.
Sessions 1–13 were the components; this is whether you can assemble them and defend the seams.

## The prompt

> Design the **live order-tracking client** for a Swiggy / Zomato / Blinkit-scale app at dinner
> rush. From the moment the user opens a placed order, they should see the rider move on a map,
> a trustworthy ETA, and every status change — over a WebSocket/SSE stream on a flaky mobile
> network, on a ₹8,000 Android phone, without draining the battery or freezing the map.

Draw the pipeline end to end and name, for each stage, which session owns it:
**transport → stream → state → render**.

## Constraints to pin down in the first 5 minutes

Say these back before designing:

- **The connection will drop, constantly.** Metros, lifts, tunnels. Reconnect + resume is the
  default path, not the error path. (Sessions 1, 2, 3.)
- **The stream is at-least-once and can reorder.** Sequence, dedup, and gap-fill are mandatory.
  (Session 4.)
- **The last message is not "now".** The dot must move smoothly between updates and freeze when
  stale. (Sessions 6, 7, 9.)
- **The map is a performance budget.** Thousands of markers in the city, twelve on screen.
  (Session 8.)
- **Cold start and background are first-class.** Launch fast from cache; a silent push may be
  the only signal while backgrounded. (Sessions 10, 12.)

## Draw these, and be ready to zoom into any one

1. **The transport layer** — connection state machine (S1), reconnect with backoff + resume
   token (S2), heartbeat/liveness deciding when a quiet socket is actually dead (S3). What's a
   drop vs a close, and what auto-reconnects.
2. **The stream layer** — seq-gated ordering + dedup + gap→replay (S4) feeding the order
   lifecycle reducer (S5). Where the resume burst (S2) meets backpressure (S9).
3. **The render layer** — interpolate/extrapolate the rider dot (S6), compose + smooth the ETA
   (S7), cull + diff markers to the viewport (S8), coalesce the update firehose to a frame
   budget (S9).
4. **The lifecycle layer** — cold-start planner painting from cache (S10), offline action outbox
   for tips/chat (S11), silent-push reconciliation while backgrounded (S12), batching/multi-stop
   for the rider side (S13).

## Scripted interruptions (the interviewer will cut in)

Answer each in 2–3 minutes, then return to your diagram.

1. *"The user enters a tunnel for 90 seconds. Walk me from the drop, through the reconnect, to a
   correct up-to-date screen — and tell me exactly what the map shows during the 90s."* (S1, S3,
   S2, S6, S4.)
2. *"On reconnect the server replays 300 buffered events at once. What happens to your reducer,
   your map, and your frame rate?"* (S2, S4, S9, S8.)
3. *"The socket looks 'open' but you've heard nothing for 40 seconds. Alive or dead? How sure,
   and what did that cost you either way?"* (S3.)
4. *"A silent push says the order is 'delivered' but your socket last said 'on the way'. Which do
   you believe, and what do you actually do?"* (S12, S4, S5.)
5. *"The rider dot is jumping across buildings on every update. Fix it."* (S6, S9.)
6. *"Cold launch from a notification tap, no network for the first 2 seconds. What's on screen at
   0ms, 500ms, 2s?"* (S10, S12.)
7. *"Now it's a Blinkit batch: one rider, three orders, and the map has all three customers plus
   the rider. Sequence it and render it."* (S13, S8, S7.)

## Rubric (how a staff answer scores)

| Dimension | Senior | Staff |
|---|---|---|
| **Two gaps** | Handles connect + messages | Explicitly reasons about the time gap (interpolate/freeze) AND the stream gap (reconnect/resume/gap-fill) as separate problems (S2/4/6) |
| **Drop ≠ done** | Reconnects on error | Only user-close is terminal; a drop resumes, a quiet socket is probed not killed (S1/3) |
| **Ordering** | Applies events | Seq-gates, dedups, and replays a gap instead of applying a hole (S4) |
| **Last ≠ now** | Snaps to last fix | Interpolates, extrapolates within a cap, freezes past it; ETA monotonic (S6/7) |
| **Map budget** | Uses a maps SDK | Culls to viewport, diffs frame-to-frame, coalesces the update firehose (S8/9) |
| **Launch + background** | Loads on start | Paints from cache instantly, reconciles silent push, never blanks a live screen (S10/12) |
| **Type honesty** | Models states | For each component, names the one thing its types *can't* express and what he'd add (the 13 planted deficiencies) |

## The through-line to land in your closing

Say it explicitly: **the connection is not the order, and the last message is not now.** Every
hard problem in this pipeline is one of those two gaps wearing a costume — a dropped socket, a
missed event, a stale dot, a cold cache, a partial push. The client's job is to hold both gaps
honestly: keep the stream whole across reconnects, and keep the picture moving between updates —
without ever letting a gap masquerade as the truth.

## The deficiency thread, cashed in

Each session hid a type that couldn't express a correct answer. Notice how many converge on two
missing ideas — **identity/epoch** (subscription confirmation, stream epoch/generation, per-send
idempotency key, adaptive RTT) and **richer structure over a flat scalar** (route polyline for
interpolation, per-leg unknown ETA, per-section cold-start priority, sub-orders, stop
coordinates). Be ready to name all thirteen and group them; that grouping is the strongest thing
you can show a staff interviewer.

## How to run this session with me

Give me the opening (constraints + top-level pipeline diagram) as your first message. I'll play
the interviewer: cut in with the interruptions above in a deliberately inconvenient order, push
on any hand-wave, and score you against the rubric at the end. Bring all thirteen components —
I'll know if you skip one.
