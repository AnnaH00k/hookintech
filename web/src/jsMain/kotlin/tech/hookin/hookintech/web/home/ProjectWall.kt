package tech.hookin.hookintech.web.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.browser.window
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Canvas
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Section
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLVideoElement
import tech.hookin.hookintech.content.HomeContent
import tech.hookin.hookintech.content.Icon
import tech.hookin.hookintech.content.Project
import tech.hookin.hookintech.content.Projects
import tech.hookin.hookintech.content.Sections
import tech.hookin.hookintech.web.isPrerendering
import tech.hookin.hookintech.web.prefersStillness
import tech.hookin.hookintech.web.scene.Cleanup
import tech.hookin.hookintech.web.showAtOnce
import tech.hookin.hookintech.web.ui.IconView
import tech.hookin.hookintech.web.ui.LinkTo
import tech.hookin.hookintech.web.ui.Noscript
import tech.hookin.hookintech.web.ui.aria
import tech.hookin.hookintech.web.ui.css

private class Opened(val project: Project, val tile: HTMLElement? = null)

/** All projects in a moving carousel. A click opens the large view. */
@Composable
fun ProjectWall() {
    val moves = remember { !prefersStillness }
    var opened by remember { mutableStateOf<Opened?>(null) }
    var isInView by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    // Cards move and videos run while the section is in view.
    val isRunning = moves && isInView && !isPaused && opened == null

    Section({
        id(Sections.PROJECTS)
        css("scroll-mt-16 py-10 sm:py-14")
        ref { section ->
            val cleanup = Cleanup()
            cleanup.watchVisibility(section) { isInView = it }
            // An address like #azubiothek opens that project.
            val openFromAddress = {
                Projects.all.find { "#${it.id}" == window.location.hash }?.let {
                    section.showAtOnce()
                    opened = Opened(it)
                }
            }
            openFromAddress()
            cleanup.listen(window, "hashchange") { openFromAddress() }
            onDispose { cleanup.run() }
        }
    }) {
        Div({ css("orb mx-auto flex w-fit items-center justify-center gap-3") }) {
            H2({ css("font-display text-3xl font-bold leading-tight text-cream sm:text-5xl") }) {
                Text(HomeContent.PROJECTS)
            }
            if (moves) Button({
                attr("type", "button")
                aria("label", if (isPaused) "Move the projects" else "Pause the projects")
                css("grid h-11 w-11 place-items-center rounded-full text-moss transition-colors hover:text-cream focus-visible:outline focus-visible:outline-2 focus-visible:outline-cream")
                onClick { isPaused = !isPaused }
            }) { IconView(if (isPaused) Icon.Play else Icon.Pause, 22) }
        }
        Tiles(moves, isRunning) { project, tile -> opened = Opened(project, tile) }
        // Without JavaScript the large views do not open, so their links stand here.
        if (isPrerendering) Noscript {
            Ul({ css("px-6 pb-8 text-center text-moss") }) {
                for (link in Projects.all.flatMap { it.links }) Li { LinkTo(link.target, "") { Text(link.label) } }
            }
        }
        opened?.let {
            ProjectDialog(it.project, it.tile) {
                if (window.location.hash == "#${it.project.id}") {
                    window.history.replaceState(window.history.state, "", "#${Sections.PROJECTS}")
                }
                opened = null
            }
        }
    }
}

@Composable
private fun Tiles(moves: Boolean, isRunning: Boolean, open: (Project, HTMLElement) -> Unit) {
    var carousel by remember { mutableStateOf<Carousel?>(null) }
    SideEffect { carousel?.isHalted = !isRunning }
    Ul({
        css("carousel")
        if (moves) attr("data-moves", "true")
        if (moves) ref { list ->
            val cleanup = Cleanup()
            carousel = Carousel(list, cleanup).also { it.start() }
            onDispose { cleanup.run() }
        }
    }) {
        for (project in Projects.all) Li { Tile(project, isRunning, open) }
    }
}

@Composable
private fun Tile(project: Project, isPlaying: Boolean, open: (Project, HTMLElement) -> Unit) {
    var video by remember { mutableStateOf<HTMLVideoElement?>(null) }
    var canvas by remember { mutableStateOf<HTMLCanvasElement?>(null) }
    LaunchedEffect(video, isPlaying) { video?.run { if (isPlaying) start() else pause() } }
    DisposableEffect(video, canvas) {
        val cleanup = Cleanup()
        video?.let { from -> canvas?.let { to -> showOnCanvas(from, to, cleanup) } }
        onDispose { cleanup.run() }
    }

    Button({
        attr("type", "button")
        aria("haspopup", "dialog")
        css("wall-tile group block w-full select-none text-left focus-visible:outline-none")
        onClick { open(project, it.currentTarget as HTMLElement) }
    }) {
        Span({ css("relative block aspect-[16/10] overflow-hidden rounded-lg border border-edge bg-lighterBackground transition-colors group-hover:border-moss group-focus-visible:border-shimmer") }) {
            SiteScreen(project.preview) { element, _ -> video = element }
            Canvas({
                css("absolute inset-0 h-full w-full object-cover")
                ref {
                    canvas = it
                    onDispose { }
                }
            })
        }
        Span({ css("orb mt-3 block w-fit") }) {
            Span({ css("block font-display text-lg font-bold leading-tight text-cream group-hover:text-shimmer group-focus-visible:text-shimmer sm:text-xl") }) {
                Text(project.name)
            }
            Span({ css("block text-sm leading-snug text-moss") }) { Text(project.preview.description) }
        }
    }
}
