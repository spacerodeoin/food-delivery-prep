package dev.prep.actionqueue

import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

/**
 * This suite IS the spec. The theme: **an action taken offline is not a lost action** — and
 * two edits of the same thing coalesce into one send.
 */
class ActionOutboxTest {

    private fun action(id: String, coalesceKey: String?, payload: String) = Action(id, coalesceKey, payload)
    private fun enqueue(outbox: Outbox, a: Action) = ActionOutbox.enqueue(outbox, a)

    // ------------------------------------------------------------------ enqueue

    @Nested
    inner class Enqueue {

        @Test
        fun `a new action is appended`() {
            val o = enqueue(Outbox(), action("a1", "tip:42", "10"))
            assertEquals(listOf("10"), o.pending.map { it.payload })
        }

        @Test
        fun `a second action with the same coalesce key replaces the first`() {
            var o = enqueue(Outbox(), action("a1", "tip:42", "10"))
            o = enqueue(o, action("a2", "tip:42", "20"))
            assertEquals(1, o.pending.size, "two tip edits collapse to one")
            assertEquals("20", o.pending.single().payload, "the later edit wins")
        }

        @Test
        fun `coalescing keeps the earlier action's position`() {
            var o = enqueue(Outbox(), action("a1", "tip:42", "10"))
            o = enqueue(o, action("b1", null, "chat: on my way?"))
            o = enqueue(o, action("a2", "tip:42", "25"))
            assertEquals(listOf("25", "chat: on my way?"), o.pending.map { it.payload }, "the tip stays in slot 0")
        }

        @Test
        fun `different coalesce keys are both kept`() {
            var o = enqueue(Outbox(), action("a1", "tip:42", "10"))
            o = enqueue(o, action("r1", "rate:42", "5"))
            assertEquals(2, o.pending.size)
        }

        @Test
        fun `a null coalesce key never coalesces`() {
            var o = enqueue(Outbox(), action("c1", null, "hi"))
            o = enqueue(o, action("c2", null, "you there?"))
            assertEquals(listOf("hi", "you there?"), o.pending.map { it.payload })
        }
    }

    // --------------------------------------------------------------------- ack

    @Nested
    inner class Ack {

        @Test
        fun `an ack removes the acked action and keeps the rest in order`() {
            var o = enqueue(Outbox(), action("a1", "tip:42", "10"))
            o = enqueue(o, action("b1", null, "hi"))
            o = ActionOutbox.onAck(o, "a1")
            assertEquals(listOf("hi"), o.pending.map { it.payload })
        }
    }
}
