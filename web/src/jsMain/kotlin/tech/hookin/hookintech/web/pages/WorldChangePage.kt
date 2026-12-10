package tech.hookin.hookintech.web.pages

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.H3
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul
import tech.hookin.hookintech.content.Initiative
import tech.hookin.hookintech.content.WorldChange
import tech.hookin.hookintech.web.frame.PageShell
import tech.hookin.hookintech.web.ui.ButtonStyle
import tech.hookin.hookintech.web.ui.IconView
import tech.hookin.hookintech.web.ui.LinkTo
import tech.hookin.hookintech.web.ui.css

@Composable
fun WorldChangePage() = PageShell(WorldChange.TITLE, WorldChange.INTRO) {
    Ul({ css("grid gap-5 md:grid-cols-2") }) {
        for (initiative in WorldChange.initiatives) InitiativeCard(initiative)
    }
}

@Composable
private fun InitiativeCard(initiative: Initiative) = Li({
    id(initiative.id)
    css("flex scroll-mt-24 flex-col rounded-xl border border-edge bg-panel p-6 sm:p-8")
}) {
    Div({ css("flex items-center gap-4") }) {
        IconView(initiative.icon, 36, "shrink-0 text-spring")
        H2({ css("font-display text-2xl font-bold text-cream sm:text-3xl") }) { Text(initiative.title) }
    }
    P({ css("mt-4 max-w-[55ch] text-lg leading-relaxed") }) { Text(initiative.description) }
    H3({ css("mt-6 font-semibold text-cream") }) { Text(WorldChange.STARTING_POINTS) }
    Ul({ css("mt-3 grid gap-x-6 gap-y-2 sm:grid-cols-2") }) {
        for (point in initiative.startingPoints) Li({ css("border-l-2 border-greeny pl-3") }) { Text(point) }
    }
    initiative.link?.let { link ->
        Div({ css("mt-auto pt-8") }) {
            LinkTo(link.target, ButtonStyle.OUTLINE) { Text(link.label) }
        }
    }
}
