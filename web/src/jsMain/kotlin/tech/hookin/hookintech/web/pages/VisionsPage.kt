package tech.hookin.hookintech.web.pages

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H1
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.H3
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Main
import org.jetbrains.compose.web.dom.Ol
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Section
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul
import tech.hookin.hookintech.content.Target
import tech.hookin.hookintech.content.Vision
import tech.hookin.hookintech.content.Visions
import tech.hookin.hookintech.web.asset
import tech.hookin.hookintech.web.effects.BurstingGlobe
import tech.hookin.hookintech.web.effects.EARTH
import tech.hookin.hookintech.web.effects.SpiralSection
import tech.hookin.hookintech.web.frame.SiteFooter
import tech.hookin.hookintech.web.prefersStillness
import tech.hookin.hookintech.web.ui.ButtonStyle
import tech.hookin.hookintech.web.ui.LinkTo
import tech.hookin.hookintech.web.ui.PictureView
import tech.hookin.hookintech.web.ui.css
import tech.hookin.hookintech.web.ui.hideFromReaders

private const val CARD_LINK =
    "block overflow-hidden rounded-2xl border border-edge bg-panel focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-cream"

@Composable
fun VisionsPage() = Div({ css("relative isolate bg-background text-moss") }) {
    Main {
        if (prefersStillness) {
            StillHero()
            StillGallery()
        } else {
            Hero()
            Spiral()
        }
        Projects()
        Credits()
    }
    SiteFooter()
}

/** The globe bursts, and out of the dust come the three acts. */
@Composable
private fun Hero() = Section({ css("relative h-[340vh]") }) {
    Div({ css("sticky top-0 h-screen overflow-hidden") }) {
        BurstingGlobe("absolute inset-0")
        Div({ css("visions-welcome absolute inset-0 mx-auto flex max-w-7xl flex-col justify-end px-6 pb-16 lg:justify-center lg:pb-0") }) {
            Welcome()
        }
        Ol({ css("pointer-events-none absolute inset-0 mx-auto flex max-w-7xl flex-col justify-center gap-6 px-6 sm:gap-10") }) {
            Visions.acts.forEachIndexed { index, act ->
                Li({
                    css("visions-act")
                    style { property("--index", "$index") }
                }) { ActWords(act) }
            }
        }
    }
}

@Composable
private fun Welcome() {
    H1({ css("max-w-[12ch] font-display text-5xl font-bold leading-[1.05] text-cream sm:text-7xl xl:text-8xl") }) {
        Text(Visions.TITLE)
    }
    P({ css("mt-6 max-w-[46ch] text-lg leading-relaxed sm:text-xl") }) { Text(Visions.INTRO) }
}

@Composable
private fun ActWords(act: Visions.Act) {
    Span({ css("block font-display text-6xl font-bold leading-none text-cream sm:text-8xl lg:text-9xl") }) { Text(act.name) }
    Span({ css("mt-2 block text-xl text-moss sm:text-2xl") }) { Text(act.description) }
}

@Composable
private fun StillHero() = Section({ css("mx-auto max-w-7xl px-6 pb-16 pt-32") }) {
    Div({ css("grid items-center gap-10 lg:grid-cols-[3fr_2fr]") }) {
        Div { Welcome() }
        Div({
            css("still-globe mx-auto aspect-square w-full max-w-sm rounded-full")
            style { property("background-image", "url(${asset(EARTH)})") }
            hideFromReaders()
        })
    }
    Ol({ css("mt-20 grid gap-10 md:grid-cols-3") }) {
        for (act in Visions.acts) Li {
            Span({ css("block font-display text-4xl font-bold text-cream") }) { Text(act.name) }
            Span({ css("mt-2 block text-lg") }) { Text(act.description) }
        }
    }
}

@Composable
private fun StillGallery() = Ul({ css("mx-auto grid max-w-7xl gap-8 px-6 pb-24 sm:grid-cols-2 lg:grid-cols-3") }) {
    for (vision in Visions.all) Li({
        id(vision.id)
        css("scroll-mt-24")
    }) {
        Card(vision)
        P({ css("mt-4 font-display text-xl font-bold text-cream") }) { Text(vision.headline) }
        P({ css("mt-1 text-lg leading-relaxed") }) { Text(vision.summary) }
    }
}

@Composable
private fun Spiral() = SpiralSection(Visions.all, id = { it.id }, card = { Card(it) }) { vision, index ->
    P({ css("font-display text-bark") }) { Text("${index + 1} / ${Visions.all.size}") }
    H2({ css("mt-1 font-display text-4xl font-bold leading-tight text-cream sm:text-5xl lg:text-6xl") }) {
        Text(vision.headline)
    }
    P({ css("mt-3 max-w-[40ch] text-base leading-relaxed sm:text-lg lg:mt-5 lg:text-xl") }) { Text(vision.summary) }
    Div({ css("pointer-events-auto mt-5 lg:mt-8") }) {
        LinkTo(Target.To(vision.page), ButtonStyle.PRIMARY) { Text("${vision.name}: ${Visions.OPEN.lowercase()}") }
    }
}

@Composable
private fun Card(vision: Vision) = LinkTo(Target.To(vision.page), CARD_LINK, { attr("draggable", "false") }) {
    Div({ css("relative aspect-[4/5]") }) {
        PictureView(vision.picture, 560, 700, "pointer-events-none absolute inset-0 h-full w-full object-cover")
        Div({ css("card-name absolute inset-x-0 bottom-0 bg-gradient-to-t from-background via-background/70 to-transparent px-5 pb-5 pt-20") }) {
            H3({ css("font-display text-2xl font-bold text-cream sm:text-3xl") }) { Text(vision.name) }
        }
    }
}

@Composable
private fun Projects() = Section({ css("relative z-10 mx-auto max-w-7xl px-6 py-24 sm:py-32") }) {
    H2({ css("font-display text-4xl font-bold text-cream sm:text-6xl") }) { Text(Visions.ALL_PROJECTS) }
    P({ css("mt-4 text-lg sm:text-xl") }) { Text(Visions.ALL_PROJECTS_INTRO) }
    Ul({ css("mt-12 border-b border-edge") }) {
        for (vision in Visions.all) for (project in vision.projects.filter { it.isToCome }) Li({
            css("grid gap-x-10 gap-y-2 border-t border-edge py-7 md:grid-cols-[2fr_3fr_9rem] md:items-baseline")
        }) {
            H3({ css("font-display text-2xl font-bold text-cream") }) { Text(project.name) }
            P({ css("max-w-[55ch] text-lg leading-relaxed") }) { Text(project.description) }
            LinkTo(
                project.link?.target ?: Target.To(vision.page),
                "py-2 text-spring underline underline-offset-4 transition-colors hover:text-cream",
            ) { Text(project.link?.label ?: vision.name) }
        }
    }
}

@Composable
private fun Credits() = Section({ css("mx-auto max-w-7xl px-6 pb-16 text-sm text-bark") }) {
    H2({ css("font-semibold") }) { Text(Visions.CREDITS) }
    Ul({ css("mt-2 flex flex-wrap gap-x-5 gap-y-1") }) {
        for ((name, credit) in Visions.credits) Li {
            Text("$name: ")
            LinkTo(Target.Outside(credit.address), "underline underline-offset-2 hover:text-cream") { Text(credit.name) }
        }
    }
}
