package tech.hookin.hookintech.web.consent

import androidx.compose.runtime.Composable
import kotlinx.browser.window
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Text
import tech.hookin.hookintech.web.ui.aria
import tech.hookin.hookintech.web.ui.css

private const val OUTLINED =
    "bg-transparent hover:bg-white/10 text-white text-sm px-4 py-1.5 border border-white rounded-md transition-colors"

@Composable
fun ConsentBanner() {
    if (!Consent.isAsking) return
    Div({
        css("fixed bottom-0 left-0 right-0 bg-black/80 text-white text-sm p-8 flex flex-col items-center justify-center min-h-auto h-auto w-full max-w-full z-50")
        attr("role", "region")
        aria("label", "Cookie consent")
    }) {
        Div({ css("flex flex-col gap-2 w-full") }) {
            P({ css("m-0 text-sm text-white text-center") }) {
                Text("This site would like to use cookies from Google to count visits and show ads. They are only set if you accept.")
            }
            Div({ css("flex flex-wrap items-center justify-center gap-2") }) {
                Choice("Accept all", "bg-green-500 hover:bg-green-600 text-white text-sm px-4 py-1.5 rounded-md transition-colors") {
                    Consent.give(Consent.Answer.Yes)
                }
                Choice("Decline", OUTLINED) { Consent.give(Consent.Answer.No) }
                Choice("Leave page", OUTLINED) { window.location.href = "https://www.google.com" }
            }
        }
    }
}

@Composable
private fun Choice(label: String, classes: String, choose: () -> Unit) = Button({
    attr("type", "button")
    css(classes)
    onClick { choose() }
}) { Text(label) }
