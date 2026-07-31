package dev.prep.order

import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * This suite IS the spec. The theme: **a late event is not a state change** — the lifecycle
 * only moves forward, terminals absorb, and rider assignment rides alongside it.
 */
class OrderReducerTest {

    private val id = OrderId("ord-1")
    private val rider = Rider("rdr-9")

    private fun order(state: OrderState, riderVal: Rider? = null, lastSeq: Seq? = null) =
        Order(id, state, riderVal, lastSeq)

    private fun reduce(order: Order, event: OrderEvent) = OrderReducer.reduce(order, event)
    private fun valid(order: Order, event: OrderEvent) =
        reduce(order, event).let { assertIs<OrderTransition.Valid>(it, "got $it") }

    // ---------------------------------------------------------------- happy path

    @Nested
    inner class HappyPath {

        @Test
        fun `confirm moves placed to confirmed`() {
            val r = valid(order(OrderState.Placed), OrderEvent.Confirm(Seq(1)))
            assertEquals(OrderState.Confirmed, r.newState)
            assertEquals(Seq(1), r.order.lastSeq)
        }

        @Test
        fun `a full lifecycle walk ends delivered and notifies once`() {
            var o = order(OrderState.Placed)
            o = valid(o, OrderEvent.Confirm(Seq(1))).order
            o = valid(o, OrderEvent.StartPreparing(Seq(2))).order
            o = valid(o, OrderEvent.MarkReady(Seq(3))).order
            o = valid(o, OrderEvent.AssignRider(rider, Seq(4))).order
            o = valid(o, OrderEvent.PickUp(Seq(5))).order
            o = valid(o, OrderEvent.MarkArrived(Seq(6))).order
            val r = valid(o, OrderEvent.Deliver(Seq(7)))
            assertEquals(OrderState.Delivered, r.newState)
            assertEquals(1, r.effects.count { it is OrderEffect.NotifyDelivered })
        }

        @Test
        fun `cancel from an active state is terminal and notifies`() {
            val r = valid(order(OrderState.Preparing, lastSeq = Seq(2)), OrderEvent.Cancel(CancelReason.RESTAURANT_REJECTED, Seq(3)))
            assertEquals(OrderState.Cancelled(CancelReason.RESTAURANT_REJECTED), r.newState)
            assertTrue(r.effects.any { it is OrderEffect.NotifyCancelled })
        }
    }

    // ------------------------------------------------------------- rider assignment

    @Nested
    inner class RiderAssignment {

        @Test
        fun `assigning a rider sets it without changing the lifecycle`() {
            val r = valid(order(OrderState.Preparing, lastSeq = Seq(2)), OrderEvent.AssignRider(rider, Seq(3)))
            assertEquals(OrderState.Preparing, r.newState)
            assertEquals(rider, r.order.rider)
        }

        @Test
        fun `pickup without an assigned rider is illegal`() {
            val r = reduce(order(OrderState.ReadyForPickup, riderVal = null, lastSeq = Seq(3)), OrderEvent.PickUp(Seq(4)))
            assertIs<OrderTransition.Illegal>(r, "got $r")
        }

        @Test
        fun `assigning a rider then picking up succeeds`() {
            var o = order(OrderState.ReadyForPickup, lastSeq = Seq(3))
            o = valid(o, OrderEvent.AssignRider(rider, Seq(4))).order
            val r = valid(o, OrderEvent.PickUp(Seq(5)))
            assertEquals(OrderState.PickedUp, r.newState)
        }
    }

    // ------------------------------------------------------------- illegal & absorb

    @Nested
    inner class IllegalAndAbsorb {

        @Test
        fun `skipping a step is illegal`() {
            assertIs<OrderTransition.Illegal>(reduce(order(OrderState.Placed), OrderEvent.MarkReady(Seq(1))))
        }

        @Test
        fun `delivering before pickup is illegal`() {
            assertIs<OrderTransition.Illegal>(reduce(order(OrderState.Confirmed, lastSeq = Seq(1)), OrderEvent.Deliver(Seq(2))))
        }

        @Test
        fun `a late event after delivered is ignored, not applied`() {
            val delivered = order(OrderState.Delivered, lastSeq = Seq(7))
            val r = reduce(delivered, OrderEvent.Cancel(CancelReason.CUSTOMER, Seq(9)))
            assertIs<OrderTransition.Ignored>(r, "a delivered order never walks back; got $r")
        }

        @Test
        fun `a stale sequence event is ignored`() {
            val r = reduce(order(OrderState.Preparing, lastSeq = Seq(5)), OrderEvent.MarkReady(Seq(3)))
            assertIs<OrderTransition.Ignored>(r, "got $r")
        }

        @Test
        fun `a higher sequence event applies`() {
            val r = valid(order(OrderState.Confirmed, lastSeq = Seq(4)), OrderEvent.StartPreparing(Seq(5)))
            assertEquals(OrderState.Preparing, r.newState)
        }
    }
}
