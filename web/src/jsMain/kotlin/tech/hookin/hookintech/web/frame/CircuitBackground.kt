package tech.hookin.hookintech.web.frame

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Div
import tech.hookin.hookintech.content.CircuitArt
import tech.hookin.hookintech.content.Drawing
import tech.hookin.hookintech.web.prefersStillness
import tech.hookin.hookintech.web.ui.Svg
import tech.hookin.hookintech.web.ui.SvgCircle
import tech.hookin.hookintech.web.ui.SvgPath
import tech.hookin.hookintech.web.ui.SvgTag
import tech.hookin.hookintech.web.ui.css
import tech.hookin.hookintech.web.ui.hideFromReaders

/** One color of the light that slides through a line: where it starts and ends, and how strong it is. */
private class Light(val from: Double, val to: Double, val offset: String, val opacity: Double)

private val lights = listOf(
    Light(-1.0, 2.0, "0%", 0.2),
    Light(-0.5, 2.5, "50%", 0.6),
    Light(0.0, 3.0, "100%", 0.2),
)

/** Thin shimmering lines and dots in the margins beside the content, until the 3D is there. */
@Composable
fun CircuitBackground() = Div({ css("flat-circuit") }) {
    Div({
        css("pointer-events-none fixed inset-0 z-0 overflow-hidden")
        hideFromReaders()
    }) {
        Shine()
        Margin("left-0")
        Margin("right-0 -scale-x-100")
    }
}

@Composable
private fun Shine() = SvgTag("svg", {
    attr("width", "0")
    attr("height", "0")
    css("absolute")
    if (prefersStillness) ref {
        it.asDynamic().pauseAnimations()
        onDispose { }
    }
}) {
    SvgTag("defs") {
        SvgTag("linearGradient", { id("shimmer") }) {
            for (light in lights) SvgTag("stop", {
                attr("offset", light.offset)
                attr("stop-color", "#90EE90")
                attr("stop-opacity", "${light.opacity}")
            }) {
                SvgTag("animate", {
                    attr("attributeName", "offset")
                    attr("values", "${light.from}; ${light.to}")
                    attr("dur", "3s")
                    attr("repeatCount", "indefinite")
                })
            }
        }
    }
}

@Composable
private fun Margin(classes: String) = Div({
    css("absolute inset-y-0 w-[clamp(12px,calc(50vw_-_35rem),300px)] overflow-hidden opacity-50 $classes")
}) {
    Piece(CircuitArt.corner, "top-0")
    Piece(CircuitArt.side, "top-1/2 -translate-y-1/2")
    Piece(CircuitArt.corner, "bottom-0 -scale-y-100")
}

@Composable
private fun Piece(drawing: Drawing, classes: String) =
    Svg("absolute left-0 h-[300px] w-[300px] $classes", "0 0 ${CircuitArt.SIZE} ${CircuitArt.SIZE}", {
        attr("fill", "none")
    }) {
        for (line in drawing.lines) SvgPath(line) {
            attr("stroke", "url(#shimmer)")
            attr("stroke-width", "1")
        }
        for ((x, y) in drawing.dots) SvgCircle(x, y, 2.5) { css("fill-greeny") }
    }
