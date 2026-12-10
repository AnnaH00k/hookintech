package tech.hookin.hookintech.web.pages

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Section
import org.jetbrains.compose.web.dom.Text
import tech.hookin.hookintech.content.Privacy
import tech.hookin.hookintech.content.Target
import tech.hookin.hookintech.web.frame.PageShell
import tech.hookin.hookintech.web.ui.ButtonStyle
import tech.hookin.hookintech.web.ui.LinkTo
import tech.hookin.hookintech.web.ui.css

@Composable
fun DataSecurityPage() = PageShell(Privacy.TITLE) {
    Div({ css("max-w-[70ch] space-y-10") }) {
        for (passage in Privacy.passages) Section {
            H2({ css("font-display text-2xl font-bold text-cream") }) { Text(passage.title) }
            P({ css("mt-3 text-lg leading-relaxed") }) { Text(passage.text) }
        }
        LinkTo(Target.email, ButtonStyle.OUTLINE) { Text(Privacy.CONTACT) }
    }
}
