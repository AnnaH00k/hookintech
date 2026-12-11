package tech.hookin.hookintech.web.effects

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Section
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul
import org.w3c.dom.HTMLElement
import org.w3c.dom.get
import tech.hookin.hookintech.web.scene.Cleanup
import tech.hookin.hookintech.web.ui.css
import tech.hookin.hookintech.web.ui.hideFromReaders

/** How far to scroll for each sheet, in hundredths of the window. */
private const val STEP = 75

/** A sheet lies still for this share of its way, and turns in the rest. */
private const val REST = 0.45

/** Under its [title] lies a pad whose sheets flip over its rings while scrolling. A [sheet] can ask whether it is seen. */
@Composable
fun <T> SketchPad(items: List<T>, title: String, sheet: @Composable (T, isSeen: () -> Boolean) -> Unit) = Section({
    css("relative")
    style { property("height", "${100 + (items.size - 1) * STEP}vh") }
}) {
    val place = Place()
    Div({ css("sketch-view") }) {
        H2({ css("text-center font-display text-2xl font-bold leading-tight text-cream text-balance sm:text-4xl xl:text-5xl") }) { Text(title) }
        Div({ css("sketch-pad") }) {
            Ul({
                css("absolute inset-0")
                ref { list ->
                    val cleanup = Cleanup()
                    followSheets(list, items.size, place, cleanup)
                    onDispose { cleanup.run() }
                }
            }) {
                items.forEachIndexed { index, item ->
                    Li({
                        css("sketch-sheet")
                        style { property("z-index", "${items.size - index}") }
                    }) {
                        sheet(item) { index == place.sheet || index == place.sheet + 1 }
                    }
                }
            }
            Div({
                css("sketch-rings")
                hideFromReaders()
            })
        }
    }
}

/** Where the pad is open. */
private class Place(var sheet: Int = 0)

private fun followSheets(list: HTMLElement, count: Int, place: Place, cleanup: Cleanup) {
    val section = list.section()
    section.followScroll(cleanup) { progress ->
        val way = progress * (count - 1)
        place.sheet = way.toInt()
        for (index in 0 until count) {
            val sheet = list.children[index] as HTMLElement
            val turn = ((way - index - REST) / (1 - REST)).coerceIn(0.0, 1.0)
            sheet.style.setProperty("--turn", "${turn * turn * (3 - 2 * turn)}")
            sheet.style.setProperty("pointer-events", if (turn > 0.5) "none" else "auto")
        }
    }
    // Whoever moves by keyboard gets to see the sheet with the link.
    cleanup.listen(list, "focusin") { event ->
        val index = (0 until count).first { list.children[it]!!.contains(event.target as HTMLElement) }
        if (index != place.sheet) section.scrollToProgress(((index + 0.1) / (count - 1)).coerceAtMost(1.0))
    }
}
