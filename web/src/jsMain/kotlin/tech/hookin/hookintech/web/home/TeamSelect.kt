package tech.hookin.hookintech.web.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.browser.window
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.H3
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Section
import org.jetbrains.compose.web.dom.Text
import org.w3c.dom.HTMLElement
import tech.hookin.hookintech.content.HomeContent
import tech.hookin.hookintech.content.Icon
import tech.hookin.hookintech.content.Picture
import tech.hookin.hookintech.content.Sections
import tech.hookin.hookintech.content.Team
import tech.hookin.hookintech.web.prefersStillness
import tech.hookin.hookintech.web.scene.Cleanup
import tech.hookin.hookintech.web.scene.Portraits
import tech.hookin.hookintech.web.showAtOnce
import tech.hookin.hookintech.web.ui.IconView
import tech.hookin.hookintech.web.ui.PictureView
import tech.hookin.hookintech.web.ui.Svg
import tech.hookin.hookintech.web.ui.SvgTag
import tech.hookin.hookintech.web.ui.aria
import tech.hookin.hookintech.web.ui.css
import tech.hookin.hookintech.web.ui.hideFromReaders

private const val ARROW =
    "grid h-12 w-12 shrink-0 place-items-center rounded-full border border-greeny text-cream transition-colors hover:bg-lighterBackground focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-cream absolute bottom-0 z-10"

/** Pick a developer like a character in a game. */
@Composable
fun TeamSelect() {
    val team = Team.developers
    var selected by remember { mutableStateOf(0) }
    var area by remember { mutableStateOf<HTMLElement?>(null) }
    val developer = team[selected]
    fun select(index: Int) {
        selected = index.mod(team.size)
    }

    Section({
        id(Sections.TEAM)
        aria("labelledby", "choose")
        css("relative scroll-mt-16 px-6 py-12 sm:py-16")
        onKeyDown {
            if (it.altKey || it.ctrlKey || it.metaKey) return@onKeyDown
            if (it.key == "ArrowLeft") select(selected - 1)
            if (it.key == "ArrowRight") select(selected + 1)
        }
        ref { section ->
            area = section
            val cleanup = Cleanup()
            // An address like #maddox picks that developer.
            val followAddress = {
                val index = team.indexOfFirst { "#${it.id}" == window.location.hash }
                if (index >= 0) {
                    select(index)
                    section.showAtOnce()
                }
            }
            followAddress()
            cleanup.listen(window, "hashchange") { followAddress() }
            onDispose { cleanup.run() }
        }
    }) {
        H2({
            id("choose")
            css("orb mx-auto mb-6 w-fit text-center font-display text-3xl font-bold text-cream sm:text-5xl")
        }) { Text(HomeContent.TEAM) }
        Div({ css("mx-auto grid max-w-7xl grid-cols-1 items-center gap-y-6 lg:grid-cols-[1fr_auto_1fr]") }) {
            Div({ css("orb flex h-[max(33svh,260px)] justify-center sm:px-36 lg:order-2") }) {
                PortraitStage(selected, area)
                Arrow("Previous developer", Icon.CaretLeft, "left-0 sm:left-6") { select(selected - 1) }
                Arrow("Next developer", Icon.CaretRight, "right-0 sm:right-6") { select(selected + 1) }
            }
            Div({
                aria("live", "polite")
                css("orb mx-auto w-fit text-center lg:order-1 lg:mx-0 lg:text-left")
            }) {
                Div({ css("relative z-10") }) {
                    P({ css("font-semibold text-spring") }) { Text(developer.role) }
                    H3({ css("font-display text-4xl font-bold leading-none text-cream") }) { Text(developer.name) }
                    P({ css("mt-2 text-moss text-balance") }) { Text(developer.line) }
                }
            }
            key(developer.id) {
                Div({ css("orb mx-auto w-full max-w-sm lg:order-3 lg:mr-0") }) {
                    Div({ css("relative z-10") }) { Abilities(developer) }
                }
            }
        }
        Div({ css("orb mx-auto mt-12 max-w-7xl") }) {
            Div({ css("relative z-10") }) { DeveloperFile(developer) }
        }
    }
}

@Composable
private fun Arrow(label: String, icon: Icon, place: String, turn: () -> Unit) = Button({
    attr("type", "button")
    aria("label", label)
    css("$ARROW $place")
    onClick { turn() }
}) { IconView(icon, 22) }

/** The turntable. Shows the plain portrait without WebGL and for reduced motion. */
@Composable
private fun PortraitStage(selected: Int, area: HTMLElement?) {
    var stage by remember { mutableStateOf<HTMLElement?>(null) }
    var portraits by remember { mutableStateOf<Portraits?>(null) }
    var isLive by remember { mutableStateOf(false) }

    DisposableEffect(stage, area) {
        val from = stage
        if (from != null && area != null && !prefersStillness) {
            portraits = Portraits(Team.developers, from, area, selected) { isLive = true }
        }
        onDispose {
            portraits?.dispose()
            portraits = null
        }
    }
    LaunchedEffect(portraits, selected) { portraits?.select(selected) }

    val developer = Team.developers[selected]
    Div({ css("relative aspect-square h-full max-h-full") }) {
        Pedestal()
        PictureView(
            Picture(developer.portrait, developer.alt),
            320,
            320,
            "absolute inset-0 m-auto w-[88%] ${if (isLive) "opacity-0" else ""}",
        )
        Div({
            css("absolute inset-0")
            hideFromReaders()
            ref {
                stage = it
                onDispose { }
            }
        })
    }
}

/** The circuit board the portrait stands on. A soft band of light glides over it. */
@Composable
private fun Pedestal() = Div({
    css("absolute bottom-[-7%] left-1/2 aspect-[4/1] w-[92%] -translate-x-1/2")
    hideFromReaders()
}) {
    Svg("absolute inset-0", "0 0 400 100", { attr("fill", "none") }) {
        Ring(190, 44, "stroke-edge")
        Ring(150, 33, "stroke-edge", isDotted = true)
        Ring(112, 23, "stroke-edge")
    }
    // Only transforms move (the band one way, its content the other), so nothing is painted again.
    Div({ css("absolute inset-0 overflow-hidden") }) {
        Div({ css("shimmer-band absolute inset-0") }) {
            Div({ css("shimmer-content absolute inset-0") }) {
                Svg("stroke-shimmer", "0 0 400 100", { attr("fill", "none") }) {
                    Ring(190, 44)
                    Ring(112, 23)
                }
            }
        }
    }
}

@Composable
private fun Ring(radiusX: Int, radiusY: Int, classes: String = "", isDotted: Boolean = false) = SvgTag("ellipse", {
    attr("cx", "200")
    attr("cy", "50")
    attr("rx", "$radiusX")
    attr("ry", "$radiusY")
    css(classes)
    if (isDotted) {
        attr("stroke-dasharray", "2 5")
        attr("stroke-width", "3")
    }
})
