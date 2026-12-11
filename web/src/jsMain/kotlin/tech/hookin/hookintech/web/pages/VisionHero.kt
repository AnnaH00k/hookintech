package tech.hookin.hookintech.web.pages

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H1
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Section
import org.jetbrains.compose.web.dom.Text
import tech.hookin.hookintech.content.Designs
import tech.hookin.hookintech.content.Page
import tech.hookin.hookintech.content.PoliticsContent
import tech.hookin.hookintech.content.Target
import tech.hookin.hookintech.content.Vision
import tech.hookin.hookintech.content.Visions
import tech.hookin.hookintech.web.effects.AsciiPicture
import tech.hookin.hookintech.web.effects.BeforeAfter
import tech.hookin.hookintech.web.effects.BurstingGlobe
import tech.hookin.hookintech.web.effects.Forest
import tech.hookin.hookintech.web.effects.LiquidPicture
import tech.hookin.hookintech.web.effects.section
import tech.hookin.hookintech.web.effects.styleByScroll
import tech.hookin.hookintech.web.prefersStillness
import tech.hookin.hookintech.web.scene.Cleanup
import tech.hookin.hookintech.web.ui.LinkTo
import tech.hookin.hookintech.web.ui.PictureView
import tech.hookin.hookintech.web.ui.css

private const val FULL = "absolute inset-0 h-full w-full object-cover"

/** The top of a vision's page, with an effect of its own. */
@Composable
internal fun VisionHero(vision: Vision) = when {
    vision.page == Page.Energy -> EnergyHero(vision)
    prefersStillness -> PhotoHero(vision)
    vision.page == Page.Space -> SpaceHero(vision)
    vision.page == Page.Nature -> ForestHero(vision)
    vision.page == Page.Oceans || vision.page == Page.Creativity ->
        FullHero(vision) { LiquidPicture(vision.largePicture, "absolute inset-0") }
    vision.page == Page.Politichiv ->
        FullHero(vision) { AsciiPicture(vision.largePicture, "absolute inset-0 text-spring") }
    else -> PhotoHero(vision)
}

@Composable
private fun PhotoHero(vision: Vision) =
    FullHero(vision) { PictureView(vision.largePicture, 1600, 900, FULL, isUrgent = true) }

@Composable
private fun FullHero(vision: Vision, background: @Composable () -> Unit) =
    Section({ css("relative flex min-h-screen items-end overflow-hidden") }) {
        background()
        Veil()
        Div({ css("pointer-events-none relative mx-auto w-full max-w-7xl px-6 pb-16 pt-40") }) { HeroWords(vision) }
    }

/** Darkens a picture towards its lower edge, so that words are easy to read. */
@Composable
private fun Veil() =
    Div({ css("pointer-events-none absolute inset-0 bg-gradient-to-t from-background via-background/60 to-transparent") })

@Composable
private fun HeroWords(vision: Vision) {
    P({ css("text-lg text-cream") }) { Text(vision.name) }
    H1({ css("mt-2 max-w-[14ch] font-display text-5xl font-bold leading-[1.05] text-cream text-balance sm:text-7xl") }) {
        Text(vision.headline)
    }
    P({ css("mt-6 max-w-[50ch] text-lg leading-relaxed text-cream sm:text-xl") }) {
        Text(if (vision.page == Page.Politichiv) "${PoliticsContent.INTRO}. ${vision.summary}" else vision.summary)
    }
    DesignLabel(vision.page)
}

/** Says which design concept a page shows, and leads to the others. */
@Composable
private fun DesignLabel(page: Page) {
    val design = Designs.of(page) ?: return
    P({ css("pointer-events-auto mt-8 text-sm text-moss") }) {
        Text("${Designs.SHOWN}: ")
        LinkTo(Target.To(Page.Creativity), "underline underline-offset-4 transition-colors hover:text-cream") { Text(design.name) }
    }
}

/** Two landscapes. They are two different places, so each says what it is. */
@Composable
private fun EnergyHero(vision: Vision) = Section({ css("relative h-screen min-h-[40rem] overflow-hidden") }) {
    BeforeAfter(
        Visions.ENERGY_SLIDER,
        "absolute inset-0",
        before = {
            PictureView(Visions.coal, 1600, 900, FULL, isUrgent = true)
            Caption(Visions.ENERGY_BEFORE, "left-6")
        },
        after = {
            PictureView(vision.largePicture, 1600, 900, FULL, isUrgent = true)
            Caption(Visions.ENERGY_AFTER, "right-6 text-right")
        },
    )
    Div({ css("pointer-events-none absolute inset-x-0 bottom-0 z-20 bg-gradient-to-t from-background via-background/80 to-transparent pt-32") }) {
        Div({ css("mx-auto max-w-7xl px-6 pb-12") }) { HeroWords(vision) }
    }
}

@Composable
private fun Caption(text: String, place: String) =
    P({ css("absolute top-20 max-w-[40vw] rounded-lg bg-background/70 px-3 py-1.5 text-sm text-cream $place") }) { Text(text) }

/** Dust around the Earth comes together, until the sky is clear. */
@Composable
private fun SpaceHero(vision: Vision) = Section({ css("relative h-[260vh]") }) {
    Div({ css("sticky top-0 h-screen overflow-hidden") }) {
        BurstingGlobe("absolute inset-0", isGathering = true)
        Div({ css("pointer-events-none absolute inset-x-0 bottom-0 h-2/3 bg-gradient-to-t from-background via-background/70 to-transparent lg:inset-y-0 lg:h-auto lg:w-2/3 lg:bg-gradient-to-r") })
        Div({ css("pointer-events-none absolute inset-0 mx-auto flex max-w-7xl flex-col justify-end px-6 pb-16 lg:justify-center lg:pb-0") }) {
            HeroWords(vision)
        }
    }
}

/** A walk between the firs, to the cabin behind them. */
@Composable
private fun ForestHero(vision: Vision) = Section({
    css("relative h-[280vh]")
    ref { section ->
        val cleanup = Cleanup()
        section.section().styleByScroll(cleanup)
        onDispose { cleanup.run() }
    }
}) {
    Div({ css("sticky top-0 h-screen overflow-hidden") }) {
        PictureView(vision.largePicture, 1600, 900, "forest-view $FULL", isUrgent = true)
        Forest()
        Div({ css("forest-words absolute inset-0") }) { Veil() }
        Div({ css("forest-words pointer-events-none absolute inset-0 mx-auto flex max-w-7xl flex-col justify-end px-6 pb-16") }) { HeroWords(vision) }
    }
}
