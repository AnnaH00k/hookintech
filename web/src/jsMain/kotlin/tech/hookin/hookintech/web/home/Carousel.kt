package tech.hookin.hookintech.web.home

import kotlinx.browser.window
import org.w3c.dom.HTMLElement
import org.w3c.dom.asList
import org.w3c.dom.events.Event
import org.w3c.dom.pointerevents.PointerEvent
import kotlin.math.abs
import tech.hookin.hookintech.CarouselMotion
import tech.hookin.hookintech.web.matches
import tech.hookin.hookintech.web.scene.Cleanup
import tech.hookin.hookintech.web.scene.FrameLoop

/** The click that ends a drag comes a moment after the finger is lifted. */
private const val CLICK_MILLIS = 30

/** Moves the cards of a list, and lets a hand drag them. */
internal class Carousel(private val list: HTMLElement, private val cleanup: Cleanup) {
    private val cards = list.children.asList().map { it as HTMLElement }
    private val motion = CarouselMotion(cards.size)
    private var homes = emptyList<Int>()

    /** The cards come to rest. */
    var isHalted = true

    private var isDown = false
    private var isDragging = false
    private var dragX = 0
    private var dragTime = 0.0
    private var dragSpeed = 0f

    // Without a mouse, the last tapped card would count as hovered for good.
    private val resting =
        if (matches("(hover: hover)")) ".wall-tile:is(:hover, :focus-visible)" else ":focus-visible"

    fun start() {
        list.scrollLeft = 0.0
        measure()
        cleanup.watchSize(list) { measure() }
        val loop = FrameLoop(::frame)
        loop.isRunning = true
        cleanup.add {
            loop.isRunning = false
            cards.forEach { it.style.transform = "" }
        }

        cleanup.listen(list, "pointerdown") { press(it as PointerEvent) }
        cleanup.listen(list, "pointermove") { pull(it as PointerEvent) }
        for (type in listOf("pointerup", "pointercancel")) cleanup.listen(list, type) { release() }
        cleanup.listen(list, "focusin", ::centerFocused)
        val swallow: (Event) -> Unit = {
            if (isDragging) {
                it.preventDefault()
                it.stopPropagation()
            }
        }
        list.addEventListener("click", swallow, true)
        cleanup.add { list.removeEventListener("click", swallow, true) }
    }

    private fun measure() {
        homes = cards.map { it.offsetLeft }
        val step = homes[1] - homes[0]
        motion.measure(list.clientWidth.toFloat(), cards[0].offsetWidth.toFloat(), step.toFloat())
    }

    private fun frame(seconds: Float) {
        if (!isDragging) motion.advance(seconds, isDown || isHalted || list.querySelector(resting) != null)
        cards.forEachIndexed { index, card ->
            val x = motion.place(index) - homes[index]
            val side = motion.side(index)
            card.style.transform =
                "translateX(${x}px) perspective(${CarouselMotion.EYE}px) translateZ(${CarouselMotion.depth(side)}px) rotateY(${CarouselMotion.turn(side)}deg)"
        }
    }

    /** A card that gets the keyboard's focus comes to the middle. */
    private fun centerFocused(event: Event) {
        val target = event.target as? HTMLElement ?: return
        if (!target.matches(":focus-visible")) return
        val index = cards.indexOfFirst { it.contains(target) }
        if (index >= 0) motion.center(index)
    }

    private fun press(event: PointerEvent) {
        if (event.button.toInt() != 0) return
        isDown = true
        isDragging = false
        dragX = event.clientX
        dragTime = window.performance.now()
        dragSpeed = 0f
    }

    private fun pull(event: PointerEvent) {
        if (!isDown) return
        if (event.buttons.toInt() == 0) {
            isDown = false
            return
        }
        val by = dragX - event.clientX
        if (!isDragging) {
            if (abs(by) < CarouselMotion.DRAG_START) return
            isDragging = true
            list.asDynamic().setPointerCapture(event.pointerId)
        }
        val now = window.performance.now()
        dragSpeed = (by / (now - dragTime).coerceAtLeast(4.0) * 1000).toFloat()
        dragTime = now
        dragX = event.clientX
        motion.drag(by.toFloat(), dragSpeed)
    }

    private fun release() {
        isDown = false
        if (!isDragging) return
        if (window.performance.now() - dragTime > CarouselMotion.THROW_MILLIS) motion.stop()
        window.setTimeout({ isDragging = false }, CLICK_MILLIS)
    }
}
