package tech.hookin.hookintech.web.pages

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Table
import org.jetbrains.compose.web.dom.Tbody
import org.jetbrains.compose.web.dom.Td
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Th
import org.jetbrains.compose.web.dom.Thead
import org.jetbrains.compose.web.dom.Tr
import tech.hookin.hookintech.content.Idea
import tech.hookin.hookintech.content.Ideas
import tech.hookin.hookintech.content.Target
import tech.hookin.hookintech.web.frame.PageShell
import tech.hookin.hookintech.web.ui.LinkTo
import tech.hookin.hookintech.web.ui.css

/** A table on wide screens, a list of blocks on phones. */
@Composable
fun IdeasPage() = PageShell(Ideas.TITLE) {
    Table({ css("block w-full text-left md:table") }) {
        Thead({ css("sr-only md:not-sr-only md:table-header-group") }) {
            Tr({ css("text-cream") }) {
                val widths = listOf("w-1/4 pr-6", "pr-6", "w-1/4")
                for ((name, width) in Ideas.columns.zip(widths)) Th({
                    attr("scope", "col")
                    css("py-3 font-semibold $width")
                }) { Text(name) }
            }
        }
        Tbody({ css("block md:table-row-group") }) {
            for (idea in Ideas.all) IdeaRow(idea)
        }
    }
}

@Composable
private fun IdeaRow(idea: Idea) = Tr({
    css("block border-t border-edge py-5 align-top md:table-row md:py-0")
}) {
    Th({
        attr("scope", "row")
        css("block text-lg font-semibold text-cream md:table-cell md:py-4 md:pr-6")
    }) {
        val page = idea.page
        if (page == null) Text(idea.name)
        else LinkTo(Target.To(page), "text-spring underline underline-offset-4 transition-colors hover:text-cream") {
            Text(idea.name)
        }
    }
    Td({ css("block break-words pt-1 [overflow-wrap:anywhere] md:table-cell md:py-4 md:pr-6") }) {
        Text(idea.description)
    }
    Td({ css("block pt-2 text-bark md:table-cell md:py-4") }) { Text(idea.audience) }
}
