package tech.hookin.hookintech.web.frame

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Header
import org.jetbrains.compose.web.dom.Nav
import org.jetbrains.compose.web.dom.Text
import tech.hookin.hookintech.content.Company
import tech.hookin.hookintech.content.Icon
import tech.hookin.hookintech.content.Navigation
import tech.hookin.hookintech.content.Page
import tech.hookin.hookintech.content.Picture
import tech.hookin.hookintech.content.Target
import tech.hookin.hookintech.web.Router
import tech.hookin.hookintech.web.ui.IconView
import tech.hookin.hookintech.web.ui.LinkTo
import tech.hookin.hookintech.web.ui.PictureView
import tech.hookin.hookintech.web.ui.aria
import tech.hookin.hookintech.web.ui.css
import tech.hookin.hookintech.web.ui.hideFromReaders

private const val LINK =
    "whitespace-nowrap rounded px-1.5 py-3 text-[0.8125rem] font-medium text-moss transition-colors hover:text-cream focus-visible:outline focus-visible:outline-2 focus-visible:outline-cream aria-[current]:text-spring sm:px-2 sm:text-base"
private val logo = Picture("images/HookInTechImageWithoutText.png", "${Company.name} home")

@Composable
fun SiteHeader() = Header({ css("fixed inset-x-0 top-0 z-50 bg-background/80 backdrop-blur-md") }) {
    Div({ css("mx-auto flex h-16 max-w-7xl items-center justify-between gap-3 px-3 sm:px-6") }) {
        LinkTo(Target.To(Page.Home), "relative h-11 w-14 shrink-0 sm:w-20") {
            PictureView(logo, 80, 44, "absolute inset-0 h-full w-full object-contain", isUrgent = true)
        }
        Nav({
            css("flex gap-1 sm:gap-4")
            aria("label", "Main")
        }) {
            for (link in Navigation.header) {
                val isOpen = (link.target as? Target.To)?.page == Router.page
                LinkTo(link.target, LINK, { if (isOpen) aria("current", "page") }) { Text(link.label) }
            }
        }
    }
    Div({
        css("h-px bg-edge")
        hideFromReaders()
    })
}

/** The only thing at the top of a page with a look of its own: the way back. */
@Composable
fun BackHeader(frame: String, button: String) = Header {
    Nav {
        Div({ css("flex flex-row items-center justify-center py-4 px-2 gap-2 w-full $frame") }) {
            LinkTo(
                Target.To(Page.WorldChange),
                "sm:text-lg text-md text-center rounded-lg px-3 py-1 $button",
                { aria("label", "Back") },
            ) {
                IconView(Icon.House, 32)
            }
        }
    }
}
