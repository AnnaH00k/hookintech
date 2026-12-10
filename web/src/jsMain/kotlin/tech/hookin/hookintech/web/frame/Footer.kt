package tech.hookin.hookintech.web.frame

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Footer
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Nav
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul
import tech.hookin.hookintech.content.Navigation
import tech.hookin.hookintech.web.consent.Consent
import tech.hookin.hookintech.web.ui.IconView
import tech.hookin.hookintech.web.ui.LinkTo
import tech.hookin.hookintech.web.ui.aria
import tech.hookin.hookintech.web.ui.css
import tech.hookin.hookintech.web.ui.hideFromReaders

private const val LINK = "inline-block py-2 text-moss transition-colors hover:text-cream"
private const val CONTACT =
    "block p-2 text-bark transition-colors hover:text-cream focus-visible:outline focus-visible:outline-2 focus-visible:outline-cream"

@Composable
fun SiteFooter() = Footer({ css("relative z-10 w-full bg-background") }) {
    Div({
        css("trace-line")
        hideFromReaders()
    })
    Div({ css("mx-auto grid max-w-7xl gap-10 px-6 py-14 md:grid-cols-[auto_1fr] md:gap-20") }) {
        Div {
            H2({ css("font-display text-3xl font-bold text-cream") }) { Text("Contact us") }
            Ul({ css("mt-4 flex flex-wrap gap-1") }) {
                for (contact in Navigation.contacts) Li {
                    LinkTo(contact.target, CONTACT, { aria("label", contact.label) }) { IconView(contact.icon, 30) }
                }
            }
        }
        Nav({ aria("label", "Pages") }) {
            Ul({ css("grid grid-cols-2 gap-x-8 sm:grid-cols-3") }) {
                for (link in Navigation.footer) Li {
                    LinkTo(link.target, LINK) { Text(link.label) }
                }
                Li {
                    Button({
                        attr("type", "button")
                        css("$LINK text-left")
                        onClick { Consent.ask() }
                    }) { Text("Cookie settings") }
                }
            }
        }
    }
}
