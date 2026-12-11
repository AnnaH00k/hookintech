package tech.hookin.hookintech.web

import kotlinx.browser.document
import org.w3c.dom.Element
import org.w3c.dom.HTMLElement
import tech.hookin.hookintech.content.Company
import tech.hookin.hookintech.content.Page

/** What browsers and search engines are told about the open page. */
object Head {
    fun describe(page: Page?) {
        document.title = titleOf(page)
        set("meta[name=description]", "content", page?.description ?: Company.DESCRIPTION)
        set("link[rel=canonical]", "href", "${Company.ADDRESS}/${page?.path.orEmpty()}")
        val robots = if (page == null) "noindex" else "index, follow"
        set("meta[name=robots]", "content", robots)
    }

    private fun titleOf(page: Page?): String = when (page) {
        null -> "Page not found – ${Company.name}"
        Page.Home -> "${Company.name} – ${page.title}"
        else -> "${page.title} – ${Company.name}"
    }

    private fun set(selector: String, attribute: String, value: String) {
        document.head?.querySelector(selector).unsafeCast<Element?>()?.setAttribute(attribute, value)
    }

    /** Tells the build which pages there are. */
    fun listPages() {
        val root = document.documentElement as HTMLElement
        root.setAttribute("data-pages", Page.entries.joinToString(",") { it.path })
        root.setAttribute("data-former-pages", Page.entries.flatMap { it.formerPaths }.joinToString(","))
    }
}
