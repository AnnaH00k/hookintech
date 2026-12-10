package tech.hookin.hookintech.web.home

import androidx.compose.runtime.Composable
import kotlinx.browser.window
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H1
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Section
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.w3c.dom.HTMLElement
import org.w3c.dom.pointerevents.PointerEvent
import tech.hookin.hookintech.content.Company
import tech.hookin.hookintech.content.HomeContent
import tech.hookin.hookintech.content.Sections
import tech.hookin.hookintech.content.Target
import tech.hookin.hookintech.content.TreeArt
import tech.hookin.hookintech.web.matches
import tech.hookin.hookintech.web.scene.Cleanup
import tech.hookin.hookintech.web.scene.TREE_BOX
import tech.hookin.hookintech.web.ui.ButtonStyle
import tech.hookin.hookintech.web.ui.LinkTo
import tech.hookin.hookintech.web.ui.Svg
import tech.hookin.hookintech.web.ui.SvgCircle
import tech.hookin.hookintech.web.ui.SvgPath
import tech.hookin.hookintech.web.ui.SvgTag
import tech.hookin.hookintech.web.ui.css
import tech.hookin.hookintech.web.ui.hideFromReaders

@Composable
fun Hero() = Section({
    css("hero-ground relative flex min-h-[100svh] flex-col items-center justify-center px-6 py-16 text-center")
}) {
    // The 3D tree stands in this box too.
    Div({
        id(TREE_BOX)
        css("relative h-[min(27svh,38vw)] self-stretch")
    }) { FlatTree() }
    Div({ css("orb mt-3 flex [--orb-top:2.5rem] flex-col items-center") }) {
        H1({ css("font-display text-[clamp(1.75rem,min(6.5vw,5svh),3.5rem)] font-bold leading-none text-bark") }) {
            for (part in Company.nameParts) Span({ if (part.isBright) css("text-cream") }) { Text(part.text) }
        }
        P({ css("mt-2 max-w-[42ch] text-lg leading-snug text-moss text-balance sm:text-xl") }) { Text(Company.TAGLINE) }
        Div({ css("mt-5") }) {
            LinkTo(Target.Section(Sections.PROJECTS), ButtonStyle.PRIMARY) { Text(HomeContent.START) }
        }
    }
}

/** The logo tree, grown into a circuit board. Stands in for the 3D tree. */
@Composable
private fun FlatTree() = Div({
    css("tree-circuit pointer-events-none absolute inset-0 overflow-hidden tree-growing")
    hideFromReaders()
    ref { element ->
        val cleanup = Cleanup()
        driftWithMouse(element, cleanup)
        onDispose { cleanup.run() }
    }
}) {
    Svg("absolute inset-0 h-full w-full overflow-visible", "0 0 ${TreeArt.WIDTH} ${TreeArt.HEIGHT}") {
        SvgTag("g", {
            css("tree-traces stroke-shimmer/20")
            attr("fill", "none")
            attr("stroke-width", "1.5")
            attr("stroke-linejoin", "round")
        }) {
            for (line in TreeArt.circuit.lines) SvgPath(line) {
                attr("pathLength", "100")
                css("tree-trace")
            }
            for ((x, y) in TreeArt.circuit.dots) SvgCircle(x, y, 4) { css("tree-pad fill-greeny") }
        }
        SvgPath(TreeArt.OUTLINE) {
            attr("fill-rule", "evenodd")
            css("tree-body fill-bark")
        }
    }
}

/** How far the traces follow the mouse, in pixels. */
private const val DRIFT = 5

private fun driftWithMouse(element: HTMLElement, cleanup: Cleanup) {
    if (!matches("(hover: hover) and (prefers-reduced-motion: no-preference)")) return
    cleanup.listen(window, "pointermove") {
        it as PointerEvent
        val x = (0.5 - it.clientX.toDouble() / window.innerWidth) * 2 * DRIFT
        val y = (0.5 - it.clientY.toDouble() / window.innerHeight) * 2 * DRIFT
        element.style.setProperty("--drift", "${x}px, ${y}px")
    }
}
