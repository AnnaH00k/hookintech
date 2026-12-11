package tech.hookin.hookintech.web.pages

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.H3
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Section
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul
import tech.hookin.hookintech.content.LifeContent
import tech.hookin.hookintech.visions.Models
import tech.hookin.hookintech.web.effects.ExplodedView
import tech.hookin.hookintech.web.ui.css

private const val HEADING = "max-w-[20ch] font-display text-4xl font-bold leading-tight text-cream text-balance sm:text-6xl"

/** Who the page about life is for. */
@Composable
internal fun Dedication() = Section({ css("max-w-3xl") }) {
    P({ css("font-display text-3xl font-bold text-cream sm:text-4xl") }) { Text(LifeContent.DEDICATION) }
    P({ css("mt-2 text-xl text-spring") }) { Text(LifeContent.MOTTO) }
    P({ css("mt-6 text-lg leading-relaxed sm:text-xl") }) { Text(LifeContent.INTRO) }
}

@Composable
internal fun LifeSections() {
    ExplodedView(Models.bungalow, LifeContent.MODEL, LifeContent.MODEL_INTRO, LifeContent.MODEL_END, LifeContent.features)
    Div({ css("$COLUMN space-y-24 pt-24 sm:space-y-32 sm:pt-32") }) {
        Section {
            H2({ css(HEADING) }) { Text(LifeContent.GOALS) }
            Items(LifeContent.goals, "mt-10 grid gap-x-12 gap-y-4 text-xl sm:grid-cols-2")
        }
        Section {
            H2({ css(HEADING) }) { Text(LifeContent.ACCESS) }
            P({ css("mt-4 max-w-[60ch] text-lg leading-relaxed sm:text-xl") }) { Text(LifeContent.ACCESS_INTRO) }
            Div({ css("mt-12 grid gap-12 lg:grid-cols-3") }) {
                for (measures in LifeContent.measures) Div {
                    H3({ css("font-display text-2xl font-bold text-cream") }) { Text(measures.title) }
                    Items(measures.items, "mt-5 space-y-4 text-lg")
                }
            }
        }
    }
}

@Composable
private fun Items(items: List<String>, classes: String) = Ul({ css(classes) }) {
    for (item in items) Li({ css("border-l-2 border-greeny pl-4 leading-relaxed") }) { Text(item) }
}
