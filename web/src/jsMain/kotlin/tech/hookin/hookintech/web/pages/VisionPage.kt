package tech.hookin.hookintech.web.pages

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.H3
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Main
import org.jetbrains.compose.web.dom.Ol
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Section
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul
import tech.hookin.hookintech.content.Page
import tech.hookin.hookintech.content.Passage
import tech.hookin.hookintech.content.Target
import tech.hookin.hookintech.content.Vision
import tech.hookin.hookintech.content.VisionProject
import tech.hookin.hookintech.content.Visions
import tech.hookin.hookintech.visions.Models
import tech.hookin.hookintech.web.effects.Accordion
import tech.hookin.hookintech.web.effects.ExplodedView
import tech.hookin.hookintech.web.frame.SiteFooter
import tech.hookin.hookintech.web.ui.ButtonStyle
import tech.hookin.hookintech.web.ui.LinkTo
import tech.hookin.hookintech.web.ui.PictureView
import tech.hookin.hookintech.web.ui.css

/** Where the words of a page about a vision are. */
internal const val COLUMN = "mx-auto max-w-7xl px-6"

/** The page of one vision. */
@Composable
fun VisionPage(vision: Vision) = Div({ css("relative isolate flex min-h-screen flex-col bg-background text-moss") }) {
    Main({ css("flex-1") }) {
        VisionHero(vision)
        Div({ css("$COLUMN space-y-24 py-24 sm:py-32") }) {
            if (vision.page == Page.HookedOnLife) Dedication()
            Acts(vision)
        }
        Special(vision)
        Div({ css("$COLUMN space-y-24 py-24 sm:space-y-32 sm:py-32") }) {
            if (vision.page != Page.Knowledge) StartingPoints(vision)
            if (vision.projects.isNotEmpty()) Projects(vision.projects)
            Next(Visions.after(vision))
        }
    }
    SiteFooter()
}

/** What only this vision has. */
@Composable
private fun Special(vision: Vision) = when (vision.page) {
    Page.Knowledge -> Shelf(vision)
    Page.HookedOnLife -> LifeSections()
    Page.Politichiv -> Archive()
    Page.Food -> ExplodedView(Models.farm, Visions.FARM, Visions.FARM_INTRO, Visions.FARM_END, Visions.farm)
    Page.Creativity -> Showroom()
    else -> Unit
}

@Composable
private fun Acts(vision: Vision) = Ol({ css("space-y-16") }) {
    for ((act, text) in Visions.acts.zip(vision.acts)) Li({ css("grid gap-3 md:grid-cols-[1fr_3fr] md:gap-10") }) {
        H2({ css("font-display text-2xl font-bold text-spring md:pt-2") }) { Text(act.name) }
        P({ css("max-w-[24ch] font-display text-3xl font-bold leading-tight text-cream text-balance sm:text-5xl") }) { Text(text) }
    }
}

/** The starting points of the page about knowledge, as books to pull out. */
@Composable
private fun Shelf(vision: Vision) = Section({ css(COLUMN) }) {
    H2({ css("mb-8 font-display text-4xl font-bold text-cream sm:text-6xl") }) { Text(Visions.STARTING_POINTS) }
    Accordion(Visions.shelf.map { Passage(it.title, it.text) }, "accordion-photos") {
        PictureView(Visions.shelf[it].picture, 900, 1000, "absolute inset-0 h-full w-full object-cover")
    }
    vision.link?.let {
        Div({ css("mt-10") }) { LinkTo(it.target, ButtonStyle.OUTLINE) { Text(it.label) } }
    }
}

@Composable
private fun StartingPoints(vision: Vision) = Section({ css("grid gap-6 md:grid-cols-[1fr_3fr] md:gap-10") }) {
    H2({ css("font-display text-2xl font-bold text-spring") }) { Text(Visions.STARTING_POINTS) }
    Div {
        Ul({ css("grid gap-4 text-lg sm:grid-cols-2") }) {
            for (point in vision.startingPoints) Li({ css("border-l-2 border-greeny pl-4") }) { Text(point) }
        }
        vision.link?.let {
            Div({ css("mt-10") }) { LinkTo(it.target, ButtonStyle.OUTLINE) { Text(it.label) } }
        }
    }
}

@Composable
private fun Projects(projects: List<VisionProject>) = Section({ css("grid gap-6 md:grid-cols-[1fr_3fr] md:gap-10") }) {
    H2({ css("font-display text-2xl font-bold text-spring") }) { Text(Visions.PROJECTS) }
    Ul({ css("space-y-5") }) {
        for (project in projects) Li({ css("rounded-2xl border border-edge bg-panel p-6 sm:p-8") }) {
            if (project.isToCome) P({ css("text-bark") }) { Text(Visions.TO_COME) }
            H3({ css("font-display text-2xl font-bold text-cream sm:text-3xl") }) { Text(project.name) }
            P({ css("mt-3 max-w-[55ch] text-lg leading-relaxed") }) { Text(project.description) }
            project.link?.let {
                Div({ css("mt-6") }) { LinkTo(it.target, ButtonStyle.OUTLINE) { Text(it.label) } }
            }
        }
    }
}

@Composable
private fun Next(vision: Vision) = LinkTo(
    Target.To(vision.page),
    "block border-t border-edge pt-10 text-moss transition-colors hover:text-cream focus-visible:outline focus-visible:outline-2 focus-visible:outline-cream",
) {
    P({ css("text-lg") }) { Text(Visions.NEXT) }
    P({ css("mt-2 font-display text-4xl font-bold text-cream sm:text-6xl") }) { Text(vision.name) }
}
