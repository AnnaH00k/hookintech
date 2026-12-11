package tech.hookin.hookintech.web.pages

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.H3
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Ol
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Section
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul
import tech.hookin.hookintech.content.PoliticsContent
import tech.hookin.hookintech.content.PoliticsContent.Drawer
import tech.hookin.hookintech.content.Target
import tech.hookin.hookintech.web.ui.ButtonStyle
import tech.hookin.hookintech.web.ui.LinkTo
import tech.hookin.hookintech.web.ui.css
import tech.hookin.hookintech.web.ui.hideFromReaders

private const val HEADING = "max-w-[18ch] font-display text-4xl font-bold leading-tight text-cream text-balance sm:text-6xl"

/** The thought experiment of Politichiv, filed. */
@Composable
internal fun Archive() = Div({ css("$COLUMN space-y-24 sm:space-y-32") }) {
    for (drawer in PoliticsContent.drawers) DrawerView(drawer)
    Section {
        H2({ css(HEADING) }) { Text(PoliticsContent.STEPS) }
        Ol({ css("mt-10 pb-10") }) {
            PoliticsContent.steps.forEachIndexed { index, step ->
                // The folders stay where they come to, each a bit lower than the one before.
                Li({
                    css("folder folder-step")
                    style { property("--index", "$index") }
                }) {
                    Div({ css("folder-tab") }) {
                        Span({ hideFromReaders() }) { Text("${index + 1}") }
                    }
                    Div({ css("folder-body min-h-56") }) {
                        H3({ css("font-display text-3xl font-bold text-cream sm:text-4xl") }) { Text(step.title) }
                        P({ css("mt-3 max-w-[50ch] text-lg leading-relaxed sm:text-xl") }) { Text(step.text) }
                    }
                }
            }
        }
    }
    Section({ css("flex flex-col items-start gap-5") }) {
        P({ css("max-w-[30ch] font-display text-3xl font-bold text-cream text-balance") }) { Text(PoliticsContent.JOIN_INTRO) }
        LinkTo(Target.email, ButtonStyle.PRIMARY) { Text(PoliticsContent.JOIN) }
    }
}

@Composable
private fun DrawerView(drawer: Drawer) = Section {
    H2({ css(HEADING) }) { Text(drawer.title) }
    P({ css("mt-4 max-w-[60ch] text-lg leading-relaxed sm:text-xl") }) { Text(drawer.text) }
    Ul({ css("mt-10 flex flex-wrap gap-5") }) {
        for (file in drawer.files) Li({ css("folder min-w-72 flex-1 basis-[30%]") }) {
            Div({
                css("folder-tab")
                hideFromReaders()
            })
            Div({ css("folder-body h-full") }) {
                H3({ css("font-display text-2xl font-bold text-cream") }) { Text(file.title) }
                P({ css("mt-3 text-lg leading-relaxed") }) { Text(file.text) }
            }
        }
    }
}
