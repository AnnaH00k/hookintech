package tech.hookin.hookintech

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CarouselMotionTest {
    private val motion = CarouselMotion(CARDS).apply { measure(WINDOW, CARD, STEP) }

    @Test
    fun beginsWithTheFirstCardInTheMiddle() {
        assertEquals((WINDOW - CARD) / 2, motion.place(0))
        assertEquals(0f, motion.side(0))
    }

    @Test
    fun glidesToTheLeft() {
        val before = motion.place(0)
        repeat(60) { motion.advance(1 / 60f, isHalted = false) }
        assertTrue(motion.place(0) < before)
    }

    @Test
    fun comesToRest() {
        repeat(60) { motion.advance(1 / 60f, isHalted = false) }
        repeat(600) { motion.advance(1 / 60f, isHalted = true) }
        val before = motion.place(0)
        motion.advance(1 / 60f, isHalted = true)
        assertEquals(before, motion.place(0), absoluteTolerance = 0.01f)
    }

    @Test
    fun cardsThatLeaveOnOneSideComeInOnTheOther() {
        val before = List(CARDS, motion::place)
        motion.drag(STEP * CARDS * 3, 0f)
        for (card in 0 until CARDS) assertEquals(before[card], motion.place(card), absoluteTolerance = 0.1f)
    }

    @Test
    fun neverLeavesAGapInTheWindow() {
        repeat(200) {
            motion.drag(17f, 0f)
            val lefts = List(CARDS, motion::place).sorted()
            assertTrue(lefts.first() <= STEP - CARD, "Gap on the left: $lefts")
            assertTrue(lefts.last() + STEP >= WINDOW, "Gap on the right: $lefts")
        }
    }

    @Test
    fun bringsACardToTheMiddle() {
        motion.center(3)
        assertEquals(0f, motion.side(3), absoluteTolerance = 0.001f)
    }

    private companion object {
        const val CARDS = 5
        const val WINDOW = 1000f
        const val CARD = 340f
        const val STEP = 360f
    }
}
