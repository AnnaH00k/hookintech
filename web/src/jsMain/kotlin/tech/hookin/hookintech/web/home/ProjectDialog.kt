package tech.hookin.hookintech.web.home

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul
import org.w3c.dom.HTMLElement
import tech.hookin.hookintech.content.Icon
import tech.hookin.hookintech.content.Project
import tech.hookin.hookintech.web.prefersStillness
import tech.hookin.hookintech.web.ui.ButtonStyle
import tech.hookin.hookintech.web.ui.Dialog
import tech.hookin.hookintech.web.ui.IconView
import tech.hookin.hookintech.web.ui.LinkTo
import tech.hookin.hookintech.web.ui.aria
import tech.hookin.hookintech.web.ui.closeModal
import tech.hookin.hookintech.web.ui.css
import tech.hookin.hookintech.web.ui.showModal

/** The large view of a project. Grows out of its [tile], if it was opened from one. */
@Composable
fun ProjectDialog(project: Project, tile: HTMLElement?, close: () -> Unit) {
    var dialog: HTMLElement? = null
    Dialog({
        aria("label", project.name)
        css("m-auto max-h-[92svh] w-[min(1280px,94vw)] max-w-none overflow-y-auto overscroll-contain rounded-xl border border-edge bg-background text-moss backdrop:bg-background/85")
        ref { element ->
            dialog = element
            element.showModal()
            if (tile != null && !prefersStillness) element.growFrom(tile)
            onDispose { }
        }
        addEventListener("close") { close() }
        // A click beside the dialog closes it.
        addEventListener("click") { if (it.target == it.currentTarget) dialog?.closeModal() }
    }) {
        Div({ css("grid items-center gap-8 p-5 pt-16 sm:p-10 sm:pt-16 lg:grid-cols-[3fr_2fr] lg:gap-12") }) {
            SitePreview(project.preview)
            Div {
                Story(project)
                Div({ css("mt-8 flex flex-wrap gap-3") }) {
                    project.links.forEachIndexed { index, link ->
                        LinkTo(link.target, if (index == 0) ButtonStyle.PRIMARY else ButtonStyle.OUTLINE) {
                            Text(link.label)
                        }
                    }
                }
            }
        }
        Button({
            attr("type", "button")
            aria("label", "Close")
            css("absolute right-3 top-3 grid h-11 w-11 place-items-center rounded-full text-cream transition-colors hover:bg-lighterBackground focus-visible:outline focus-visible:outline-2 focus-visible:outline-cream")
            onClick { dialog?.closeModal() }
        }) { IconView(Icon.Close, 22) }
    }
}

@Composable
private fun Story(project: Project) = Div({ css("[text-shadow:0_0_24px_#0A1109,0_0_8px_#0A1109]") }) {
    P({ css("text-lg font-semibold text-spring") }) { Text(project.name) }
    H2({ css("mt-3 font-display text-4xl font-bold leading-tight text-cream text-balance xl:text-5xl") }) {
        Text(project.headline)
    }
    if (project.story.isNotEmpty()) {
        P({ css("mt-6 max-w-[60ch] text-lg leading-relaxed text-moss") }) { Text(project.story) }
    }
    Ul({ css("mt-6 max-w-[60ch] space-y-3 text-base text-cream") }) {
        for (fact in project.facts) Li({ css("border-l-2 border-greeny pl-4") }) { Text(fact) }
    }
}

private fun HTMLElement.growFrom(tile: HTMLElement) {
    val from = tile.getBoundingClientRect()
    val to = getBoundingClientRect()
    val x = from.left + from.width / 2 - to.left - to.width / 2
    val y = from.top + from.height / 2 - to.top - to.height / 2
    val start = js("({ opacity: 0.4 })")
    start.transform = "translate(${x}px, ${y}px) scale(${from.width / to.width})"
    val end = js("({ transform: 'none', opacity: 1 })")
    asDynamic().animate(arrayOf(start, end), js("({ duration: 420, easing: 'cubic-bezier(0.2, 0.8, 0.2, 1)' })"))
}
