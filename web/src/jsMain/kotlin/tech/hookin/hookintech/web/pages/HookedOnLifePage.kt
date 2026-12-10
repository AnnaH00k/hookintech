package tech.hookin.hookintech.web.pages

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.A
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H1
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.H3
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Main
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Section
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul
import tech.hookin.hookintech.content.LifeContent
import tech.hookin.hookintech.content.LineIcon
import tech.hookin.hookintech.content.Passage
import tech.hookin.hookintech.web.ui.LineIconView
import tech.hookin.hookintech.web.ui.css

@Composable
fun HookedOnLifePage() = Main({ css("flex flex-col items-center min-h-screen justify-between py-20 bg-[#C4B8AC] w-full") }) {
    Section({ css("bg-[#D1C8BD] rounded-xl py-12 px-4") }) {
        Div({ css("flex flex-col items-center justify-center max-w-4xl mx-auto") }) {
            H1({ css("text-4xl text-[#7E674E] text-center font-bold mb-6") }) { Text(LifeContent.TITLE) }
            P({ css("text-lg text-[#1E0C08] text-center mb-8") }) { Text(LifeContent.INTRO) }
            P({ css("text-sm text-[#7E674E] italic text-center") }) { Text(LifeContent.MOTTO) }
        }
    }
    Block {
        Heading(LifeContent.GOALS)
        CheckList(LifeContent.goals)
    }
    Section({ css("w-full flex items-center justify-center py-8") }) {
        Div({ css("container grid grid-cols-1 gap-6 px-4 md:grid-cols-2 lg:grid-cols-3 lg:gap-8") }) {
            for (feature in LifeContent.features) FeatureCard(feature)
        }
    }
    Block {
        Heading(LifeContent.ACCESS)
        P({ css("text-lg text-[#1E0C08] text-center mb-8") }) { Text(LifeContent.ACCESS_INTRO) }
        CheckList(LifeContent.measures)
    }
}

@Composable
private fun Block(content: @Composable () -> Unit) = Section({ css("py-8 px-4") }) {
    Div({ css("max-w-4xl mx-auto") }) { content() }
}

@Composable
private fun Heading(text: String) =
    H2({ css("text-3xl text-[#7E674E] font-bold text-center mb-6") }) { Text(text) }

@Composable
private fun CheckList(items: List<String>) = Ul({ css("grid grid-cols-1 md:grid-cols-2 gap-4") }) {
    for (item in items) Li({ css("flex items-start mb-4") }) {
        LineIconView(LineIcon.Check, "h-6 w-6 mr-2 text-[#7E674E]")
        Span({ css("text-lg text-[#1E0C08]") }) { Text(item) }
    }
}

@Composable
private fun FeatureCard(feature: Passage) = Div({
    css("flex flex-col items-start justify-center group rounded-lg p-6 shadow-sm transition-all hover:shadow-lg bg-[#D1C8BD]")
}) {
    H3({ css("mb-2 text-xl font-semibold text-[#1E0C08]") }) { Text(feature.title) }
    P({ css("mb-4 text-[#1E0C08]") }) { Text(feature.text) }
    A(href = "#", attrs = {
        css("inline-flex h-9 items-center justify-center rounded-md bg-[#1E0C08] opacity-30 px-4 text-sm font-medium text-[#F3EFEC] shadow transition-colors hover:bg-[#1E0C08] focus-visible:outline-none focus-visible:ring-1 focus-visible:ring-[#1E0C08]")
    }) { Text(LifeContent.MORE) }
}
