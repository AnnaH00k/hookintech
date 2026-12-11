package tech.hookin.hookintech.web.effects

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.browser.window
import org.w3c.dom.HTMLElement
import org.w3c.dom.asList
import org.w3c.dom.events.Event
import org.w3c.dom.pointerevents.PointerEvent
import tech.hookin.hookintech.web.scene.Cleanup
import tech.hookin.hookintech.web.scene.FrameLoop

/**
 * Winds the cards of a list into a spiral. It turns while the window moves through the [section],
 * which is taller than the window, so dragging the spiral scrolls the page.
 */
internal class SpiralGallery(
    private val section: HTMLElement,
    private val list: HTMLElement,
    private val cleanup: Cleanup,
    private val onFront: (Int) -> Unit,
) {
    private val cards = list.children.asList().map { it as HTMLElement }
    private val last = cards.lastIndex
    private var position = section.scrollProgress() * last
    private var front = -1

    private var isDown = false
    private var isDragging = false
    private var startX = 0
    private var lastX = 0

    fun start() {
        val loop = FrameLoop(::frame)
        cleanup.watchVisibility(section) { loop.isRunning = it }
        cleanup.add { loop.isRunning = false }
        frame(0f)

        cleanup.listen(list, "pointerdown") { press(it as PointerEvent) }
        cleanup.listen(list, "pointermove") { pull(it as PointerEvent) }
        for (type in listOf("pointerup", "pointercancel")) cleanup.listen(list, type) { release() }
        cleanup.listen(list, "focusin", ::bringFocused)
        // The click that ends a drag should not open a link.
        val swallow: (Event) -> Unit = {
            if (isDragging) {
                it.preventDefault()
                it.stopPropagation()
            }
        }
        list.addEventListener("click", swallow, true)
        cleanup.add { list.removeEventListener("click", swallow, true) }
    }

    private fun frame(seconds: Float) {
        val goal = section.scrollProgress() * last
        position += (goal - position) * (1 - exp(-SPEED * seconds))
        val radius = min(list.clientWidth * RADIUS_SHARE, MAX_RADIUS)
        val rise = list.clientHeight * RISE_SHARE
        cards.forEachIndexed { index, card ->
            val distance = index - position
            val angle = distance * ANGLE
            val closeness = (1 - abs(distance) / REACH).coerceIn(0.0, 1.0)
            card.style.transform =
                "translate(-50%, -50%) translateZ(${-radius}px) rotateY(${angle}deg) translateY(${distance * rise}px) translateZ(${radius}px)"
            card.style.opacity = "${min(1.0, closeness * 1.6)}"
            val facing = cos(angle / 180 * PI)
            // Cards at the back are in the dark, and their names would be mirrored.
            card.style.setProperty("--light", "${0.65 + facing * 0.35}")
            card.style.setProperty("--name", "${(facing * 2).coerceIn(0.0, 1.0)}")
            card.style.zIndex = "${(facing * 100).roundToInt() + 100}"
            card.style.asDynamic().pointerEvents = if (abs(distance) < TOUCHABLE) "" else "none"
        }
        val nearest = position.roundToInt().coerceIn(0, last)
        if (nearest != front) {
            front = nearest
            onFront(nearest)
        }
    }

    private fun bringFocused(event: Event) {
        val target = event.target as? HTMLElement ?: return
        if (!target.matches(":focus-visible")) return
        val index = cards.indexOfFirst { it.contains(target) }
        if (index >= 0) section.scrollToProgress(index.toDouble() / last)
    }

    private fun press(event: PointerEvent) {
        if (event.button.toInt() != 0) return
        isDown = true
        isDragging = false
        startX = event.clientX
        lastX = event.clientX
    }

    private fun pull(event: PointerEvent) {
        if (!isDown) return
        if (event.buttons.toInt() == 0) return release()
        if (!isDragging) {
            if (abs(event.clientX - startX) < DRAG_START) return
            isDragging = true
            list.asDynamic().setPointerCapture(event.pointerId)
        }
        window.scrollBy(0.0, (lastX - event.clientX) * DRAG_FACTOR)
        lastX = event.clientX
    }

    private fun release() {
        isDown = false
        if (isDragging) window.setTimeout({ isDragging = false }, CLICK_MILLIS)
    }

    private companion object {
        const val SPEED = 8f

        /** Degrees from one card to the next. */
        const val ANGLE = 50.0
        const val RADIUS_SHARE = 0.36
        const val MAX_RADIUS = 480.0

        /** How far down the next card is, as a share of the list's height. */
        const val RISE_SHARE = 0.13

        /** Cards further away than this many are invisible. */
        const val REACH = 5.0
        const val TOUCHABLE = 1.7
        const val DRAG_START = 6
        const val DRAG_FACTOR = 1.6
        const val CLICK_MILLIS = 30
    }
}
