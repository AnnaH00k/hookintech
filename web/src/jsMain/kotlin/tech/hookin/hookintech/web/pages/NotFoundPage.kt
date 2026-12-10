package tech.hookin.hookintech.web.pages

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Text
import tech.hookin.hookintech.content.Page
import tech.hookin.hookintech.content.Target
import tech.hookin.hookintech.web.frame.PageShell
import tech.hookin.hookintech.web.ui.ButtonStyle
import tech.hookin.hookintech.web.ui.LinkTo

@Composable
fun NotFoundPage() = PageShell("Page not found", "There is nothing at this address.") {
    LinkTo(Target.To(Page.Home), ButtonStyle.OUTLINE) { Text("Go to the home page") }
}
