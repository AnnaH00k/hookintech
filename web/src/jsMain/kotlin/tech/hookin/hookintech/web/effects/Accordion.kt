package tech.hookin.hookintech.web.effects

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import tech.hookin.hookintech.content.Passage
import tech.hookin.hookintech.web.ui.aria
import tech.hookin.hookintech.web.ui.css
import tech.hookin.hookintech.web.ui.hideFromReaders

/** Narrow strips side by side, or on top of each other on a phone. The chosen one is wide and shows its text. */
@Composable
fun Accordion(passages: List<Passage>, look: String, background: @Composable (Int) -> Unit = {}) {
    var open by remember { mutableStateOf(0) }
    Div({
        css("accordion $look")
        style { property("--count", "${passages.size}") }
    }) {
        passages.forEachIndexed { index, passage ->
            Button({
                css("accordion-strip")
                attr("type", "button")
                aria("expanded", "${index == open}")
                onClick { open = index }
                onFocus { open = index }
            }) {
                background(index)
                Span({
                    css("accordion-spine font-display")
                    hideFromReaders()
                }) { Text(passage.title) }
                Span({ css("accordion-words") }) {
                    Span({ css("block font-display text-3xl font-bold leading-tight sm:text-4xl") }) { Text(passage.title) }
                    Span({ css("mt-2 block max-w-[40ch] text-lg leading-relaxed") }) { Text(passage.text) }
                }
            }
        }
    }
}
