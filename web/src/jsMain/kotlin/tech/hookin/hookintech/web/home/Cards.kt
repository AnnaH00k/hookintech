package tech.hookin.hookintech.web.home

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.H3
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Section
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul
import kotlin.math.abs
import kotlinx.browser.window
import org.w3c.dom.HTMLElement
import tech.hookin.hookintech.content.HomeContent
import tech.hookin.hookintech.web.prefersStillness
import tech.hookin.hookintech.web.scene.Cleanup
import tech.hookin.hookintech.web.scene.FrameLoop
import tech.hookin.hookintech.web.ui.LinkTo
import tech.hookin.hookintech.web.ui.PictureView
import tech.hookin.hookintech.web.ui.css

private const val CARD =
    "block h-full rounded-xl border border-edge bg-panel p-6 trace-card transition-colors hover:border-greeny hover:bg-lighterBackground focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-cream"

/** A plain section of the home page that rises from the board. */
@Composable
fun RisingSection(heading: String, content: @Composable () -> Unit) = Section({ css("px-6 py-16 sm:py-24") }) {
    Div({
        css("rise-in mx-auto max-w-6xl")
        ref { element ->
            val cleanup = Cleanup()
            if (!prefersStillness) riseWithScroll(element, cleanup)
            onDispose { cleanup.run() }
        }
    }) {
        H2({ css("orb mb-8 w-fit font-display text-4xl font-bold text-cream sm:text-5xl") }) { Text(heading) }
        content()
    }
}

/** Cards in rows, the last row as wide as the others. */
@Composable
fun LinkCards() = Ul({ css("flex flex-wrap gap-4") }) {
    for (link in HomeContent.links) Li({ css("grow basis-full sm:basis-[45%] lg:basis-[22%]") }) {
        LinkTo(link.target, CARD) {
            H3({ css("text-lg font-semibold text-cream break-words") }) { Text(link.title) }
            P({ css("mt-1 text-moss") }) { Text(link.description) }
        }
    }
}

/** The VR library, as the small experiment it is. */
@Composable
fun LabCard() {
    val library = HomeContent.vrLibrary
    Div({
        id(library.id)
        css("grid scroll-mt-24 items-center gap-6 overflow-hidden rounded-xl border border-edge bg-panel sm:grid-cols-[1fr_2fr]")
    }) {
        PictureView(library.image, 1600, 900, "h-full w-full object-cover")
        Div({ css("p-6 pt-0 sm:pl-0 sm:pt-6") }) {
            H3({ css("text-lg font-semibold text-cream") }) { Text(library.name) }
            P({ css("mt-1 max-w-[55ch] text-moss") }) { Text(library.description) }
        }
    }
}

private const val SMOOTHING = 0.12
private const val SETTLED = 0.001

/** The part of the window in which the entrance happens. */
private const val ENTRANCE = 0.6

/** Tells the styles with --enter (0 to 1) how far the element has come in. */
private fun riseWithScroll(element: HTMLElement, cleanup: Cleanup) {
    fun progress(): Double {
        val distance = window.innerHeight - element.getBoundingClientRect().top
        return (distance / (window.innerHeight * ENTRANCE)).coerceIn(0.0, 1.0)
    }

    var current = progress()
    fun show() {
        val left = 1 - current
        element.style.setProperty("--enter", "${1 - left * left * left}")
    }

    lateinit var loop: FrameLoop
    loop = FrameLoop {
        val remaining = progress() - current
        val isSettled = abs(remaining) < SETTLED
        current += if (isSettled) remaining else remaining * SMOOTHING
        show()
        if (isSettled) loop.isRunning = false
    }
    show()
    for (type in listOf("scroll", "resize")) cleanup.listen(window, type) { loop.isRunning = true }
    cleanup.add { loop.isRunning = false }
}
