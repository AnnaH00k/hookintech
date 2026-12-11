package tech.hookin.hookintech.web.effects

import kotlinx.browser.window
import org.w3c.dom.HTMLElement
import tech.hookin.hookintech.web.scene.Cleanup

/**
 * How far the window has come through an element that is taller than itself: 0 when their tops
 * meet, 1 when their bottoms do.
 */
internal fun HTMLElement.scrollProgress(): Double {
    val box = getBoundingClientRect()
    val way = box.height - window.innerHeight
    return if (way <= 0) 0.0 else (-box.top / way).coerceIn(0.0, 1.0)
}

/** Scrolls to where [scrollProgress] has that value. */
internal fun HTMLElement.scrollToProgress(progress: Double) {
    val box = getBoundingClientRect()
    window.scrollTo(0.0, window.scrollY + box.top + (box.height - window.innerHeight) * progress)
}

/** The section that this element is in. */
internal fun HTMLElement.section() = asDynamic().closest("section") as HTMLElement

/** Calls [handle] with the [scrollProgress], now and whenever it may have changed. */
internal fun HTMLElement.followScroll(cleanup: Cleanup, handle: (Double) -> Unit) {
    val update = { handle(scrollProgress()) }
    update()
    cleanup.listen(window, "scroll") { update() }
    cleanup.listen(window, "resize") { update() }
}

/** Lets the styles know about the [scrollProgress], as --progress. */
internal fun HTMLElement.styleByScroll(cleanup: Cleanup) =
    followScroll(cleanup) { style.setProperty("--progress", "$it") }
