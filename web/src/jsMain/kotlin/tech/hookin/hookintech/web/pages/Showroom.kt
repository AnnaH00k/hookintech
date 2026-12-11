package tech.hookin.hookintech.web.pages

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Blockquote
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.H3
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Section
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul
import tech.hookin.hookintech.content.Design
import tech.hookin.hookintech.content.Designs
import tech.hookin.hookintech.content.Target
import tech.hookin.hookintech.web.effects.DesignDemo
import tech.hookin.hookintech.web.effects.SketchPad
import tech.hookin.hookintech.web.prefersStillness
import tech.hookin.hookintech.web.ui.ButtonStyle
import tech.hookin.hookintech.web.ui.LinkTo
import tech.hookin.hookintech.web.ui.css

/** The design concepts of the site, as a first taste of the showroom to come. */
@Composable
internal fun Showroom() {
    if (prefersStillness) StillShowroom() else {
        Section({
            id(Designs.ID)
            css("$COLUMN scroll-mt-28 text-center")
        }) { P({ css("mx-auto $INTRO") }) { Text(Designs.INTRO) } }
        SketchPad(Designs.all, Designs.TITLE) { design, isSeen -> Sheet(design, isSeen) }
    }
}

private const val INTRO = "max-w-[55ch] text-lg leading-relaxed sm:text-xl"

@Composable
private fun StillShowroom() = Section({
    id(Designs.ID)
    css("$COLUMN scroll-mt-16")
}) {
    H2({ css("max-w-[16ch] font-display text-4xl font-bold leading-tight text-cream text-balance sm:text-6xl") }) { Text(Designs.TITLE) }
    P({ css("mt-4 $INTRO") }) { Text(Designs.INTRO) }
    Ul({ css("mt-12 grid gap-x-12 gap-y-14 sm:grid-cols-2") }) {
        for (design in Designs.all) Li {
            Words(design, "text-cream", "border-spring text-cream", "text-spring")
            LinkTo(Target.To(design.page), ButtonStyle.OUTLINE, { css("mt-5") }) { Text(Designs.SEE) }
        }
    }
}

/** A sheet of the sketch pad: the concept at work, and the words for it. */
@Composable
private fun Sheet(design: Design, isSeen: () -> Boolean) {
    DesignDemo(design, "sheet-demo", isSeen)
    Div({ css("sheet-words") }) {
        Words(design, "text-background", "border-background/40 text-background", "text-background/70")
        Div({ css("mt-4 lg:mt-8") }) {
            LinkTo(
                Target.To(design.page),
                "inline-block rounded-lg bg-background px-5 py-2.5 font-semibold text-cream transition-opacity hover:opacity-80 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-background",
            ) { Text(Designs.SEE) }
        }
    }
}

@Composable
private fun Words(design: Design, nameColor: String, promptColor: String, askColor: String) {
    H3({ css("font-display text-3xl font-bold leading-tight text-balance sm:text-4xl xl:text-5xl $nameColor") }) { Text(design.name) }
    P({ css("sheet-description mt-2 max-w-[40ch] text-base leading-snug sm:text-lg sm:leading-relaxed lg:mt-4") }) { Text(design.description) }
    Blockquote({ css("mt-3 max-w-[46ch] border-l-2 pl-4 text-base leading-snug sm:leading-relaxed lg:mt-6 $promptColor") }) {
        Span({ css("block text-sm $askColor") }) { Text(Designs.ASK) }
        Text(design.prompt)
    }
}
