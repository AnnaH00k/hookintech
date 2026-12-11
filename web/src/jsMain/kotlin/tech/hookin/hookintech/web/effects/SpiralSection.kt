package tech.hookin.hookintech.web.effects

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Section
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Ul
import tech.hookin.hookintech.web.scene.Cleanup
import tech.hookin.hookintech.web.ui.css
import tech.hookin.hookintech.web.ui.hideFromReaders

/** How far to scroll from one card to the next, in hundredths of the window. */
private const val STEP = 55

/**
 * A spiral of cards that turns while scrolling, with the [words] about the one in front beside it.
 * An address that ends with an [id] leads to where that card is in front.
 */
@Composable
fun <T> SpiralSection(
    items: List<T>,
    id: ((T) -> String)? = null,
    card: @Composable (T) -> Unit,
    words: @Composable (T, Int) -> Unit,
) = Section({
    css("relative")
    style { property("height", "${100 + (items.size - 1) * STEP}vh") }
}) {
    if (id != null) items.forEachIndexed { index, item ->
        Span({
            id(id(item))
            css("absolute")
            style { property("top", "${index * STEP}vh") }
            hideFromReaders()
        })
    }
    var front by remember { mutableStateOf(0) }
    Div({ css("sticky top-0 h-screen overflow-hidden") }) {
        Ul({
            css("spiral absolute inset-0")
            ref { list ->
                val cleanup = Cleanup()
                SpiralGallery(list.section(), list, cleanup) { front = it }.start()
                onDispose { cleanup.run() }
            }
        }) {
            for (item in items) Li({ css("spiral-card") }) { card(item) }
        }
        Div({ css("pointer-events-none absolute inset-x-0 bottom-0 z-[300] bg-gradient-to-t from-background via-background/90 to-transparent pt-20 lg:inset-y-0 lg:left-0 lg:right-auto lg:w-[42%] lg:bg-gradient-to-r lg:pt-0") }) {
            Div({ css("flex h-full flex-col justify-center px-6 pb-8 lg:pb-0 lg:pl-[max(1.5rem,calc(50vw-38.5rem))] lg:pr-16") }) {
                words(items[front], front)
            }
        }
    }
}
