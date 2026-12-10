package tech.hookin.hookintech.web.home

import androidx.compose.runtime.Composable
import kotlin.math.max
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H4
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul
import tech.hookin.hookintech.content.Developer
import tech.hookin.hookintech.content.Stat
import tech.hookin.hookintech.content.Team
import tech.hookin.hookintech.web.ui.Dd
import tech.hookin.hookintech.web.ui.Dl
import tech.hookin.hookintech.web.ui.Dt
import tech.hookin.hookintech.web.ui.css
import tech.hookin.hookintech.web.ui.hideFromReaders

/** Width of a pad and the gap after it, in pixels. */
private const val PAD_STEP = 13

/** Special move and stats. */
@Composable
fun Abilities(developer: Developer) {
    P({ css("text-moss") }) { Text("Special move") }
    P({ css("font-display text-2xl font-bold text-cream") }) { Text(developer.move.name) }
    Dl({ css("mt-3 space-y-1.5") }) {
        for (stat in developer.stats) StatBar(stat)
    }
}

@Composable
private fun StatBar(stat: Stat) = Div({ css("flex items-center justify-between gap-4") }) {
    val pads = max(Stat.FULL, stat.value)
    Dt({ css("text-moss") }) { Text(stat.label) }
    Dd({
        css("flex items-center gap-[3px]")
        // Pads past the last one hang over, so all bars start in line.
        style { property("margin-right", "${(Stat.FULL - pads) * PAD_STEP}px") }
    }) {
        Span({ css("sr-only") }) { Text("${stat.value} of ${Stat.FULL}") }
        for (pad in 0 until pads) Span({
            hideFromReaders()
            css("h-4 w-2.5 rounded-[2px] ${if (pad < stat.value) "stat-pad bg-spring" else "bg-edge"}")
            style { property("animation-delay", "${0.2 + pad * 0.05}s") }
        })
    }
}

/** More about the chosen developer. */
@Composable
fun DeveloperFile(developer: Developer) {
    if (developer.record.isEmpty()) return TechStack()
    Div({ css("grid gap-10 md:grid-cols-2 md:gap-16") }) {
        Div {
            Heading(developer.move.name)
            P({ css("max-w-[45ch] text-lg leading-relaxed text-moss") }) { Text(developer.move.description) }
        }
        Div {
            Heading("${developer.name} at work")
            Ul({ css("space-y-3 text-moss") }) {
                for (entry in developer.record) Li({ css("border-l-2 border-greeny pl-4") }) { Text(entry) }
            }
        }
    }
}

@Composable
private fun TechStack() {
    Heading("Tech stack")
    Dl({ css("grid gap-x-8 gap-y-5 sm:grid-cols-2 lg:grid-cols-4") }) {
        for (skill in Team.skills) Div({ css("border-l-2 border-greeny pl-4") }) {
            Dt({ css("font-semibold text-cream") }) { Text(skill.title) }
            for (detail in skill.details) Dd({ css("text-moss") }) { Text(detail) }
        }
    }
}

@Composable
private fun Heading(text: String) = H4({ css("mb-4 font-display text-2xl font-bold text-cream") }) { Text(text) }
