package tech.hookin.hookintech

import tech.hookin.hookintech.graphics.ease

/**
 * Cards that glide from right to left without end. Each must be at least a third of the window
 * wide, so that the one that leaves on the left is free to come in on the right.
 */
class CarouselMotion(private val count: Int) {
    private var width = 1f
    private var cardWidth = 1f
    private var step = 1f
    private var offset = 0f
    private var speed = 0f

    /** [step] is the distance between the left edges of two cards. */
    fun measure(width: Float, cardWidth: Float, step: Float) {
        this.width = width
        this.cardWidth = cardWidth
        this.step = step
    }

    /** Glides on, or comes to rest if [isHalted]. */
    fun advance(seconds: Float, isHalted: Boolean) {
        val delta = seconds.coerceIn(0f, MAX_STEP)
        speed += ((if (isHalted) 0f else SPEED) - speed) * ease(EASE, delta)
        offset += speed * delta
    }

    /** A hand moves the cards to the left, at this [speed] per second. They keep it when let go. */
    fun drag(by: Float, speed: Float) {
        offset += by
        this.speed = speed
    }

    /** Lets go of cards that a hand holds still. */
    fun stop() {
        speed = 0f
    }

    /** Brings a card to the middle. */
    fun center(index: Int) {
        offset += place(index) - (width - cardWidth) / 2
    }

    /** A card's left edge now. The first card begins in the middle. */
    fun place(index: Int): Float {
        val start = (width - cardWidth) / 2 + index * step
        return (start - offset + step).mod(step * count) - step
    }

    /** How far a card is from the middle: -1 and 1 are the window's edges. */
    fun side(index: Int): Float =
        ((place(index) + cardWidth / 2) / (width / 2) - 1).coerceIn(-1.5f, 1.5f)

    companion object {
        private const val SPEED = 32f
        private const val EASE = 4f
        private const val MAX_STEP = 0.1f

        /** Pixels the pointer moves before it counts as dragging. */
        const val DRAG_START = 6f

        /** A finger that rests this long before it lets go does not throw the cards. */
        const val THROW_MILLIS = 80

        /** How far the eye is from the cards, and how far the side ones turn (degrees) and step back. */
        const val EYE = 1400f
        private const val TURN = 16f
        private const val BACK = 90f

        fun turn(side: Float) = -side * TURN
        fun depth(side: Float) = -minOf(side * side, 2f) * BACK
    }
}
