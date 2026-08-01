# Session 11 — Offline Action Outbox

## Your task

Implement `enqueue` and `onAck` in
`delivery-core/src/main/kotlin/dev/prep/actionqueue/ActionOutbox.kt`.

The tests are red. Make them green without editing them.

```bash
cd ~/StudioProjects/food-delivery-prep && ./gradlew :delivery-core:test --tests "dev.prep.actionqueue.*"
```

## The one idea

The user tips the rider, rates the order, or sends "on my way?" — from a lift, a basement, a
tunnel. Those actions can't be lost just because the socket was down. So they go into a durable
outbox and flush on reconnect. **An action taken offline is not a lost action.**

The one subtlety worth a session is **coalescing**. The user drags the tip slider from ₹10 to
₹15 to ₹25 while offline. That's not three tips to send — it's one. Actions carry a
`coalesceKey` (`"tip:42"`), and a new action with a key already pending *replaces* the old one
in place. A `null` key (a chat message) coalesces with nothing — every one is distinct.

## Rules the tests encode

1. New/`null`-key action → append.
2. Matching `coalesceKey` → replace in place, keeping the earlier position; the later payload
   wins.
3. Different keys → both kept; two `null` keys → both kept.
4. `onAck(id)` removes that action, order preserved.

## Hints

- `enqueue`: find the index of a pending action with the same non-null `coalesceKey`; if found,
  replace at that index; else append.
- `onAck`: `pending.filterNot { it.id == actionId }`.

## When you're green

- The flush sends the ₹25 tip, the socket dies before the ack. Did the server get it? You
  re-send — but your `coalesceKey` isn't an idempotency key. What could the server double-apply?
- The user rated 5 stars, then edited to 4 while still offline. Coalesced — good. But they'd
  already seen "rated 5" confirmation optimistically. What does reconcile show?
- Chat messages must arrive in order and exactly once. Your outbox preserves order, but on a
  retry after a half-failed flush, could it duplicate one?

That first question is the **planted model deficiency**. `coalesceKey` decides *what
supersedes what*, but there's no **per-send idempotency key** to make a retry safe — a flush
that times out can't be resent without risking a double-apply on the server. Name the field
you'd add (distinct from `coalesceKey`), echoing the checkout idempotency key from the
e-commerce track. Eleventh time asking.
