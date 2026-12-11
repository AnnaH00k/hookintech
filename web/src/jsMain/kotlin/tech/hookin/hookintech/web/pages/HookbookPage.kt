package tech.hookin.hookintech.web.pages

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H1
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.Main
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Section
import org.jetbrains.compose.web.dom.Text
import tech.hookin.hookintech.content.HookbookContent
import tech.hookin.hookintech.web.effects.Accordion
import tech.hookin.hookintech.web.effects.AsciiPicture
import tech.hookin.hookintech.web.effects.BeforeAfter
import tech.hookin.hookintech.web.effects.section
import tech.hookin.hookintech.web.effects.styleByScroll
import tech.hookin.hookintech.web.frame.SiteFooter
import tech.hookin.hookintech.web.prefersStillness
import tech.hookin.hookintech.web.scene.Cleanup
import tech.hookin.hookintech.web.ui.LinkTo
import tech.hookin.hookintech.web.ui.PictureView
import tech.hookin.hookintech.web.ui.css

private const val HEADING = "max-w-[18ch] font-serif text-4xl font-bold leading-tight text-[#f0e4d0] text-balance sm:text-6xl"
private const val INTRO = "mt-4 max-w-[52ch] text-lg leading-relaxed sm:text-xl"

/** It looks like an old book, unlike the other pages. */
@Composable
fun HookbookPage() = Div({ css("relative isolate bg-[#1d150a] text-[#cbbfae]") }) {
    Main {
        Hero()
        Div({ css("mx-auto max-w-7xl space-y-28 px-6 py-28 sm:space-y-40 sm:py-40") }) {
            Drafts()
            Chapters()
            Section {
                H2({ css("font-serif text-2xl font-bold text-[#f0e4d0]") }) { Text(HookbookContent.LIBRARY) }
                P({ css("mt-2 max-w-[52ch] text-lg") }) { Text(HookbookContent.LIBRARY_INTRO) }
                Div({ css("mt-10") }) {
                    LinkTo(
                        HookbookContent.end.target,
                        "inline-flex min-h-12 items-center rounded-full border border-[#8B7355] px-6 font-semibold text-[#f0e4d0] transition-colors hover:bg-[#2d2016] focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-[#f0e4d0]",
                    ) { Text(HookbookContent.end.label) }
                }
            }
        }
    }
    SiteFooter()
}

/** Letters that become the world they tell about. */
@Composable
private fun Hero() = Section({
    css("relative ${if (prefersStillness) "h-screen" else "h-[260vh]"}")
    ref { element ->
        val cleanup = Cleanup()
        if (!prefersStillness) element.section().styleByScroll(cleanup)
        onDispose { cleanup.run() }
    }
}) {
    Div({ css("sticky top-0 h-screen overflow-hidden") }) {
        PictureView(HookbookContent.world, 1600, 900, "${if (prefersStillness) "" else "story-world"} absolute inset-0 h-full w-full object-cover", isUrgent = true)
        if (!prefersStillness) AsciiPicture(HookbookContent.world, "story-letters absolute inset-0")
        Div({ css("pointer-events-none absolute inset-0 bg-gradient-to-t from-[#1d150a] via-[#1d150a]/50 to-transparent") })
        Div({ css("absolute inset-x-0 bottom-0 mx-auto max-w-7xl px-6 pb-16") }) {
            P({ css("text-lg text-[#f0e4d0]") }) { Text(HookbookContent.status) }
            H1({ css("mt-2 font-serif text-6xl font-bold text-[#f0e4d0] sm:text-8xl") }) { Text(HookbookContent.TITLE) }
            P({ css("mt-2 font-serif text-3xl italic text-[#f0e4d0]") }) { Text(HookbookContent.SUBTITLE) }
            P({ css("mt-5 max-w-[46ch] text-lg leading-relaxed text-[#f0e4d0] sm:text-xl") }) { Text(HookbookContent.INTRO) }
        }
    }
}

@Composable
private fun Drafts() = Section {
    H2({ css(HEADING) }) { Text(HookbookContent.DRAFT_TITLE) }
    P({ css(INTRO) }) { Text(HookbookContent.DRAFT_INTRO) }
    BeforeAfter(
        HookbookContent.DRAFT_INTRO,
        "mt-10 h-[30rem] max-w-5xl overflow-hidden rounded-2xl border border-[#4A3C31] sm:h-96",
        before = {
            Div({ css("draft-rough h-full p-7 sm:p-12") }) {
                P({ css("text-sm font-bold") }) { Text(HookbookContent.DRAFT) }
                P({ css("mt-4 text-lg leading-8 sm:text-3xl sm:leading-[3rem]") }) { Text(HookbookContent.ROUGH) }
            }
        },
        after = {
            Div({ css("draft-finished h-full p-7 sm:p-12") }) {
                P({ css("text-right text-sm font-bold") }) { Text(HookbookContent.FINISHED) }
                P({ css("mt-4 font-serif text-xl leading-8 sm:text-3xl sm:leading-[3rem]") }) { Text(HookbookContent.POLISHED) }
            }
        },
    )
}

@Composable
private fun Chapters() = Section {
    H2({ css(HEADING) }) { Text(HookbookContent.CHAPTERS_TITLE) }
    P({ css("$INTRO mb-10") }) { Text(HookbookContent.CHAPTERS_INTRO) }
    Accordion(HookbookContent.chapters, "accordion-books")
}
