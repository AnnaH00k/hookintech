package tech.hookin.hookintech.web.pages

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H1
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.Header
import org.jetbrains.compose.web.dom.Img
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Section
import org.jetbrains.compose.web.dom.Text
import tech.hookin.hookintech.content.FabAppContent
import tech.hookin.hookintech.content.Link
import tech.hookin.hookintech.web.ui.LinkTo
import tech.hookin.hookintech.web.ui.css

@Composable
fun FabAppPage() = Div({
    css("flex flex-col justify-start w-[100vw] min-h-[100vh] bg-fabMainBeige text-fabMainBlue font-serif font-semibold cursor-default pt-[100px]")
}) {
    Menu()
    Section({ css("flex flex-col items-center w-full bg-fabMainBlue text-fabMainBeige p-6 py-20") }) {
        H1({ css("text-center text-4xl") }) { Text(FabAppContent.BENEFITS) }
        Section({ css("grid grid-cols-3 gap-6 pt-6 max-w-6xl") }) {
            FabAppContent.benefits.forEachIndexed { index, benefit ->
                // The outer cards stand on the ground, the one between them hangs from above.
                BenefitCard(benefit, if (index == 1) "" else "justify-end")
            }
        }
    }
    About()
}

@Composable
private fun Menu() = Header({
    css("flex flex-row gap-2 top-0 fixed p-4 w-full h-[100px] bg-fabMainBeige shadow-fabMainBlue/20 shadow-xl text-center text-xl items-center justify-between")
}) {
    Div({ css("flex gap-6 font-thin border-0") }) {
        for (entry in FabAppContent.menu) P({ css("p-2 rounded-full") }) { Text(entry) }
    }
    BlueButton(FabAppContent.download)
}

@Composable
private fun BenefitCard(benefit: FabAppContent.Benefit, classes: String) = Div({
    css("bg-[#04091E] flex flex-col items-center gap-4 rounded-lg p-4 max-w-sm font-sans $classes")
}) {
    Img(src = benefit.image, alt = benefit.alt) {
        attr("width", "400")
        attr("height", "200")
        attr("loading", "lazy")
        css("object-cover rounded-lg")
    }
    P { Text(benefit.text) }
}

@Composable
private fun About() = Section({
    css("w-full bg-fabMainBeige text-fabMainBlue p-10 font-sans flex flex-col items-center justify-center text-lg gap-4")
}) {
    H2({ css("text-4xl font-serif") }) { Text(FabAppContent.TITLE) }
    Div({ css("max-w-4xl") }) {
        for (line in FabAppContent.about) P { Text(line) }
    }
    P({ css("font-light") }) { Text(FabAppContent.QUESTIONS) }
    BlueButton(FabAppContent.contact)
}

@Composable
private fun BlueButton(link: Link) =
    LinkTo(link.target, "bg-fabMainBlue text-fabMainBeige py-2 px-4 rounded-lg", { attr("target", "_self") }) {
        Text(link.label)
    }
