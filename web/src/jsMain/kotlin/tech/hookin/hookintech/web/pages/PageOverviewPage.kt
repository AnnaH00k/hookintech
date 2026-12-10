package tech.hookin.hookintech.web.pages

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul
import tech.hookin.hookintech.content.Page
import tech.hookin.hookintech.content.PageOverview
import tech.hookin.hookintech.content.Target
import tech.hookin.hookintech.web.frame.PageShell
import tech.hookin.hookintech.web.ui.LinkTo
import tech.hookin.hookintech.web.ui.css

private const val LINK =
    "inline-block py-1.5 text-lg text-cream transition-colors hover:text-spring focus-visible:outline focus-visible:outline-2 focus-visible:outline-cream"

@Composable
fun PageOverviewPage() = PageShell(PageOverview.title, PageOverview.INTRO) {
    Ul({ css("space-y-1 border-l-2 border-edge pl-5") }) {
        for (page in Page.listed) Li({ css("break-words") }) {
            LinkTo(Target.To(page), LINK) { Text(page.listName) }
        }
    }
}
