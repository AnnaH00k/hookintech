package tech.hookin.hookintech.web.ui

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.A
import org.jetbrains.compose.web.dom.AttrBuilderContext
import org.jetbrains.compose.web.dom.ContentBuilder
import org.w3c.dom.HTMLAnchorElement
import tech.hookin.hookintech.content.Target
import tech.hookin.hookintech.web.Router

private const val LEFT_BUTTON: Short = 0

/** A link. Other websites open in a tab of their own. */
@Composable
fun LinkTo(
    target: Target,
    classes: String,
    attrs: AttrBuilderContext<HTMLAnchorElement> = {},
    content: ContentBuilder<HTMLAnchorElement>,
) = A(href = Router.addressOf(target), attrs = {
    css(classes)
    if (target is Target.Outside) {
        attr("target", "_blank")
        attr("rel", "noopener")
    }
    onClick { event ->
        // With a key held or another mouse button, the browser opens a tab or a window.
        val isPlain = event.button == LEFT_BUTTON && !event.ctrlKey && !event.metaKey && !event.shiftKey && !event.altKey
        if (isPlain && Router.canOpen(target)) {
            event.preventDefault()
            Router.open(target)
        }
    }
    attrs()
}, content = content)

object ButtonStyle {
    private const val BASE =
        "inline-flex min-h-12 items-center justify-center rounded-full px-6 text-base font-semibold transition-colors focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-[#D7E0C5]"
    const val PRIMARY = "$BASE bg-[#D7E0C5] text-[#0A1109] hover:bg-white"
    const val OUTLINE = "$BASE border border-[#7C9838] text-[#D7E0C5] hover:bg-[#1A2310]"
}
