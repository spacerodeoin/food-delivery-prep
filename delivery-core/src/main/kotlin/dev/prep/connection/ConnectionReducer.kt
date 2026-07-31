package dev.prep.connection

/**
 * Pure function: (connection state, event) -> (new state, effects).
 *
 * Rules the tests encode:
 *
 *  1. `OpenRequested` from `Disconnected`/`ClosedByUser` → `Connecting` + `OpenSocket`.
 *  2. `Opened` → `Connected` + `Subscribe` (open is not subscribed — the effect is the point).
 *  3. `Dropped` → `Reconnecting` + `ScheduleReconnect`, never terminal. From `Reconnecting` it
 *     increments the attempt.
 *  4. `RetryTimerFired` from `Reconnecting` → `Connecting` + `OpenSocket`.
 *  5. `CloseRequested` → `ClosedByUser` + `CloseSocket`; after that, `Dropped` is ignored (no
 *     auto-reconnect) and `OpenRequested` reconnects fresh.
 *
 * Invalid/no-op transitions return the state unchanged with no effects.
 *
 * Keep it pure. Every timestamp arrives in the event; the backoff *delay* is session 2.
 */
object ConnectionReducer {

    fun reduce(state: ConnectionState, event: ConnectionEvent): ConnectionResult {
        TODO("Session 1: implement me — read ConnectionReducerTest first, it is the spec")
    }
}
