package tech.hookin.hookintech.web.pages

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Footer
import org.jetbrains.compose.web.dom.H1
import org.jetbrains.compose.web.dom.H3
import org.jetbrains.compose.web.dom.Header
import org.jetbrains.compose.web.dom.Main
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import tech.hookin.hookintech.content.Icon
import tech.hookin.hookintech.content.Page
import tech.hookin.hookintech.content.Studies
import tech.hookin.hookintech.content.StudyProgram
import tech.hookin.hookintech.content.Target
import tech.hookin.hookintech.web.ui.IconView
import tech.hookin.hookintech.web.ui.LinkTo
import tech.hookin.hookintech.web.ui.css

/** Study programs, left and right of a line down the page. */
@Composable
fun StudiesPage() = Div({ css("w-full pt-[7vh] bg-background relative overflow-hidden") }) {
    Main({ css("flex flex-col items-center justify-start min-h-screen bg-[#0A1109]/90 py-8 px-4") }) {
        Heading()
        Div({ css("w-full max-w-7xl relative") }) {
            Div({ css("absolute left-1/2 top-0 bottom-0 w-[2px] bg-[#2A3828]") })
            Div({ css("relative py-8") }) {
                Studies.programs.forEachIndexed { index, program ->
                    Div({ css("mb-16") }) { Stop(program, isLeft = index % 2 == 0) }
                }
            }
        }
        Footer({ css("w-full max-w-2xl text-center mt-12 mb-8") }) {
            P({ css("text-[#A0A2A0]/80 italic") }) { Text(Studies.CLOSING) }
        }
    }
}

@Composable
private fun Heading() = Header({ css("w-full max-w-7xl flex items-center justify-between mb-12") }) {
    LinkTo(
        Target.To(Page.Home),
        "text-lg text-[#A0A2A0] hover:scale-110 transition-transform p-4 flex items-center gap-2",
    ) {
        IconView(Icon.ArrowLeft, 24)
        Span { Text(Studies.BACK) }
    }
    Div({ css("text-center") }) {
        H1({ css("text-4xl text-[#A0A2A0] font-bold mb-2") }) { Text(Studies.TITLE) }
        P({ css("text-[#A0A2A0]/80 max-w-xl") }) { Text(Studies.INTRO) }
    }
    // As wide as the link, so that the heading is in the middle.
    Div({ css("w-[88px]") })
}

@Composable
private fun Stop(program: StudyProgram, isLeft: Boolean) = Div({
    css("relative flex w-1/2 ml-auto ${if (isLeft) "justify-end pr-8 mr-[50%]" else "justify-start pl-8 ml-[50%]"}")
}) {
    Div({ css("absolute top-1/2 w-8 h-[2px] bg-[#2A3828] ${if (isLeft) "right-0" else "left-0"}") })
    Div({ css("w-[400px] bg-[#151C14] border border-[#2A3828]/30 rounded-lg p-6 shadow-[0_4px_12px_rgba(15,25,12,0.5)] hover:shadow-[0_6px_16px_rgba(15,25,12,0.6)] hover:border-[#2A3828]/50 transition-all duration-300 relative group") }) {
        Div({ css("absolute -left-3 top-1/2 transform -translate-y-1/2 w-6 h-6 bg-[#2A3828] rounded-full border-4 border-[#151C14] group-hover:bg-[#3A4838] transition-colors duration-300") })
        H3({ css("text-xl text-[#A0A2A0] font-bold group-hover:text-[#B0B2B0] transition-colors duration-300") }) {
            Text(program.title)
        }
        P({ css("text-sm text-[#A0A2A0]/80 mt-3 group-hover:text-[#A0A2A0] transition-colors duration-300") }) {
            Text(program.impact)
        }
        Div({ css("mt-4 pt-3 border-t border-[#2A3828]/30") }) {
            P({ css("text-xs text-[#A0A2A0]/60") }) { Text(Studies.UNIVERSITIES) }
            P({ css("text-sm text-[#A0A2A0]/80") }) { Text(program.universities) }
        }
    }
}
