package tech.hookin.hookintech.web

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.browser.document
import kotlinx.browser.window
import org.w3c.dom.HTMLElement
import tech.hookin.hookintech.content.Page
import tech.hookin.hookintech.content.Target

/** Changes pages without loading them anew. */
object Router {
    /** The open page, or null for an address that does not exist. */
    var page by mutableStateOf(Page.ofPath(currentPath()))
        private set

    fun start() {
        if (!isPrerendering) leaveFormerAddress()
        window.addEventListener("popstate", { page = Page.ofPath(currentPath()) })
    }

    /** A page that was opened by an address it had before shows the one it has now. */
    private fun leaveFormerAddress() {
        val page = page ?: return
        if (currentPath().trim('/') !in page.formerPaths) return
        window.history.replaceState(null, "", asset(page.path) + window.location.search + window.location.hash)
    }

    fun addressOf(target: Target): String = when (target) {
        is Target.To -> asset(target.page.path)
        is Target.Section -> (if (page == Page.Home) "" else asset("")) + "#${target.id}"
        is Target.Outside -> target.address
    }

    /** Whether this happens inside of the site, rather than by the browser. */
    fun canOpen(target: Target): Boolean =
        target is Target.To || (target is Target.Section && page != Page.Home)

    fun open(target: Target) {
        val address = addressOf(target)
        window.history.pushState(null, "", address)
        page = Page.ofPath(currentPath())
        if (target is Target.To) window.scrollTo(0.0, 0.0)
    }

    /** Brings the part of the page that the address names into view, if there is one. */
    fun showSection() {
        val id = window.location.hash.drop(1)
        if (id.isNotEmpty()) (document.getElementById(id) as? HTMLElement)?.showAtOnce()
    }
}

/** Scrolls there without gliding. */
fun HTMLElement.showAtOnce() {
    val options = js("({})")
    options.behavior = "instant"
    asDynamic().scrollIntoView(options)
}
